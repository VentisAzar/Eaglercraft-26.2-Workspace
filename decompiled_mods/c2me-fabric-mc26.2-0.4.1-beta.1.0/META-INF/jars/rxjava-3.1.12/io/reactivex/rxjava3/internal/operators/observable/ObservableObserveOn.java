package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.observers.BasicIntQueueDisposable;
import io.reactivex.rxjava3.internal.schedulers.TrampolineScheduler;
import io.reactivex.rxjava3.operators.QueueDisposable;
import io.reactivex.rxjava3.operators.SimpleQueue;
import io.reactivex.rxjava3.operators.SpscLinkedArrayQueue;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;

public final class ObservableObserveOn<T> extends AbstractObservableWithUpstream<T, T> {
   final Scheduler scheduler;
   final boolean delayError;
   final int bufferSize;

   public ObservableObserveOn(ObservableSource<T> source, Scheduler scheduler, boolean delayError, int bufferSize) {
      super(source);
      this.scheduler = scheduler;
      this.delayError = delayError;
      this.bufferSize = bufferSize;
   }

   @Override
   protected void subscribeActual(Observer<? super T> observer) {
      if (this.scheduler instanceof TrampolineScheduler) {
         this.source.subscribe(observer);
      } else {
         Scheduler.Worker w = this.scheduler.createWorker();
         this.source.subscribe(new ObservableObserveOn.ObserveOnObserver<>(observer, w, this.delayError, this.bufferSize));
      }
   }

   static final class ObserveOnObserver<T> extends BasicIntQueueDisposable<T> implements Observer<T>, Runnable {
      private static final long serialVersionUID = 6576896619930983584L;
      final Observer<? super T> downstream;
      final Scheduler.Worker worker;
      final boolean delayError;
      final int bufferSize;
      SimpleQueue<T> queue;
      Disposable upstream;
      Throwable error;
      volatile boolean done;
      volatile boolean disposed;
      int sourceMode;
      boolean outputFused;

      ObserveOnObserver(Observer<? super T> actual, Scheduler.Worker worker, boolean delayError, int bufferSize) {
         this.downstream = actual;
         this.worker = worker;
         this.delayError = delayError;
         this.bufferSize = bufferSize;
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            if (d instanceof QueueDisposable) {
               QueueDisposable<T> qd = (QueueDisposable<T>)d;
               int m = qd.requestFusion(7);
               if (m == 1) {
                  this.sourceMode = m;
                  this.queue = qd;
                  this.done = true;
                  this.downstream.onSubscribe(this);
                  this.schedule();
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
      public void onNext(T t) {
         if (!this.done) {
            if (this.sourceMode != 2) {
               this.queue.offer(t);
            }

            this.schedule();
         }
      }

      @Override
      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.error = t;
            this.done = true;
            this.schedule();
         }
      }

      @Override
      public void onComplete() {
         if (!this.done) {
            this.done = true;
            this.schedule();
         }
      }

      @Override
      public void dispose() {
         if (!this.disposed) {
            this.disposed = true;
            this.upstream.dispose();
            this.worker.dispose();
            if (!this.outputFused && this.getAndIncrement() == 0) {
               this.queue.clear();
            }
         }
      }

      @Override
      public boolean isDisposed() {
         return this.disposed;
      }

      void schedule() {
         if (this.getAndIncrement() == 0) {
            this.worker.schedule(this);
         }
      }

      void drainNormal() {
         int missed = 1;
         SimpleQueue<T> q = this.queue;
         Observer<? super T> a = this.downstream;

         while (!this.checkTerminated(this.done, q.isEmpty(), a)) {
            while (true) {
               boolean d = this.done;

               T v;
               try {
                  v = q.poll();
               } catch (Throwable ex) {
                  Exceptions.throwIfFatal(ex);
                  this.disposed = true;
                  this.upstream.dispose();
                  q.clear();
                  a.onError(ex);
                  this.worker.dispose();
                  return;
               }

               boolean empty = v == null;
               if (this.checkTerminated(d, empty, a)) {
                  return;
               }

               if (empty) {
                  missed = this.addAndGet(-missed);
                  if (missed == 0) {
                     return;
                  }
                  break;
               }

               a.onNext(v);
            }
         }
      }

      void drainFused() {
         int missed = 1;

         while (!this.disposed) {
            boolean d = this.done;
            Throwable ex = this.error;
            if (!this.delayError && d && ex != null) {
               this.disposed = true;
               this.downstream.onError(this.error);
               this.worker.dispose();
               return;
            }

            this.downstream.onNext(null);
            if (d) {
               this.disposed = true;
               ex = this.error;
               if (ex != null) {
                  this.downstream.onError(ex);
               } else {
                  this.downstream.onComplete();
               }

               this.worker.dispose();
               return;
            }

            missed = this.addAndGet(-missed);
            if (missed == 0) {
               return;
            }
         }
      }

      @Override
      public void run() {
         if (this.outputFused) {
            this.drainFused();
         } else {
            this.drainNormal();
         }
      }

      boolean checkTerminated(boolean d, boolean empty, Observer<? super T> a) {
         if (this.disposed) {
            this.queue.clear();
            return true;
         }

         if (d) {
            Throwable e = this.error;
            if (this.delayError) {
               if (empty) {
                  this.disposed = true;
                  if (e != null) {
                     a.onError(e);
                  } else {
                     a.onComplete();
                  }

                  this.worker.dispose();
                  return true;
               }
            } else {
               if (e != null) {
                  this.disposed = true;
                  this.queue.clear();
                  a.onError(e);
                  this.worker.dispose();
                  return true;
               }

               if (empty) {
                  this.disposed = true;
                  a.onComplete();
                  this.worker.dispose();
                  return true;
               }
            }
         }

         return false;
      }

      @Override
      public int requestFusion(int mode) {
         if ((mode & 2) != 0) {
            this.outputFused = true;
            return 2;
         } else {
            return 0;
         }
      }

      @Nullable
      @Override
      public T poll() throws Throwable {
         return this.queue.poll();
      }

      @Override
      public void clear() {
         this.queue.clear();
      }

      @Override
      public boolean isEmpty() {
         return this.queue.isEmpty();
      }
   }
}
