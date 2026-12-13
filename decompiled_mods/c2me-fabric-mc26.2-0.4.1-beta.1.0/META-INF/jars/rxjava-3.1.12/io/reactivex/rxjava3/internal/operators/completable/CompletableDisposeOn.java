package io.reactivex.rxjava3.internal.operators.completable;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.CompletableSource;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;

public final class CompletableDisposeOn extends Completable {
   final CompletableSource source;
   final Scheduler scheduler;

   public CompletableDisposeOn(CompletableSource source, Scheduler scheduler) {
      this.source = source;
      this.scheduler = scheduler;
   }

   @Override
   protected void subscribeActual(final CompletableObserver observer) {
      this.source.subscribe(new CompletableDisposeOn.DisposeOnObserver(observer, this.scheduler));
   }

   static final class DisposeOnObserver implements CompletableObserver, Disposable, Runnable {
      final CompletableObserver downstream;
      final Scheduler scheduler;
      Disposable upstream;
      volatile boolean disposed;

      DisposeOnObserver(CompletableObserver observer, Scheduler scheduler) {
         this.downstream = observer;
         this.scheduler = scheduler;
      }

      @Override
      public void onComplete() {
         if (!this.disposed) {
            this.downstream.onComplete();
         }
      }

      @Override
      public void onError(Throwable e) {
         if (this.disposed) {
            RxJavaPlugins.onError(e);
         } else {
            this.downstream.onError(e);
         }
      }

      @Override
      public void onSubscribe(final Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void dispose() {
         this.disposed = true;
         this.scheduler.scheduleDirect(this);
      }

      @Override
      public boolean isDisposed() {
         return this.disposed;
      }

      @Override
      public void run() {
         this.upstream.dispose();
         this.upstream = DisposableHelper.DISPOSED;
      }
   }
}
