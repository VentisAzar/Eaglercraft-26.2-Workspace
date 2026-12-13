package io.reactivex.rxjava3.subjects;

import io.reactivex.rxjava3.annotations.CheckReturnValue;
import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.internal.functions.ObjectHelper;
import io.reactivex.rxjava3.internal.observers.BasicIntQueueDisposable;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.operators.SimpleQueue;
import io.reactivex.rxjava3.operators.SpscLinkedArrayQueue;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public final class UnicastSubject<T> extends Subject<T> {
   final SpscLinkedArrayQueue<T> queue;
   final AtomicReference<Observer<? super T>> downstream;
   final AtomicReference<Runnable> onTerminate;
   final boolean delayError;
   volatile boolean disposed;
   volatile boolean done;
   Throwable error;
   final AtomicBoolean once;
   final BasicIntQueueDisposable<T> wip;
   boolean enableOperatorFusion;

   @CheckReturnValue
   @NonNull
   public static <T> UnicastSubject<T> create() {
      return new UnicastSubject<>(bufferSize(), null, true);
   }

   @CheckReturnValue
   @NonNull
   public static <T> UnicastSubject<T> create(int capacityHint) {
      ObjectHelper.verifyPositive(capacityHint, "capacityHint");
      return new UnicastSubject<>(capacityHint, null, true);
   }

   @CheckReturnValue
   @NonNull
   public static <T> UnicastSubject<T> create(int capacityHint, @NonNull Runnable onTerminate) {
      ObjectHelper.verifyPositive(capacityHint, "capacityHint");
      Objects.requireNonNull(onTerminate, "onTerminate");
      return new UnicastSubject<>(capacityHint, onTerminate, true);
   }

   @CheckReturnValue
   @NonNull
   public static <T> UnicastSubject<T> create(int capacityHint, @NonNull Runnable onTerminate, boolean delayError) {
      ObjectHelper.verifyPositive(capacityHint, "capacityHint");
      Objects.requireNonNull(onTerminate, "onTerminate");
      return new UnicastSubject<>(capacityHint, onTerminate, delayError);
   }

   @CheckReturnValue
   @NonNull
   public static <T> UnicastSubject<T> create(boolean delayError) {
      return new UnicastSubject<>(bufferSize(), null, delayError);
   }

   UnicastSubject(int capacityHint, Runnable onTerminate, boolean delayError) {
      this.queue = new SpscLinkedArrayQueue<>(capacityHint);
      this.onTerminate = new AtomicReference<>(onTerminate);
      this.delayError = delayError;
      this.downstream = new AtomicReference<>();
      this.once = new AtomicBoolean();
      this.wip = new UnicastSubject.UnicastQueueDisposable();
   }

   @Override
   protected void subscribeActual(Observer<? super T> observer) {
      if (!this.once.get() && this.once.compareAndSet(false, true)) {
         observer.onSubscribe(this.wip);
         this.downstream.lazySet(observer);
         if (this.disposed) {
            this.downstream.lazySet(null);
            return;
         }

         this.drain();
      } else {
         EmptyDisposable.error(new IllegalStateException("Only a single observer allowed."), observer);
      }
   }

   void doTerminate() {
      Runnable r = this.onTerminate.get();
      if (r != null && this.onTerminate.compareAndSet(r, null)) {
         r.run();
      }
   }

   @Override
   public void onSubscribe(Disposable d) {
      if (this.done || this.disposed) {
         d.dispose();
      }
   }

   @Override
   public void onNext(T t) {
      ExceptionHelper.nullCheck(t, "onNext called with a null value.");
      if (!this.done && !this.disposed) {
         this.queue.offer(t);
         this.drain();
      }
   }

   @Override
   public void onError(Throwable t) {
      ExceptionHelper.nullCheck(t, "onError called with a null Throwable.");
      if (!this.done && !this.disposed) {
         this.error = t;
         this.done = true;
         this.doTerminate();
         this.drain();
      } else {
         RxJavaPlugins.onError(t);
      }
   }

   @Override
   public void onComplete() {
      if (!this.done && !this.disposed) {
         this.done = true;
         this.doTerminate();
         this.drain();
      }
   }

   void drainNormal(Observer<? super T> a) {
      int missed = 1;
      SimpleQueue<T> q = this.queue;
      boolean failFast = !this.delayError;
      boolean canBeError = true;

      while (!this.disposed) {
         boolean d = this.done;
         T v = this.queue.poll();
         boolean empty = v == null;
         if (d) {
            if (failFast && canBeError) {
               if (this.failedFast(q, a)) {
                  return;
               }

               canBeError = false;
            }

            if (empty) {
               this.errorOrComplete(a);
               return;
            }
         }

         if (empty) {
            missed = this.wip.addAndGet(-missed);
            if (missed == 0) {
               return;
            }
         } else {
            a.onNext(v);
         }
      }

      this.downstream.lazySet(null);
      q.clear();
   }

   void drainFused(Observer<? super T> a) {
      int missed = 1;
      SpscLinkedArrayQueue<T> q = this.queue;
      boolean failFast = !this.delayError;

      while (!this.disposed) {
         boolean d = this.done;
         if (failFast && d && this.failedFast(q, a)) {
            return;
         }

         a.onNext(null);
         if (d) {
            this.errorOrComplete(a);
            return;
         }

         missed = this.wip.addAndGet(-missed);
         if (missed == 0) {
            return;
         }
      }

      this.downstream.lazySet(null);
   }

   void errorOrComplete(Observer<? super T> a) {
      this.downstream.lazySet(null);
      Throwable ex = this.error;
      if (ex != null) {
         a.onError(ex);
      } else {
         a.onComplete();
      }
   }

   boolean failedFast(final SimpleQueue<T> q, Observer<? super T> a) {
      Throwable ex = this.error;
      if (ex != null) {
         this.downstream.lazySet(null);
         q.clear();
         a.onError(ex);
         return true;
      } else {
         return false;
      }
   }

   void drain() {
      if (this.wip.getAndIncrement() == 0) {
         Observer<? super T> a = this.downstream.get();
         int missed = 1;

         while (a == null) {
            missed = this.wip.addAndGet(-missed);
            if (missed == 0) {
               return;
            }

            a = this.downstream.get();
         }

         if (this.enableOperatorFusion) {
            this.drainFused(a);
         } else {
            this.drainNormal(a);
         }
      }
   }

   @CheckReturnValue
   @Override
   public boolean hasObservers() {
      return this.downstream.get() != null;
   }

   @CheckReturnValue
   @Nullable
   @Override
   public Throwable getThrowable() {
      return this.done ? this.error : null;
   }

   @CheckReturnValue
   @Override
   public boolean hasThrowable() {
      return this.done && this.error != null;
   }

   @CheckReturnValue
   @Override
   public boolean hasComplete() {
      return this.done && this.error == null;
   }

   final class UnicastQueueDisposable extends BasicIntQueueDisposable<T> {
      private static final long serialVersionUID = 7926949470189395511L;

      @Override
      public int requestFusion(int mode) {
         if ((mode & 2) != 0) {
            UnicastSubject.this.enableOperatorFusion = true;
            return 2;
         } else {
            return 0;
         }
      }

      @Nullable
      @Override
      public T poll() {
         return UnicastSubject.this.queue.poll();
      }

      @Override
      public boolean isEmpty() {
         return UnicastSubject.this.queue.isEmpty();
      }

      @Override
      public void clear() {
         UnicastSubject.this.queue.clear();
      }

      @Override
      public void dispose() {
         if (!UnicastSubject.this.disposed) {
            UnicastSubject.this.disposed = true;
            UnicastSubject.this.doTerminate();
            UnicastSubject.this.downstream.lazySet(null);
            if (UnicastSubject.this.wip.getAndIncrement() == 0) {
               UnicastSubject.this.downstream.lazySet(null);
               if (!UnicastSubject.this.enableOperatorFusion) {
                  UnicastSubject.this.queue.clear();
               }
            }
         }
      }

      @Override
      public boolean isDisposed() {
         return UnicastSubject.this.disposed;
      }
   }
}
