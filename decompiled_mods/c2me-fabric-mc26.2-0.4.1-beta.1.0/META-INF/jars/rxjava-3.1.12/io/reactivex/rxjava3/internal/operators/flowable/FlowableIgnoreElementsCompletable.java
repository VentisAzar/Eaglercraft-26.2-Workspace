package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.fuseable.FuseToFlowable;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import org.reactivestreams.Subscription;

public final class FlowableIgnoreElementsCompletable<T> extends Completable implements FuseToFlowable<T> {
   final Flowable<T> source;

   public FlowableIgnoreElementsCompletable(Flowable<T> source) {
      this.source = source;
   }

   @Override
   protected void subscribeActual(final CompletableObserver t) {
      this.source.subscribe(new FlowableIgnoreElementsCompletable.IgnoreElementsSubscriber<>(t));
   }

   @Override
   public Flowable<T> fuseToFlowable() {
      return RxJavaPlugins.onAssembly(new FlowableIgnoreElements<>(this.source));
   }

   static final class IgnoreElementsSubscriber<T> implements FlowableSubscriber<T>, Disposable {
      final CompletableObserver downstream;
      Subscription upstream;

      IgnoreElementsSubscriber(CompletableObserver downstream) {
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
         this.upstream = SubscriptionHelper.CANCELLED;
         this.downstream.onError(t);
      }

      public void onComplete() {
         this.upstream = SubscriptionHelper.CANCELLED;
         this.downstream.onComplete();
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
