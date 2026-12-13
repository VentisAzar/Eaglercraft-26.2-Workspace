package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscription;

public final class MaybeTakeUntilPublisher<T, U> extends AbstractMaybeWithUpstream<T, T> {
   final Publisher<U> other;

   public MaybeTakeUntilPublisher(MaybeSource<T> source, Publisher<U> other) {
      super(source);
      this.other = other;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      MaybeTakeUntilPublisher.TakeUntilMainMaybeObserver<T, U> parent = new MaybeTakeUntilPublisher.TakeUntilMainMaybeObserver<>(observer);
      observer.onSubscribe(parent);
      this.other.subscribe(parent.other);
      this.source.subscribe(parent);
   }

   static final class TakeUntilMainMaybeObserver<T, U> extends AtomicReference<Disposable> implements MaybeObserver<T>, Disposable {
      private static final long serialVersionUID = -2187421758664251153L;
      final MaybeObserver<? super T> downstream;
      final MaybeTakeUntilPublisher.TakeUntilMainMaybeObserver.TakeUntilOtherMaybeObserver<U> other;

      TakeUntilMainMaybeObserver(MaybeObserver<? super T> downstream) {
         this.downstream = downstream;
         this.other = new MaybeTakeUntilPublisher.TakeUntilMainMaybeObserver.TakeUntilOtherMaybeObserver<>(this);
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this);
         SubscriptionHelper.cancel(this.other);
      }

      @Override
      public boolean isDisposed() {
         return DisposableHelper.isDisposed(this.get());
      }

      @Override
      public void onSubscribe(Disposable d) {
         DisposableHelper.setOnce(this, d);
      }

      @Override
      public void onSuccess(T value) {
         SubscriptionHelper.cancel(this.other);
         if (this.getAndSet(DisposableHelper.DISPOSED) != DisposableHelper.DISPOSED) {
            this.downstream.onSuccess(value);
         }
      }

      @Override
      public void onError(Throwable e) {
         SubscriptionHelper.cancel(this.other);
         if (this.getAndSet(DisposableHelper.DISPOSED) != DisposableHelper.DISPOSED) {
            this.downstream.onError(e);
         } else {
            RxJavaPlugins.onError(e);
         }
      }

      @Override
      public void onComplete() {
         SubscriptionHelper.cancel(this.other);
         if (this.getAndSet(DisposableHelper.DISPOSED) != DisposableHelper.DISPOSED) {
            this.downstream.onComplete();
         }
      }

      void otherError(Throwable e) {
         if (DisposableHelper.dispose(this)) {
            this.downstream.onError(e);
         } else {
            RxJavaPlugins.onError(e);
         }
      }

      void otherComplete() {
         if (DisposableHelper.dispose(this)) {
            this.downstream.onComplete();
         }
      }

      static final class TakeUntilOtherMaybeObserver<U> extends AtomicReference<Subscription> implements FlowableSubscriber<U> {
         private static final long serialVersionUID = -1266041316834525931L;
         final MaybeTakeUntilPublisher.TakeUntilMainMaybeObserver<?, U> parent;

         TakeUntilOtherMaybeObserver(MaybeTakeUntilPublisher.TakeUntilMainMaybeObserver<?, U> parent) {
            this.parent = parent;
         }

         @Override
         public void onSubscribe(Subscription s) {
            SubscriptionHelper.setOnce(this, s, Long.MAX_VALUE);
         }

         public void onNext(Object value) {
            SubscriptionHelper.cancel(this);
            this.parent.otherComplete();
         }

         public void onError(Throwable e) {
            this.parent.otherError(e);
         }

         public void onComplete() {
            this.parent.otherComplete();
         }
      }
   }
}
