package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.observers.SerializedObserver;
import java.util.concurrent.TimeUnit;

public final class ObservableDelay<T> extends AbstractObservableWithUpstream<T, T> {
   final long delay;
   final TimeUnit unit;
   final Scheduler scheduler;
   final boolean delayError;

   public ObservableDelay(ObservableSource<T> source, long delay, TimeUnit unit, Scheduler scheduler, boolean delayError) {
      super(source);
      this.delay = delay;
      this.unit = unit;
      this.scheduler = scheduler;
      this.delayError = delayError;
   }

   @Override
   public void subscribeActual(Observer<? super T> t) {
      Observer<T> observer;
      if (this.delayError) {
         observer = (Observer<T>)t;
      } else {
         observer = new SerializedObserver<>(t);
      }

      Scheduler.Worker w = this.scheduler.createWorker();
      this.source.subscribe(new ObservableDelay.DelayObserver<>(observer, this.delay, this.unit, w, this.delayError));
   }

   static final class DelayObserver<T> implements Observer<T>, Disposable {
      final Observer<? super T> downstream;
      final long delay;
      final TimeUnit unit;
      final Scheduler.Worker w;
      final boolean delayError;
      Disposable upstream;

      DelayObserver(Observer<? super T> actual, long delay, TimeUnit unit, Scheduler.Worker w, boolean delayError) {
         this.downstream = actual;
         this.delay = delay;
         this.unit = unit;
         this.w = w;
         this.delayError = delayError;
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onNext(final T t) {
         this.w.schedule(new ObservableDelay.DelayObserver.OnNext(t), this.delay, this.unit);
      }

      @Override
      public void onError(final Throwable t) {
         this.w.schedule(new ObservableDelay.DelayObserver.OnError(t), this.delayError ? this.delay : 0L, this.unit);
      }

      @Override
      public void onComplete() {
         this.w.schedule(new ObservableDelay.DelayObserver.OnComplete(), this.delay, this.unit);
      }

      @Override
      public void dispose() {
         this.upstream.dispose();
         this.w.dispose();
      }

      @Override
      public boolean isDisposed() {
         return this.w.isDisposed();
      }

      final class OnComplete implements Runnable {
         @Override
         public void run() {
            try {
               DelayObserver.this.downstream.onComplete();
            } finally {
               DelayObserver.this.w.dispose();
            }
         }
      }

      final class OnError implements Runnable {
         private final Throwable throwable;

         OnError(Throwable throwable) {
            this.throwable = throwable;
         }

         @Override
         public void run() {
            try {
               DelayObserver.this.downstream.onError(this.throwable);
            } finally {
               DelayObserver.this.w.dispose();
            }
         }
      }

      final class OnNext implements Runnable {
         private final T t;

         OnNext(T t) {
            this.t = t;
         }

         @Override
         public void run() {
            if (!DelayObserver.this.w.isDisposed()) {
               DelayObserver.this.downstream.onNext(this.t);
            }
         }
      }
   }
}
