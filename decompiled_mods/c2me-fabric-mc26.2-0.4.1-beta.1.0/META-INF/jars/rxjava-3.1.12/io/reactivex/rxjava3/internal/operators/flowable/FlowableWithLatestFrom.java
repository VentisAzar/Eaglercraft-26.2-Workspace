package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.BiFunction;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.operators.ConditionalSubscriber;
import io.reactivex.rxjava3.subscribers.SerializedSubscriber;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableWithLatestFrom<T, U, R> extends AbstractFlowableWithUpstream<T, R> {
   final BiFunction<? super T, ? super U, ? extends R> combiner;
   final Publisher<? extends U> other;

   public FlowableWithLatestFrom(Flowable<T> source, BiFunction<? super T, ? super U, ? extends R> combiner, Publisher<? extends U> other) {
      super(source);
      this.combiner = combiner;
      this.other = other;
   }

   @Override
   protected void subscribeActual(Subscriber<? super R> s) {
      SerializedSubscriber<R> serial = new SerializedSubscriber(s);
      FlowableWithLatestFrom.WithLatestFromSubscriber<T, U, R> wlf = new FlowableWithLatestFrom.WithLatestFromSubscriber<>(serial, this.combiner);
      serial.onSubscribe(wlf);
      this.other.subscribe(new FlowableWithLatestFrom.FlowableWithLatestSubscriber(wlf));
      this.source.subscribe(wlf);
   }

   final class FlowableWithLatestSubscriber implements FlowableSubscriber<U> {
      private final FlowableWithLatestFrom.WithLatestFromSubscriber<T, U, R> wlf;

      FlowableWithLatestSubscriber(FlowableWithLatestFrom.WithLatestFromSubscriber<T, U, R> wlf) {
         this.wlf = wlf;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (this.wlf.setOther(s)) {
            s.request(Long.MAX_VALUE);
         }
      }

      public void onNext(U t) {
         this.wlf.lazySet(t);
      }

      public void onError(Throwable t) {
         this.wlf.otherError(t);
      }

      public void onComplete() {
      }
   }

   static final class WithLatestFromSubscriber<T, U, R> extends AtomicReference<U> implements ConditionalSubscriber<T>, Subscription {
      private static final long serialVersionUID = -312246233408980075L;
      final Subscriber<? super R> downstream;
      final BiFunction<? super T, ? super U, ? extends R> combiner;
      final AtomicReference<Subscription> upstream = new AtomicReference<>();
      final AtomicLong requested = new AtomicLong();
      final AtomicReference<Subscription> other = new AtomicReference<>();

      WithLatestFromSubscriber(Subscriber<? super R> actual, BiFunction<? super T, ? super U, ? extends R> combiner) {
         this.downstream = actual;
         this.combiner = combiner;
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
         U u = this.get();
         if (u != null) {
            R r;
            try {
               r = Objects.requireNonNull((R)this.combiner.apply(t, u), "The combiner returned a null value");
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.cancel();
               this.downstream.onError(e);
               return false;
            }

            this.downstream.onNext(r);
            return true;
         } else {
            return false;
         }
      }

      public void onError(Throwable t) {
         SubscriptionHelper.cancel(this.other);
         this.downstream.onError(t);
      }

      public void onComplete() {
         SubscriptionHelper.cancel(this.other);
         this.downstream.onComplete();
      }

      public void request(long n) {
         SubscriptionHelper.deferredRequest(this.upstream, this.requested, n);
      }

      public void cancel() {
         SubscriptionHelper.cancel(this.upstream);
         SubscriptionHelper.cancel(this.other);
      }

      public boolean setOther(Subscription o) {
         return SubscriptionHelper.setOnce(this.other, o);
      }

      public void otherError(Throwable e) {
         SubscriptionHelper.cancel(this.upstream);
         this.downstream.onError(e);
      }
   }
}
