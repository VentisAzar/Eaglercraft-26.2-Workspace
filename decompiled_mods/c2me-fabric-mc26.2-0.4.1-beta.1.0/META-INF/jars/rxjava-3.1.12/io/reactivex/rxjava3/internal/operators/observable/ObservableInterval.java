package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.schedulers.TrampolineScheduler;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public final class ObservableInterval extends Observable<Long> {
   final Scheduler scheduler;
   final long initialDelay;
   final long period;
   final TimeUnit unit;

   public ObservableInterval(long initialDelay, long period, TimeUnit unit, Scheduler scheduler) {
      this.initialDelay = initialDelay;
      this.period = period;
      this.unit = unit;
      this.scheduler = scheduler;
   }

   @Override
   public void subscribeActual(Observer<? super Long> observer) {
      ObservableInterval.IntervalObserver is = new ObservableInterval.IntervalObserver(observer);
      observer.onSubscribe(is);
      Scheduler sch = this.scheduler;
      if (sch instanceof TrampolineScheduler) {
         Scheduler.Worker worker = sch.createWorker();
         is.setResource(worker);
         worker.schedulePeriodically(is, this.initialDelay, this.period, this.unit);
      } else {
         Disposable d = sch.schedulePeriodicallyDirect(is, this.initialDelay, this.period, this.unit);
         is.setResource(d);
      }
   }

   static final class IntervalObserver extends AtomicReference<Disposable> implements Disposable, Runnable {
      private static final long serialVersionUID = 346773832286157679L;
      final Observer<? super Long> downstream;
      long count;

      IntervalObserver(Observer<? super Long> downstream) {
         this.downstream = downstream;
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this);
      }

      @Override
      public boolean isDisposed() {
         return this.get() == DisposableHelper.DISPOSED;
      }

      @Override
      public void run() {
         if (this.get() != DisposableHelper.DISPOSED) {
            this.downstream.onNext(this.count++);
         }
      }

      public void setResource(Disposable d) {
         DisposableHelper.setOnce(this, d);
      }
   }
}
