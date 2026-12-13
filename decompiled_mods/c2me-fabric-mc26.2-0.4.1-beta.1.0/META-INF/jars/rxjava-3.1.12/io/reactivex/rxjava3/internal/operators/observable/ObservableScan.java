package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.BiFunction;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;

public final class ObservableScan<T> extends AbstractObservableWithUpstream<T, T> {
   final BiFunction<T, T, T> accumulator;

   public ObservableScan(ObservableSource<T> source, BiFunction<T, T, T> accumulator) {
      super(source);
      this.accumulator = accumulator;
   }

   @Override
   public void subscribeActual(Observer<? super T> t) {
      this.source.subscribe(new ObservableScan.ScanObserver<>(t, this.accumulator));
   }

   static final class ScanObserver<T> implements Observer<T>, Disposable {
      final Observer<? super T> downstream;
      final BiFunction<T, T, T> accumulator;
      Disposable upstream;
      T value;
      boolean done;

      ScanObserver(Observer<? super T> actual, BiFunction<T, T, T> accumulator) {
         this.downstream = actual;
         this.accumulator = accumulator;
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
            Observer<? super T> a = this.downstream;
            T v = this.value;
            if (v == null) {
               this.value = t;
               a.onNext(t);
            } else {
               T u;
               try {
                  u = Objects.requireNonNull(this.accumulator.apply(v, t), "The value returned by the accumulator is null");
               } catch (Throwable e) {
                  Exceptions.throwIfFatal(e);
                  this.upstream.dispose();
                  this.onError(e);
                  return;
               }

               this.value = u;
               a.onNext(u);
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
            this.downstream.onComplete();
         }
      }
   }
}
