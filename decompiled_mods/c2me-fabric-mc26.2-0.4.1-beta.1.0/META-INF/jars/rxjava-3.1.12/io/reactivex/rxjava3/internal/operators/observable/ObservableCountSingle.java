package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.fuseable.FuseToObservable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;

public final class ObservableCountSingle<T> extends Single<Long> implements FuseToObservable<Long> {
   final ObservableSource<T> source;

   public ObservableCountSingle(ObservableSource<T> source) {
      this.source = source;
   }

   @Override
   public void subscribeActual(SingleObserver<? super Long> t) {
      this.source.subscribe(new ObservableCountSingle.CountObserver(t));
   }

   @Override
   public Observable<Long> fuseToObservable() {
      return RxJavaPlugins.onAssembly(new ObservableCount<>(this.source));
   }

   static final class CountObserver implements Observer<Object>, Disposable {
      final SingleObserver<? super Long> downstream;
      Disposable upstream;
      long count;

      CountObserver(SingleObserver<? super Long> downstream) {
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
         this.upstream = DisposableHelper.DISPOSED;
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
         this.upstream = DisposableHelper.DISPOSED;
         this.downstream.onError(t);
      }

      @Override
      public void onComplete() {
         this.upstream = DisposableHelper.DISPOSED;
         this.downstream.onSuccess(this.count);
      }
   }
}
