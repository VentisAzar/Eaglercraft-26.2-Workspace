package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;

public final class ObservableSingleMaybe<T> extends Maybe<T> {
   final ObservableSource<T> source;

   public ObservableSingleMaybe(ObservableSource<T> source) {
      this.source = source;
   }

   @Override
   public void subscribeActual(MaybeObserver<? super T> t) {
      this.source.subscribe(new ObservableSingleMaybe.SingleElementObserver<>(t));
   }

   static final class SingleElementObserver<T> implements Observer<T>, Disposable {
      final MaybeObserver<? super T> downstream;
      Disposable upstream;
      T value;
      boolean done;

      SingleElementObserver(MaybeObserver<? super T> downstream) {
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
               this.downstream.onComplete();
            } else {
               this.downstream.onSuccess(v);
            }
         }
      }
   }
}
