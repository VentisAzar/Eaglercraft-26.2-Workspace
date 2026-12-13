package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import java.util.ArrayDeque;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableTakeLast<T> extends AbstractFlowableWithUpstream<T, T> {
   final int count;

   public FlowableTakeLast(Flowable<T> source, int count) {
      super(source);
      this.count = count;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      this.source.subscribe(new FlowableTakeLast.TakeLastSubscriber<>(s, this.count));
   }

   static final class TakeLastSubscriber<T> extends ArrayDeque<T> implements FlowableSubscriber<T>, Subscription {
      private static final long serialVersionUID = 7240042530241604978L;
      final Subscriber<? super T> downstream;
      final int count;
      Subscription upstream;
      volatile boolean done;
      volatile boolean cancelled;
      final AtomicLong requested = new AtomicLong();
      final AtomicInteger wip = new AtomicInteger();

      TakeLastSubscriber(Subscriber<? super T> actual, int count) {
         this.downstream = actual;
         this.count = count;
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
         if (this.count == this.size()) {
            this.poll();
         }

         this.offer(t);
      }

      public void onError(Throwable t) {
         this.downstream.onError(t);
      }

      public void onComplete() {
         this.done = true;
         this.drain();
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            BackpressureHelper.add(this.requested, n);
            this.drain();
         }
      }

      public void cancel() {
         this.cancelled = true;
         this.upstream.cancel();
      }

      void drain() {
         if (this.wip.getAndIncrement() == 0) {
            Subscriber<? super T> a = this.downstream;
            long r = this.requested.get();

            do {
               if (this.cancelled) {
                  return;
               }

               if (this.done) {
                  long e;
                  for (e = 0L; e != r; e++) {
                     if (this.cancelled) {
                        return;
                     }

                     T v = this.poll();
                     if (v == null) {
                        a.onComplete();
                        return;
                     }

                     a.onNext(v);
                  }

                  if (this.isEmpty()) {
                     a.onComplete();
                     return;
                  }

                  if (e != 0L) {
                     r = BackpressureHelper.produced(this.requested, e);
                  }
               }
            } while (this.wip.decrementAndGet() != 0);
         }
      }
   }
}
