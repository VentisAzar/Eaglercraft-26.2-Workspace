package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableEmitter;
import io.reactivex.rxjava3.core.ObservableOnSubscribe;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Cancellable;
import io.reactivex.rxjava3.internal.disposables.CancellableDisposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.operators.SimpleQueue;
import io.reactivex.rxjava3.operators.SpscLinkedArrayQueue;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class ObservableCreate<T> extends Observable<T> {
   final ObservableOnSubscribe<T> source;

   public ObservableCreate(ObservableOnSubscribe<T> source) {
      this.source = source;
   }

   @Override
   protected void subscribeActual(Observer<? super T> observer) {
      ObservableCreate.CreateEmitter<T> parent = new ObservableCreate.CreateEmitter<>(observer);
      observer.onSubscribe(parent);

      try {
         this.source.subscribe(parent);
      } catch (Throwable ex) {
         Exceptions.throwIfFatal(ex);
         parent.onError(ex);
      }
   }

   static final class CreateEmitter<T> extends AtomicReference<Disposable> implements ObservableEmitter<T>, Disposable {
      private static final long serialVersionUID = -3434801548987643227L;
      final Observer<? super T> observer;

      CreateEmitter(Observer<? super T> observer) {
         this.observer = observer;
      }

      @Override
      public void onNext(T t) {
         if (t == null) {
            this.onError(ExceptionHelper.createNullPointerException("onNext called with a null value."));
         } else {
            if (!this.isDisposed()) {
               this.observer.onNext(t);
            }
         }
      }

      @Override
      public void onError(Throwable t) {
         if (!this.tryOnError(t)) {
            RxJavaPlugins.onError(t);
         }
      }

      @Override
      public boolean tryOnError(Throwable t) {
         if (t == null) {
            t = ExceptionHelper.createNullPointerException("onError called with a null Throwable.");
         }

         if (!this.isDisposed()) {
            try {
               this.observer.onError(t);
            } finally {
               this.dispose();
            }

            return true;
         } else {
            return false;
         }
      }

      @Override
      public void onComplete() {
         if (!this.isDisposed()) {
            try {
               this.observer.onComplete();
            } finally {
               this.dispose();
            }
         }
      }

      @Override
      public void setDisposable(Disposable d) {
         DisposableHelper.set(this, d);
      }

      @Override
      public void setCancellable(Cancellable c) {
         this.setDisposable(new CancellableDisposable(c));
      }

      @Override
      public ObservableEmitter<T> serialize() {
         return new ObservableCreate.SerializedEmitter<>(this);
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this);
      }

      @Override
      public boolean isDisposed() {
         return DisposableHelper.isDisposed(this.get());
      }

      @Override
      public String toString() {
         return String.format("%s{%s}", this.getClass().getSimpleName(), super.toString());
      }
   }

   static final class SerializedEmitter<T> extends AtomicInteger implements ObservableEmitter<T> {
      private static final long serialVersionUID = 4883307006032401862L;
      final ObservableEmitter<T> emitter;
      final AtomicThrowable errors;
      final SpscLinkedArrayQueue<T> queue;
      volatile boolean done;

      SerializedEmitter(ObservableEmitter<T> emitter) {
         this.emitter = emitter;
         this.errors = new AtomicThrowable();
         this.queue = new SpscLinkedArrayQueue<>(16);
      }

      @Override
      public void onNext(T t) {
         if (!this.done && !this.emitter.isDisposed()) {
            if (t == null) {
               this.onError(ExceptionHelper.createNullPointerException("onNext called with a null value."));
            } else {
               if (this.get() == 0 && this.compareAndSet(0, 1)) {
                  this.emitter.onNext(t);
                  if (this.decrementAndGet() == 0) {
                     return;
                  }
               } else {
                  SimpleQueue<T> q = this.queue;
                  synchronized (q) {
                     q.offer(t);
                  }

                  if (this.getAndIncrement() != 0) {
                     return;
                  }
               }

               this.drainLoop();
            }
         }
      }

      @Override
      public void onError(Throwable t) {
         if (!this.tryOnError(t)) {
            RxJavaPlugins.onError(t);
         }
      }

      @Override
      public boolean tryOnError(Throwable t) {
         if (!this.done && !this.emitter.isDisposed()) {
            if (t == null) {
               t = ExceptionHelper.createNullPointerException("onError called with a null Throwable.");
            }

            if (this.errors.tryAddThrowable(t)) {
               this.done = true;
               this.drain();
               return true;
            } else {
               return false;
            }
         } else {
            return false;
         }
      }

      @Override
      public void onComplete() {
         if (!this.done && !this.emitter.isDisposed()) {
            this.done = true;
            this.drain();
         }
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            this.drainLoop();
         }
      }

      void drainLoop() {
         ObservableEmitter<T> e = this.emitter;
         SpscLinkedArrayQueue<T> q = this.queue;
         AtomicThrowable errors = this.errors;
         int missed = 1;

         while (!e.isDisposed()) {
            if (errors.get() != null) {
               q.clear();
               errors.tryTerminateConsumer(e);
               return;
            }

            boolean d = this.done;
            T v = q.poll();
            boolean empty = v == null;
            if (d && empty) {
               e.onComplete();
               return;
            }

            if (empty) {
               missed = this.addAndGet(-missed);
               if (missed == 0) {
                  return;
               }
            } else {
               e.onNext(v);
            }
         }

         q.clear();
      }

      @Override
      public void setDisposable(Disposable d) {
         this.emitter.setDisposable(d);
      }

      @Override
      public void setCancellable(Cancellable c) {
         this.emitter.setCancellable(c);
      }

      @Override
      public boolean isDisposed() {
         return this.emitter.isDisposed();
      }

      @Override
      public ObservableEmitter<T> serialize() {
         return this;
      }

      @Override
      public String toString() {
         return this.emitter.toString();
      }
   }
}
