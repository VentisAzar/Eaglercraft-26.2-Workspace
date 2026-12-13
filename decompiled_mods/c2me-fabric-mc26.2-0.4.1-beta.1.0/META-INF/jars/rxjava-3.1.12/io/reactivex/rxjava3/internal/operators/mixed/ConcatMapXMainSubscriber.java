package io.reactivex.rxjava3.internal.operators.mixed;

import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.QueueOverflowException;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.internal.util.ErrorMode;
import io.reactivex.rxjava3.operators.QueueSubscription;
import io.reactivex.rxjava3.operators.SimpleQueue;
import io.reactivex.rxjava3.operators.SpscArrayQueue;
import java.util.concurrent.atomic.AtomicInteger;
import org.reactivestreams.Subscription;

public abstract class ConcatMapXMainSubscriber<T> extends AtomicInteger implements FlowableSubscriber<T> {
   private static final long serialVersionUID = -3214213361171757852L;
   final AtomicThrowable errors;
   final int prefetch;
   final ErrorMode errorMode;
   SimpleQueue<T> queue;
   Subscription upstream;
   volatile boolean done;
   volatile boolean cancelled;
   boolean syncFused;

   public ConcatMapXMainSubscriber(int prefetch, ErrorMode errorMode) {
      this.errorMode = errorMode;
      this.errors = new AtomicThrowable();
      this.prefetch = prefetch;
   }

   @Override
   public final void onSubscribe(Subscription s) {
      if (SubscriptionHelper.validate(this.upstream, s)) {
         this.upstream = s;
         if (s instanceof QueueSubscription) {
            QueueSubscription<T> qs = (QueueSubscription<T>)s;
            int mode = qs.requestFusion(7);
            if (mode == 1) {
               this.queue = qs;
               this.syncFused = true;
               this.done = true;
               this.onSubscribeDownstream();
               this.drain();
               return;
            }

            if (mode == 2) {
               this.queue = qs;
               this.onSubscribeDownstream();
               this.upstream.request(this.prefetch);
               return;
            }
         }

         this.queue = new SpscArrayQueue<>(this.prefetch);
         this.onSubscribeDownstream();
         this.upstream.request(this.prefetch);
      }
   }

   public final void onNext(T t) {
      if (t != null && !this.queue.offer(t)) {
         this.upstream.cancel();
         this.onError(new QueueOverflowException());
      } else {
         this.drain();
      }
   }

   public final void onError(Throwable t) {
      if (this.errors.tryAddThrowableOrReport(t)) {
         if (this.errorMode == ErrorMode.IMMEDIATE) {
            this.disposeInner();
         }

         this.done = true;
         this.drain();
      }
   }

   public final void onComplete() {
      this.done = true;
      this.drain();
   }

   final void stop() {
      this.cancelled = true;
      this.upstream.cancel();
      this.disposeInner();
      this.errors.tryTerminateAndReport();
      if (this.getAndIncrement() == 0) {
         this.queue.clear();
         this.clearValue();
      }
   }

   void clearValue() {
   }

   abstract void onSubscribeDownstream();

   abstract void disposeInner();

   abstract void drain();
}
