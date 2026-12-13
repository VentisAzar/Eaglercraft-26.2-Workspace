package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.fuseable.FuseToFlowable;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.NoSuchElementException;
import org.reactivestreams.Subscription;

public final class FlowableElementAtSingle<T> extends Single<T> implements FuseToFlowable<T> {
   final Flowable<T> source;
   final long index;
   final T defaultValue;

   public FlowableElementAtSingle(Flowable<T> source, long index, T defaultValue) {
      this.source = source;
      this.index = index;
      this.defaultValue = defaultValue;
   }

   @Override
   protected void subscribeActual(SingleObserver<? super T> observer) {
      this.source.subscribe(new FlowableElementAtSingle.ElementAtSubscriber<>(observer, this.index, this.defaultValue));
   }

   @Override
   public Flowable<T> fuseToFlowable() {
      return RxJavaPlugins.onAssembly(new FlowableElementAt<>(this.source, this.index, this.defaultValue, true));
   }

   static final class ElementAtSubscriber<T> implements FlowableSubscriber<T>, Disposable {
      final SingleObserver<? super T> downstream;
      final long index;
      final T defaultValue;
      Subscription upstream;
      long count;
      boolean done;

      ElementAtSubscriber(SingleObserver<? super T> actual, long index, T defaultValue) {
         this.downstream = actual;
         this.index = index;
         this.defaultValue = defaultValue;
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
            T v = this.defaultValue;
            if (v != null) {
               this.downstream.onSuccess(v);
            } else {
               this.downstream.onError(new NoSuchElementException());
            }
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
