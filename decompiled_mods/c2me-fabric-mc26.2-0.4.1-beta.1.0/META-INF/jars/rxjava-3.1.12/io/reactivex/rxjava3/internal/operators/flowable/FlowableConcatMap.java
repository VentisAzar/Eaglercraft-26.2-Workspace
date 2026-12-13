package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.exceptions.QueueOverflowException;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionArbiter;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.internal.util.ErrorMode;
import io.reactivex.rxjava3.internal.util.HalfSerializer;
import io.reactivex.rxjava3.operators.QueueSubscription;
import io.reactivex.rxjava3.operators.SimpleQueue;
import io.reactivex.rxjava3.operators.SpscArrayQueue;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableConcatMap<T, R> extends AbstractFlowableWithUpstream<T, R> {
   final Function<? super T, ? extends Publisher<? extends R>> mapper;
   final int prefetch;
   final ErrorMode errorMode;

   public FlowableConcatMap(Flowable<T> source, Function<? super T, ? extends Publisher<? extends R>> mapper, int prefetch, ErrorMode errorMode) {
      super(source);
      this.mapper = mapper;
      this.prefetch = prefetch;
      this.errorMode = errorMode;
   }

   public static <T, R> Subscriber<T> subscribe(
      Subscriber<? super R> s, Function<? super T, ? extends Publisher<? extends R>> mapper, int prefetch, ErrorMode errorMode
   ) {
      switch (errorMode) {
         case BOUNDARY:
            return new FlowableConcatMap.ConcatMapDelayed<>(s, mapper, prefetch, false);
         case END:
            return new FlowableConcatMap.ConcatMapDelayed<>(s, mapper, prefetch, true);
         default:
            return new FlowableConcatMap.ConcatMapImmediate<>(s, mapper, prefetch);
      }
   }

   @Override
   protected void subscribeActual(Subscriber<? super R> s) {
      if (!FlowableScalarXMap.tryScalarXMapSubscribe(this.source, s, this.mapper)) {
         this.source.subscribe(subscribe(s, this.mapper, this.prefetch, this.errorMode));
      }
   }

   abstract static class BaseConcatMapSubscriber<T, R>
      extends AtomicInteger
      implements FlowableSubscriber<T>,
      FlowableConcatMap.ConcatMapSupport<R>,
      Subscription {
      private static final long serialVersionUID = -3511336836796789179L;
      final FlowableConcatMap.ConcatMapInner<R> inner;
      final Function<? super T, ? extends Publisher<? extends R>> mapper;
      final int prefetch;
      final int limit;
      Subscription upstream;
      int consumed;
      SimpleQueue<T> queue;
      volatile boolean done;
      volatile boolean cancelled;
      final AtomicThrowable errors;
      volatile boolean active;
      int sourceMode;

      BaseConcatMapSubscriber(Function<? super T, ? extends Publisher<? extends R>> mapper, int prefetch) {
         this.mapper = mapper;
         this.prefetch = prefetch;
         this.limit = prefetch - (prefetch >> 2);
         this.inner = new FlowableConcatMap.ConcatMapInner<>(this);
         this.errors = new AtomicThrowable();
      }

      @Override
      public final void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            if (s instanceof QueueSubscription) {
               QueueSubscription<T> f = (QueueSubscription<T>)s;
               int m = f.requestFusion(7);
               if (m == 1) {
                  this.sourceMode = m;
                  this.queue = f;
                  this.done = true;
                  this.subscribeActual();
                  this.drain();
                  return;
               }

               if (m == 2) {
                  this.sourceMode = m;
                  this.queue = f;
                  this.subscribeActual();
                  s.request(this.prefetch);
                  return;
               }
            }

            this.queue = new SpscArrayQueue<>(this.prefetch);
            this.subscribeActual();
            s.request(this.prefetch);
         }
      }

      abstract void drain();

      abstract void subscribeActual();

      public final void onNext(T t) {
         if (this.sourceMode != 2 && !this.queue.offer(t)) {
            this.upstream.cancel();
            this.onError(new QueueOverflowException());
         } else {
            this.drain();
         }
      }

      public final void onComplete() {
         this.done = true;
         this.drain();
      }

      @Override
      public final void innerComplete() {
         this.active = false;
         this.drain();
      }
   }

   static final class ConcatMapDelayed<T, R> extends FlowableConcatMap.BaseConcatMapSubscriber<T, R> {
      private static final long serialVersionUID = -2945777694260521066L;
      final Subscriber<? super R> downstream;
      final boolean veryEnd;

      ConcatMapDelayed(Subscriber<? super R> actual, Function<? super T, ? extends Publisher<? extends R>> mapper, int prefetch, boolean veryEnd) {
         super(mapper, prefetch);
         this.downstream = actual;
         this.veryEnd = veryEnd;
      }

      @Override
      void subscribeActual() {
         this.downstream.onSubscribe(this);
      }

      public void onError(Throwable t) {
         if (this.errors.tryAddThrowableOrReport(t)) {
            this.done = true;
            this.drain();
         }
      }

      @Override
      public void innerNext(R value) {
         this.downstream.onNext(value);
      }

      @Override
      public void innerError(Throwable e) {
         if (this.errors.tryAddThrowableOrReport(e)) {
            if (!this.veryEnd) {
               this.upstream.cancel();
               this.done = true;
            }

            this.active = false;
            this.drain();
         }
      }

      public void request(long n) {
         this.inner.request(n);
      }

      public void cancel() {
         if (!this.cancelled) {
            this.cancelled = true;
            this.inner.cancel();
            this.upstream.cancel();
            this.errors.tryTerminateAndReport();
         }
      }

      @Override
      void drain() {
         if (this.getAndIncrement() == 0) {
            while (true) {
               if (this.cancelled) {
                  return;
               }

               if (!this.active) {
                  boolean d = this.done;
                  if (d && !this.veryEnd) {
                     Throwable ex = this.errors.get();
                     if (ex != null) {
                        this.errors.tryTerminateConsumer(this.downstream);
                        return;
                     }
                  }

                  T v;
                  try {
                     v = this.queue.poll();
                  } catch (Throwable e) {
                     Exceptions.throwIfFatal(e);
                     this.upstream.cancel();
                     this.errors.tryAddThrowableOrReport(e);
                     this.errors.tryTerminateConsumer(this.downstream);
                     return;
                  }

                  boolean empty = v == null;
                  if (d && empty) {
                     this.errors.tryTerminateConsumer(this.downstream);
                     return;
                  }

                  if (!empty) {
                     Publisher<? extends R> p;
                     try {
                        p = Objects.requireNonNull((Publisher<? extends R>)this.mapper.apply(v), "The mapper returned a null Publisher");
                     } catch (Throwable e) {
                        Exceptions.throwIfFatal(e);
                        this.upstream.cancel();
                        this.errors.tryAddThrowableOrReport(e);
                        this.errors.tryTerminateConsumer(this.downstream);
                        return;
                     }

                     if (this.sourceMode != 1) {
                        int c = this.consumed + 1;
                        if (c == this.limit) {
                           this.consumed = 0;
                           this.upstream.request(c);
                        } else {
                           this.consumed = c;
                        }
                     }

                     if (p instanceof Supplier) {
                        Supplier<R> supplier = (Supplier<R>)p;

                        R vr;
                        try {
                           vr = supplier.get();
                        } catch (Throwable e) {
                           Exceptions.throwIfFatal(e);
                           this.errors.tryAddThrowableOrReport(e);
                           if (!this.veryEnd) {
                              this.upstream.cancel();
                              this.errors.tryTerminateConsumer(this.downstream);
                              return;
                           }

                           vr = null;
                        }

                        if (vr == null) {
                           continue;
                        }

                        if (this.inner.isUnbounded()) {
                           this.downstream.onNext(vr);
                           continue;
                        }

                        this.active = true;
                        this.inner.setSubscription(new FlowableConcatMap.SimpleScalarSubscription<>(vr, this.inner));
                     } else {
                        this.active = true;
                        p.subscribe(this.inner);
                     }
                  }
               }

               if (this.decrementAndGet() == 0) {
                  break;
               }
            }
         }
      }
   }

   static final class ConcatMapImmediate<T, R> extends FlowableConcatMap.BaseConcatMapSubscriber<T, R> {
      private static final long serialVersionUID = 7898995095634264146L;
      final Subscriber<? super R> downstream;
      final AtomicInteger wip;

      ConcatMapImmediate(Subscriber<? super R> actual, Function<? super T, ? extends Publisher<? extends R>> mapper, int prefetch) {
         super(mapper, prefetch);
         this.downstream = actual;
         this.wip = new AtomicInteger();
      }

      @Override
      void subscribeActual() {
         this.downstream.onSubscribe(this);
      }

      public void onError(Throwable t) {
         this.inner.cancel();
         HalfSerializer.onError(this.downstream, t, this, this.errors);
      }

      @Override
      public void innerNext(R value) {
         HalfSerializer.onNext(this.downstream, value, this, this.errors);
      }

      @Override
      public void innerError(Throwable e) {
         this.upstream.cancel();
         HalfSerializer.onError(this.downstream, e, this, this.errors);
      }

      public void request(long n) {
         this.inner.request(n);
      }

      public void cancel() {
         if (!this.cancelled) {
            this.cancelled = true;
            this.inner.cancel();
            this.upstream.cancel();
            this.errors.tryTerminateAndReport();
         }
      }

      @Override
      void drain() {
         if (this.wip.getAndIncrement() == 0) {
            while (true) {
               if (this.cancelled) {
                  return;
               }

               if (!this.active) {
                  boolean d = this.done;

                  T v;
                  try {
                     v = this.queue.poll();
                  } catch (Throwable e) {
                     Exceptions.throwIfFatal(e);
                     this.upstream.cancel();
                     this.errors.tryAddThrowableOrReport(e);
                     this.errors.tryTerminateConsumer(this.downstream);
                     return;
                  }

                  boolean empty = v == null;
                  if (d && empty) {
                     this.downstream.onComplete();
                     return;
                  }

                  if (!empty) {
                     Publisher<? extends R> p;
                     try {
                        p = Objects.requireNonNull((Publisher<? extends R>)this.mapper.apply(v), "The mapper returned a null Publisher");
                     } catch (Throwable e) {
                        Exceptions.throwIfFatal(e);
                        this.upstream.cancel();
                        this.errors.tryAddThrowableOrReport(e);
                        this.errors.tryTerminateConsumer(this.downstream);
                        return;
                     }

                     if (this.sourceMode != 1) {
                        int c = this.consumed + 1;
                        if (c == this.limit) {
                           this.consumed = 0;
                           this.upstream.request(c);
                        } else {
                           this.consumed = c;
                        }
                     }

                     if (p instanceof Supplier) {
                        Supplier<R> supplier = (Supplier<R>)p;

                        R vr;
                        try {
                           vr = supplier.get();
                        } catch (Throwable e) {
                           Exceptions.throwIfFatal(e);
                           this.upstream.cancel();
                           this.errors.tryAddThrowableOrReport(e);
                           this.errors.tryTerminateConsumer(this.downstream);
                           return;
                        }

                        if (vr == null) {
                           continue;
                        }

                        if (this.inner.isUnbounded()) {
                           if (!HalfSerializer.onNext(this.downstream, vr, this, this.errors)) {
                              return;
                           }
                           continue;
                        }

                        this.active = true;
                        this.inner.setSubscription(new FlowableConcatMap.SimpleScalarSubscription<>(vr, this.inner));
                     } else {
                        this.active = true;
                        p.subscribe(this.inner);
                     }
                  }
               }

               if (this.wip.decrementAndGet() == 0) {
                  break;
               }
            }
         }
      }
   }

   static final class ConcatMapInner<R> extends SubscriptionArbiter implements FlowableSubscriber<R> {
      private static final long serialVersionUID = 897683679971470653L;
      final FlowableConcatMap.ConcatMapSupport<R> parent;
      long produced;

      ConcatMapInner(FlowableConcatMap.ConcatMapSupport<R> parent) {
         super(false);
         this.parent = parent;
      }

      @Override
      public void onSubscribe(Subscription s) {
         this.setSubscription(s);
      }

      public void onNext(R t) {
         this.produced++;
         this.parent.innerNext(t);
      }

      public void onError(Throwable t) {
         long p = this.produced;
         if (p != 0L) {
            this.produced = 0L;
            this.produced(p);
         }

         this.parent.innerError(t);
      }

      public void onComplete() {
         long p = this.produced;
         if (p != 0L) {
            this.produced = 0L;
            this.produced(p);
         }

         this.parent.innerComplete();
      }
   }

   interface ConcatMapSupport<T> {
      void innerNext(T value);

      void innerComplete();

      void innerError(Throwable e);
   }

   static final class SimpleScalarSubscription<T> extends AtomicBoolean implements Subscription {
      private static final long serialVersionUID = -7606889335172043256L;
      final Subscriber<? super T> downstream;
      final T value;

      SimpleScalarSubscription(T value, Subscriber<? super T> downstream) {
         this.value = value;
         this.downstream = downstream;
      }

      public void request(long n) {
         if (n > 0L && this.compareAndSet(false, true)) {
            Subscriber<? super T> a = this.downstream;
            a.onNext(this.value);
            a.onComplete();
         }
      }

      public void cancel() {
      }
   }
}
