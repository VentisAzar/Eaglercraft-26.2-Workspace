package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.fuseable.FuseToFlowable;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import org.reactivestreams.Subscription;

public final class FlowableElementAtMaybe<T> extends Maybe<T> implements FuseToFlowable<T> {
   final Flowable<T> source;
   final long index;

   public FlowableElementAtMaybe(Flowable<T> source, long index) {
      this.source = source;
      this.index = index;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      this.source.subscribe(new FlowableElementAtMaybe.ElementAtSubscriber<>(observer, this.index));
   }

   @Override
   public Flowable<T> fuseToFlowable() {
      return RxJavaPlugins.onAssembly(new FlowableElementAt<>(this.source, this.index, null, false));
   }

   static final class ElementAtSubscriber<T> implements FlowableSubscriber<T>, Disposable {
      final MaybeObserver<? super T> downstream;
      final long index;
      Subscription upstream;
      long count;
      boolean done;

      ElementAtSubscriber(MaybeObserver<? super T> actual, long index) {
         this.downstream = actual;
         this.index = index;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
            s.request(this.index + 1L);
         }
      }

      public void onNext(T t) {
         if (!this.done) {
            long c = this.count;
            if (c == this.index) {
               this.done = true;
               this.upstream.cancel();
               this.upstream = SubscriptionHelper.CANCELLED;
               this.downstream.onSuccess(t);
            } else {
               this.count = c + 1L;
            }
         }
      }

      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.done = true;
            this.upstream = SubscriptionHelper.CANCELLED;
            this.downstream.onError(t);
         }
      }

      public void onComplete() {
         this.upstream = SubscriptionHelper.CANCELLED;
         if (!this.done) {
            this.done = true;
            this.downstream.onComplete();
         }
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
