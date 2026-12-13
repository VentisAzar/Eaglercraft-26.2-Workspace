package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.observers.DeferredScalarDisposable;

public final class SingleToObservable<T> extends Observable<T> {
   final SingleSource<? extends T> source;

   public SingleToObservable(SingleSource<? extends T> source) {
      this.source = source;
   }

   @Override
   public void subscribeActual(final Observer<? super T> observer) {
      this.source.subscribe(create(observer));
   }

   public static <T> SingleObserver<T> create(Observer<? super T> downstream) {
      return new SingleToObservable.SingleToObservableObserver<>(downstream);
   }

   static final class SingleToObservableObserver<T> extends DeferredScalarDisposable<T> implements SingleObserver<T> {
      private static final long serialVersionUID = 3786543492451018833L;
      Disposable upstream;

      SingleToObservableObserver(Observer<? super T> downstream) {
         super(downstream);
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
         this.complete(value);
      }

      @Override
      public void onError(Throwable e) {
         this.error(e);
      }

      @Override
      public void dispose() {
         super.dispose();
         this.upstream.dispose();
      }
   }
}
