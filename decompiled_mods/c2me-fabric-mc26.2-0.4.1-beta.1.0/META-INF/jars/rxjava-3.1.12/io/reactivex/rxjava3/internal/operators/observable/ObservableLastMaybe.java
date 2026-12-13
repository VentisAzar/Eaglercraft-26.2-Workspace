package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;

public final class ObservableLastMaybe<T> extends Maybe<T> {
   final ObservableSource<T> source;

   public ObservableLastMaybe(ObservableSource<T> source) {
      this.source = source;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      this.source.subscribe(new ObservableLastMaybe.LastObserver<>(observer));
   }

   static final class LastObserver<T> implements Observer<T>, Disposable {
      final MaybeObserver<? super T> downstream;
      Disposable upstream;
      T item;

      LastObserver(MaybeObserver<? super T> downstream) {
         this.downstream = downstream;
      }

      @Override
      public void dispose() {
         this.upstream.dispose();
         this.upstream = DisposableHelper.DISPOSED;
      }

      @Override
      public boolean isDisposed() {
         return this.upstream == DisposableHelper.DISPOSED;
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
         this.item = t;
      }

      @Override
      public void onError(Throwable t) {
         this.upstream = DisposableHelper.DISPOSED;
         this.item = null;
         this.downstream.onError(t);
      }

      @Override
      public void onComplete() {
         this.upstream = DisposableHelper.DISPOSED;
         T v = this.item;
         if (v != null) {
            this.item = null;
            this.downstream.onSuccess(v);
         } else {
            this.downstream.onComplete();
         }
      }
   }
}
