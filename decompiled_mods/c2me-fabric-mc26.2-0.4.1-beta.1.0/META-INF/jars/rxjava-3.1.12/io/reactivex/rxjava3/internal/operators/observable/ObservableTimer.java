package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public final class ObservableTimer extends Observable<Long> {
   final Scheduler scheduler;
   final long delay;
   final TimeUnit unit;

   public ObservableTimer(long delay, TimeUnit unit, Scheduler scheduler) {
      this.delay = delay;
      this.unit = unit;
      this.scheduler = scheduler;
   }

   @Override
   public void subscribeActual(Observer<? super Long> observer) {
      ObservableTimer.TimerObserver ios = new ObservableTimer.TimerObserver(observer);
      observer.onSubscribe(ios);
      Disposable d = this.scheduler.scheduleDirect(ios, this.delay, this.unit);
      ios.setResource(d);
   }

   static final class TimerObserver extends AtomicReference<Disposable> implements Disposable, Runnable {
      private static final long serialVersionUID = -2809475196591179431L;
      final Observer<? super Long> downstream;

      TimerObserver(Observer<? super Long> downstream) {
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
         if (!this.isDisposed()) {
            this.downstream.onNext(0L);
            this.lazySet(EmptyDisposable.INSTANCE);
            this.downstream.onComplete();
         }
      }

      public void setResource(Disposable d) {
         DisposableHelper.trySet(this, d);
      }
   }
}
