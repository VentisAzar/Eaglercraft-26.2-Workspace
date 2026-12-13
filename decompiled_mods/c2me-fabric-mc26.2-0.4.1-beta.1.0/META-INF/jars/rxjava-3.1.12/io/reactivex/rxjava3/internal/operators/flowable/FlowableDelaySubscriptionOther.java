package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableDelaySubscriptionOther<T, U> extends Flowable<T> {
   final Publisher<? extends T> main;
   final Publisher<U> other;

   public FlowableDelaySubscriptionOther(Publisher<? extends T> main, Publisher<U> other) {
      this.main = main;
      this.other = other;
   }

   @Override
   public void subscribeActual(final Subscriber<? super T> child) {
      FlowableDelaySubscriptionOther.MainSubscriber<T> parent = new FlowableDelaySubscriptionOther.MainSubscriber<>(child, this.main);
      child.onSubscribe(parent);
      this.other.subscribe(parent.other);
   }

   static final class MainSubscriber<T> extends AtomicLong implements FlowableSubscriber<T>, Subscription {
      private static final long serialVersionUID = 2259811067697317255L;
      final Subscriber<? super T> downstream;
      final Publisher<? extends T> main;
      final FlowableDelaySubscriptionOther.MainSubscriber<T>.OtherSubscriber other;
      final AtomicReference<Subscription> upstream;

      MainSubscriber(Subscriber<? super T> downstream, Publisher<? extends T> main) {
         this.downstream = downstream;
         this.main = main;
         this.other = new FlowableDelaySubscriptionOther.MainSubscriber.OtherSubscriber();
         this.upstream = new AtomicReference<>();
      }

      void next() {
         this.main.subscribe(this);
      }

      public void onNext(T t) {
         this.downstream.onNext(t);
      }

      public void onError(Throwable t) {
         this.downstream.onError(t);
      }

      public void onComplete() {
         this.downstream.onComplete();
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            SubscriptionHelper.deferredRequest(this.upstream, this, n);
         }
      }

      public void cancel() {
         SubscriptionHelper.cancel(this.other);
         SubscriptionHelper.cancel(this.upstream);
      }

      @Override
      public void onSubscribe(Subscription s) {
         SubscriptionHelper.deferredSetOnce(this.upstream, this, s);
      }

      final class OtherSubscriber extends AtomicReference<Subscription> implements FlowableSubscriber<Object> {
         private static final long serialVersionUID = -3892798459447644106L;

         @Override
         public void onSubscribe(Subscription s) {
            if (SubscriptionHelper.setOnce(this, s)) {
               s.request(Long.MAX_VALUE);
            }
         }

         public void onNext(Object t) {
            Subscription s = this.get();
            if (s != SubscriptionHelper.CANCELLED) {
               this.lazySet(SubscriptionHelper.CANCELLED);
               s.cancel();
               MainSubscriber.this.next();
            }
         }

         public void onError(Throwable t) {
            Subscription s = this.get();
            if (s != SubscriptionHelper.CANCELLED) {
               MainSubscriber.this.downstream.onError(t);
            } else {
               RxJavaPlugins.onError(t);
            }
         }

         public void onComplete() {
            Subscription s = this.get();
            if (s != SubscriptionHelper.CANCELLED) {
               MainSubscriber.this.next();
            }
         }
      }
   }
}
