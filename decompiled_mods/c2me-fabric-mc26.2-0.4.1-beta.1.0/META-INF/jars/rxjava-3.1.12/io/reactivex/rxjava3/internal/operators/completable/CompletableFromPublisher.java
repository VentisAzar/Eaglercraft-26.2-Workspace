package io.reactivex.rxjava3.internal.operators.completable;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscription;

public final class CompletableFromPublisher<T> extends Completable {
   final Publisher<T> flowable;

   public CompletableFromPublisher(Publisher<T> flowable) {
      this.flowable = flowable;
   }

   @Override
   protected void subscribeActual(final CompletableObserver downstream) {
      this.flowable.subscribe(new CompletableFromPublisher.FromPublisherSubscriber(downstream));
   }

   static final class FromPublisherSubscriber<T> implements FlowableSubscriber<T>, Disposable {
      final CompletableObserver downstream;
      Subscription upstream;

      FromPublisherSubscriber(CompletableObserver downstream) {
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
