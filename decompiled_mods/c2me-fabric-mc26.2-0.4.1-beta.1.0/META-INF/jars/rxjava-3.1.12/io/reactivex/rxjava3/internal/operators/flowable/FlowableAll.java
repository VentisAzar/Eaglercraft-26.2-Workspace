package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Predicate;
import io.reactivex.rxjava3.internal.subscriptions.DeferredScalarSubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableAll<T> extends AbstractFlowableWithUpstream<T, Boolean> {
   final Predicate<? super T> predicate;

   public FlowableAll(Flowable<T> source, Predicate<? super T> predicate) {
      super(source);
      this.predicate = predicate;
   }

   @Override
   protected void subscribeActual(Subscriber<? super Boolean> s) {
      this.source.subscribe(new FlowableAll.AllSubscriber<>(s, this.predicate));
   }

   static final class AllSubscriber<T> extends DeferredScalarSubscription<Boolean> implements FlowableSubscriber<T> {
      private static final long serialVersionUID = -3521127104134758517L;
      final Predicate<? super T> predicate;
      Subscription upstream;
      boolean done;

      AllSubscriber(Subscriber<? super Boolean> actual, Predicate<? super T> predicate) {
         super(actual);
         this.predicate = predicate;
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
            boolean b;
            try {
               b = this.predicate.test(t);
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.upstream.cancel();
               this.onError(e);
               return;
            }

            if (!b) {
               this.done = true;
               this.upstream.cancel();
               this.complete(false);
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
            this.complete(true);
         }
      }

      @Override
      public void cancel() {
         super.cancel();
         this.upstream.cancel();
      }
   }
}
