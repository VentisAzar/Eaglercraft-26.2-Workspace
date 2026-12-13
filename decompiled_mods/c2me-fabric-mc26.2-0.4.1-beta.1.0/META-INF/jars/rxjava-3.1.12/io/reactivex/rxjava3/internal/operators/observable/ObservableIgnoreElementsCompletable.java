package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.fuseable.FuseToObservable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;

public final class ObservableIgnoreElementsCompletable<T> extends Completable implements FuseToObservable<T> {
   final ObservableSource<T> source;

   public ObservableIgnoreElementsCompletable(ObservableSource<T> source) {
      this.source = source;
   }

   @Override
   public void subscribeActual(final CompletableObserver t) {
      this.source.subscribe(new ObservableIgnoreElementsCompletable.IgnoreObservable<>(t));
   }

   @Override
   public Observable<T> fuseToObservable() {
      return RxJavaPlugins.onAssembly(new ObservableIgnoreElements<>(this.source));
   }

   static final class IgnoreObservable<T> implements Observer<T>, Disposable {
      final CompletableObserver downstream;
      Disposable upstream;

      IgnoreObservable(CompletableObserver t) {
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
