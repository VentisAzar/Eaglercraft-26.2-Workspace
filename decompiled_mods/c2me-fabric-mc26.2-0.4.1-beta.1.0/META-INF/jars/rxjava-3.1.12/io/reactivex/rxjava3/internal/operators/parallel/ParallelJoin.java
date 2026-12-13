package io.reactivex.rxjava3.internal.operators.parallel;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.QueueOverflowException;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.operators.SimplePlainQueue;
import io.reactivex.rxjava3.operators.SimpleQueue;
import io.reactivex.rxjava3.operators.SpscArrayQueue;
import io.reactivex.rxjava3.parallel.ParallelFlowable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class ParallelJoin<T> extends Flowable<T> {
   final ParallelFlowable<? extends T> source;
   final int prefetch;
   final boolean delayErrors;

   public ParallelJoin(ParallelFlowable<? extends T> source, int prefetch, boolean delayErrors) {
      this.source = source;
      this.prefetch = prefetch;
      this.delayErrors = delayErrors;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      ParallelJoin.JoinSubscriptionBase<T> parent;
      if (this.delayErrors) {
         parent = new ParallelJoin.JoinSubscriptionDelayError<>(s, this.source.parallelism(), this.prefetch);
      } else {
         parent = new ParallelJoin.JoinSubscription<>(s, this.source.parallelism(), this.prefetch);
      }

      s.onSubscribe(parent);
      this.source.subscribe(parent.subscribers);
   }

   static final class JoinInnerSubscriber<T> extends AtomicReference<Subscription> implements FlowableSubscriber<T> {
      private static final long serialVersionUID = 8410034718427740355L;
      final ParallelJoin.JoinSubscriptionBase<T> parent;
      final int prefetch;
      final int limit;
      long produced;
      volatile SimplePlainQueue<T> queue;

      JoinInnerSubscriber(ParallelJoin.JoinSubscriptionBase<T> parent, int prefetch) {
         this.parent = parent;
         this.prefetch = prefetch;
         this.limit = prefetch - (prefetch >> 2);
      }

      @Override
      public void onSubscribe(Subscription s) {
         SubscriptionHelper.setOnce(this, s, this.prefetch);
      }

      public void onNext(T t) {
         this.parent.onNext(this, t);
      }

      public void onError(Throwable t) {
         this.parent.onError(t);
      }

      public void onComplete() {
         this.parent.onComplete();
      }

      public void requestOne() {
         long p = this.produced + 1L;
         if (p == this.limit) {
            this.produced = 0L;
            this.get().request(p);
         } else {
            this.produced = p;
         }
      }

      public void request(long n) {
         long p = this.produced + n;
         if (p >= this.limit) {
            this.produced = 0L;
            this.get().request(p);
         } else {
            this.produced = p;
         }
      }

      public boolean cancel() {
         return SubscriptionHelper.cancel(this);
      }

      SimplePlainQueue<T> getQueue() {
         SimplePlainQueue<T> q = this.queue;
         if (q == null) {
            q = new SpscArrayQueue<>(this.prefetch);
            this.queue = q;
         }

         return q;
      }
   }

   static final class JoinSubscription<T> extends ParallelJoin.JoinSubscriptionBase<T> {
      private static final long serialVersionUID = 6312374661811000451L;

      JoinSubscription(Subscriber<? super T> actual, int n, int prefetch) {
         super(actual, n, prefetch);
      }

      @Override
      public void onNext(ParallelJoin.JoinInnerSubscriber<T> inner, T value) {
         if (this.get() == 0 && this.compareAndSet(0, 1)) {
            if (this.requested.get() != 0L) {
               this.downstream.onNext(value);
               if (this.requested.get() != Long.MAX_VALUE) {
                  this.requested.decrementAndGet();
               }

               inner.request(1L);
            } else {
               SimplePlainQueue<T> q = inner.getQueue();
               if (!q.offer(value)) {
                  this.cancelAll();
                  Throwable mbe = new QueueOverflowException();
                  if (this.errors.compareAndSet(null, mbe)) {
                     this.downstream.onError(mbe);
                  } else {
                     RxJavaPlugins.onError(mbe);
                  }

                  return;
               }
            }

            if (this.decrementAndGet() == 0) {
               return;
            }
         } else {
            SimplePlainQueue<T> q = inner.getQueue();
            if (!q.offer(value)) {
               this.cancelAll();
               this.onError(new QueueOverflowException());
               return;
            }

            if (this.getAndIncrement() != 0) {
               return;
            }
         }

         this.drainLoop();
      }

      @Override
      public void onError(Throwable e) {
         if (this.errors.compareAndSet(null, e)) {
            this.cancelAll();
            this.drain();
         } else if (e != this.errors.get()) {
            RxJavaPlugins.onError(e);
         }
      }

      @Override
      public void onComplete() {
         this.done.decrementAndGet();
         this.drain();
      }

      @Override
      void drain() {
         if (this.getAndIncrement() == 0) {
            this.drainLoop();
         }
      }

      void drainLoop() {
         int missed = 1;
         ParallelJoin.JoinInnerSubscriber<T>[] s = this.subscribers;
         int n = s.length;
         Subscriber<? super T> a = this.downstream;

         do {
            long r = this.requested.get();
            long e = 0L;

            label84:
            while (e != r) {
               if (this.cancelled) {
                  this.cleanup();
                  return;
               }

               Throwable ex = this.errors.get();
               if (ex != null) {
                  this.cleanup();
                  a.onError(ex);
                  return;
               }

               boolean d = this.done.get() == 0;
               boolean empty = true;

               for (int i = 0; i < s.length; i++) {
                  ParallelJoin.JoinInnerSubscriber<T> inner = s[i];
                  SimplePlainQueue<T> q = inner.queue;
                  if (q != null) {
                     T v = q.poll();
                     if (v != null) {
                        empty = false;
                        a.onNext(v);
                        inner.requestOne();
                        if (++e == r) {
                           break label84;
                        }
                     }
                  }
               }

               if (d && empty) {
                  a.onComplete();
                  return;
               }

               if (empty) {
                  break;
               }
            }

            if (e == r) {
               if (this.cancelled) {
                  this.cleanup();
                  return;
               }

               Throwable ex = this.errors.get();
               if (ex != null) {
                  this.cleanup();
                  a.onError(ex);
                  return;
               }

               boolean d = this.done.get() == 0;
               boolean empty = true;

               for (int i = 0; i < n; i++) {
                  ParallelJoin.JoinInnerSubscriber<T> inner = s[i];
                  SimpleQueue<T> q = inner.queue;
                  if (q != null && !q.isEmpty()) {
                     empty = false;
                     break;
                  }
               }

               if (d && empty) {
                  a.onComplete();
                  return;
               }
            }

            if (e != 0L) {
               BackpressureHelper.produced(this.requested, e);
            }

            missed = this.addAndGet(-missed);
         } while (missed != 0);
      }
   }

   abstract static class JoinSubscriptionBase<T> extends AtomicInteger implements Subscription {
      private static final long serialVersionUID = 3100232009247827843L;
      final Subscriber<? super T> downstream;
      final ParallelJoin.JoinInnerSubscriber<T>[] subscribers;
      final AtomicThrowable errors = new AtomicThrowable();
      final AtomicLong requested = new AtomicLong();
      volatile boolean cancelled;
      final AtomicInteger done = new AtomicInteger();

      JoinSubscriptionBase(Subscriber<? super T> actual, int n, int prefetch) {
         this.downstream = actual;
         ParallelJoin.JoinInnerSubscriber<T>[] a = new ParallelJoin.JoinInnerSubscriber[n];

         for (int i = 0; i < n; i++) {
            a[i] = new ParallelJoin.JoinInnerSubscriber<>(this, prefetch);
         }

         this.subscribers = a;
         this.done.lazySet(n);
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            BackpressureHelper.add(this.requested, n);
            this.drain();
         }
      }

      public void cancel() {
         if (!this.cancelled) {
            this.cancelled = true;
            this.cancelAll();
            if (this.getAndIncrement() == 0) {
               this.cleanup();
            }
         }
      }

      void cancelAll() {
         for (ParallelJoin.JoinInnerSubscriber<T> s : this.subscribers) {
            s.cancel();
         }
      }

      void cleanup() {
         for (ParallelJoin.JoinInnerSubscriber<T> s : this.subscribers) {
            s.queue = null;
         }
      }

      abstract void onNext(ParallelJoin.JoinInnerSubscriber<T> inner, T value);

      abstract void onError(Throwable e);

      abstract void onComplete();

      abstract void drain();
   }

   static final class JoinSubscriptionDelayError<T> extends ParallelJoin.JoinSubscriptionBase<T> {
      private static final long serialVersionUID = -5737965195918321883L;

      JoinSubscriptionDelayError(Subscriber<? super T> actual, int n, int prefetch) {
         super(actual, n, prefetch);
      }

      @Override
      void onNext(ParallelJoin.JoinInnerSubscriber<T> inner, T value) {
         if (this.get() == 0 && this.compareAndSet(0, 1)) {
            if (this.requested.get() != 0L) {
               this.downstream.onNext(value);
               if (this.requested.get() != Long.MAX_VALUE) {
                  this.requested.decrementAndGet();
               }

               inner.request(1L);
            } else {
               SimplePlainQueue<T> q = inner.getQueue();
               if (!q.offer(value)) {
                  inner.cancel();
                  this.errors.tryAddThrowableOrReport(new QueueOverflowException());
                  this.done.decrementAndGet();
                  this.drainLoop();
                  return;
               }
            }

            if (this.decrementAndGet() == 0) {
               return;
            }
         } else {
            SimplePlainQueue<T> q = inner.getQueue();
            if (!q.offer(value)) {
               inner.cancel();
               this.errors.tryAddThrowableOrReport(new QueueOverflowException());
               this.done.decrementAndGet();
            }

            if (this.getAndIncrement() != 0) {
               return;
            }
         }

         this.drainLoop();
      }

      @Override
      void onError(Throwable e) {
         if (this.errors.tryAddThrowableOrReport(e)) {
            this.done.decrementAndGet();
            this.drain();
         }
      }

      @Override
      void onComplete() {
         this.done.decrementAndGet();
         this.drain();
      }

      @Override
      void drain() {
         if (this.getAndIncrement() == 0) {
            this.drainLoop();
         }
      }

      void drainLoop() {
         int missed = 1;
         ParallelJoin.JoinInnerSubscriber<T>[] s = this.subscribers;
         int n = s.length;
         Subscriber<? super T> a = this.downstream;

         do {
            long r = this.requested.get();
            long e = 0L;

            label76:
            while (e != r) {
               if (this.cancelled) {
                  this.cleanup();
                  return;
               }

               boolean d = this.done.get() == 0;
               boolean empty = true;

               for (int i = 0; i < n; i++) {
                  ParallelJoin.JoinInnerSubscriber<T> inner = s[i];
                  SimplePlainQueue<T> q = inner.queue;
                  if (q != null) {
                     T v = q.poll();
                     if (v != null) {
                        empty = false;
                        a.onNext(v);
                        inner.requestOne();
                        if (++e == r) {
                           break label76;
                        }
                     }
                  }
               }

               if (d && empty) {
                  this.errors.tryTerminateConsumer(a);
                  return;
               }

               if (empty) {
                  break;
               }
            }

            if (e == r) {
               if (this.cancelled) {
                  this.cleanup();
                  return;
               }

               boolean d = this.done.get() == 0;
               boolean empty = true;

               for (int i = 0; i < n; i++) {
                  ParallelJoin.JoinInnerSubscriber<T> inner = s[i];
                  SimpleQueue<T> q = inner.queue;
                  if (q != null && !q.isEmpty()) {
                     empty = false;
                     break;
                  }
               }

               if (d && empty) {
                  this.errors.tryTerminateConsumer(a);
                  return;
               }
            }

            if (e != 0L) {
               BackpressureHelper.produced(this.requested, e);
            }

            missed = this.addAndGet(-missed);
         } while (missed != 0);
      }
   }
}
