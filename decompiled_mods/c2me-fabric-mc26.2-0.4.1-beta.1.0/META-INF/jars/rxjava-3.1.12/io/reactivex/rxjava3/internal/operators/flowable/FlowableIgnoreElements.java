package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.operators.QueueSubscription;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableIgnoreElements<T> extends AbstractFlowableWithUpstream<T, T> {
   public FlowableIgnoreElements(Flowable<T> source) {
      super(source);
   }

   @Override
   protected void subscribeActual(final Subscriber<? super T> t) {
      this.source.subscribe(new FlowableIgnoreElements.IgnoreElementsSubscriber<>(t));
   }

   static final class IgnoreElementsSubscriber<T> implements FlowableSubscriber<T>, QueueSubscription<T> {
      final Subscriber<? super T> downstream;
      Subscription upstream;

      IgnoreElementsSubscriber(Subscriber<? super T> downstream) {
         this.downstream = downstream;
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
      }

      public void onError(Throwable t) {
         this.downstream.onError(t);
      }

      public void onComplete() {
         this.downstream.onComplete();
      }

      @Override
      public boolean offer(T e) {
         throw new UnsupportedOperationException("Should not be called!");
      }

      @Override
      public boolean offer(T v1, T v2) {
         throw new UnsupportedOperationException("Should not be called!");
      }

      @Nullable
      @Override
      public T poll() {
         return null;
      }

      @Override
      public boolean isEmpty() {
         return true;
      }

      @Override
      public void clear() {
      }

      public void request(long n) {
      }

      public void cancel() {
         this.upstream.cancel();
      }

      @Override
      public int requestFusion(int mode) {
         return mode & 2;
      }
   }
}
