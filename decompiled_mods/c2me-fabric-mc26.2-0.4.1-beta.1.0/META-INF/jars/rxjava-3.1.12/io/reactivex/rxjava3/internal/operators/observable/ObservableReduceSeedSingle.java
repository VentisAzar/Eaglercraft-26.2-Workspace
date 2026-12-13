package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.BiFunction;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;

public final class ObservableReduceSeedSingle<T, R> extends Single<R> {
   final ObservableSource<T> source;
   final R seed;
   final BiFunction<R, ? super T, R> reducer;

   public ObservableReduceSeedSingle(ObservableSource<T> source, R seed, BiFunction<R, ? super T, R> reducer) {
      this.source = source;
      this.seed = seed;
      this.reducer = reducer;
   }

   @Override
   protected void subscribeActual(SingleObserver<? super R> observer) {
      this.source.subscribe(new ObservableReduceSeedSingle.ReduceSeedObserver<>(observer, this.reducer, this.seed));
   }

   static final class ReduceSeedObserver<T, R> implements Observer<T>, Disposable {
      final SingleObserver<? super R> downstream;
      final BiFunction<R, ? super T, R> reducer;
      R value;
      Disposable upstream;

      ReduceSeedObserver(SingleObserver<? super R> actual, BiFunction<R, ? super T, R> reducer, R value) {
         this.downstream = actual;
         this.value = value;
         this.reducer = reducer;
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onNext(T value) {
         R v = this.value;
         if (v != null) {
            try {
               this.value = Objects.requireNonNull(this.reducer.apply(v, value), "The reducer returned a null value");
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               this.upstream.dispose();
               this.onError(ex);
            }
         }
      }

      @Override
      public void onError(Throwable e) {
         R v = this.value;
         if (v != null) {
            this.value = null;
            this.downstream.onError(e);
         } else {
            RxJavaPlugins.onError(e);
         }
      }

      @Override
      public void onComplete() {
         R v = this.value;
         if (v != null) {
            this.value = null;
            this.downstream.onSuccess(v);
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
