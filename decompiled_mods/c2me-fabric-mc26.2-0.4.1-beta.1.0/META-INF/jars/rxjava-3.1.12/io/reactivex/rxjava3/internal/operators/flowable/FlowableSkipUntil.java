package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.internal.util.HalfSerializer;
import io.reactivex.rxjava3.operators.ConditionalSubscriber;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableSkipUntil<T, U> extends AbstractFlowableWithUpstream<T, T> {
   final Publisher<U> other;

   public FlowableSkipUntil(Flowable<T> source, Publisher<U> other) {
      super(source);
      this.other = other;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> child) {
      FlowableSkipUntil.SkipUntilMainSubscriber<T> parent = new FlowableSkipUntil.SkipUntilMainSubscriber<>(child);
      child.onSubscribe(parent);
      this.other.subscribe(parent.other);
      this.source.subscribe(parent);
   }

   static final class SkipUntilMainSubscriber<T> extends AtomicInteger implements ConditionalSubscriber<T>, Subscription {
      private static final long serialVersionUID = -6270983465606289181L;
      final Subscriber<? super T> downstream;
      final AtomicReference<Subscription> upstream;
      final AtomicLong requested;
      final FlowableSkipUntil.SkipUntilMainSubscriber<T>.OtherSubscriber other;
      final AtomicThrowable error;
      volatile boolean gate;

      SkipUntilMainSubscriber(Subscriber<? super T> downstream) {
         this.downstream = downstream;
         this.upstream = new AtomicReference<>();
         this.requested = new AtomicLong();
         this.other = new FlowableSkipUntil.SkipUntilMainSubscriber.OtherSubscriber();
         this.error = new AtomicThrowable();
      }

      @Override
      public void onSubscribe(Subscription s) {
         SubscriptionHelper.deferredSetOnce(this.upstream, this.requested, s);
      }

      public void onNext(T t) {
         if (!this.tryOnNext(t)) {
            this.upstream.get().request(1L);
         }
      }

      @Override
      public boolean tryOnNext(T t) {
         if (this.gate) {
            HalfSerializer.onNext(this.downstream, t, this, this.error);
            return true;
         } else {
            return false;
         }
      }

      public void onError(Throwable t) {
         SubscriptionHelper.cancel(this.other);
         HalfSerializer.onError(this.downstream, t, this, this.error);
      }

      public void onComplete() {
         SubscriptionHelper.cancel(this.other);
         HalfSerializer.onComplete(this.downstream, this, this.error);
      }

      public void request(long n) {
         SubscriptionHelper.deferredRequest(this.upstream, this.requested, n);
      }

      public void cancel() {
         SubscriptionHelper.cancel(this.upstream);
         SubscriptionHelper.cancel(this.other);
      }

      final class OtherSubscriber extends AtomicReference<Subscription> implements FlowableSubscriber<Object> {
         private static final long serialVersionUID = -5592042965931999169L;

         @Override
         public void onSubscribe(Subscription s) {
            SubscriptionHelper.setOnce(this, s, Long.MAX_VALUE);
         }

         public void onNext(Object t) {
            SkipUntilMainSubscriber.this.gate = true;
            this.get().cancel();
         }

         public void onError(Throwable t) {
            SubscriptionHelper.cancel(SkipUntilMainSubscriber.this.upstream);
            HalfSerializer.onError(SkipUntilMainSubscriber.this.downstream, t, SkipUntilMainSubscriber.this, SkipUntilMainSubscriber.this.error);
         }

         public void onComplete() {
            SkipUntilMainSubscriber.this.gate = true;
         }
      }
   }
}
