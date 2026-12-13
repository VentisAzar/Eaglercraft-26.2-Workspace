package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Action;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.functions.LongConsumer;
import io.reactivex.rxjava3.internal.subscriptions.EmptySubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableDoOnLifecycle<T> extends AbstractFlowableWithUpstream<T, T> {
   private final Consumer<? super Subscription> onSubscribe;
   private final LongConsumer onRequest;
   private final Action onCancel;

   public FlowableDoOnLifecycle(Flowable<T> source, Consumer<? super Subscription> onSubscribe, LongConsumer onRequest, Action onCancel) {
      super(source);
      this.onSubscribe = onSubscribe;
      this.onRequest = onRequest;
      this.onCancel = onCancel;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      this.source.subscribe(new FlowableDoOnLifecycle.SubscriptionLambdaSubscriber<>(s, this.onSubscribe, this.onRequest, this.onCancel));
   }

   static final class SubscriptionLambdaSubscriber<T> implements FlowableSubscriber<T>, Subscription {
      final Subscriber<? super T> downstream;
      final Consumer<? super Subscription> onSubscribe;
      final LongConsumer onRequest;
      final Action onCancel;
      Subscription upstream;

      SubscriptionLambdaSubscriber(Subscriber<? super T> actual, Consumer<? super Subscription> onSubscribe, LongConsumer onRequest, Action onCancel) {
         this.downstream = actual;
         this.onSubscribe = onSubscribe;
         this.onCancel = onCancel;
         this.onRequest = onRequest;
      }

      @Override
      public void onSubscribe(Subscription s) {
         try {
            this.onSubscribe.accept(s);
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            s.cancel();
            this.upstream = SubscriptionHelper.CANCELLED;
            EmptySubscription.error(e, this.downstream);
            return;
         }

         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
         }
      }

      public void onNext(T t) {
         this.downstream.onNext(t);
      }

      public void onError(Throwable t) {
         if (this.upstream != SubscriptionHelper.CANCELLED) {
            this.downstream.onError(t);
         } else {
            RxJavaPlugins.onError(t);
         }
      }

      public void onComplete() {
         if (this.upstream != SubscriptionHelper.CANCELLED) {
            this.downstream.onComplete();
         }
      }

      public void request(long n) {
         try {
            this.onRequest.accept(n);
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            RxJavaPlugins.onError(e);
         }

         this.upstream.request(n);
      }

      public void cancel() {
         Subscription s = this.upstream;
         if (s != SubscriptionHelper.CANCELLED) {
            this.upstream = SubscriptionHelper.CANCELLED;

            try {
               this.onCancel.run();
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               RxJavaPlugins.onError(e);
            }

            s.cancel();
         }
      }
   }
}
