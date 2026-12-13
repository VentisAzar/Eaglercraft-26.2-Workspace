package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.internal.subscriptions.DeferredScalarSubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableCount<T> extends AbstractFlowableWithUpstream<T, Long> {
   public FlowableCount(Flowable<T> source) {
      super(source);
   }

   @Override
   protected void subscribeActual(Subscriber<? super Long> s) {
      this.source.subscribe(new FlowableCount.CountSubscriber(s));
   }

   static final class CountSubscriber extends DeferredScalarSubscription<Long> implements FlowableSubscriber<Object> {
      private static final long serialVersionUID = 4973004223787171406L;
      Subscription upstream;
      long count;

      CountSubscriber(Subscriber<? super Long> downstream) {
         super(downstream);
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
            s.request(Long.MAX_VALUE);
         }
      }

      public void onNext(Object t) {
         this.count++;
      }

      public void onError(Throwable t) {
         this.downstream.onError(t);
      }

      public void onComplete() {
         this.complete(this.count);
      }

      @Override
      public void cancel() {
         super.cancel();
         this.upstream.cancel();
      }
   }
}
