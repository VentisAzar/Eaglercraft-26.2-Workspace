package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.operators.QueueDisposable;
import io.reactivex.rxjava3.operators.SimplePlainQueue;
import io.reactivex.rxjava3.operators.SimpleQueue;
import io.reactivex.rxjava3.operators.SpscArrayQueue;
import io.reactivex.rxjava3.operators.SpscLinkedArrayQueue;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.ArrayDeque;
import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class ObservableFlatMap<T, U> extends AbstractObservableWithUpstream<T, U> {
   final Function<? super T, ? extends ObservableSource<? extends U>> mapper;
   final boolean delayErrors;
   final int maxConcurrency;
   final int bufferSize;

   public ObservableFlatMap(
      ObservableSource<T> source, Function<? super T, ? extends ObservableSource<? extends U>> mapper, boolean delayErrors, int maxConcurrency, int bufferSize
   ) {
      super(source);
      this.mapper = mapper;
      this.delayErrors = delayErrors;
      this.maxConcurrency = maxConcurrency;
      this.bufferSize = bufferSize;
   }

   @Override
   public void subscribeActual(Observer<? super U> t) {
      if (!ObservableScalarXMap.tryScalarXMapSubscribe(this.source, t, this.mapper)) {
         this.source.subscribe(new ObservableFlatMap.MergeObserver<>(t, this.mapper, this.delayErrors, this.maxConcurrency, this.bufferSize));
      }
   }

   static final class InnerObserver<T, U> extends AtomicReference<Disposable> implements Observer<U> {
      private static final long serialVersionUID = -4606175640614850599L;
      final long id;
      final ObservableFlatMap.MergeObserver<T, U> parent;
      volatile boolean done;
      volatile SimpleQueue<U> queue;
      int fusionMode;

      InnerObserver(ObservableFlatMap.MergeObserver<T, U> parent, long id) {
         this.id = id;
         this.parent = parent;
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.setOnce(this, d) && d instanceof QueueDisposable) {
            QueueDisposable<U> qd = (QueueDisposable<U>)d;
            int m = qd.requestFusion(7);
            if (m == 1) {
               this.fusionMode = m;
               this.queue = qd;
               this.done = true;
               this.parent.drain();
               return;
            }

            if (m == 2) {
               this.fusionMode = m;
               this.queue = qd;
            }
         }
      }

      @Override
      public void onNext(U t) {
         if (this.fusionMode == 0) {
            this.parent.tryEmit(t, this);
         } else {
            this.parent.drain();
         }
      }

      @Override
      public void onError(Throwable t) {
         if (this.parent.errors.tryAddThrowableOrReport(t)) {
            if (!this.parent.delayErrors) {
               this.parent.disposeAll();
            }

            this.done = true;
            this.parent.drain();
         }
      }

      @Override
      public void onComplete() {
         this.done = true;
         this.parent.drain();
      }

      public void dispose() {
         DisposableHelper.dispose(this);
      }
   }

   static final class MergeObserver<T, U> extends AtomicInteger implements Disposable, Observer<T> {
      private static final long serialVersionUID = -2117620485640801370L;
      final Observer<? super U> downstream;
      final Function<? super T, ? extends ObservableSource<? extends U>> mapper;
      final boolean delayErrors;
      final int maxConcurrency;
      final int bufferSize;
      volatile SimplePlainQueue<U> queue;
      volatile boolean done;
      final AtomicThrowable errors = new AtomicThrowable();
      volatile boolean disposed;
      final AtomicReference<ObservableFlatMap.InnerObserver<?, ?>[]> observers;
      static final ObservableFlatMap.InnerObserver<?, ?>[] EMPTY = new ObservableFlatMap.InnerObserver[0];
      static final ObservableFlatMap.InnerObserver<?, ?>[] CANCELLED = new ObservableFlatMap.InnerObserver[0];
      Disposable upstream;
      long uniqueId;
      int lastIndex;
      Queue<ObservableSource<? extends U>> sources;
      int wip;

      MergeObserver(
         Observer<? super U> actual,
         Function<? super T, ? extends ObservableSource<? extends U>> mapper,
         boolean delayErrors,
         int maxConcurrency,
         int bufferSize
      ) {
         this.downstream = actual;
         this.mapper = mapper;
         this.delayErrors = delayErrors;
         this.maxConcurrency = maxConcurrency;
         this.bufferSize = bufferSize;
         if (maxConcurrency != Integer.MAX_VALUE) {
            this.sources = new ArrayDeque<>(maxConcurrency);
         }

         this.observers = new AtomicReference<>(EMPTY);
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
            ObservableSource<? extends U> p;
            try {
               p = Objects.requireNonNull((ObservableSource<? extends U>)this.mapper.apply(t), "The mapper returned a null ObservableSource");
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.upstream.dispose();
               this.onError(e);
               return;
            }

            if (this.maxConcurrency != Integer.MAX_VALUE) {
               synchronized (this) {
                  if (this.wip == this.maxConcurrency) {
                     this.sources.offer(p);
                     return;
                  }

                  this.wip++;
               }
            }

            this.subscribeInner(p);
         }
      }

      void subscribeInner(ObservableSource<? extends U> p) {
         while (true) {
            if (p instanceof Supplier) {
               if (this.tryEmitScalar((Supplier<? extends U>)p) && this.maxConcurrency != Integer.MAX_VALUE) {
                  boolean empty = false;
                  synchronized (this) {
                     p = this.sources.poll();
                     if (p == null) {
                        this.wip--;
                        empty = true;
                     }
                  }

                  if (!empty) {
                     continue;
                  }

                  this.drain();
               }
            } else {
               ObservableFlatMap.InnerObserver<T, U> inner = new ObservableFlatMap.InnerObserver<>(this, this.uniqueId++);
               if (this.addInner(inner)) {
                  p.subscribe(inner);
               }
            }

            return;
         }
      }

      boolean addInner(ObservableFlatMap.InnerObserver<T, U> inner) {
         ObservableFlatMap.InnerObserver<?, ?>[] a;
         ObservableFlatMap.InnerObserver<?, ?>[] b;
         do {
            a = this.observers.get();
            if (a == CANCELLED) {
               inner.dispose();
               return false;
            }

            int n = a.length;
            b = new ObservableFlatMap.InnerObserver[n + 1];
            System.arraycopy(a, 0, b, 0, n);
            b[n] = inner;
         } while (!this.observers.compareAndSet(a, b));

         return true;
      }

      void removeInner(ObservableFlatMap.InnerObserver<T, U> inner) {
         ObservableFlatMap.InnerObserver<?, ?>[] a;
         ObservableFlatMap.InnerObserver<?, ?>[] b;
         do {
            a = this.observers.get();
            int n = a.length;
            int j = -1;

            for (int i = 0; i < n; i++) {
               if (a[i] == inner) {
                  j = i;
                  break;
               }
            }

            if (j < 0) {
               return;
            }

            if (n == 1) {
               b = EMPTY;
            } else {
               b = new ObservableFlatMap.InnerObserver[n - 1];
               System.arraycopy(a, 0, b, 0, j);
               System.arraycopy(a, j + 1, b, j, n - j - 1);
            }
         } while (!this.observers.compareAndSet(a, b));
      }

      boolean tryEmitScalar(Supplier<? extends U> value) {
         U u;
         try {
            u = (U)value.get();
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.errors.tryAddThrowableOrReport(ex);
            this.drain();
            return true;
         }

         if (u == null) {
            return true;
         }

         if (this.get() == 0 && this.compareAndSet(0, 1)) {
            this.downstream.onNext(u);
            if (this.decrementAndGet() == 0) {
               return true;
            }
         } else {
            SimplePlainQueue<U> q = this.queue;
            if (q == null) {
               if (this.maxConcurrency == Integer.MAX_VALUE) {
                  q = new SpscLinkedArrayQueue(this.bufferSize);
               } else {
                  q = new SpscArrayQueue<>(this.maxConcurrency);
               }

               this.queue = q;
            }

            q.offer(u);
            if (this.getAndIncrement() != 0) {
               return false;
            }
         }

         this.drainLoop();
         return true;
      }

      void tryEmit(U value, ObservableFlatMap.InnerObserver<T, U> inner) {
         if (this.get() == 0 && this.compareAndSet(0, 1)) {
            this.downstream.onNext(value);
            if (this.decrementAndGet() == 0) {
               return;
            }
         } else {
            SimpleQueue<U> q = inner.queue;
            if (q == null) {
               q = new SpscLinkedArrayQueue(this.bufferSize);
               inner.queue = q;
            }

            q.offer(value);
            if (this.getAndIncrement() != 0) {
               return;
            }
         }

         this.drainLoop();
      }

      @Override
      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            if (this.errors.tryAddThrowableOrReport(t)) {
               this.done = true;
               this.drain();
            }
         }
      }

      @Override
      public void onComplete() {
         if (!this.done) {
            this.done = true;
            this.drain();
         }
      }

      @Override
      public void dispose() {
         this.disposed = true;
         if (this.disposeAll()) {
            this.errors.tryTerminateAndReport();
         }
      }

      @Override
      public boolean isDisposed() {
         return this.disposed;
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            this.drainLoop();
         }
      }

      void drainLoop() {
         Observer<? super U> child = this.downstream;
         int missed = 1;

         while (!this.checkTerminate()) {
            int innerCompleted = 0;
            SimplePlainQueue<U> svq = this.queue;
            if (svq != null) {
               while (true) {
                  if (this.checkTerminate()) {
                     return;
                  }

                  U o = svq.poll();
                  if (o == null) {
                     break;
                  }

                  child.onNext(o);
                  innerCompleted++;
               }
            }

            if (innerCompleted == 0) {
               boolean d = this.done;
               svq = this.queue;
               ObservableFlatMap.InnerObserver<?, ?>[] inner = this.observers.get();
               int n = inner.length;
               int nSources = 0;
               if (this.maxConcurrency != Integer.MAX_VALUE) {
                  synchronized (this) {
                     nSources = this.sources.size();
                  }
               }

               if (d && (svq == null || svq.isEmpty()) && n == 0 && nSources == 0) {
                  this.errors.tryTerminateConsumer(this.downstream);
                  return;
               }

               if (n != 0) {
                  int j = Math.min(n - 1, this.lastIndex);

                  label121:
                  for (int i = 0; i < n; i++) {
                     if (this.checkTerminate()) {
                        return;
                     }

                     ObservableFlatMap.InnerObserver<T, U> is = (ObservableFlatMap.InnerObserver<T, U>)inner[j];
                     SimpleQueue<U> q = is.queue;
                     if (q != null) {
                        while (true) {
                           U o;
                           try {
                              o = q.poll();
                           } catch (Throwable ex) {
                              Exceptions.throwIfFatal(ex);
                              is.dispose();
                              this.errors.tryAddThrowableOrReport(ex);
                              if (this.checkTerminate()) {
                                 return;
                              }

                              this.removeInner(is);
                              innerCompleted++;
                              if (++j == n) {
                                 j = 0;
                              }
                              continue label121;
                           }

                           if (o == null) {
                              break;
                           }

                           child.onNext(o);
                           if (this.checkTerminate()) {
                              return;
                           }
                        }
                     }

                     boolean innerDone = is.done;
                     SimpleQueue<U> innerQueue = is.queue;
                     if (innerDone && (innerQueue == null || innerQueue.isEmpty())) {
                        this.removeInner(is);
                        innerCompleted++;
                     }

                     if (++j == n) {
                        j = 0;
                     }
                  }

                  this.lastIndex = j;
               }

               if (innerCompleted != 0) {
                  if (this.maxConcurrency != Integer.MAX_VALUE) {
                     this.subscribeMore(innerCompleted);
                     int var17 = false;
                  }
               } else {
                  missed = this.addAndGet(-missed);
                  if (missed == 0) {
                     return;
                  }
               }
            } else if (this.maxConcurrency != Integer.MAX_VALUE) {
               this.subscribeMore(innerCompleted);
               int var18 = false;
            }
         }
      }

      void subscribeMore(int innerCompleted) {
         while (innerCompleted-- != 0) {
            ObservableSource<? extends U> p;
            synchronized (this) {
               p = this.sources.poll();
               if (p == null) {
                  this.wip--;
                  continue;
               }
            }

            this.subscribeInner(p);
         }
      }

      boolean checkTerminate() {
         if (this.disposed) {
            return true;
         } else {
            Throwable e = this.errors.get();
            if (!this.delayErrors && e != null) {
               this.disposeAll();
               this.errors.tryTerminateConsumer(this.downstream);
               return true;
            } else {
               return false;
            }
         }
      }

      boolean disposeAll() {
         this.upstream.dispose();
         ObservableFlatMap.InnerObserver<?, ?>[] a = this.observers.getAndSet(CANCELLED);
         if (a == CANCELLED) {
            return false;
         }

         for (ObservableFlatMap.InnerObserver<?, ?> inner : a) {
            inner.dispose();
         }

         return true;
      }
   }
}
