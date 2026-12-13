package io.reactivex.rxjava3.internal.operators.completable;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;

public final class CompletableFromObservable<T> extends Completable {
   final ObservableSource<T> observable;

   public CompletableFromObservable(ObservableSource<T> observable) {
      this.observable = observable;
   }

   @Override
   protected void subscribeActual(final CompletableObserver observer) {
      this.observable.subscribe(new CompletableFromObservable.CompletableFromObservableObserver<>(observer));
   }

   static final class CompletableFromObservableObserver<T> implements Observer<T> {
      final CompletableObserver co;

      CompletableFromObservableObserver(CompletableObserver co) {
         this.co = co;
      }

      @Override
      public void onSubscribe(Disposable d) {
         this.co.onSubscribe(d);
      }

      @Override
      public void onNext(T value) {
      }

      @Override
      public void onError(Throwable e) {
         this.co.onError(e);
      }

      @Override
      public void onComplete() {
         this.co.onComplete();
      }
   }
}
