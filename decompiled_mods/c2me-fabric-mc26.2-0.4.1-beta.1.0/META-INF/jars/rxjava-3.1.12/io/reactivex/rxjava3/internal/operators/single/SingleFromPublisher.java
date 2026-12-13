package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.NoSuchElementException;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscription;

public final class SingleFromPublisher<T> extends Single<T> {
   final Publisher<? extends T> publisher;

   public SingleFromPublisher(Publisher<? extends T> publisher) {
      this.publisher = publisher;
   }

   @Override
   protected void subscribeActual(final SingleObserver<? super T> observer) {
      this.publisher.subscribe(new SingleFromPublisher.ToSingleObserver<>(observer));
   }

   static final class ToSingleObserver<T> implements FlowableSubscriber<T>, Disposable {
      final SingleObserver<? super T> downstream;
      Subscription upstream;
      T value;
      boolean done;
      volatile boolean disposed;

      ToSingleObserver(SingleObserver<? super T> downstream) {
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
         if (!this.done) {
            if (this.value != null) {
               this.upstream.cancel();
               this.done = true;
               this.value = null;
               this.downstream.onError(new IndexOutOfBoundsException("Too many elements in the Publisher"));
            } else {
               this.value = t;
            }
         }
      }

      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.done = true;
            this.value = null;
            this.downstream.onError(t);
         }
      }

      public void onComplete() {
         if (!this.done) {
            this.done = true;
            T v = this.value;
            this.value = null;
            if (v == null) {
               this.downstream.onError(new NoSuchElementException("The source Publisher is empty"));
            } else {
               this.downstream.onSuccess(v);
            }
         }
      }

      @Override
      public boolean isDisposed() {
         return this.disposed;
      }

      @Override
      public void dispose() {
         this.disposed = true;
         this.upstream.cancel();
      }
   }
}
