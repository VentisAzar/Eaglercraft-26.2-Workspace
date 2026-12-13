package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.NoSuchElementException;

public final class ObservableSingleSingle<T> extends Single<T> {
   final ObservableSource<? extends T> source;
   final T defaultValue;

   public ObservableSingleSingle(ObservableSource<? extends T> source, T defaultValue) {
      this.source = source;
      this.defaultValue = defaultValue;
   }

   @Override
   public void subscribeActual(SingleObserver<? super T> t) {
      this.source.subscribe(new ObservableSingleSingle.SingleElementObserver<>(t, this.defaultValue));
   }

   static final class SingleElementObserver<T> implements Observer<T>, Disposable {
      final SingleObserver<? super T> downstream;
      final T defaultValue;
      Disposable upstream;
      T value;
      boolean done;

      SingleElementObserver(SingleObserver<? super T> actual, T defaultValue) {
         this.downstream = actual;
         this.defaultValue = defaultValue;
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
      public void onNext(T t) {
         if (!this.done) {
            if (this.value != null) {
               this.done = true;
               this.upstream.dispose();
               this.downstream.onError(new IllegalArgumentException("Sequence contains more than one element!"));
            } else {
               this.value = t;
            }
         }
      }

      @Override
      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.done = true;
            this.downstream.onError(t);
         }
      }

      @Override
      public void onComplete() {
         if (!this.done) {
            this.done = true;
            T v = this.value;
            this.value = null;
            if (v == null) {
               v = this.defaultValue;
            }

            if (v != null) {
               this.downstream.onSuccess(v);
            } else {
               this.downstream.onError(new NoSuchElementException());
            }
         }
      }
   }
}
