package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.queue.MpscLinkedQueue;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.observers.DisposableObserver;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.subjects.UnicastSubject;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class ObservableWindowBoundary<T, B> extends AbstractObservableWithUpstream<T, Observable<T>> {
   final ObservableSource<B> other;
   final int capacityHint;

   public ObservableWindowBoundary(ObservableSource<T> source, ObservableSource<B> other, int capacityHint) {
      super(source);
      this.other = other;
      this.capacityHint = capacityHint;
   }

   @Override
   public void subscribeActual(Observer<? super Observable<T>> observer) {
      ObservableWindowBoundary.WindowBoundaryMainObserver<T, B> parent = new ObservableWindowBoundary.WindowBoundaryMainObserver<>(observer, this.capacityHint);
      observer.onSubscribe(parent);
      this.other.subscribe(parent.boundaryObserver);
      this.source.subscribe(parent);
   }

   static final class WindowBoundaryInnerObserver<T, B> extends DisposableObserver<B> {
      final ObservableWindowBoundary.WindowBoundaryMainObserver<T, B> parent;
      boolean done;

      WindowBoundaryInnerObserver(ObservableWindowBoundary.WindowBoundaryMainObserver<T, B> parent) {
         this.parent = parent;
      }

      @Override
      public void onNext(B t) {
         if (!this.done) {
            this.parent.innerNext();
         }
      }

      @Override
      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.done = true;
            this.parent.innerError(t);
         }
      }

      @Override
      public void onComplete() {
         if (!this.done) {
            this.done = true;
            this.parent.innerComplete();
         }
      }
   }

   static final class WindowBoundaryMainObserver<T, B> extends AtomicInteger implements Observer<T>, Disposable, Runnable {
      private static final long serialVersionUID = 2233020065421370272L;
      final Observer<? super Observable<T>> downstream;
      final int capacityHint;
      final ObservableWindowBoundary.WindowBoundaryInnerObserver<T, B> boundaryObserver;
      final AtomicReference<Disposable> upstream;
      final AtomicInteger windows;
      final MpscLinkedQueue<Object> queue;
      final AtomicThrowable errors;
      final AtomicBoolean stopWindows;
      static final Object NEXT_WINDOW = new Object();
      volatile boolean done;
      UnicastSubject<T> window;

      WindowBoundaryMainObserver(Observer<? super Observable<T>> downstream, int capacityHint) {
         this.downstream = downstream;
         this.capacityHint = capacityHint;
         this.boundaryObserver = new ObservableWindowBoundary.WindowBoundaryInnerObserver<>(this);
         this.upstream = new AtomicReference<>();
         this.windows = new AtomicInteger(1);
         this.queue = new MpscLinkedQueue<>();
         this.errors = new AtomicThrowable();
         this.stopWindows = new AtomicBoolean();
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.setOnce(this.upstream, d)) {
            this.innerNext();
         }
      }

      @Override
      public void onNext(T t) {
         this.queue.offer(t);
         this.drain();
      }

      @Override
      public void onError(Throwable e) {
         this.boundaryObserver.dispose();
         if (this.errors.tryAddThrowableOrReport(e)) {
            this.done = true;
            this.drain();
         }
      }

      @Override
      public void onComplete() {
         this.boundaryObserver.dispose();
         this.done = true;
         this.drain();
      }

      @Override
      public void dispose() {
         if (this.stopWindows.compareAndSet(false, true)) {
            this.boundaryObserver.dispose();
            if (this.windows.decrementAndGet() == 0) {
               DisposableHelper.dispose(this.upstream);
            }
         }
      }

      @Override
      public boolean isDisposed() {
         return this.stopWindows.get();
      }

      @Override
      public void run() {
         if (this.windows.decrementAndGet() == 0) {
            DisposableHelper.dispose(this.upstream);
         }
      }

      void innerNext() {
         this.queue.offer(NEXT_WINDOW);
         this.drain();
      }

      void innerError(Throwable e) {
         DisposableHelper.dispose(this.upstream);
         if (this.errors.tryAddThrowableOrReport(e)) {
            this.done = true;
            this.drain();
         }
      }

      void innerComplete() {
         DisposableHelper.dispose(this.upstream);
         this.done = true;
         this.drain();
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            int missed = 1;
            Observer<? super Observable<T>> downstream = this.downstream;
            MpscLinkedQueue<Object> queue = this.queue;
            AtomicThrowable errors = this.errors;

            while (this.windows.get() != 0) {
               UnicastSubject<T> w = this.window;
               boolean d = this.done;
               if (d && errors.get() != null) {
                  queue.clear();
                  Throwable ex = errors.terminate();
                  if (w != null) {
                     this.window = null;
                     w.onError(ex);
                  }

                  downstream.onError(ex);
                  return;
               }

               Object v = queue.poll();
               boolean empty = v == null;
               if (d && empty) {
                  Throwable ex = errors.terminate();
                  if (ex == null) {
                     if (w != null) {
                        this.window = null;
                        w.onComplete();
                     }

                     downstream.onComplete();
                  } else {
                     if (w != null) {
                        this.window = null;
                        w.onError(ex);
                     }

                     downstream.onError(ex);
                  }

                  return;
               }

               if (empty) {
                  missed = this.addAndGet(-missed);
                  if (missed == 0) {
                     return;
                  }
               } else if (v != NEXT_WINDOW) {
                  w.onNext((T)v);
               } else {
                  if (w != null) {
                     this.window = null;
                     w.onComplete();
                  }

                  if (!this.stopWindows.get()) {
                     w = UnicastSubject.create(this.capacityHint, this);
                     this.window = w;
                     this.windows.getAndIncrement();
                     ObservableWindowSubscribeIntercept<T> intercept = new ObservableWindowSubscribeIntercept<>(w);
                     downstream.onNext(intercept);
                     if (intercept.tryAbandon()) {
                        w.onComplete();
                     }
                  }
               }
            }

            queue.clear();
            this.window = null;
         }
      }
   }
}
