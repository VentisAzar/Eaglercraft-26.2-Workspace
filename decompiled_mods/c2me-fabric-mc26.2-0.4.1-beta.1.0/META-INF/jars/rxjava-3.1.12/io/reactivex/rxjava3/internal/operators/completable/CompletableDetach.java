package io.reactivex.rxjava3.internal.operators.completable;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.CompletableSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;

public final class CompletableDetach extends Completable {
   final CompletableSource source;

   public CompletableDetach(CompletableSource source) {
      this.source = source;
   }

   @Override
   protected void subscribeActual(CompletableObserver observer) {
      this.source.subscribe(new CompletableDetach.DetachCompletableObserver(observer));
   }

   static final class DetachCompletableObserver implements CompletableObserver, Disposable {
      CompletableObserver downstream;
      Disposable upstream;

      DetachCompletableObserver(CompletableObserver downstream) {
         this.downstream = downstream;
      }

      @Override
      public void dispose() {
         this.downstream = null;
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
      public void onError(Throwable e) {
         this.upstream = DisposableHelper.DISPOSED;
         CompletableObserver a = this.downstream;
         if (a != null) {
            this.downstream = null;
            a.onError(e);
         }
      }

      @Override
      public void onComplete() {
         this.upstream = DisposableHelper.DISPOSED;
         CompletableObserver a = this.downstream;
         if (a != null) {
            this.downstream = null;
            a.onComplete();
         }
      }
   }
}
