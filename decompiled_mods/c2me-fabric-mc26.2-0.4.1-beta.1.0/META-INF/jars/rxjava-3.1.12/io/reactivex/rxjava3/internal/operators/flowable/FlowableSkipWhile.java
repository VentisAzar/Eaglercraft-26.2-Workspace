package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Predicate;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableSkipWhile<T> extends AbstractFlowableWithUpstream<T, T> {
   final Predicate<? super T> predicate;

   public FlowableSkipWhile(Flowable<T> source, Predicate<? super T> predicate) {
      super(source);
      this.predicate = predicate;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      this.source.subscribe(new FlowableSkipWhile.SkipWhileSubscriber<>(s, this.predicate));
   }

   static final class SkipWhileSubscriber<T> implements FlowableSubscriber<T>, Subscription {
      final Subscriber<? super T> downstream;
      final Predicate<? super T> predicate;
      Subscription upstream;
      boolean notSkipping;

      SkipWhileSubscriber(Subscriber<? super T> actual, Predicate<? super T> predicate) {
         this.downstream = actual;
         this.predicate = predicate;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
         }
      }

      public void onNext(T t) {
         if (this.notSkipping) {
            this.downstream.onNext(t);
         } else {
            boolean b;
            try {
               b = this.predicate.test(t);
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.upstream.cancel();
               this.downstream.onError(e);
               return;
            }

            if (b) {
               this.upstream.request(1L);
            } else {
               this.notSkipping = true;
               this.downstream.onNext(t);
            }
         }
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
