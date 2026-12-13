package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.disposables.SequentialDisposable;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

public final class ObservableTimeoutTimed<T> extends AbstractObservableWithUpstream<T, T> {
   final long timeout;
   final TimeUnit unit;
   final Scheduler scheduler;
   final ObservableSource<? extends T> other;

   public ObservableTimeoutTimed(Observable<T> source, long timeout, TimeUnit unit, Scheduler scheduler, ObservableSource<? extends T> other) {
      super(source);
      this.timeout = timeout;
      this.unit = unit;
      this.scheduler = scheduler;
      this.other = other;
   }

   @Override
   protected void subscribeActual(Observer<? super T> observer) {
      if (this.other == null) {
         ObservableTimeoutTimed.TimeoutObserver<T> parent = new ObservableTimeoutTimed.TimeoutObserver<>(
            observer, this.timeout, this.unit, this.scheduler.createWorker()
         );
         observer.onSubscribe(parent);
         parent.startTimeout(0L);
         this.source.subscribe(parent);
      } else {
         ObservableTimeoutTimed.TimeoutFallbackObserver<T> parent = new ObservableTimeoutTimed.TimeoutFallbackObserver<>(
            observer, this.timeout, this.unit, this.scheduler.createWorker(), this.other
         );
         observer.onSubscribe(parent);
         parent.startTimeout(0L);
         this.source.subscribe(parent);
      }
   }

   static final class FallbackObserver<T> implements Observer<T> {
      final Observer<? super T> downstream;
      final AtomicReference<Disposable> arbiter;

      FallbackObserver(Observer<? super T> actual, AtomicReference<Disposable> arbiter) {
         this.downstream = actual;
         this.arbiter = arbiter;
      }

      @Override
      public void onSubscribe(Disposable d) {
         DisposableHelper.replace(this.arbiter, d);
      }

      @Override
      public void onNext(T t) {
         this.downstream.onNext(t);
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

   static final class TimeoutFallbackObserver<T> extends AtomicReference<Disposable> implements Observer<T>, Disposable, ObservableTimeoutTimed.TimeoutSupport {
      private static final long serialVersionUID = 3764492702657003550L;
      final Observer<? super T> downstream;
      final long timeout;
      final TimeUnit unit;
      final Scheduler.Worker worker;
      final SequentialDisposable task;
      final AtomicLong index;
      final AtomicReference<Disposable> upstream;
      ObservableSource<? extends T> fallback;

      TimeoutFallbackObserver(Observer<? super T> actual, long timeout, TimeUnit unit, Scheduler.Worker worker, ObservableSource<? extends T> fallback) {
         this.downstream = actual;
         this.timeout = timeout;
         this.unit = unit;
         this.worker = worker;
         this.fallback = fallback;
         this.task = new SequentialDisposable();
         this.index = new AtomicLong();
         this.upstream = new AtomicReference<>();
      }

      @Override
      public void onSubscribe(Disposable d) {
         DisposableHelper.setOnce(this.upstream, d);
      }

      @Override
      public void onNext(T t) {
         long idx = this.index.get();
         if (idx != Long.MAX_VALUE && this.index.compareAndSet(idx, idx + 1L)) {
            this.task.get().dispose();
            this.downstream.onNext(t);
            this.startTimeout(idx + 1L);
         }
      }

      void startTimeout(long nextIndex) {
         this.task.replace(this.worker.schedule(new ObservableTimeoutTimed.TimeoutTask(nextIndex, this), this.timeout, this.unit));
      }

      @Override
      public void onError(Throwable t) {
         if (this.index.getAndSet(Long.MAX_VALUE) != Long.MAX_VALUE) {
            this.task.dispose();
            this.downstream.onError(t);
            this.worker.dispose();
         } else {
            RxJavaPlugins.onError(t);
         }
      }

      @Override
      public void onComplete() {
         if (this.index.getAndSet(Long.MAX_VALUE) != Long.MAX_VALUE) {
            this.task.dispose();
            this.downstream.onComplete();
            this.worker.dispose();
         }
      }

      @Override
      public void onTimeout(long idx) {
         if (this.index.compareAndSet(idx, Long.MAX_VALUE)) {
            DisposableHelper.dispose(this.upstream);
            ObservableSource<? extends T> f = this.fallback;
            this.fallback = null;
            f.subscribe(new ObservableTimeoutTimed.FallbackObserver<>(this.downstream, this));
            this.worker.dispose();
         }
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this.upstream);
         DisposableHelper.dispose(this);
         this.worker.dispose();
      }

      @Override
      public boolean isDisposed() {
         return DisposableHelper.isDisposed(this.get());
      }
   }

   static final class TimeoutObserver<T> extends AtomicLong implements Observer<T>, Disposable, ObservableTimeoutTimed.TimeoutSupport {
      private static final long serialVersionUID = 3764492702657003550L;
      final Observer<? super T> downstream;
      final long timeout;
      final TimeUnit unit;
      final Scheduler.Worker worker;
      final SequentialDisposable task;
      final AtomicReference<Disposable> upstream;

      TimeoutObserver(Observer<? super T> actual, long timeout, TimeUnit unit, Scheduler.Worker worker) {
         this.downstream = actual;
         this.timeout = timeout;
         this.unit = unit;
         this.worker = worker;
         this.task = new SequentialDisposable();
         this.upstream = new AtomicReference<>();
      }

      @Override
      public void onSubscribe(Disposable d) {
         DisposableHelper.setOnce(this.upstream, d);
      }

      @Override
      public void onNext(T t) {
         long idx = this.get();
         if (idx != Long.MAX_VALUE && this.compareAndSet(idx, idx + 1L)) {
            this.task.get().dispose();
            this.downstream.onNext(t);
            this.startTimeout(idx + 1L);
         }
      }

      void startTimeout(long nextIndex) {
         this.task.replace(this.worker.schedule(new ObservableTimeoutTimed.TimeoutTask(nextIndex, this), this.timeout, this.unit));
      }

      @Override
      public void onError(Throwable t) {
         if (this.getAndSet(Long.MAX_VALUE) != Long.MAX_VALUE) {
            this.task.dispose();
            this.downstream.onError(t);
            this.worker.dispose();
         } else {
            RxJavaPlugins.onError(t);
         }
      }

      @Override
      public void onComplete() {
         if (this.getAndSet(Long.MAX_VALUE) != Long.MAX_VALUE) {
            this.task.dispose();
            this.downstream.onComplete();
            this.worker.dispose();
         }
      }

      @Override
      public void onTimeout(long idx) {
         if (this.compareAndSet(idx, Long.MAX_VALUE)) {
            DisposableHelper.dispose(this.upstream);
            this.downstream.onError(new TimeoutException(ExceptionHelper.timeoutMessage(this.timeout, this.unit)));
            this.worker.dispose();
         }
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this.upstream);
         this.worker.dispose();
      }

      @Override
      public boolean isDisposed() {
         return DisposableHelper.isDisposed(this.upstream.get());
      }
   }

   interface TimeoutSupport {
      void onTimeout(long idx);
   }

   static final class TimeoutTask implements Runnable {
      final ObservableTimeoutTimed.TimeoutSupport parent;
      final long idx;

      TimeoutTask(long idx, ObservableTimeoutTimed.TimeoutSupport parent) {
         this.idx = idx;
         this.parent = parent;
      }

      @Override
      public void run() {
         this.parent.onTimeout(this.idx);
      }
   }
}
