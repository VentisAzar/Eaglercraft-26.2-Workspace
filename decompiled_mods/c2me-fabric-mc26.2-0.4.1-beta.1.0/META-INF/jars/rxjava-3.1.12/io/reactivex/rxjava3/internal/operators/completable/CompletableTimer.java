package io.reactivex.rxjava3.internal.operators.completable;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public final class CompletableTimer extends Completable {
   final long delay;
   final TimeUnit unit;
   final Scheduler scheduler;

   public CompletableTimer(long delay, TimeUnit unit, Scheduler scheduler) {
      this.delay = delay;
      this.unit = unit;
      this.scheduler = scheduler;
   }

   @Override
   protected void subscribeActual(final CompletableObserver observer) {
      CompletableTimer.TimerDisposable parent = new CompletableTimer.TimerDisposable(observer);
      observer.onSubscribe(parent);
      parent.setFuture(this.scheduler.scheduleDirect(parent, this.delay, this.unit));
   }

   static final class TimerDisposable extends AtomicReference<Disposable> implements Disposable, Runnable {
      private static final long serialVersionUID = 3167244060586201109L;
      final CompletableObserver downstream;

      TimerDisposable(final CompletableObserver downstream) {
         this.downstream = downstream;
      }

      @Override
      public void run() {
         this.downstream.onComplete();
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this);
      }

      @Override
      public boolean isDisposed() {
         return DisposableHelper.isDisposed(this.get());
      }

      void setFuture(Disposable d) {
         DisposableHelper.replace(this, d);
      }
   }
}
