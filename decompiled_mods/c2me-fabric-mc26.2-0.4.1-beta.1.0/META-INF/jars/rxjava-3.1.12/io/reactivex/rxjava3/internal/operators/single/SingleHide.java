package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;

public final class SingleHide<T> extends Single<T> {
   final SingleSource<? extends T> source;

   public SingleHide(SingleSource<? extends T> source) {
      this.source = source;
   }

   @Override
   protected void subscribeActual(SingleObserver<? super T> observer) {
      this.source.subscribe(new SingleHide.HideSingleObserver<>(observer));
   }

   static final class HideSingleObserver<T> implements SingleObserver<T>, Disposable {
      final SingleObserver<? super T> downstream;
      Disposable upstream;

      HideSingleObserver(SingleObserver<? super T> downstream) {
         this.downstream = downstream;
      }

      @Override
      public void dispose() {
         this.upstream.dispose();
      }

      @Override
      public boolean isDisposed() {
         return this.upstream.isDisposed();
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
         this.downstream.onSuccess(value);
      }

      @Override
      public void onError(Throwable e) {
         this.downstream.onError(e);
      }
   }
}
