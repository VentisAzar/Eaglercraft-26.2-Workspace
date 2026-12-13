package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;

public final class ObservableTake<T> extends AbstractObservableWithUpstream<T, T> {
   final long limit;

   public ObservableTake(ObservableSource<T> source, long limit) {
      super(source);
      this.limit = limit;
   }

   @Override
   protected void subscribeActual(Observer<? super T> observer) {
      this.source.subscribe(new ObservableTake.TakeObserver<>(observer, this.limit));
   }

   static final class TakeObserver<T> implements Observer<T>, Disposable {
      final Observer<? super T> downstream;
      boolean done;
      Disposable upstream;
      long remaining;

      TakeObserver(Observer<? super T> actual, long limit) {
         this.downstream = actual;
         this.remaining = limit;
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            if (this.remaining == 0L) {
               this.done = true;
               d.dispose();
               EmptyDisposable.complete(this.downstream);
            } else {
               this.downstream.onSubscribe(this);
            }
         }
      }

      @Override
      public void onNext(T t) {
         if (!this.done && this.remaining-- > 0L) {
            boolean stop = this.remaining == 0L;
            this.downstream.onNext(t);
            if (stop) {
               this.onComplete();
            }
         }
      }

      @Override
      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.done = true;
            this.upstream.dispose();
            this.downstream.onError(t);
         }
      }

      @Override
      public void onComplete() {
         if (!this.done) {
            this.done = true;
            this.upstream.dispose();
            this.downstream.onComplete();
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
   }
}
