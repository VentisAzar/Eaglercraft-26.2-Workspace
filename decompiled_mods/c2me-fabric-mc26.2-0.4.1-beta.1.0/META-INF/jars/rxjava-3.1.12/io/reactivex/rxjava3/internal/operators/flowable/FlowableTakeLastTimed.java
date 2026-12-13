package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.operators.SpscLinkedArrayQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableTakeLastTimed<T> extends AbstractFlowableWithUpstream<T, T> {
   final long count;
   final long time;
   final TimeUnit unit;
   final Scheduler scheduler;
   final int bufferSize;
   final boolean delayError;

   public FlowableTakeLastTimed(Flowable<T> source, long count, long time, TimeUnit unit, Scheduler scheduler, int bufferSize, boolean delayError) {
      super(source);
      this.count = count;
      this.time = time;
      this.unit = unit;
      this.scheduler = scheduler;
      this.bufferSize = bufferSize;
      this.delayError = delayError;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      this.source
         .subscribe(new FlowableTakeLastTimed.TakeLastTimedSubscriber<>(s, this.count, this.time, this.unit, this.scheduler, this.bufferSize, this.delayError));
   }

   static final class TakeLastTimedSubscriber<T> extends AtomicInteger implements FlowableSubscriber<T>, Subscription {
      private static final long serialVersionUID = -5677354903406201275L;
      final Subscriber<? super T> downstream;
      final long count;
      final long time;
      final TimeUnit unit;
      final Scheduler scheduler;
      final SpscLinkedArrayQueue<Object> queue;
      final boolean delayError;
      Subscription upstream;
      final AtomicLong requested = new AtomicLong();
      volatile boolean cancelled;
      volatile boolean done;
      Throwable error;

      TakeLastTimedSubscriber(Subscriber<? super T> actual, long count, long time, TimeUnit unit, Scheduler scheduler, int bufferSize, boolean delayError) {
         this.downstream = actual;
         this.count = count;
         this.time = time;
         this.unit = unit;
         this.scheduler = scheduler;
         this.queue = new SpscLinkedArrayQueue<>(bufferSize);
         this.delayError = delayError;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
            s.request(Long.MAX_VALUE);
         }
      }

      public void onNext(T t) {
         SpscLinkedArrayQueue<Object> q = this.queue;
         long now = this.scheduler.now(this.unit);
         q.offer(now, t);
         this.trim(now, q);
      }

      public void onError(Throwable t) {
         if (this.delayError) {
            this.trim(this.scheduler.now(this.unit), this.queue);
         }

         this.error = t;
         this.done = true;
         this.drain();
      }

      public void onComplete() {
         this.trim(this.scheduler.now(this.unit), this.queue);
         this.done = true;
         this.drain();
      }

      void trim(long now, SpscLinkedArrayQueue<Object> q) {
         long time = this.time;
         long c = this.count;
         boolean unbounded = c == Long.MAX_VALUE;

         while (!q.isEmpty()) {
            long ts = (Long)q.peek();
            if (ts >= now - time && (unbounded || q.size() >> 1 <= c)) {
               break;
            }

            q.poll();
            q.poll();
         }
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
            this.upstream.cancel();
            if (this.getAndIncrement() == 0) {
               this.queue.clear();
            }
         }
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            int missed = 1;
            Subscriber<? super T> a = this.downstream;
            SpscLinkedArrayQueue<Object> q = this.queue;
            boolean delayError = this.delayError;

            do {
               if (this.done) {
                  boolean empty = q.isEmpty();
                  if (this.checkTerminated(empty, a, delayError)) {
                     return;
                  }

                  long r = this.requested.get();
                  long e = 0L;

                  while (true) {
                     Object ts = q.peek();
                     empty = ts == null;
                     if (this.checkTerminated(empty, a, delayError)) {
                        return;
                     }

                     if (r == e) {
                        if (e != 0L) {
                           BackpressureHelper.produced(this.requested, e);
                        }
                        break;
                     }

                     q.poll();
                     T o = (T)q.poll();
                     a.onNext(o);
                     e++;
                  }
               }

               missed = this.addAndGet(-missed);
            } while (missed != 0);
         }
      }

      boolean checkTerminated(boolean empty, Subscriber<? super T> a, boolean delayError) {
         if (this.cancelled) {
            this.queue.clear();
            return true;
         }

         if (delayError) {
            if (empty) {
               Throwable e = this.error;
               if (e != null) {
                  a.onError(e);
               } else {
                  a.onComplete();
               }

               return true;
            }
         } else {
            Throwable e = this.error;
            if (e != null) {
               this.queue.clear();
               a.onError(e);
               return true;
            }

            if (empty) {
               a.onComplete();
               return true;
            }
         }

         return false;
      }
   }
}
