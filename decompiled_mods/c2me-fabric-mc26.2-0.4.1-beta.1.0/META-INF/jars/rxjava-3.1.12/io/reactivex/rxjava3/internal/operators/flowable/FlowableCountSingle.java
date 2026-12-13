package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.fuseable.FuseToFlowable;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import org.reactivestreams.Subscription;

public final class FlowableCountSingle<T> extends Single<Long> implements FuseToFlowable<Long> {
   final Flowable<T> source;

   public FlowableCountSingle(Flowable<T> source) {
      this.source = source;
   }

   @Override
   protected void subscribeActual(SingleObserver<? super Long> observer) {
      this.source.subscribe(new FlowableCountSingle.CountSubscriber(observer));
   }

   @Override
   public Flowable<Long> fuseToFlowable() {
      return RxJavaPlugins.onAssembly(new FlowableCount<>(this.source));
   }

   static final class CountSubscriber implements FlowableSubscriber<Object>, Disposable {
      final SingleObserver<? super Long> downstream;
      Subscription upstream;
      long count;

      CountSubscriber(SingleObserver<? super Long> downstream) {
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

      public void onNext(Object t) {
         this.count++;
      }

      public void onError(Throwable t) {
         this.upstream = SubscriptionHelper.CANCELLED;
         this.downstream.onError(t);
      }

      public void onComplete() {
         this.upstream = SubscriptionHelper.CANCELLED;
         this.downstream.onSuccess(this.count);
      }

      @Override
      public void dispose() {
         this.upstream.cancel();
         this.upstream = SubscriptionHelper.CANCELLED;
      }

      @Override
      public boolean isDisposed() {
         return this.upstream == SubscriptionHelper.CANCELLED;
      }
   }
}
