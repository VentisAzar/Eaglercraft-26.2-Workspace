package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.SequentialDisposable;
import java.util.concurrent.TimeUnit;

public final class SingleDelay<T> extends Single<T> {
   final SingleSource<? extends T> source;
   final long time;
   final TimeUnit unit;
   final Scheduler scheduler;
   final boolean delayError;

   public SingleDelay(SingleSource<? extends T> source, long time, TimeUnit unit, Scheduler scheduler, boolean delayError) {
      this.source = source;
      this.time = time;
      this.unit = unit;
      this.scheduler = scheduler;
      this.delayError = delayError;
   }

   @Override
   protected void subscribeActual(final SingleObserver<? super T> observer) {
      SequentialDisposable sd = new SequentialDisposable();
      observer.onSubscribe(sd);
      this.source.subscribe(new SingleDelay.Delay(sd, observer));
   }

   final class Delay implements SingleObserver<T> {
      private final SequentialDisposable sd;
      final SingleObserver<? super T> downstream;

      Delay(SequentialDisposable sd, SingleObserver<? super T> observer) {
         this.sd = sd;
         this.downstream = observer;
      }

      @Override
      public void onSubscribe(Disposable d) {
         this.sd.replace(d);
      }

      @Override
      public void onSuccess(final T value) {
         this.sd.replace(SingleDelay.this.scheduler.scheduleDirect(new SingleDelay.Delay.OnSuccess(value), SingleDelay.this.time, SingleDelay.this.unit));
      }

      @Override
      public void onError(final Throwable e) {
         this.sd
            .replace(
               SingleDelay.this.scheduler
                  .scheduleDirect(new SingleDelay.Delay.OnError(e), SingleDelay.this.delayError ? SingleDelay.this.time : 0L, SingleDelay.this.unit)
            );
      }

      final class OnError implements Runnable {
         private final Throwable e;

         OnError(Throwable e) {
            this.e = e;
         }

         @Override
         public void run() {
            Delay.this.downstream.onError(this.e);
         }
      }

      final class OnSuccess implements Runnable {
         private final T value;

         OnSuccess(T value) {
            this.value = value;
         }

         @Override
         public void run() {
            Delay.this.downstream.onSuccess(this.value);
         }
      }
   }
}
