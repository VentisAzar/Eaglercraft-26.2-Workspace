package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;

public final class ObservableIgnoreElements<T> extends AbstractObservableWithUpstream<T, T> {
   public ObservableIgnoreElements(ObservableSource<T> source) {
      super(source);
   }

   @Override
   public void subscribeActual(final Observer<? super T> t) {
      this.source.subscribe(new ObservableIgnoreElements.IgnoreObservable<>(t));
   }

   static final class IgnoreObservable<T> implements Observer<T>, Disposable {
      final Observer<? super T> downstream;
      Disposable upstream;

      IgnoreObservable(Observer<? super T> t) {
         this.downstream = t;
      }

      @Override
      public void onSubscribe(Disposable d) {
         this.upstream = d;
         this.downstream.onSubscribe(this);
      }

      @Override
      public void onNext(T v) {
      }

      @Override
      public void onError(Throwable e) {
         this.downstream.onError(e);
      }

      @Override
      public void onComplete() {
         this.downstream.onComplete();
      }

      @Override
      public void dispose() {
         this.upstream.dispose();
      }

      @Override
      public boolean isDisposed() {
         return this.upstream.isDisposed();
      }
   }
}
