package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicReference;

public final class MaybeTakeUntilMaybe<T, U> extends AbstractMaybeWithUpstream<T, T> {
   final MaybeSource<U> other;

   public MaybeTakeUntilMaybe(MaybeSource<T> source, MaybeSource<U> other) {
      super(source);
      this.other = other;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      MaybeTakeUntilMaybe.TakeUntilMainMaybeObserver<T, U> parent = new MaybeTakeUntilMaybe.TakeUntilMainMaybeObserver<>(observer);
      observer.onSubscribe(parent);
      this.other.subscribe(parent.other);
      this.source.subscribe(parent);
   }

   static final class TakeUntilMainMaybeObserver<T, U> extends AtomicReference<Disposable> implements MaybeObserver<T>, Disposable {
      private static final long serialVersionUID = -2187421758664251153L;
      final MaybeObserver<? super T> downstream;
      final MaybeTakeUntilMaybe.TakeUntilMainMaybeObserver.TakeUntilOtherMaybeObserver<U> other;

      TakeUntilMainMaybeObserver(MaybeObserver<? super T> downstream) {
         this.downstream = downstream;
         this.other = new MaybeTakeUntilMaybe.TakeUntilMainMaybeObserver.TakeUntilOtherMaybeObserver<>(this);
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this);
         DisposableHelper.dispose(this.other);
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
         DisposableHelper.dispose(this.other);
         if (this.getAndSet(DisposableHelper.DISPOSED) != DisposableHelper.DISPOSED) {
            this.downstream.onSuccess(value);
         }
      }

      @Override
      public void onError(Throwable e) {
         DisposableHelper.dispose(this.other);
         if (this.getAndSet(DisposableHelper.DISPOSED) != DisposableHelper.DISPOSED) {
            this.downstream.onError(e);
         } else {
            RxJavaPlugins.onError(e);
         }
      }

      @Override
      public void onComplete() {
         DisposableHelper.dispose(this.other);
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

      static final class TakeUntilOtherMaybeObserver<U> extends AtomicReference<Disposable> implements MaybeObserver<U> {
         private static final long serialVersionUID = -1266041316834525931L;
         final MaybeTakeUntilMaybe.TakeUntilMainMaybeObserver<?, U> parent;

         TakeUntilOtherMaybeObserver(MaybeTakeUntilMaybe.TakeUntilMainMaybeObserver<?, U> parent) {
            this.parent = parent;
         }

         @Override
         public void onSubscribe(Disposable d) {
            DisposableHelper.setOnce(this, d);
         }

         @Override
         public void onSuccess(Object value) {
            this.parent.otherComplete();
         }

         @Override
         public void onError(Throwable e) {
            this.parent.otherError(e);
         }

         @Override
         public void onComplete() {
            this.parent.otherComplete();
         }
      }
   }
}
