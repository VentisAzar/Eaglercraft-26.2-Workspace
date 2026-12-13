package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.fuseable.FuseToObservable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;

public final class ObservableElementAtMaybe<T> extends Maybe<T> implements FuseToObservable<T> {
   final ObservableSource<T> source;
   final long index;

   public ObservableElementAtMaybe(ObservableSource<T> source, long index) {
      this.source = source;
      this.index = index;
   }

   @Override
   public void subscribeActual(MaybeObserver<? super T> t) {
      this.source.subscribe(new ObservableElementAtMaybe.ElementAtObserver<>(t, this.index));
   }

   @Override
   public Observable<T> fuseToObservable() {
      return RxJavaPlugins.onAssembly(new ObservableElementAt<>(this.source, this.index, null, false));
   }

   static final class ElementAtObserver<T> implements Observer<T>, Disposable {
      final MaybeObserver<? super T> downstream;
      final long index;
      Disposable upstream;
      long count;
      boolean done;

      ElementAtObserver(MaybeObserver<? super T> actual, long index) {
         this.downstream = actual;
         this.index = index;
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
            long c = this.count;
            if (c == this.index) {
               this.done = true;
               this.upstream.dispose();
               this.downstream.onSuccess(t);
            } else {
               this.count = c + 1L;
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
