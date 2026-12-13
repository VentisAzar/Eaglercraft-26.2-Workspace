package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.schedulers.Timed;
import java.util.concurrent.TimeUnit;

public final class ObservableTimeInterval<T> extends AbstractObservableWithUpstream<T, Timed<T>> {
   final Scheduler scheduler;
   final TimeUnit unit;

   public ObservableTimeInterval(ObservableSource<T> source, TimeUnit unit, Scheduler scheduler) {
      super(source);
      this.scheduler = scheduler;
      this.unit = unit;
   }

   @Override
   public void subscribeActual(Observer<? super Timed<T>> t) {
      this.source.subscribe(new ObservableTimeInterval.TimeIntervalObserver<>(t, this.unit, this.scheduler));
   }

   static final class TimeIntervalObserver<T> implements Observer<T>, Disposable {
      final Observer<? super Timed<T>> downstream;
      final TimeUnit unit;
      final Scheduler scheduler;
      long lastTime;
      Disposable upstream;

      TimeIntervalObserver(Observer<? super Timed<T>> actual, TimeUnit unit, Scheduler scheduler) {
         this.downstream = actual;
         this.scheduler = scheduler;
         this.unit = unit;
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            this.lastTime = this.scheduler.now(this.unit);
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void dispose() {
         this.upstream.dispose();
      }

      @Override
      public boolean isDisposed() {
         return this.upstream.isDisposed();
      }

      @Override
      public void onNext(T t) {
         long now = this.scheduler.now(this.unit);
         long last = this.lastTime;
         this.lastTime = now;
         long delta = now - last;
         this.downstream.onNext(new Timed<>(t, delta, this.unit));
      }

      @Override
      public void onError(Throwable t) {
         this.downstream.onError(t);
      }

      @Override
      public void onComplete() {
         this.downstream.onComplete();
      }
   }
}
