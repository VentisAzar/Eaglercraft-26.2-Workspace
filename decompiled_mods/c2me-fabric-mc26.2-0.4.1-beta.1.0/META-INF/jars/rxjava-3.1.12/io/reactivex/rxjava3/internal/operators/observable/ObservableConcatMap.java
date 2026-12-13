package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.internal.util.ErrorMode;
import io.reactivex.rxjava3.observers.SerializedObserver;
import io.reactivex.rxjava3.operators.QueueDisposable;
import io.reactivex.rxjava3.operators.SimpleQueue;
import io.reactivex.rxjava3.operators.SpscLinkedArrayQueue;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class ObservableConcatMap<T, U> extends AbstractObservableWithUpstream<T, U> {
   final Function<? super T, ? extends ObservableSource<? extends U>> mapper;
   final int bufferSize;
   final ErrorMode delayErrors;

   public ObservableConcatMap(
      ObservableSource<T> source, Function<? super T, ? extends ObservableSource<? extends U>> mapper, int bufferSize, ErrorMode delayErrors
   ) {
      super(source);
      this.mapper = mapper;
      this.delayErrors = delayErrors;
      this.bufferSize = Math.max(8, bufferSize);
   }

   @Override
   public void subscribeActual(Observer<? super U> observer) {
      if (!ObservableScalarXMap.tryScalarXMapSubscribe(this.source, observer, this.mapper)) {
         if (this.delayErrors == ErrorMode.IMMEDIATE) {
            SerializedObserver<U> serial = new SerializedObserver<>(observer);
            this.source.subscribe(new ObservableConcatMap.SourceObserver<>(serial, this.mapper, this.bufferSize));
         } else {
            this.source
               .subscribe(new ObservableConcatMap.ConcatMapDelayErrorObserver<>(observer, this.mapper, this.bufferSize, this.delayErrors == ErrorMode.END));
         }
      }
   }

   static final class ConcatMapDelayErrorObserver<T, R> extends AtomicInteger implements Observer<T>, Disposable {
      private static final long serialVersionUID = -6951100001833242599L;
      final Observer<? super R> downstream;
      final Function<? super T, ? extends ObservableSource<? extends R>> mapper;
      final int bufferSize;
      final AtomicThrowable errors;
      final ObservableConcatMap.ConcatMapDelayErrorObserver.DelayErrorInnerObserver<R> observer;
      final boolean tillTheEnd;
      SimpleQueue<T> queue;
      Disposable upstream;
      volatile boolean active;
      volatile boolean done;
      volatile boolean cancelled;
      int sourceMode;

      ConcatMapDelayErrorObserver(
         Observer<? super R> actual, Function<? super T, ? extends ObservableSource<? extends R>> mapper, int bufferSize, boolean tillTheEnd
      ) {
         this.downstream = actual;
         this.mapper = mapper;
         this.bufferSize = bufferSize;
         this.tillTheEnd = tillTheEnd;
         this.errors = new AtomicThrowable();
         this.observer = new ObservableConcatMap.ConcatMapDelayErrorObserver.DelayErrorInnerObserver<>(actual, this);
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            if (d instanceof QueueDisposable) {
               QueueDisposable<T> qd = (QueueDisposable<T>)d;
               int m = qd.requestFusion(3);
               if (m == 1) {
                  this.sourceMode = m;
                  this.queue = qd;
                  this.done = true;
                  this.downstream.onSubscribe(this);
                  this.drain();
                  return;
               }

               if (m == 2) {
                  this.sourceMode = m;
                  this.queue = qd;
                  this.downstream.onSubscribe(this);
                  return;
               }
            }

            this.queue = new SpscLinkedArrayQueue<>(this.bufferSize);
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onNext(T value) {
         if (this.sourceMode == 0) {
            this.queue.offer(value);
         }

         this.drain();
      }

      @Override
      public void onError(Throwable e) {
         if (this.errors.tryAddThrowableOrReport(e)) {
            this.done = true;
            this.drain();
         }
      }

      @Override
      public void onComplete() {
         this.done = true;
         this.drain();
      }

      @Override
      public boolean isDisposed() {
         return this.cancelled;
      }

      @Override
      public void dispose() {
         this.cancelled = true;
         this.upstream.dispose();
         this.observer.dispose();
         this.errors.tryTerminateAndReport();
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            Observer<? super R> downstream = this.downstream;
            SimpleQueue<T> queue = this.queue;
            AtomicThrowable errors = this.errors;

            while (true) {
               if (!this.active) {
                  if (this.cancelled) {
                     queue.clear();
                     return;
                  }

                  if (!this.tillTheEnd) {
                     Throwable ex = errors.get();
                     if (ex != null) {
                        queue.clear();
                        this.cancelled = true;
                        errors.tryTerminateConsumer(downstream);
                        return;
                     }
                  }

                  boolean d = this.done;

                  T v;
                  try {
                     v = queue.poll();
                  } catch (Throwable ex) {
                     Exceptions.throwIfFatal(ex);
                     this.cancelled = true;
                     this.upstream.dispose();
                     errors.tryAddThrowableOrReport(ex);
                     errors.tryTerminateConsumer(downstream);
                     return;
                  }

                  boolean empty = v == null;
                  if (d && empty) {
                     this.cancelled = true;
                     errors.tryTerminateConsumer(downstream);
                     return;
                  }

                  if (!empty) {
                     ObservableSource<? extends R> o;
                     try {
                        o = Objects.requireNonNull((ObservableSource<? extends R>)this.mapper.apply(v), "The mapper returned a null ObservableSource");
                     } catch (Throwable ex) {
                        Exceptions.throwIfFatal(ex);
                        this.cancelled = true;
                        this.upstream.dispose();
                        queue.clear();
                        errors.tryAddThrowableOrReport(ex);
                        errors.tryTerminateConsumer(downstream);
                        return;
                     }

                     if (o instanceof Supplier) {
                        R w;
                        try {
                           w = (R)((Supplier)o).get();
                        } catch (Throwable ex) {
                           Exceptions.throwIfFatal(ex);
                           errors.tryAddThrowableOrReport(ex);
                           continue;
                        }

                        if (w != null && !this.cancelled) {
                           downstream.onNext(w);
                        }
                        continue;
                     }

                     this.active = true;
                     o.subscribe(this.observer);
                  }
               }

               if (this.decrementAndGet() == 0) {
                  return;
               }
            }
         }
      }

      static final class DelayErrorInnerObserver<R> extends AtomicReference<Disposable> implements Observer<R> {
         private static final long serialVersionUID = 2620149119579502636L;
         final Observer<? super R> downstream;
         final ObservableConcatMap.ConcatMapDelayErrorObserver<?, R> parent;

         DelayErrorInnerObserver(Observer<? super R> actual, ObservableConcatMap.ConcatMapDelayErrorObserver<?, R> parent) {
            this.downstream = actual;
            this.parent = parent;
         }

         @Override
         public void onSubscribe(Disposable d) {
            DisposableHelper.replace(this, d);
         }

         @Override
         public void onNext(R value) {
            this.downstream.onNext(value);
         }

         @Override
         public void onError(Throwable e) {
            ObservableConcatMap.ConcatMapDelayErrorObserver<?, R> p = this.parent;
            if (p.errors.tryAddThrowableOrReport(e)) {
               if (!p.tillTheEnd) {
                  p.upstream.dispose();
               }

               p.active = false;
               p.drain();
            }
         }

         @Override
         public void onComplete() {
            ObservableConcatMap.ConcatMapDelayErrorObserver<?, R> p = this.parent;
            p.active = false;
            p.drain();
         }

         void dispose() {
            DisposableHelper.dispose(this);
         }
      }
   }

   static final class SourceObserver<T, U> extends AtomicInteger implements Observer<T>, Disposable {
      private static final long serialVersionUID = 8828587559905699186L;
      final Observer<? super U> downstream;
      final Function<? super T, ? extends ObservableSource<? extends U>> mapper;
      final ObservableConcatMap.SourceObserver.InnerObserver<U> inner;
      final int bufferSize;
      SimpleQueue<T> queue;
      Disposable upstream;
      volatile boolean active;
      volatile boolean disposed;
      volatile boolean done;
      int fusionMode;

      SourceObserver(Observer<? super U> actual, Function<? super T, ? extends ObservableSource<? extends U>> mapper, int bufferSize) {
         this.downstream = actual;
         this.mapper = mapper;
         this.bufferSize = bufferSize;
         this.inner = new ObservableConcatMap.SourceObserver.InnerObserver<>(actual, this);
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            if (d instanceof QueueDisposable) {
               QueueDisposable<T> qd = (QueueDisposable<T>)d;
               int m = qd.requestFusion(3);
               if (m == 1) {
                  this.fusionMode = m;
                  this.queue = qd;
                  this.done = true;
                  this.downstream.onSubscribe(this);
                  this.drain();
                  return;
               }

               if (m == 2) {
                  this.fusionMode = m;
                  this.queue = qd;
                  this.downstream.onSubscribe(this);
                  return;
               }
            }

            this.queue = new SpscLinkedArrayQueue<>(this.bufferSize);
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onNext(T t) {
         if (!this.done) {
            if (this.fusionMode == 0) {
               this.queue.offer(t);
            }

            this.drain();
         }
      }

      @Override
      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.done = true;
            this.dispose();
            this.downstream.onError(t);
         }
      }

      @Override
      public void onComplete() {
         if (!this.done) {
            this.done = true;
            this.drain();
         }
      }

      void innerComplete() {
         this.active = false;
         this.drain();
      }

      @Override
      public boolean isDisposed() {
         return this.disposed;
      }

      @Override
      public void dispose() {
         this.disposed = true;
         this.inner.dispose();
         this.upstream.dispose();
         if (this.getAndIncrement() == 0) {
            this.queue.clear();
         }
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            while (!this.disposed) {
               if (!this.active) {
                  boolean d = this.done;

                  T t;
                  try {
                     t = this.queue.poll();
                  } catch (Throwable ex) {
                     Exceptions.throwIfFatal(ex);
                     this.dispose();
                     this.queue.clear();
                     this.downstream.onError(ex);
                     return;
                  }

                  boolean empty = t == null;
                  if (d && empty) {
                     this.disposed = true;
                     this.downstream.onComplete();
                     return;
                  }

                  if (!empty) {
                     ObservableSource<? extends U> o;
                     try {
                        o = Objects.requireNonNull((ObservableSource<? extends U>)this.mapper.apply(t), "The mapper returned a null ObservableSource");
                     } catch (Throwable ex) {
                        Exceptions.throwIfFatal(ex);
                        this.dispose();
                        this.queue.clear();
                        this.downstream.onError(ex);
                        return;
                     }

                     this.active = true;
                     o.subscribe(this.inner);
                  }
               }

               if (this.decrementAndGet() == 0) {
                  return;
               }
            }

            this.queue.clear();
         }
      }

      static final class InnerObserver<U> extends AtomicReference<Disposable> implements Observer<U> {
         private static final long serialVersionUID = -7449079488798789337L;
         final Observer<? super U> downstream;
         final ObservableConcatMap.SourceObserver<?, ?> parent;

         InnerObserver(Observer<? super U> actual, ObservableConcatMap.SourceObserver<?, ?> parent) {
            this.downstream = actual;
            this.parent = parent;
         }

         @Override
         public void onSubscribe(Disposable d) {
            DisposableHelper.replace(this, d);
         }

         @Override
         public void onNext(U t) {
            this.downstream.onNext(t);
         }

         @Override
         public void onError(Throwable t) {
            this.parent.dispose();
            this.downstream.onError(t);
         }

         @Override
         public void onComplete() {
            this.parent.innerComplete();
         }

         void dispose() {
            DisposableHelper.dispose(this);
         }
      }
   }
}
