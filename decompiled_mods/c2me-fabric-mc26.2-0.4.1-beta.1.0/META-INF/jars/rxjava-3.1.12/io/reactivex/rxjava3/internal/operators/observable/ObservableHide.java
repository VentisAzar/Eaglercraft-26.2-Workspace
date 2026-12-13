package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;

public final class ObservableHide<T> extends AbstractObservableWithUpstream<T, T> {
   public ObservableHide(ObservableSource<T> source) {
      super(source);
   }

   @Override
   protected void subscribeActual(Observer<? super T> o) {
      this.source.subscribe(new ObservableHide.HideDisposable<>(o));
   }

   static final class HideDisposable<T> implements Observer<T>, Disposable {
      final Observer<? super T> downstream;
      Disposable upstream;

      HideDisposable(Observer<? super T> downstream) {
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
      public void onNext(T t) {
         this.downstream.onNext(t);
      }

      @Override
      public void onError(Throwable t) {
         this.downstream.onError(t);
      }

      @Override
      public void onComplete() {
         this.downstream.onComplete();
      }
   }
}
