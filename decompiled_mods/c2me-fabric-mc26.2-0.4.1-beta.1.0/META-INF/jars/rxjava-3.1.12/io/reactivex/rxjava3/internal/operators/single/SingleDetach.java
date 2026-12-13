package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;

public final class SingleDetach<T> extends Single<T> {
   final SingleSource<T> source;

   public SingleDetach(SingleSource<T> source) {
      this.source = source;
   }

   @Override
   protected void subscribeActual(SingleObserver<? super T> observer) {
      this.source.subscribe(new SingleDetach.DetachSingleObserver<>(observer));
   }

   static final class DetachSingleObserver<T> implements SingleObserver<T>, Disposable {
      SingleObserver<? super T> downstream;
      Disposable upstream;

      DetachSingleObserver(SingleObserver<? super T> downstream) {
         this.downstream = downstream;
      }

      @Override
      public void dispose() {
         this.downstream = null;
         this.upstream.dispose();
         this.upstream = DisposableHelper.DISPOSED;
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
         this.upstream = DisposableHelper.DISPOSED;
         SingleObserver<? super T> a = this.downstream;
         if (a != null) {
            this.downstream = null;
            a.onSuccess(value);
         }
      }

      @Override
      public void onError(Throwable e) {
         this.upstream = DisposableHelper.DISPOSED;
         SingleObserver<? super T> a = this.downstream;
         if (a != null) {
            this.downstream = null;
            a.onError(e);
         }
      }
   }
}
