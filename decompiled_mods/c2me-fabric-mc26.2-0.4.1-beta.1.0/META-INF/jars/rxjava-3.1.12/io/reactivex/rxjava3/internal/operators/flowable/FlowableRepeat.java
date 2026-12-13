package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionArbiter;
import java.util.concurrent.atomic.AtomicInteger;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableRepeat<T> extends AbstractFlowableWithUpstream<T, T> {
   final long count;

   public FlowableRepeat(Flowable<T> source, long count) {
      super(source);
      this.count = count;
   }

   @Override
   public void subscribeActual(Subscriber<? super T> s) {
      SubscriptionArbiter sa = new SubscriptionArbiter(false);
      s.onSubscribe(sa);
      FlowableRepeat.RepeatSubscriber<T> rs = new FlowableRepeat.RepeatSubscriber<>(
         s, this.count != Long.MAX_VALUE ? this.count - 1L : Long.MAX_VALUE, sa, this.source
      );
      rs.subscribeNext();
   }

   static final class RepeatSubscriber<T> extends AtomicInteger implements FlowableSubscriber<T> {
      private static final long serialVersionUID = -7098360935104053232L;
      final Subscriber<? super T> downstream;
      final SubscriptionArbiter sa;
      final Publisher<? extends T> source;
      long remaining;
      long produced;

      RepeatSubscriber(Subscriber<? super T> actual, long count, SubscriptionArbiter sa, Publisher<? extends T> source) {
         this.downstream = actual;
         this.sa = sa;
         this.source = source;
         this.remaining = count;
      }

      @Override
      public void onSubscribe(Subscription s) {
         this.sa.setSubscription(s);
      }

      public void onNext(T t) {
         this.produced++;
         this.downstream.onNext(t);
      }

      public void onError(Throwable t) {
         this.downstream.onError(t);
      }

      public void onComplete() {
         long r = this.remaining;
         if (r != Long.MAX_VALUE) {
            this.remaining = r - 1L;
         }

         if (r != 0L) {
            this.subscribeNext();
         } else {
            this.downstream.onComplete();
         }
      }

      void subscribeNext() {
         if (this.getAndIncrement() == 0) {
            int missed = 1;

            do {
               if (this.sa.isCancelled()) {
                  return;
               }

               long p = this.produced;
               if (p != 0L) {
                  this.produced = 0L;
                  this.sa.produced(p);
               }

               this.source.subscribe(this);
               missed = this.addAndGet(-missed);
            } while (missed != 0);
         }
      }
   }
}
