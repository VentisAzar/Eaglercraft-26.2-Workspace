package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.BackpressureStrategy;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableEmitter;
import io.reactivex.rxjava3.core.FlowableOnSubscribe;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.exceptions.MissingBackpressureException;
import io.reactivex.rxjava3.functions.Cancellable;
import io.reactivex.rxjava3.internal.disposables.CancellableDisposable;
import io.reactivex.rxjava3.internal.disposables.SequentialDisposable;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.operators.SimplePlainQueue;
import io.reactivex.rxjava3.operators.SpscLinkedArrayQueue;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableCreate<T> extends Flowable<T> {
   final FlowableOnSubscribe<T> source;
   final BackpressureStrategy backpressure;

   public FlowableCreate(FlowableOnSubscribe<T> source, BackpressureStrategy backpressure) {
      this.source = source;
      this.backpressure = backpressure;
   }

   @Override
   public void subscribeActual(Subscriber<? super T> t) {
      FlowableCreate.BaseEmitter<T> emitter;
      switch (this.backpressure) {
         case MISSING:
            emitter = new FlowableCreate.MissingEmitter<>(t);
            break;
         case ERROR:
            emitter = new FlowableCreate.ErrorAsyncEmitter<>(t);
            break;
         case DROP:
            emitter = new FlowableCreate.DropAsyncEmitter<>(t);
            break;
         case LATEST:
            emitter = new FlowableCreate.LatestAsyncEmitter<>(t);
            break;
         default:
            emitter = new FlowableCreate.BufferAsyncEmitter<>(t, bufferSize());
      }

      t.onSubscribe(emitter);

      try {
         this.source.subscribe(emitter);
      } catch (Throwable ex) {
         Exceptions.throwIfFatal(ex);
         emitter.onError(ex);
      }
   }

   abstract static class BaseEmitter<T> extends AtomicLong implements FlowableEmitter<T>, Subscription {
      private static final long serialVersionUID = 7326289992464377023L;
      final Subscriber<? super T> downstream;
      final SequentialDisposable serial;

      BaseEmitter(Subscriber<? super T> downstream) {
         this.downstream = downstream;
         this.serial = new SequentialDisposable();
      }

      @Override
      public void onComplete() {
         this.completeDownstream();
      }

      protected void completeDownstream() {
         if (!this.isCancelled()) {
            try {
               this.downstream.onComplete();
            } finally {
               this.serial.dispose();
            }
         }
      }

      @Override
      public final void onError(Throwable e) {
         if (e == null) {
            e = ExceptionHelper.createNullPointerException("onError called with a null Throwable.");
         }

         if (!this.signalError(e)) {
            RxJavaPlugins.onError(e);
         }
      }

      @Override
      public final boolean tryOnError(Throwable e) {
         if (e == null) {
            e = ExceptionHelper.createNullPointerException("tryOnError called with a null Throwable.");
         }

         return this.signalError(e);
      }

      public boolean signalError(Throwable e) {
         return this.errorDownstream(e);
      }

      protected boolean errorDownstream(Throwable e) {
         if (this.isCancelled()) {
            return false;
         }

         try {
            this.downstream.onError(e);
         } finally {
            this.serial.dispose();
         }

         return true;
      }

      public final void cancel() {
         this.serial.dispose();
         this.onUnsubscribed();
      }

      void onUnsubscribed() {
      }

      @Override
      public final boolean isCancelled() {
         return this.serial.isDisposed();
      }

      public final void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            BackpressureHelper.add(this, n);
            this.onRequested();
         }
      }

      void onRequested() {
      }

      @Override
      public final void setDisposable(Disposable d) {
         this.serial.update(d);
      }

      @Override
      public final void setCancellable(Cancellable c) {
         this.setDisposable(new CancellableDisposable(c));
      }

      @Override
      public final long requested() {
         return this.get();
      }

      @Override
      public final FlowableEmitter<T> serialize() {
         return new FlowableCreate.SerializedEmitter<>(this);
      }

      @Override
      public String toString() {
         return String.format("%s{%s}", this.getClass().getSimpleName(), super.toString());
      }
   }

   static final class BufferAsyncEmitter<T> extends FlowableCreate.BaseEmitter<T> {
      private static final long serialVersionUID = 2427151001689639875L;
      final SpscLinkedArrayQueue<T> queue;
      Throwable error;
      volatile boolean done;
      final AtomicInteger wip;

      BufferAsyncEmitter(Subscriber<? super T> actual, int capacityHint) {
         super(actual);
         this.queue = new SpscLinkedArrayQueue<>(capacityHint);
         this.wip = new AtomicInteger();
      }

      @Override
      public void onNext(T t) {
         if (!this.done && !this.isCancelled()) {
            if (t == null) {
               this.onError(ExceptionHelper.createNullPointerException("onNext called with a null value."));
            } else {
               this.queue.offer(t);
               this.drain();
            }
         }
      }

      @Override
      public boolean signalError(Throwable e) {
         if (!this.done && !this.isCancelled()) {
            this.error = e;
            this.done = true;
            this.drain();
            return true;
         } else {
            return false;
         }
      }

      @Override
      public void onComplete() {
         this.done = true;
         this.drain();
      }

      @Override
      void onRequested() {
         this.drain();
      }

      @Override
      void onUnsubscribed() {
         if (this.wip.getAndIncrement() == 0) {
            this.queue.clear();
         }
      }

      void drain() {
         if (this.wip.getAndIncrement() == 0) {
            int missed = 1;
            Subscriber<? super T> a = this.downstream;
            SpscLinkedArrayQueue<T> q = this.queue;

            do {
               long r = this.get();

               long e;
               for (e = 0L; e != r; e++) {
                  if (this.isCancelled()) {
                     q.clear();
                     return;
                  }

                  boolean d = this.done;
                  T o = q.poll();
                  boolean empty = o == null;
                  if (d && empty) {
                     Throwable ex = this.error;
                     if (ex != null) {
                        this.errorDownstream(ex);
                     } else {
                        this.completeDownstream();
                     }

                     return;
                  }

                  if (empty) {
                     break;
                  }

                  a.onNext(o);
               }

               if (e == r) {
                  if (this.isCancelled()) {
                     q.clear();
                     return;
                  }

                  boolean d = this.done;
                  boolean empty = q.isEmpty();
                  if (d && empty) {
                     Throwable ex = this.error;
                     if (ex != null) {
                        this.errorDownstream(ex);
                     } else {
                        this.completeDownstream();
                     }

                     return;
                  }
               }

               if (e != 0L) {
                  BackpressureHelper.produced(this, e);
               }

               missed = this.wip.addAndGet(-missed);
            } while (missed != 0);
         }
      }
   }

   static final class DropAsyncEmitter<T> extends FlowableCreate.NoOverflowBaseAsyncEmitter<T> {
      private static final long serialVersionUID = 8360058422307496563L;

      DropAsyncEmitter(Subscriber<? super T> downstream) {
         super(downstream);
      }

      @Override
      void onOverflow() {
      }
   }

   static final class ErrorAsyncEmitter<T> extends FlowableCreate.NoOverflowBaseAsyncEmitter<T> {
      private static final long serialVersionUID = 338953216916120960L;

      ErrorAsyncEmitter(Subscriber<? super T> downstream) {
         super(downstream);
      }

      @Override
      void onOverflow() {
         this.onError(new MissingBackpressureException("create: Could not emit value due to lack of requests"));
      }
   }

   static final class LatestAsyncEmitter<T> extends FlowableCreate.BaseEmitter<T> {
      private static final long serialVersionUID = 4023437720691792495L;
      final AtomicReference<T> queue = new AtomicReference<>();
      Throwable error;
      volatile boolean done;
      final AtomicInteger wip = new AtomicInteger();

      LatestAsyncEmitter(Subscriber<? super T> downstream) {
         super(downstream);
      }

      @Override
      public void onNext(T t) {
         if (!this.done && !this.isCancelled()) {
            if (t == null) {
               this.onError(ExceptionHelper.createNullPointerException("onNext called with a null value."));
            } else {
               this.queue.set(t);
               this.drain();
            }
         }
      }

      @Override
      public boolean signalError(Throwable e) {
         if (!this.done && !this.isCancelled()) {
            this.error = e;
            this.done = true;
            this.drain();
            return true;
         } else {
            return false;
         }
      }

      @Override
      public void onComplete() {
         this.done = true;
         this.drain();
      }

      @Override
      void onRequested() {
         this.drain();
      }

      @Override
      void onUnsubscribed() {
         if (this.wip.getAndIncrement() == 0) {
            this.queue.lazySet(null);
         }
      }

      void drain() {
         if (this.wip.getAndIncrement() == 0) {
            int missed = 1;
            Subscriber<? super T> a = this.downstream;
            AtomicReference<T> q = this.queue;

            do {
               long r = this.get();

               long e;
               for (e = 0L; e != r; e++) {
                  if (this.isCancelled()) {
                     q.lazySet(null);
                     return;
                  }

                  boolean d = this.done;
                  T o = q.getAndSet(null);
                  boolean empty = o == null;
                  if (d && empty) {
                     Throwable ex = this.error;
                     if (ex != null) {
                        this.errorDownstream(ex);
                     } else {
                        this.completeDownstream();
                     }

                     return;
                  }

                  if (empty) {
                     break;
                  }

                  a.onNext(o);
               }

               if (e == r) {
                  if (this.isCancelled()) {
                     q.lazySet(null);
                     return;
                  }

                  boolean d = this.done;
                  boolean empty = q.get() == null;
                  if (d && empty) {
                     Throwable ex = this.error;
                     if (ex != null) {
                        this.errorDownstream(ex);
                     } else {
                        this.completeDownstream();
                     }

                     return;
                  }
               }

               if (e != 0L) {
                  BackpressureHelper.produced(this, e);
               }

               missed = this.wip.addAndGet(-missed);
            } while (missed != 0);
         }
      }
   }

   static final class MissingEmitter<T> extends FlowableCreate.BaseEmitter<T> {
      private static final long serialVersionUID = 3776720187248809713L;

      MissingEmitter(Subscriber<? super T> downstream) {
         super(downstream);
      }

      @Override
      public void onNext(T t) {
         if (!this.isCancelled()) {
            if (t == null) {
               this.onError(ExceptionHelper.createNullPointerException("onNext called with a null value."));
            } else {
               this.downstream.onNext(t);

               long r;
               do {
                  r = this.get();
               } while (r != 0L && !this.compareAndSet(r, r - 1L));
            }
         }
      }
   }

   abstract static class NoOverflowBaseAsyncEmitter<T> extends FlowableCreate.BaseEmitter<T> {
      private static final long serialVersionUID = 4127754106204442833L;

      NoOverflowBaseAsyncEmitter(Subscriber<? super T> downstream) {
         super(downstream);
      }

      @Override
      public final void onNext(T t) {
         if (!this.isCancelled()) {
            if (t == null) {
               this.onError(ExceptionHelper.createNullPointerException("onNext called with a null value."));
            } else {
               if (this.get() != 0L) {
                  this.downstream.onNext(t);
                  BackpressureHelper.produced(this, 1L);
               } else {
                  this.onOverflow();
               }
            }
         }
      }

      abstract void onOverflow();
   }

   static final class SerializedEmitter<T> extends AtomicInteger implements FlowableEmitter<T> {
      private static final long serialVersionUID = 4883307006032401862L;
      final FlowableCreate.BaseEmitter<T> emitter;
      final AtomicThrowable errors;
      final SimplePlainQueue<T> queue;
      volatile boolean done;

      SerializedEmitter(FlowableCreate.BaseEmitter<T> emitter) {
         this.emitter = emitter;
         this.errors = new AtomicThrowable();
         this.queue = new SpscLinkedArrayQueue<>(16);
      }

      @Override
      public void onNext(T t) {
         if (!this.emitter.isCancelled() && !this.done) {
            if (t == null) {
               this.onError(ExceptionHelper.createNullPointerException("onNext called with a null value."));
            } else {
               if (this.get() == 0 && this.compareAndSet(0, 1)) {
                  this.emitter.onNext(t);
                  if (this.decrementAndGet() == 0) {
                     return;
                  }
               } else {
                  SimplePlainQueue<T> q = this.queue;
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
         if (!this.emitter.isCancelled() && !this.done) {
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
         if (!this.emitter.isCancelled() && !this.done) {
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
         FlowableCreate.BaseEmitter<T> e = this.emitter;
         SimplePlainQueue<T> q = this.queue;
         AtomicThrowable errors = this.errors;
         int missed = 1;

         while (!e.isCancelled()) {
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
      public long requested() {
         return this.emitter.requested();
      }

      @Override
      public boolean isCancelled() {
         return this.emitter.isCancelled();
      }

      @Override
      public FlowableEmitter<T> serialize() {
         return this;
      }

      @Override
      public String toString() {
         return this.emitter.toString();
      }
   }
}
