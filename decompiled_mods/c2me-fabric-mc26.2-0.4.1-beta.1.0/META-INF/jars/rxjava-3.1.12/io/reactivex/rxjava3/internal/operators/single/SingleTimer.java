package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public final class SingleTimer extends Single<Long> {
   final long delay;
   final TimeUnit unit;
   final Scheduler scheduler;

   public SingleTimer(long delay, TimeUnit unit, Scheduler scheduler) {
      this.delay = delay;
      this.unit = unit;
      this.scheduler = scheduler;
   }

   @Override
   protected void subscribeActual(final SingleObserver<? super Long> observer) {
      SingleTimer.TimerDisposable parent = new SingleTimer.TimerDisposable(observer);
      observer.onSubscribe(parent);
      parent.setFuture(this.scheduler.scheduleDirect(parent, this.delay, this.unit));
   }

   static final class TimerDisposable extends AtomicReference<Disposable> implements Disposable, Runnable {
      private static final long serialVersionUID = 8465401857522493082L;
      final SingleObserver<? super Long> downstream;

      TimerDisposable(final SingleObserver<? super Long> downstream) {
         this.downstream = downstream;
      }

      @Override
      public void run() {
         this.downstream.onSuccess(0L);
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
