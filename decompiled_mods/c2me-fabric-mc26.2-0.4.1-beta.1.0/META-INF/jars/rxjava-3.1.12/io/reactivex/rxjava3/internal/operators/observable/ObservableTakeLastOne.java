package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;

public final class ObservableTakeLastOne<T> extends AbstractObservableWithUpstream<T, T> {
   public ObservableTakeLastOne(ObservableSource<T> source) {
      super(source);
   }

   @Override
   public void subscribeActual(Observer<? super T> observer) {
      this.source.subscribe(new ObservableTakeLastOne.TakeLastOneObserver<>(observer));
   }

   static final class TakeLastOneObserver<T> implements Observer<T>, Disposable {
      final Observer<? super T> downstream;
      Disposable upstream;
      T value;

      TakeLastOneObserver(Observer<? super T> downstream) {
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
      public void onNext(T t) {
         this.value = t;
      }

      @Override
      public void onError(Throwable t) {
         this.value = null;
         this.downstream.onError(t);
      }

      @Override
      public void onComplete() {
         this.emit();
      }

      void emit() {
         T v = this.value;
         if (v != null) {
            this.value = null;
            this.downstream.onNext(v);
         }

         this.downstream.onComplete();
      }

      @Override
      public void dispose() {
         this.value = null;
         this.upstream.dispose();
      }

      @Override
      public boolean isDisposed() {
         return this.upstream.isDisposed();
      }
   }
}
