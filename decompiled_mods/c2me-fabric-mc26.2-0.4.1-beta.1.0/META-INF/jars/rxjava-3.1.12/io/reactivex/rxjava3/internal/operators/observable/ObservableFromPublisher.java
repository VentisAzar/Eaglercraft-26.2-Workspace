package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscription;

public final class ObservableFromPublisher<T> extends Observable<T> {
   final Publisher<? extends T> source;

   public ObservableFromPublisher(Publisher<? extends T> publisher) {
      this.source = publisher;
   }

   @Override
   protected void subscribeActual(final Observer<? super T> o) {
      this.source.subscribe(new ObservableFromPublisher.PublisherSubscriber<>(o));
   }

   static final class PublisherSubscriber<T> implements FlowableSubscriber<T>, Disposable {
      final Observer<? super T> downstream;
      Subscription upstream;

      PublisherSubscriber(Observer<? super T> o) {
         this.downstream = o;
      }

      public void onComplete() {
         this.downstream.onComplete();
      }

      public void onError(Throwable t) {
         this.downstream.onError(t);
      }

      public void onNext(T t) {
         this.downstream.onNext(t);
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
            s.request(Long.MAX_VALUE);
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
