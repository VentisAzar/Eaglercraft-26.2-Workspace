package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;

public final class ObservableSkip<T> extends AbstractObservableWithUpstream<T, T> {
   final long n;

   public ObservableSkip(ObservableSource<T> source, long n) {
      super(source);
      this.n = n;
   }

   @Override
   public void subscribeActual(Observer<? super T> observer) {
      this.source.subscribe(new ObservableSkip.SkipObserver<>(observer, this.n));
   }

   static final class SkipObserver<T> implements Observer<T>, Disposable {
      final Observer<? super T> downstream;
      long remaining;
      Disposable upstream;

      SkipObserver(Observer<? super T> actual, long n) {
         this.downstream = actual;
         this.remaining = n;
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onNext(T t) {
         if (this.remaining != 0L) {
            this.remaining--;
         } else {
            this.downstream.onNext(t);
         }
      }

      @Override
      public void onError(Throwable t) {
         this.downstream.onError(t);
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
