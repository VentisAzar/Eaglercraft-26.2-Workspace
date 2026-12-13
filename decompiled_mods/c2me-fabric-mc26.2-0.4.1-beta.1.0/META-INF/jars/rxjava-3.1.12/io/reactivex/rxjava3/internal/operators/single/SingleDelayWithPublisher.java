package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.observers.ResumeSingleObserver;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscription;

public final class SingleDelayWithPublisher<T, U> extends Single<T> {
   final SingleSource<T> source;
   final Publisher<U> other;

   public SingleDelayWithPublisher(SingleSource<T> source, Publisher<U> other) {
      this.source = source;
      this.other = other;
   }

   @Override
   protected void subscribeActual(SingleObserver<? super T> observer) {
      this.other.subscribe(new SingleDelayWithPublisher.OtherSubscriber<>(observer, this.source));
   }

   static final class OtherSubscriber<T, U> extends AtomicReference<Disposable> implements FlowableSubscriber<U>, Disposable {
      private static final long serialVersionUID = -8565274649390031272L;
      final SingleObserver<? super T> downstream;
      final SingleSource<T> source;
      boolean done;
      Subscription upstream;

      OtherSubscriber(SingleObserver<? super T> actual, SingleSource<T> source) {
         this.downstream = actual;
         this.source = source;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
            s.request(Long.MAX_VALUE);
         }
      }

      public void onNext(U value) {
         this.upstream.cancel();
         this.onComplete();
      }

      public void onError(Throwable e) {
         if (this.done) {
            RxJavaPlugins.onError(e);
         } else {
            this.done = true;
            this.downstream.onError(e);
         }
      }

      public void onComplete() {
         if (!this.done) {
            this.done = true;
            this.source.subscribe(new ResumeSingleObserver<>(this, this.downstream));
         }
      }

      @Override
      public void dispose() {
         this.upstream.cancel();
         DisposableHelper.dispose(this);
      }

      @Override
      public boolean isDisposed() {
         return DisposableHelper.isDisposed(this.get());
      }
   }
}
