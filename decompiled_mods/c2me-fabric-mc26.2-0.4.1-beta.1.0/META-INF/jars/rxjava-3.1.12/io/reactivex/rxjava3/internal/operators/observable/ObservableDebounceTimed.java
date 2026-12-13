package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.observers.SerializedObserver;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public final class ObservableDebounceTimed<T> extends AbstractObservableWithUpstream<T, T> {
   final long timeout;
   final TimeUnit unit;
   final Scheduler scheduler;
   final Consumer<? super T> onDropped;

   public ObservableDebounceTimed(ObservableSource<T> source, long timeout, TimeUnit unit, Scheduler scheduler, Consumer<? super T> onDropped) {
      super(source);
      this.timeout = timeout;
      this.unit = unit;
      this.scheduler = scheduler;
      this.onDropped = onDropped;
   }

   @Override
   public void subscribeActual(Observer<? super T> t) {
      this.source
         .subscribe(
            new ObservableDebounceTimed.DebounceTimedObserver<>(
               new SerializedObserver<>(t), this.timeout, this.unit, this.scheduler.createWorker(), this.onDropped
            )
         );
   }

   static final class DebounceEmitter<T> extends AtomicReference<Disposable> implements Runnable, Disposable {
      private static final long serialVersionUID = 6812032969491025141L;
      final T value;
      final long idx;
      final ObservableDebounceTimed.DebounceTimedObserver<T> parent;
      final AtomicBoolean once = new AtomicBoolean();

      DebounceEmitter(T value, long idx, ObservableDebounceTimed.DebounceTimedObserver<T> parent) {
         this.value = value;
         this.idx = idx;
         this.parent = parent;
      }

      @Override
      public void run() {
         if (this.once.compareAndSet(false, true)) {
            this.parent.emit(this.idx, this.value, this);
         }
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this);
      }

      @Override
      public boolean isDisposed() {
         return this.get() == DisposableHelper.DISPOSED;
      }

      public void setResource(Disposable d) {
         DisposableHelper.replace(this, d);
      }
   }

   static final class DebounceTimedObserver<T> implements Observer<T>, Disposable {
      final Observer<? super T> downstream;
      final long timeout;
      final TimeUnit unit;
      final Scheduler.Worker worker;
      final Consumer<? super T> onDropped;
      Disposable upstream;
      ObservableDebounceTimed.DebounceEmitter<T> timer;
      volatile long index;
      boolean done;

      DebounceTimedObserver(Observer<? super T> actual, long timeout, TimeUnit unit, Scheduler.Worker worker, Consumer<? super T> onDropped) {
         this.downstream = actual;
         this.timeout = timeout;
         this.unit = unit;
         this.worker = worker;
         this.onDropped = onDropped;
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onNext(T t) {
         if (!this.done) {
            long idx = this.index + 1L;
            this.index = idx;
            ObservableDebounceTimed.DebounceEmitter<T> currentEmitter = this.timer;
            if (currentEmitter != null) {
               currentEmitter.dispose();
            }

            if (this.onDropped != null && currentEmitter != null) {
               try {
                  this.onDropped.accept(this.timer.value);
               } catch (Throwable ex) {
                  Exceptions.throwIfFatal(ex);
                  this.upstream.dispose();
                  this.downstream.onError(ex);
                  this.done = true;
               }
            }

            ObservableDebounceTimed.DebounceEmitter<T> newEmitter = new ObservableDebounceTimed.DebounceEmitter<>(t, idx, this);
            this.timer = newEmitter;
            newEmitter.setResource(this.worker.schedule(newEmitter, this.timeout, this.unit));
         }
      }

      @Override
      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            Disposable d = this.timer;
            if (d != null) {
               d.dispose();
            }

            this.done = true;
            this.downstream.onError(t);
            this.worker.dispose();
         }
      }

      @Override
      public void onComplete() {
         if (!this.done) {
            this.done = true;
            ObservableDebounceTimed.DebounceEmitter<T> d = this.timer;
            if (d != null) {
               d.dispose();
            }

            if (d != null) {
               d.run();
            }

            this.downstream.onComplete();
            this.worker.dispose();
         }
      }

      @Override
      public void dispose() {
         this.upstream.dispose();
         this.worker.dispose();
      }

      @Override
      public boolean isDisposed() {
         return this.worker.isDisposed();
      }

      void emit(long idx, T t, ObservableDebounceTimed.DebounceEmitter<T> emitter) {
         if (idx == this.index) {
            this.downstream.onNext(t);
            emitter.dispose();
         }
      }
   }
}
