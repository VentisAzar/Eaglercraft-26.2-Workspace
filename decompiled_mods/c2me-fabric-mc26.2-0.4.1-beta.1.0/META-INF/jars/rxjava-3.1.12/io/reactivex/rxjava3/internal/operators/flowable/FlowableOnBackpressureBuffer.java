package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.exceptions.MissingBackpressureException;
import io.reactivex.rxjava3.functions.Action;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.internal.subscriptions.BasicIntQueueSubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.operators.SimplePlainQueue;
import io.reactivex.rxjava3.operators.SpscArrayQueue;
import io.reactivex.rxjava3.operators.SpscLinkedArrayQueue;
import java.util.concurrent.atomic.AtomicLong;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableOnBackpressureBuffer<T> extends AbstractFlowableWithUpstream<T, T> {
   final int bufferSize;
   final boolean unbounded;
   final boolean delayError;
   final Action onOverflow;
   final Consumer<? super T> onDropped;

   public FlowableOnBackpressureBuffer(
      Flowable<T> source, int bufferSize, boolean unbounded, boolean delayError, Action onOverflow, Consumer<? super T> onDropped
   ) {
      super(source);
      this.bufferSize = bufferSize;
      this.unbounded = unbounded;
      this.delayError = delayError;
      this.onOverflow = onOverflow;
      this.onDropped = onDropped;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      this.source
         .subscribe(
            new FlowableOnBackpressureBuffer.BackpressureBufferSubscriber<>(
               s, this.bufferSize, this.unbounded, this.delayError, this.onOverflow, this.onDropped
            )
         );
   }

   static final class BackpressureBufferSubscriber<T> extends BasicIntQueueSubscription<T> implements FlowableSubscriber<T> {
      private static final long serialVersionUID = -2514538129242366402L;
      final Subscriber<? super T> downstream;
      final SimplePlainQueue<T> queue;
      final boolean delayError;
      final Action onOverflow;
      final Consumer<? super T> onDropped;
      Subscription upstream;
      volatile boolean cancelled;
      volatile boolean done;
      Throwable error;
      final AtomicLong requested = new AtomicLong();
      boolean outputFused;

      BackpressureBufferSubscriber(
         Subscriber<? super T> actual, int bufferSize, boolean unbounded, boolean delayError, Action onOverflow, Consumer<? super T> onDropped
      ) {
         this.downstream = actual;
         this.onOverflow = onOverflow;
         this.delayError = delayError;
         this.onDropped = onDropped;
         SimplePlainQueue<T> q;
         if (unbounded) {
            q = new SpscLinkedArrayQueue<>(bufferSize);
         } else {
            q = new SpscArrayQueue<>(bufferSize);
         }

         this.queue = q;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
            s.request(Long.MAX_VALUE);
         }
      }

      public void onNext(T t) {
         if (!this.queue.offer(t)) {
            this.upstream.cancel();
            MissingBackpressureException ex = new MissingBackpressureException("Buffer is full");

            try {
               this.onOverflow.run();
               this.onDropped.accept(t);
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               ex.initCause(e);
            }

            this.onError(ex);
         } else {
            if (this.outputFused) {
               this.downstream.onNext(null);
            } else {
               this.drain();
            }
         }
      }

      public void onError(Throwable t) {
         this.error = t;
         this.done = true;
         if (this.outputFused) {
            this.downstream.onError(t);
         } else {
            this.drain();
         }
      }

      public void onComplete() {
         this.done = true;
         if (this.outputFused) {
            this.downstream.onComplete();
         } else {
            this.drain();
         }
      }

      public void request(long n) {
         if (!this.outputFused && SubscriptionHelper.validate(n)) {
            BackpressureHelper.add(this.requested, n);
            this.drain();
         }
      }

      public void cancel() {
         if (!this.cancelled) {
            this.cancelled = true;
            this.upstream.cancel();
            if (!this.outputFused && this.getAndIncrement() == 0) {
               this.queue.clear();
            }
         }
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            int missed = 1;
            SimplePlainQueue<T> q = this.queue;
            Subscriber<? super T> a = this.downstream;

            do {
               if (this.checkTerminated(this.done, q.isEmpty(), a)) {
                  return;
               }

               long r = this.requested.get();

               long e;
               for (e = 0L; e != r; e++) {
                  boolean d = this.done;
                  T v = q.poll();
                  boolean empty = v == null;
                  if (this.checkTerminated(d, empty, a)) {
                     return;
                  }

                  if (empty) {
                     break;
                  }

                  a.onNext(v);
               }

               if (e == r) {
                  boolean d = this.done;
                  boolean empty = q.isEmpty();
                  if (this.checkTerminated(d, empty, a)) {
                     return;
                  }
               }

               if (e != 0L && r != Long.MAX_VALUE) {
                  this.requested.addAndGet(-e);
               }

               missed = this.addAndGet(-missed);
            } while (missed != 0);
         }
      }

      boolean checkTerminated(boolean d, boolean empty, Subscriber<? super T> a) {
         if (this.cancelled) {
            this.queue.clear();
            return true;
         }

         if (d) {
            if (this.delayError) {
               if (empty) {
                  Throwable e = this.error;
                  if (e != null) {
                     a.onError(e);
                  } else {
                     a.onComplete();
                  }

                  return true;
               }
            } else {
               Throwable e = this.error;
               if (e != null) {
                  this.queue.clear();
                  a.onError(e);
                  return true;
               }

               if (empty) {
                  a.onComplete();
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
      public T poll() {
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
