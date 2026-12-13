package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;

public final class MaybeIgnoreElement<T> extends AbstractMaybeWithUpstream<T, T> {
   public MaybeIgnoreElement(MaybeSource<T> source) {
      super(source);
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      this.source.subscribe(new MaybeIgnoreElement.IgnoreMaybeObserver<>(observer));
   }

   static final class IgnoreMaybeObserver<T> implements MaybeObserver<T>, Disposable {
      final MaybeObserver<? super T> downstream;
      Disposable upstream;

      IgnoreMaybeObserver(MaybeObserver<? super T> downstream) {
         this.downstream = downstream;
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onSuccess(T value) {
         this.upstream = DisposableHelper.DISPOSED;
         this.downstream.onComplete();
      }

      @Override
      public void onError(Throwable e) {
         this.upstream = DisposableHelper.DISPOSED;
         this.downstream.onError(e);
      }

      @Override
      public void onComplete() {
         this.upstream = DisposableHelper.DISPOSED;
         this.downstream.onComplete();
      }

      @Override
      public boolean isDisposed() {
         return this.upstream.isDisposed();
      }

      @Override
      public void dispose() {
         this.upstream.dispose();
         this.upstream = DisposableHelper.DISPOSED;
      }
   }
}
