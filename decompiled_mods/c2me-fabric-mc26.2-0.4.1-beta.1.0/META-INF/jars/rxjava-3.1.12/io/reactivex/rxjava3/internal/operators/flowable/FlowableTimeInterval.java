package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.schedulers.Timed;
import java.util.concurrent.TimeUnit;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableTimeInterval<T> extends AbstractFlowableWithUpstream<T, Timed<T>> {
   final Scheduler scheduler;
   final TimeUnit unit;

   public FlowableTimeInterval(Flowable<T> source, TimeUnit unit, Scheduler scheduler) {
      super(source);
      this.scheduler = scheduler;
      this.unit = unit;
   }

   @Override
   protected void subscribeActual(Subscriber<? super Timed<T>> s) {
      this.source.subscribe(new FlowableTimeInterval.TimeIntervalSubscriber<>(s, this.unit, this.scheduler));
   }

   static final class TimeIntervalSubscriber<T> implements FlowableSubscriber<T>, Subscription {
      final Subscriber<? super Timed<T>> downstream;
      final TimeUnit unit;
      final Scheduler scheduler;
      Subscription upstream;
      long lastTime;

      TimeIntervalSubscriber(Subscriber<? super Timed<T>> actual, TimeUnit unit, Scheduler scheduler) {
         this.downstream = actual;
         this.scheduler = scheduler;
         this.unit = unit;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.lastTime = this.scheduler.now(this.unit);
            this.upstream = s;
            this.downstream.onSubscribe(this);
         }
      }

      public void onNext(T t) {
         long now = this.scheduler.now(this.unit);
         long last = this.lastTime;
         this.lastTime = now;
         long delta = now - last;
         this.downstream.onNext(new Timed(t, delta, this.unit));
      }

      public void onError(Throwable t) {
         this.downstream.onError(t);
      }

      public void onComplete() {
         this.downstream.onComplete();
      }

      public void request(long n) {
         this.upstream.request(n);
      }

      public void cancel() {
         this.upstream.cancel();
      }
   }
}
