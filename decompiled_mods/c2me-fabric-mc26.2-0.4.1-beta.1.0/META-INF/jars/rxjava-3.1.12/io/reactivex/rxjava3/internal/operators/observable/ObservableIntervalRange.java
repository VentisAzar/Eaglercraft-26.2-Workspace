package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.schedulers.TrampolineScheduler;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public final class ObservableIntervalRange extends Observable<Long> {
   final Scheduler scheduler;
   final long start;
   final long end;
   final long initialDelay;
   final long period;
   final TimeUnit unit;

   public ObservableIntervalRange(long start, long end, long initialDelay, long period, TimeUnit unit, Scheduler scheduler) {
      this.initialDelay = initialDelay;
      this.period = period;
      this.unit = unit;
      this.scheduler = scheduler;
      this.start = start;
      this.end = end;
   }

   @Override
   public void subscribeActual(Observer<? super Long> observer) {
      ObservableIntervalRange.IntervalRangeObserver is = new ObservableIntervalRange.IntervalRangeObserver(observer, this.start, this.end);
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

   static final class IntervalRangeObserver extends AtomicReference<Disposable> implements Disposable, Runnable {
      private static final long serialVersionUID = 1891866368734007884L;
      final Observer<? super Long> downstream;
      final long end;
      long count;

      IntervalRangeObserver(Observer<? super Long> actual, long start, long end) {
         this.downstream = actual;
         this.count = start;
         this.end = end;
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
         if (!this.isDisposed()) {
            long c = this.count;
            this.downstream.onNext(c);
            if (c == this.end) {
               if (!this.isDisposed()) {
                  this.downstream.onComplete();
               }

               DisposableHelper.dispose(this);
               return;
            }

            this.count = c + 1L;
         }
      }

      public void setResource(Disposable d) {
         DisposableHelper.setOnce(this, d);
      }
   }
}
