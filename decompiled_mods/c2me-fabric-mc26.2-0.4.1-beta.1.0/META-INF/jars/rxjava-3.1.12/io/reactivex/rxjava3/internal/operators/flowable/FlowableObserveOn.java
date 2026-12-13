package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.exceptions.QueueOverflowException;
import io.reactivex.rxjava3.internal.subscriptions.BasicIntQueueSubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.operators.ConditionalSubscriber;
import io.reactivex.rxjava3.operators.QueueSubscription;
import io.reactivex.rxjava3.operators.SimpleQueue;
import io.reactivex.rxjava3.operators.SpscArrayQueue;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicLong;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableObserveOn<T> extends AbstractFlowableWithUpstream<T, T> {
   final Scheduler scheduler;
   final boolean delayError;
   final int prefetch;

   public FlowableObserveOn(Flowable<T> source, Scheduler scheduler, boolean delayError, int prefetch) {
      super(source);
      this.scheduler = scheduler;
      this.delayError = delayError;
      this.prefetch = prefetch;
   }

   @Override
   public void subscribeActual(Subscriber<? super T> s) {
      Scheduler.Worker worker = this.scheduler.createWorker();
      if (s instanceof ConditionalSubscriber) {
         this.source
            .subscribe(new FlowableObserveOn.ObserveOnConditionalSubscriber<>((ConditionalSubscriber<? super T>)s, worker, this.delayError, this.prefetch));
      } else {
         this.source.subscribe(new FlowableObserveOn.ObserveOnSubscriber<>(s, worker, this.delayError, this.prefetch));
      }
   }

   abstract static class BaseObserveOnSubscriber<T> extends BasicIntQueueSubscription<T> implements FlowableSubscriber<T>, Runnable {
      private static final long serialVersionUID = -8241002408341274697L;
      final Scheduler.Worker worker;
      final boolean delayError;
      final int prefetch;
      final int limit;
      final AtomicLong requested;
      Subscription upstream;
      SimpleQueue<T> queue;
      volatile boolean cancelled;
      volatile boolean done;
      Throwable error;
      int sourceMode;
      long produced;
      boolean outputFused;

      BaseObserveOnSubscriber(Scheduler.Worker worker, boolean delayError, int prefetch) {
         this.worker = worker;
         this.delayError = delayError;
         this.prefetch = prefetch;
         this.requested = new AtomicLong();
         this.limit = prefetch - (prefetch >> 2);
      }

      public final void onNext(T t) {
         if (!this.done) {
            if (this.sourceMode == 2) {
               this.trySchedule();
            } else {
               if (!this.queue.offer(t)) {
                  this.upstream.cancel();
                  this.error = new QueueOverflowException();
                  this.done = true;
               }

               this.trySchedule();
            }
         }
      }

      public final void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.error = t;
            this.done = true;
            this.trySchedule();
         }
      }

      public final void onComplete() {
         if (!this.done) {
            this.done = true;
            this.trySchedule();
         }
      }

      public final void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            BackpressureHelper.add(this.requested, n);
            this.trySchedule();
         }
      }

      public final void cancel() {
         if (!this.cancelled) {
            this.cancelled = true;
            this.upstream.cancel();
            this.worker.dispose();
            if (!this.outputFused && this.getAndIncrement() == 0) {
               this.queue.clear();
            }
         }
      }

      final void trySchedule() {
         if (this.getAndIncrement() == 0) {
            this.worker.schedule(this);
         }
      }

      @Override
      public final void run() {
         if (this.outputFused) {
            this.runBackfused();
         } else if (this.sourceMode == 1) {
            this.runSync();
         } else {
            this.runAsync();
         }
      }

      abstract void runBackfused();

      abstract void runSync();

      abstract void runAsync();

      final boolean checkTerminated(boolean d, boolean empty, Subscriber<?> a) {
         if (this.cancelled) {
            this.clear();
            return true;
         }

         if (d) {
            if (this.delayError) {
               if (empty) {
                  this.cancelled = true;
                  Throwable e = this.error;
                  if (e != null) {
                     a.onError(e);
                  } else {
                     a.onComplete();
                  }

                  this.worker.dispose();
                  return true;
               }
            } else {
               Throwable e = this.error;
               if (e != null) {
                  this.cancelled = true;
                  this.clear();
                  a.onError(e);
                  this.worker.dispose();
                  return true;
               }

               if (empty) {
                  this.cancelled = true;
                  a.onComplete();
                  this.worker.dispose();
                  return true;
               }
            }
         }

         return false;
      }

      @Override
      public final int requestFusion(int requestedMode) {
         if ((requestedMode & 2) != 0) {
            this.outputFused = true;
            return 2;
         } else {
            return 0;
         }
      }

      @Override
      public final void clear() {
         this.queue.clear();
      }

      @Override
      public final boolean isEmpty() {
         return this.queue.isEmpty();
      }
   }

   static final class ObserveOnConditionalSubscriber<T> extends FlowableObserveOn.BaseObserveOnSubscriber<T> {
      private static final long serialVersionUID = 644624475404284533L;
      final ConditionalSubscriber<? super T> downstream;
      long consumed;

      ObserveOnConditionalSubscriber(ConditionalSubscriber<? super T> actual, Scheduler.Worker worker, boolean delayError, int prefetch) {
         super(worker, delayError, prefetch);
         this.downstream = actual;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            if (s instanceof QueueSubscription) {
               QueueSubscription<T> f = (QueueSubscription<T>)s;
               int m = f.requestFusion(7);
               if (m == 1) {
                  this.sourceMode = 1;
                  this.queue = f;
                  this.done = true;
                  this.downstream.onSubscribe(this);
                  return;
               }

               if (m == 2) {
                  this.sourceMode = 2;
                  this.queue = f;
                  this.downstream.onSubscribe(this);
                  s.request(this.prefetch);
                  return;
               }
            }

            this.queue = new SpscArrayQueue<>(this.prefetch);
            this.downstream.onSubscribe(this);
            s.request(this.prefetch);
         }
      }

      @Override
      void runSync() {
         int missed = 1;
         ConditionalSubscriber<? super T> a = this.downstream;
         SimpleQueue<T> q = this.queue;
         long e = this.produced;

         do {
            long r = this.requested.get();

            while (e != r) {
               T v;
               try {
                  v = q.poll();
               } catch (Throwable ex) {
                  Exceptions.throwIfFatal(ex);
                  this.cancelled = true;
                  this.upstream.cancel();
                  a.onError(ex);
                  this.worker.dispose();
                  return;
               }

               if (this.cancelled) {
                  return;
               }

               if (v == null) {
                  this.cancelled = true;
                  a.onComplete();
                  this.worker.dispose();
                  return;
               }

               if (a.tryOnNext(v)) {
                  e++;
               }
            }

            if (this.cancelled) {
               return;
            }

            if (q.isEmpty()) {
               this.cancelled = true;
               a.onComplete();
               this.worker.dispose();
               return;
            }

            this.produced = e;
            missed = this.addAndGet(-missed);
         } while (missed != 0);
      }

      @Override
      void runAsync() {
         int missed = 1;
         ConditionalSubscriber<? super T> a = this.downstream;
         SimpleQueue<T> q = this.queue;
         long emitted = this.produced;
         long polled = this.consumed;

         do {
            long r = this.requested.get();

            while (emitted != r) {
               boolean d = this.done;

               T v;
               try {
                  v = q.poll();
               } catch (Throwable ex) {
                  Exceptions.throwIfFatal(ex);
                  this.cancelled = true;
                  this.upstream.cancel();
                  q.clear();
                  a.onError(ex);
                  this.worker.dispose();
                  return;
               }

               boolean empty = v == null;
               if (this.checkTerminated(d, empty, a)) {
                  return;
               }

               if (empty) {
                  break;
               }

               if (a.tryOnNext(v)) {
                  emitted++;
               }

               if (++polled == this.limit) {
                  this.upstream.request(polled);
                  polled = 0L;
               }
            }

            if (emitted == r && this.checkTerminated(this.done, q.isEmpty(), a)) {
               return;
            }

            this.produced = emitted;
            this.consumed = polled;
            missed = this.addAndGet(-missed);
         } while (missed != 0);
      }

      @Override
      void runBackfused() {
         int missed = 1;

         while (!this.cancelled) {
            boolean d = this.done;
            this.downstream.onNext(null);
            if (d) {
               this.cancelled = true;
               Throwable e = this.error;
               if (e != null) {
                  this.downstream.onError(e);
               } else {
                  this.downstream.onComplete();
               }

               this.worker.dispose();
               return;
            }

            missed = this.addAndGet(-missed);
            if (missed == 0) {
               return;
            }
         }
      }

      @Nullable
      @Override
      public T poll() throws Throwable {
         T v = this.queue.poll();
         if (v != null && this.sourceMode != 1) {
            long p = this.consumed + 1L;
            if (p == this.limit) {
               this.consumed = 0L;
               this.upstream.request(p);
            } else {
               this.consumed = p;
            }
         }

         return v;
      }
   }

   static final class ObserveOnSubscriber<T> extends FlowableObserveOn.BaseObserveOnSubscriber<T> {
      private static final long serialVersionUID = -4547113800637756442L;
      final Subscriber<? super T> downstream;

      ObserveOnSubscriber(Subscriber<? super T> actual, Scheduler.Worker worker, boolean delayError, int prefetch) {
         super(worker, delayError, prefetch);
         this.downstream = actual;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            if (s instanceof QueueSubscription) {
               QueueSubscription<T> f = (QueueSubscription<T>)s;
               int m = f.requestFusion(7);
               if (m == 1) {
                  this.sourceMode = 1;
                  this.queue = f;
                  this.done = true;
                  this.downstream.onSubscribe(this);
                  return;
               }

               if (m == 2) {
                  this.sourceMode = 2;
                  this.queue = f;
                  this.downstream.onSubscribe(this);
                  s.request(this.prefetch);
                  return;
               }
            }

            this.queue = new SpscArrayQueue<>(this.prefetch);
            this.downstream.onSubscribe(this);
            s.request(this.prefetch);
         }
      }

      @Override
      void runSync() {
         int missed = 1;
         Subscriber<? super T> a = this.downstream;
         SimpleQueue<T> q = this.queue;
         long e = this.produced;

         do {
            for (long r = this.requested.get(); e != r; e++) {
               T v;
               try {
                  v = q.poll();
               } catch (Throwable ex) {
                  Exceptions.throwIfFatal(ex);
                  this.cancelled = true;
                  this.upstream.cancel();
                  a.onError(ex);
                  this.worker.dispose();
                  return;
               }

               if (this.cancelled) {
                  return;
               }

               if (v == null) {
                  this.cancelled = true;
                  a.onComplete();
                  this.worker.dispose();
                  return;
               }

               a.onNext(v);
            }

            if (this.cancelled) {
               return;
            }

            if (q.isEmpty()) {
               this.cancelled = true;
               a.onComplete();
               this.worker.dispose();
               return;
            }

            this.produced = e;
            missed = this.addAndGet(-missed);
         } while (missed != 0);
      }

      @Override
      void runAsync() {
         int missed = 1;
         Subscriber<? super T> a = this.downstream;
         SimpleQueue<T> q = this.queue;
         long e = this.produced;

         while (true) {
            long r = this.requested.get();

            while (e != r) {
               boolean d = this.done;

               T v;
               try {
                  v = q.poll();
               } catch (Throwable ex) {
                  Exceptions.throwIfFatal(ex);
                  this.cancelled = true;
                  this.upstream.cancel();
                  q.clear();
                  a.onError(ex);
                  this.worker.dispose();
                  return;
               }

               boolean empty = v == null;
               if (this.checkTerminated(d, empty, a)) {
                  return;
               }

               if (empty) {
                  break;
               }

               a.onNext(v);
               if (++e == this.limit) {
                  if (r != Long.MAX_VALUE) {
                     r = this.requested.addAndGet(-e);
                  }

                  this.upstream.request(e);
                  e = 0L;
               }
            }

            if (e == r && this.checkTerminated(this.done, q.isEmpty(), a)) {
               return;
            }

            int w = this.get();
            if (missed == w) {
               this.produced = e;
               missed = this.addAndGet(-missed);
               if (missed == 0) {
                  return;
               }
            } else {
               missed = w;
            }
         }
      }

      @Override
      void runBackfused() {
         int missed = 1;

         while (!this.cancelled) {
            boolean d = this.done;
            this.downstream.onNext(null);
            if (d) {
               this.cancelled = true;
               Throwable e = this.error;
               if (e != null) {
                  this.downstream.onError(e);
               } else {
                  this.downstream.onComplete();
               }

               this.worker.dispose();
               return;
            }

            missed = this.addAndGet(-missed);
            if (missed == 0) {
               return;
            }
         }
      }

      @Nullable
      @Override
      public T poll() throws Throwable {
         T v = this.queue.poll();
         if (v != null && this.sourceMode != 1) {
            long p = this.produced + 1L;
            if (p == this.limit) {
               this.produced = 0L;
               this.upstream.request(p);
            } else {
               this.produced = p;
            }
         }

         return v;
      }
   }
}
