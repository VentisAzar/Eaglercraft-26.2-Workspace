package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.MissingBackpressureException;
import io.reactivex.rxjava3.internal.queue.MpscLinkedQueue;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.processors.UnicastProcessor;
import io.reactivex.rxjava3.subscribers.DisposableSubscriber;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableWindowBoundary<T, B> extends AbstractFlowableWithUpstream<T, Flowable<T>> {
   final Publisher<B> other;
   final int capacityHint;

   public FlowableWindowBoundary(Flowable<T> source, Publisher<B> other, int capacityHint) {
      super(source);
      this.other = other;
      this.capacityHint = capacityHint;
   }

   @Override
   protected void subscribeActual(Subscriber<? super Flowable<T>> subscriber) {
      FlowableWindowBoundary.WindowBoundaryMainSubscriber<T, B> parent = new FlowableWindowBoundary.WindowBoundaryMainSubscriber<>(
         subscriber, this.capacityHint
      );
      subscriber.onSubscribe(parent);
      parent.innerNext();
      this.other.subscribe(parent.boundarySubscriber);
      this.source.subscribe(parent);
   }

   static final class WindowBoundaryInnerSubscriber<T, B> extends DisposableSubscriber<B> {
      final FlowableWindowBoundary.WindowBoundaryMainSubscriber<T, B> parent;
      boolean done;

      WindowBoundaryInnerSubscriber(FlowableWindowBoundary.WindowBoundaryMainSubscriber<T, B> parent) {
         this.parent = parent;
      }

      public void onNext(B t) {
         if (!this.done) {
            this.parent.innerNext();
         }
      }

      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.done = true;
            this.parent.innerError(t);
         }
      }

      public void onComplete() {
         if (!this.done) {
            this.done = true;
            this.parent.innerComplete();
         }
      }
   }

   static final class WindowBoundaryMainSubscriber<T, B> extends AtomicInteger implements FlowableSubscriber<T>, Subscription, Runnable {
      private static final long serialVersionUID = 2233020065421370272L;
      final Subscriber<? super Flowable<T>> downstream;
      final int capacityHint;
      final FlowableWindowBoundary.WindowBoundaryInnerSubscriber<T, B> boundarySubscriber;
      final AtomicReference<Subscription> upstream;
      final AtomicInteger windows;
      final MpscLinkedQueue<Object> queue;
      final AtomicThrowable errors;
      final AtomicBoolean stopWindows;
      final AtomicLong requested;
      static final Object NEXT_WINDOW = new Object();
      volatile boolean done;
      UnicastProcessor<T> window;
      long emitted;

      WindowBoundaryMainSubscriber(Subscriber<? super Flowable<T>> downstream, int capacityHint) {
         this.downstream = downstream;
         this.capacityHint = capacityHint;
         this.boundarySubscriber = new FlowableWindowBoundary.WindowBoundaryInnerSubscriber<>(this);
         this.upstream = new AtomicReference<>();
         this.windows = new AtomicInteger(1);
         this.queue = new MpscLinkedQueue<>();
         this.errors = new AtomicThrowable();
         this.stopWindows = new AtomicBoolean();
         this.requested = new AtomicLong();
      }

      @Override
      public void onSubscribe(Subscription s) {
         SubscriptionHelper.setOnce(this.upstream, s, Long.MAX_VALUE);
      }

      public void onNext(T t) {
         this.queue.offer(t);
         this.drain();
      }

      public void onError(Throwable e) {
         this.boundarySubscriber.dispose();
         if (this.errors.tryAddThrowableOrReport(e)) {
            this.done = true;
            this.drain();
         }
      }

      public void onComplete() {
         this.boundarySubscriber.dispose();
         this.done = true;
         this.drain();
      }

      public void cancel() {
         if (this.stopWindows.compareAndSet(false, true)) {
            this.boundarySubscriber.dispose();
            if (this.windows.decrementAndGet() == 0) {
               SubscriptionHelper.cancel(this.upstream);
            }
         }
      }

      public void request(long n) {
         BackpressureHelper.add(this.requested, n);
      }

      @Override
      public void run() {
         if (this.windows.decrementAndGet() == 0) {
            SubscriptionHelper.cancel(this.upstream);
         }
      }

      void innerNext() {
         this.queue.offer(NEXT_WINDOW);
         this.drain();
      }

      void innerError(Throwable e) {
         SubscriptionHelper.cancel(this.upstream);
         if (this.errors.tryAddThrowableOrReport(e)) {
            this.done = true;
            this.drain();
         }
      }

      void innerComplete() {
         SubscriptionHelper.cancel(this.upstream);
         this.done = true;
         this.drain();
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            int missed = 1;
            Subscriber<? super Flowable<T>> downstream = this.downstream;
            MpscLinkedQueue<Object> queue = this.queue;
            AtomicThrowable errors = this.errors;
            long emitted = this.emitted;

            while (this.windows.get() != 0) {
               UnicastProcessor<T> w = this.window;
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
                  this.emitted = emitted;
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
                     w = UnicastProcessor.create(this.capacityHint, this);
                     this.window = w;
                     this.windows.getAndIncrement();
                     if (emitted != this.requested.get()) {
                        emitted++;
                        FlowableWindowSubscribeIntercept<T> intercept = new FlowableWindowSubscribeIntercept<>(w);
                        downstream.onNext(intercept);
                        if (intercept.tryAbandon()) {
                           w.onComplete();
                        }
                     } else {
                        SubscriptionHelper.cancel(this.upstream);
                        this.boundarySubscriber.dispose();
                        errors.tryAddThrowableOrReport(MissingBackpressureException.createDefault());
                        this.done = true;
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
