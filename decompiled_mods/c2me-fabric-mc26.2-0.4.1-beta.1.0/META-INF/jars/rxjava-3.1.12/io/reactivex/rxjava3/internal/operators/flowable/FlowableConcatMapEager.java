package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.exceptions.MissingBackpressureException;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.subscribers.InnerQueuedSubscriber;
import io.reactivex.rxjava3.internal.subscribers.InnerQueuedSubscriberSupport;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.internal.util.ErrorMode;
import io.reactivex.rxjava3.operators.SimpleQueue;
import io.reactivex.rxjava3.operators.SpscLinkedArrayQueue;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableConcatMapEager<T, R> extends AbstractFlowableWithUpstream<T, R> {
   final Function<? super T, ? extends Publisher<? extends R>> mapper;
   final int maxConcurrency;
   final int prefetch;
   final ErrorMode errorMode;

   public FlowableConcatMapEager(
      Flowable<T> source, Function<? super T, ? extends Publisher<? extends R>> mapper, int maxConcurrency, int prefetch, ErrorMode errorMode
   ) {
      super(source);
      this.mapper = mapper;
      this.maxConcurrency = maxConcurrency;
      this.prefetch = prefetch;
      this.errorMode = errorMode;
   }

   @Override
   protected void subscribeActual(Subscriber<? super R> s) {
      this.source
         .subscribe(new FlowableConcatMapEager.ConcatMapEagerDelayErrorSubscriber<>(s, this.mapper, this.maxConcurrency, this.prefetch, this.errorMode));
   }

   static final class ConcatMapEagerDelayErrorSubscriber<T, R>
      extends AtomicInteger
      implements FlowableSubscriber<T>,
      Subscription,
      InnerQueuedSubscriberSupport<R> {
      private static final long serialVersionUID = -4255299542215038287L;
      final Subscriber<? super R> downstream;
      final Function<? super T, ? extends Publisher<? extends R>> mapper;
      final int maxConcurrency;
      final int prefetch;
      final ErrorMode errorMode;
      final AtomicThrowable errors;
      final AtomicLong requested;
      final SpscLinkedArrayQueue<InnerQueuedSubscriber<R>> subscribers;
      Subscription upstream;
      volatile boolean cancelled;
      volatile boolean done;
      volatile InnerQueuedSubscriber<R> current;

      ConcatMapEagerDelayErrorSubscriber(
         Subscriber<? super R> actual, Function<? super T, ? extends Publisher<? extends R>> mapper, int maxConcurrency, int prefetch, ErrorMode errorMode
      ) {
         this.downstream = actual;
         this.mapper = mapper;
         this.maxConcurrency = maxConcurrency;
         this.prefetch = prefetch;
         this.errorMode = errorMode;
         this.subscribers = new SpscLinkedArrayQueue<>(Math.min(prefetch, maxConcurrency));
         this.errors = new AtomicThrowable();
         this.requested = new AtomicLong();
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
            s.request(this.maxConcurrency == Integer.MAX_VALUE ? Long.MAX_VALUE : this.maxConcurrency);
         }
      }

      public void onNext(T t) {
         Publisher<? extends R> p;
         try {
            p = Objects.requireNonNull((Publisher<? extends R>)this.mapper.apply(t), "The mapper returned a null Publisher");
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.upstream.cancel();
            this.onError(ex);
            return;
         }

         InnerQueuedSubscriber<R> inner = new InnerQueuedSubscriber<>(this, this.prefetch);
         if (!this.cancelled) {
            this.subscribers.offer(inner);
            p.subscribe(inner);
            if (this.cancelled) {
               inner.cancel();
               this.drainAndCancel();
            }
         }
      }

      public void onError(Throwable t) {
         if (this.errors.tryAddThrowableOrReport(t)) {
            this.done = true;
            this.drain();
         }
      }

      public void onComplete() {
         this.done = true;
         this.drain();
      }

      public void cancel() {
         if (!this.cancelled) {
            this.cancelled = true;
            this.upstream.cancel();
            this.errors.tryTerminateAndReport();
            this.drainAndCancel();
         }
      }

      void drainAndCancel() {
         if (this.getAndIncrement() == 0) {
            do {
               this.cancelAll();
            } while (this.decrementAndGet() != 0);
         }
      }

      void cancelAll() {
         InnerQueuedSubscriber<R> inner = this.current;
         this.current = null;
         if (inner != null) {
            inner.cancel();
         }

         while ((inner = this.subscribers.poll()) != null) {
            inner.cancel();
         }
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            BackpressureHelper.add(this.requested, n);
            this.drain();
         }
      }

      @Override
      public void innerNext(InnerQueuedSubscriber<R> inner, R value) {
         if (inner.queue().offer(value)) {
            this.drain();
         } else {
            inner.cancel();
            this.innerError(inner, MissingBackpressureException.createDefault());
         }
      }

      @Override
      public void innerError(InnerQueuedSubscriber<R> inner, Throwable e) {
         if (this.errors.tryAddThrowableOrReport(e)) {
            inner.setDone();
            if (this.errorMode != ErrorMode.END) {
               this.upstream.cancel();
            }

            this.drain();
         }
      }

      @Override
      public void innerComplete(InnerQueuedSubscriber<R> inner) {
         inner.setDone();
         this.drain();
      }

      @Override
      public void drain() {
         if (this.getAndIncrement() == 0) {
            int missed = 1;
            InnerQueuedSubscriber<R> inner = this.current;
            Subscriber<? super R> a = this.downstream;
            ErrorMode em = this.errorMode;

            while (true) {
               long r = this.requested.get();
               long e = 0L;
               if (inner == null) {
                  if (em != ErrorMode.END) {
                     Throwable ex = this.errors.get();
                     if (ex != null) {
                        this.cancelAll();
                        this.errors.tryTerminateConsumer(this.downstream);
                        return;
                     }
                  }

                  boolean outerDone = this.done;
                  inner = this.subscribers.poll();
                  if (outerDone && inner == null) {
                     this.errors.tryTerminateConsumer(this.downstream);
                     return;
                  }

                  if (inner != null) {
                     this.current = inner;
                  }
               }

               boolean continueNextSource = false;
               if (inner != null) {
                  SimpleQueue<R> q = inner.queue();
                  if (q != null) {
                     while (e != r) {
                        if (this.cancelled) {
                           this.cancelAll();
                           return;
                        }

                        if (em == ErrorMode.IMMEDIATE) {
                           Throwable ex = this.errors.get();
                           if (ex != null) {
                              this.current = null;
                              inner.cancel();
                              this.cancelAll();
                              this.errors.tryTerminateConsumer(this.downstream);
                              return;
                           }
                        }

                        boolean d = inner.isDone();

                        R v;
                        try {
                           v = q.poll();
                        } catch (Throwable ex) {
                           Exceptions.throwIfFatal(ex);
                           this.current = null;
                           inner.cancel();
                           this.cancelAll();
                           a.onError(ex);
                           return;
                        }

                        boolean empty = v == null;
                        if (d && empty) {
                           inner = null;
                           this.current = null;
                           this.upstream.request(1L);
                           continueNextSource = true;
                           break;
                        }

                        if (empty) {
                           break;
                        }

                        a.onNext(v);
                        e++;
                        inner.request(1L);
                     }

                     if (e == r) {
                        if (this.cancelled) {
                           this.cancelAll();
                           return;
                        }

                        if (em == ErrorMode.IMMEDIATE) {
                           Throwable ex = this.errors.get();
                           if (ex != null) {
                              this.current = null;
                              inner.cancel();
                              this.cancelAll();
                              this.errors.tryTerminateConsumer(this.downstream);
                              return;
                           }
                        }

                        boolean d = inner.isDone();
                        boolean empty = q.isEmpty();
                        if (d && empty) {
                           inner = null;
                           this.current = null;
                           this.upstream.request(1L);
                           continueNextSource = true;
                        }
                     }
                  }
               }

               if (e != 0L && r != Long.MAX_VALUE) {
                  this.requested.addAndGet(-e);
               }

               if (!continueNextSource) {
                  missed = this.addAndGet(-missed);
                  if (missed == 0) {
                     return;
                  }
               }
            }
         }
      }
   }
}
