package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.internal.subscriptions.DeferredScalarSubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.NoSuchElementException;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableSingle<T> extends AbstractFlowableWithUpstream<T, T> {
   final T defaultValue;
   final boolean failOnEmpty;

   public FlowableSingle(Flowable<T> source, T defaultValue, boolean failOnEmpty) {
      super(source);
      this.defaultValue = defaultValue;
      this.failOnEmpty = failOnEmpty;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      this.source.subscribe(new FlowableSingle.SingleElementSubscriber<>(s, this.defaultValue, this.failOnEmpty));
   }

   static final class SingleElementSubscriber<T> extends DeferredScalarSubscription<T> implements FlowableSubscriber<T> {
      private static final long serialVersionUID = -5526049321428043809L;
      final T defaultValue;
      final boolean failOnEmpty;
      Subscription upstream;
      boolean done;

      SingleElementSubscriber(Subscriber<? super T> actual, T defaultValue, boolean failOnEmpty) {
         super(actual);
         this.defaultValue = defaultValue;
         this.failOnEmpty = failOnEmpty;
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
            if (this.value != null) {
               this.done = true;
               this.upstream.cancel();
               this.downstream.onError(new IllegalArgumentException("Sequence contains more than one element!"));
            } else {
               this.value = t;
            }
         }
      }

      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.done = true;
            this.downstream.onError(t);
         }
      }

      public void onComplete() {
         if (!this.done) {
            this.done = true;
            T v = this.value;
            this.value = null;
            if (v == null) {
               v = this.defaultValue;
            }

            if (v == null) {
               if (this.failOnEmpty) {
                  this.downstream.onError(new NoSuchElementException());
               } else {
                  this.downstream.onComplete();
               }
            } else {
               this.complete(v);
            }
         }
      }

      @Override
      public void cancel() {
         super.cancel();
         this.upstream.cancel();
      }
   }
}
