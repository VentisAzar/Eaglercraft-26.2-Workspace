package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.CompletableSource;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.fuseable.AbstractEmptyQueueFuseable;
import io.reactivex.rxjava3.internal.fuseable.HasUpstreamCompletableSource;

public final class ObservableFromCompletable<T> extends Observable<T> implements HasUpstreamCompletableSource {
   final CompletableSource source;

   public ObservableFromCompletable(CompletableSource source) {
      this.source = source;
   }

   @Override
   public CompletableSource source() {
      return this.source;
   }

   @Override
   protected void subscribeActual(Observer<? super T> observer) {
      this.source.subscribe(new ObservableFromCompletable.FromCompletableObserver<>(observer));
   }

   public static final class FromCompletableObserver<T> extends AbstractEmptyQueueFuseable<T> implements CompletableObserver {
      final Observer<? super T> downstream;
      Disposable upstream;

      public FromCompletableObserver(Observer<? super T> downstream) {
         this.downstream = downstream;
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
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onComplete() {
         this.upstream = DisposableHelper.DISPOSED;
         this.downstream.onComplete();
      }

      @Override
      public void onError(Throwable e) {
         this.upstream = DisposableHelper.DISPOSED;
         this.downstream.onError(e);
      }
   }
}
