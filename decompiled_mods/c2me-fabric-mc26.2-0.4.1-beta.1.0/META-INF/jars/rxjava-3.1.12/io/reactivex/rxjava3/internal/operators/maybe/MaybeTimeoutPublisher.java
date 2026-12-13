package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscription;

public final class MaybeTimeoutPublisher<T, U> extends AbstractMaybeWithUpstream<T, T> {
   final Publisher<U> other;
   final MaybeSource<? extends T> fallback;

   public MaybeTimeoutPublisher(MaybeSource<T> source, Publisher<U> other, MaybeSource<? extends T> fallback) {
      super(source);
      this.other = other;
      this.fallback = fallback;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      MaybeTimeoutPublisher.TimeoutMainMaybeObserver<T, U> parent = new MaybeTimeoutPublisher.TimeoutMainMaybeObserver<>(observer, this.fallback);
      observer.onSubscribe(parent);
      this.other.subscribe(parent.other);
      this.source.subscribe(parent);
   }

   static final class TimeoutFallbackMaybeObserver<T> extends AtomicReference<Disposable> implements MaybeObserver<T> {
      private static final long serialVersionUID = 8663801314800248617L;
      final MaybeObserver<? super T> downstream;

      TimeoutFallbackMaybeObserver(MaybeObserver<? super T> downstream) {
         this.downstream = downstream;
      }

      @Override
      public void onSubscribe(Disposable d) {
         DisposableHelper.setOnce(this, d);
      }

      @Override
      public void onSuccess(T value) {
         this.downstream.onSuccess(value);
      }

      @Override
      public void onError(Throwable e) {
         this.downstream.onError(e);
      }

      @Override
      public void onComplete() {
         this.downstream.onComplete();
      }
   }

   static final class TimeoutMainMaybeObserver<T, U> extends AtomicReference<Disposable> implements MaybeObserver<T>, Disposable {
      private static final long serialVersionUID = -5955289211445418871L;
      final MaybeObserver<? super T> downstream;
      final MaybeTimeoutPublisher.TimeoutOtherMaybeObserver<T, U> other;
      final MaybeSource<? extends T> fallback;
      final MaybeTimeoutPublisher.TimeoutFallbackMaybeObserver<T> otherObserver;

      TimeoutMainMaybeObserver(MaybeObserver<? super T> actual, MaybeSource<? extends T> fallback) {
         this.downstream = actual;
         this.other = new MaybeTimeoutPublisher.TimeoutOtherMaybeObserver<>(this);
         this.fallback = fallback;
         this.otherObserver = fallback != null ? new MaybeTimeoutPublisher.TimeoutFallbackMaybeObserver<>(actual) : null;
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this);
         SubscriptionHelper.cancel(this.other);
         MaybeTimeoutPublisher.TimeoutFallbackMaybeObserver<T> oo = this.otherObserver;
         if (oo != null) {
            DisposableHelper.dispose(oo);
         }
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

      public void otherError(Throwable e) {
         if (DisposableHelper.dispose(this)) {
            this.downstream.onError(e);
         } else {
            RxJavaPlugins.onError(e);
         }
      }

      public void otherComplete() {
         if (DisposableHelper.dispose(this)) {
            if (this.fallback == null) {
               this.downstream.onError(new TimeoutException());
            } else {
               this.fallback.subscribe(this.otherObserver);
            }
         }
      }
   }

   static final class TimeoutOtherMaybeObserver<T, U> extends AtomicReference<Subscription> implements FlowableSubscriber<Object> {
      private static final long serialVersionUID = 8663801314800248617L;
      final MaybeTimeoutPublisher.TimeoutMainMaybeObserver<T, U> parent;

      TimeoutOtherMaybeObserver(MaybeTimeoutPublisher.TimeoutMainMaybeObserver<T, U> parent) {
         this.parent = parent;
      }

      @Override
      public void onSubscribe(Subscription s) {
         SubscriptionHelper.setOnce(this, s, Long.MAX_VALUE);
      }

      public void onNext(Object value) {
         this.get().cancel();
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
