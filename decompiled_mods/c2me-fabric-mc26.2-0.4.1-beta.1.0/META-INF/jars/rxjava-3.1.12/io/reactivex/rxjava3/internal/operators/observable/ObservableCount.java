package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;

public final class ObservableCount<T> extends AbstractObservableWithUpstream<T, Long> {
   public ObservableCount(ObservableSource<T> source) {
      super(source);
   }

   @Override
   public void subscribeActual(Observer<? super Long> t) {
      this.source.subscribe(new ObservableCount.CountObserver(t));
   }

   static final class CountObserver implements Observer<Object>, Disposable {
      final Observer<? super Long> downstream;
      Disposable upstream;
      long count;

      CountObserver(Observer<? super Long> downstream) {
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
      public void dispose() {
         this.upstream.dispose();
      }

      @Override
      public boolean isDisposed() {
         return this.upstream.isDisposed();
      }

      @Override
      public void onNext(Object t) {
         this.count++;
      }

      @Override
      public void onError(Throwable t) {
         this.downstream.onError(t);
      }

      @Override
      public void onComplete() {
         this.downstream.onNext(this.count);
         this.downstream.onComplete();
      }
   }
}
