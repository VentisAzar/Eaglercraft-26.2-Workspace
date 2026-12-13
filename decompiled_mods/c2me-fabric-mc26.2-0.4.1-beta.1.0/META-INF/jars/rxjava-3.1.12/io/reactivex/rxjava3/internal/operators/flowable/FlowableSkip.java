package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableSkip<T> extends AbstractFlowableWithUpstream<T, T> {
   final long n;

   public FlowableSkip(Flowable<T> source, long n) {
      super(source);
      this.n = n;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      this.source.subscribe(new FlowableSkip.SkipSubscriber<>(s, this.n));
   }

   static final class SkipSubscriber<T> implements FlowableSubscriber<T>, Subscription {
      final Subscriber<? super T> downstream;
      long remaining;
      Subscription upstream;

      SkipSubscriber(Subscriber<? super T> actual, long n) {
         this.downstream = actual;
         this.remaining = n;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            long n = this.remaining;
            this.upstream = s;
            this.downstream.onSubscribe(this);
            s.request(n);
         }
      }

      public void onNext(T t) {
         if (this.remaining != 0L) {
            this.remaining--;
         } else {
            this.downstream.onNext(t);
         }
      }

      public void onError(Throwable t) {
         this.downstream.onError(t);
      }

      public void onComplete() {
         this.downstream.onComplete();
      }

      public void request(long n) {
         this.upstream.request(n);
      }

      public void cancel() {
         this.upstream.cancel();
      }
   }
}
