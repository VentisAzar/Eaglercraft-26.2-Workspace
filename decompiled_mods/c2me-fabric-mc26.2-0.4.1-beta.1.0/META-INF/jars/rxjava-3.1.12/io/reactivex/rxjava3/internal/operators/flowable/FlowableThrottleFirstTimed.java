package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.exceptions.MissingBackpressureException;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.internal.disposables.SequentialDisposable;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.subscribers.SerializedSubscriber;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableThrottleFirstTimed<T> extends AbstractFlowableWithUpstream<T, T> {
   final long timeout;
   final TimeUnit unit;
   final Scheduler scheduler;
   final Consumer<? super T> onDropped;

   public FlowableThrottleFirstTimed(Flowable<T> source, long timeout, TimeUnit unit, Scheduler scheduler, Consumer<? super T> onDropped) {
      super(source);
      this.timeout = timeout;
      this.unit = unit;
      this.scheduler = scheduler;
      this.onDropped = onDropped;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      this.source
         .subscribe(
            new FlowableThrottleFirstTimed.DebounceTimedSubscriber<>(
               new SerializedSubscriber<>(s), this.timeout, this.unit, this.scheduler.createWorker(), this.onDropped
            )
         );
   }

   static final class DebounceTimedSubscriber<T> extends AtomicLong implements FlowableSubscriber<T>, Subscription, Runnable {
      private static final long serialVersionUID = -9102637559663639004L;
      final Subscriber<? super T> downstream;
      final long timeout;
      final TimeUnit unit;
      final Scheduler.Worker worker;
      final Consumer<? super T> onDropped;
      Subscription upstream;
      final SequentialDisposable timer = new SequentialDisposable();
      volatile boolean gate;
      boolean done;

      DebounceTimedSubscriber(Subscriber<? super T> actual, long timeout, TimeUnit unit, Scheduler.Worker worker, Consumer<? super T> onDropped) {
         this.downstream = actual;
         this.timeout = timeout;
         this.unit = unit;
         this.worker = worker;
         this.onDropped = onDropped;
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
         if (!this.done) {
            if (!this.gate) {
               this.gate = true;
               long r = this.get();
               if (r == 0L) {
                  this.upstream.cancel();
                  this.done = true;
                  this.downstream.onError(MissingBackpressureException.createDefault());
                  this.worker.dispose();
                  return;
               }

               this.downstream.onNext(t);
               BackpressureHelper.produced(this, 1L);
               Disposable d = this.timer.get();
               if (d != null) {
                  d.dispose();
               }

               this.timer.replace(this.worker.schedule(this, this.timeout, this.unit));
            } else if (this.onDropped != null) {
               try {
                  this.onDropped.accept(t);
               } catch (Throwable ex) {
                  Exceptions.throwIfFatal(ex);
                  this.upstream.cancel();
                  this.done = true;
                  this.downstream.onError(ex);
                  this.worker.dispose();
               }
            }
         }
      }

      @Override
      public void run() {
         this.gate = false;
      }

      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.done = true;
            this.downstream.onError(t);
            this.worker.dispose();
         }
      }

      public void onComplete() {
         if (!this.done) {
            this.done = true;
            this.downstream.onComplete();
            this.worker.dispose();
         }
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            BackpressureHelper.add(this, n);
         }
      }

      public void cancel() {
         this.upstream.cancel();
         this.worker.dispose();
      }
   }
}
