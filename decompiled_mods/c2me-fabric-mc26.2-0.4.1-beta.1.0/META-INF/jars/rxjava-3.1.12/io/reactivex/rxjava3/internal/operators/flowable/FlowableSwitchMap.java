package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.exceptions.QueueOverflowException;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.operators.QueueSubscription;
import io.reactivex.rxjava3.operators.SimpleQueue;
import io.reactivex.rxjava3.operators.SpscArrayQueue;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableSwitchMap<T, R> extends AbstractFlowableWithUpstream<T, R> {
   final Function<? super T, ? extends Publisher<? extends R>> mapper;
   final int bufferSize;
   final boolean delayErrors;

   public FlowableSwitchMap(Flowable<T> source, Function<? super T, ? extends Publisher<? extends R>> mapper, int bufferSize, boolean delayErrors) {
      super(source);
      this.mapper = mapper;
      this.bufferSize = bufferSize;
      this.delayErrors = delayErrors;
   }

   @Override
   protected void subscribeActual(Subscriber<? super R> s) {
      if (!FlowableScalarXMap.tryScalarXMapSubscribe(this.source, s, this.mapper)) {
         this.source.subscribe(new FlowableSwitchMap.SwitchMapSubscriber<>(s, this.mapper, this.bufferSize, this.delayErrors));
      }
   }

   static final class SwitchMapInnerSubscriber<T, R> extends AtomicReference<Subscription> implements FlowableSubscriber<R> {
      private static final long serialVersionUID = 3837284832786408377L;
      final FlowableSwitchMap.SwitchMapSubscriber<T, R> parent;
      final long index;
      final int bufferSize;
      volatile SimpleQueue<R> queue;
      volatile boolean done;
      int fusionMode;

      SwitchMapInnerSubscriber(FlowableSwitchMap.SwitchMapSubscriber<T, R> parent, long index, int bufferSize) {
         this.parent = parent;
         this.index = index;
         this.bufferSize = bufferSize;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.setOnce(this, s)) {
            if (s instanceof QueueSubscription) {
               QueueSubscription<R> qs = (QueueSubscription<R>)s;
               int m = qs.requestFusion(7);
               if (m == 1) {
                  this.fusionMode = m;
                  this.queue = qs;
                  this.done = true;
                  this.parent.drain();
                  return;
               }

               if (m == 2) {
                  this.fusionMode = m;
                  this.queue = qs;
                  s.request(this.bufferSize);
                  return;
               }
            }

            this.queue = new SpscArrayQueue<>(this.bufferSize);
            s.request(this.bufferSize);
         }
      }

      public void onNext(R t) {
         FlowableSwitchMap.SwitchMapSubscriber<T, R> p = this.parent;
         if (this.index == p.unique) {
            if (this.fusionMode == 0 && !this.queue.offer(t)) {
               this.onError(new QueueOverflowException());
               return;
            }

            p.drain();
         }
      }

      public void onError(Throwable t) {
         FlowableSwitchMap.SwitchMapSubscriber<T, R> p = this.parent;
         if (this.index == p.unique && p.errors.tryAddThrowable(t)) {
            if (!p.delayErrors) {
               p.upstream.cancel();
               p.done = true;
            }

            this.done = true;
            p.drain();
         } else {
            RxJavaPlugins.onError(t);
         }
      }

      public void onComplete() {
         FlowableSwitchMap.SwitchMapSubscriber<T, R> p = this.parent;
         if (this.index == p.unique) {
            this.done = true;
            p.drain();
         }
      }

      public void cancel() {
         SubscriptionHelper.cancel(this);
      }

      public void request(long n) {
         if (this.fusionMode != 1) {
            this.get().request(n);
         }
      }
   }

   static final class SwitchMapSubscriber<T, R> extends AtomicInteger implements FlowableSubscriber<T>, Subscription {
      private static final long serialVersionUID = -3491074160481096299L;
      final Subscriber<? super R> downstream;
      final Function<? super T, ? extends Publisher<? extends R>> mapper;
      final int bufferSize;
      final boolean delayErrors;
      volatile boolean done;
      final AtomicThrowable errors;
      volatile boolean cancelled;
      Subscription upstream;
      final AtomicReference<FlowableSwitchMap.SwitchMapInnerSubscriber<T, R>> active = new AtomicReference<>();
      final AtomicLong requested = new AtomicLong();
      static final FlowableSwitchMap.SwitchMapInnerSubscriber<Object, Object> CANCELLED = new FlowableSwitchMap.SwitchMapInnerSubscriber<>(null, -1L, 1);
      volatile long unique;

      SwitchMapSubscriber(Subscriber<? super R> actual, Function<? super T, ? extends Publisher<? extends R>> mapper, int bufferSize, boolean delayErrors) {
         this.downstream = actual;
         this.mapper = mapper;
         this.bufferSize = bufferSize;
         this.delayErrors = delayErrors;
         this.errors = new AtomicThrowable();
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
         }
      }

      public void onNext(T t) {
         if (!this.done) {
            long c = this.unique + 1L;
            this.unique = c;
            FlowableSwitchMap.SwitchMapInnerSubscriber<T, R> inner = this.active.get();
            if (inner != null) {
               inner.cancel();
            }

            Publisher<? extends R> p;
            try {
               p = Objects.requireNonNull((Publisher<? extends R>)this.mapper.apply(t), "The publisher returned is null");
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.upstream.cancel();
               this.onError(e);
               return;
            }

            FlowableSwitchMap.SwitchMapInnerSubscriber<T, R> nextInner = new FlowableSwitchMap.SwitchMapInnerSubscriber<>(this, c, this.bufferSize);

            while (true) {
               inner = this.active.get();
               if (inner == CANCELLED) {
                  break;
               }

               if (this.active.compareAndSet(inner, nextInner)) {
                  p.subscribe(nextInner);
                  break;
               }
            }
         }
      }

      public void onError(Throwable t) {
         if (!this.done && this.errors.tryAddThrowable(t)) {
            if (!this.delayErrors) {
               this.disposeInner();
            }

            this.done = true;
            this.drain();
         } else {
            RxJavaPlugins.onError(t);
         }
      }

      public void onComplete() {
         if (!this.done) {
            this.done = true;
            this.drain();
         }
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            BackpressureHelper.add(this.requested, n);
            if (this.unique == 0L) {
               this.upstream.request(Long.MAX_VALUE);
            } else {
               this.drain();
            }
         }
      }

      public void cancel() {
         if (!this.cancelled) {
            this.cancelled = true;
            this.upstream.cancel();
            this.disposeInner();
            this.errors.tryTerminateAndReport();
         }
      }

      void disposeInner() {
         FlowableSwitchMap.SwitchMapInnerSubscriber<T, R> a = this.active.getAndSet((FlowableSwitchMap.SwitchMapInnerSubscriber<T, R>)CANCELLED);
         if (a != CANCELLED && a != null) {
            a.cancel();
         }
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            Subscriber<? super R> a = this.downstream;
            int missing = 1;

            while (!this.cancelled) {
               if (this.done) {
                  if (this.delayErrors) {
                     if (this.active.get() == null) {
                        this.errors.tryTerminateConsumer(a);
                        return;
                     }
                  } else {
                     Throwable err = this.errors.get();
                     if (err != null) {
                        this.disposeInner();
                        this.errors.tryTerminateConsumer(a);
                        return;
                     }

                     if (this.active.get() == null) {
                        a.onComplete();
                        return;
                     }
                  }
               }

               FlowableSwitchMap.SwitchMapInnerSubscriber<T, R> inner = this.active.get();
               SimpleQueue<R> q = inner != null ? inner.queue : null;
               if (q != null) {
                  long r = this.requested.get();
                  long e = 0L;
                  boolean retry = false;

                  while (e != r) {
                     if (this.cancelled) {
                        return;
                     }

                     boolean d = inner.done;

                     R v;
                     try {
                        v = q.poll();
                     } catch (Throwable ex) {
                        Exceptions.throwIfFatal(ex);
                        inner.cancel();
                        this.errors.tryAddThrowableOrReport(ex);
                        d = true;
                        v = null;
                     }

                     boolean empty = v == null;
                     if (inner != this.active.get()) {
                        retry = true;
                        break;
                     }

                     if (d) {
                        if (!this.delayErrors) {
                           Throwable err = this.errors.get();
                           if (err != null) {
                              this.errors.tryTerminateConsumer(a);
                              return;
                           }

                           if (empty) {
                              this.active.compareAndSet(inner, null);
                              retry = true;
                              break;
                           }
                        } else if (empty) {
                           this.active.compareAndSet(inner, null);
                           retry = true;
                           break;
                        }
                     }

                     if (empty) {
                        break;
                     }

                     a.onNext(v);
                     e++;
                  }

                  if (e == r && inner.done) {
                     if (!this.delayErrors) {
                        Throwable err = this.errors.get();
                        if (err != null) {
                           this.disposeInner();
                           this.errors.tryTerminateConsumer(a);
                           return;
                        }

                        if (q.isEmpty()) {
                           this.active.compareAndSet(inner, null);
                           continue;
                        }
                     } else if (q.isEmpty()) {
                        this.active.compareAndSet(inner, null);
                        continue;
                     }
                  }

                  if (e != 0L && !this.cancelled) {
                     if (r != Long.MAX_VALUE) {
                        this.requested.addAndGet(-e);
                     }

                     inner.request(e);
                  }

                  if (retry) {
                     continue;
                  }
               }

               missing = this.addAndGet(-missing);
               if (missing == 0) {
                  return;
               }
            }
         }
      }

      static {
         CANCELLED.cancel();
      }
   }
}
