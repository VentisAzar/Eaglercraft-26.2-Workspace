package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import java.util.NoSuchElementException;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscription;

public final class FlowableLastSingle<T> extends Single<T> {
   final Publisher<T> source;
   final T defaultItem;

   public FlowableLastSingle(Publisher<T> source, T defaultItem) {
      this.source = source;
      this.defaultItem = defaultItem;
   }

   @Override
   protected void subscribeActual(SingleObserver<? super T> observer) {
      this.source.subscribe(new FlowableLastSingle.LastSubscriber<>(observer, this.defaultItem));
   }

   static final class LastSubscriber<T> implements FlowableSubscriber<T>, Disposable {
      final SingleObserver<? super T> downstream;
      final T defaultItem;
      Subscription upstream;
      T item;

      LastSubscriber(SingleObserver<? super T> actual, T defaultItem) {
         this.downstream = actual;
         this.defaultItem = defaultItem;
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

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
            s.request(Long.MAX_VALUE);
         }
      }

      public void onNext(T t) {
         this.item = t;
      }

      public void onError(Throwable t) {
         this.upstream = SubscriptionHelper.CANCELLED;
         this.item = null;
         this.downstream.onError(t);
      }

      public void onComplete() {
         this.upstream = SubscriptionHelper.CANCELLED;
         T v = this.item;
         if (v != null) {
            this.item = null;
            this.downstream.onSuccess(v);
         } else {
            v = this.defaultItem;
            if (v != null) {
               this.downstream.onSuccess(v);
            } else {
               this.downstream.onError(new NoSuchElementException());
            }
         }
      }
   }
}
