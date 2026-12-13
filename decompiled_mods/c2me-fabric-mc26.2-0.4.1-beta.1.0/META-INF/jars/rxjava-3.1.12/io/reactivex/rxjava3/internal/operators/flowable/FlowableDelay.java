package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.subscribers.SerializedSubscriber;
import java.util.concurrent.TimeUnit;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableDelay<T> extends AbstractFlowableWithUpstream<T, T> {
   final long delay;
   final TimeUnit unit;
   final Scheduler scheduler;
   final boolean delayError;

   public FlowableDelay(Flowable<T> source, long delay, TimeUnit unit, Scheduler scheduler, boolean delayError) {
      super(source);
      this.delay = delay;
      this.unit = unit;
      this.scheduler = scheduler;
      this.delayError = delayError;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> t) {
      Subscriber<? super T> downstream;
      if (this.delayError) {
         downstream = t;
      } else {
         downstream = new SerializedSubscriber<>(t);
      }

      Scheduler.Worker w = this.scheduler.createWorker();
      this.source.subscribe(new FlowableDelay.DelaySubscriber<>(downstream, this.delay, this.unit, w, this.delayError));
   }

   static final class DelaySubscriber<T> implements FlowableSubscriber<T>, Subscription {
      final Subscriber<? super T> downstream;
      final long delay;
      final TimeUnit unit;
      final Scheduler.Worker w;
      final boolean delayError;
      Subscription upstream;

      DelaySubscriber(Subscriber<? super T> actual, long delay, TimeUnit unit, Scheduler.Worker w, boolean delayError) {
         this.downstream = actual;
         this.delay = delay;
         this.unit = unit;
         this.w = w;
         this.delayError = delayError;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
         }
      }

      public void onNext(final T t) {
         this.w.schedule(new FlowableDelay.DelaySubscriber.OnNext(t), this.delay, this.unit);
      }

      public void onError(final Throwable t) {
         this.w.schedule(new FlowableDelay.DelaySubscriber.OnError(t), this.delayError ? this.delay : 0L, this.unit);
      }

      public void onComplete() {
         this.w.schedule(new FlowableDelay.DelaySubscriber.OnComplete(), this.delay, this.unit);
      }

      public void request(long n) {
         this.upstream.request(n);
      }

      public void cancel() {
         this.upstream.cancel();
         this.w.dispose();
      }

      final class OnComplete implements Runnable {
         @Override
         public void run() {
            try {
               DelaySubscriber.this.downstream.onComplete();
            } finally {
               DelaySubscriber.this.w.dispose();
            }
         }
      }

      final class OnError implements Runnable {
         private final Throwable t;

         OnError(Throwable t) {
            this.t = t;
         }

         @Override
         public void run() {
            try {
               DelaySubscriber.this.downstream.onError(this.t);
            } finally {
               DelaySubscriber.this.w.dispose();
            }
         }
      }

      final class OnNext implements Runnable {
         private final T t;

         OnNext(T t) {
            this.t = t;
         }

         @Override
         public void run() {
            if (!DelaySubscriber.this.w.isDisposed()) {
               DelaySubscriber.this.downstream.onNext(this.t);
            }
         }
      }
   }
}
