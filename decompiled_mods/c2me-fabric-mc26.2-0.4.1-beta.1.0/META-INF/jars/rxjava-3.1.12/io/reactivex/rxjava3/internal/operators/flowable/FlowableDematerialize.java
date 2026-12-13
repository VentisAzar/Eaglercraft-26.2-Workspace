package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.Notification;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableDematerialize<T, R> extends AbstractFlowableWithUpstream<T, R> {
   final Function<? super T, ? extends Notification<R>> selector;

   public FlowableDematerialize(Flowable<T> source, Function<? super T, ? extends Notification<R>> selector) {
      super(source);
      this.selector = selector;
   }

   @Override
   protected void subscribeActual(Subscriber<? super R> subscriber) {
      this.source.subscribe(new FlowableDematerialize.DematerializeSubscriber<>(subscriber, this.selector));
   }

   static final class DematerializeSubscriber<T, R> implements FlowableSubscriber<T>, Subscription {
      final Subscriber<? super R> downstream;
      final Function<? super T, ? extends Notification<R>> selector;
      boolean done;
      Subscription upstream;

      DematerializeSubscriber(Subscriber<? super R> downstream, Function<? super T, ? extends Notification<R>> selector) {
         this.downstream = downstream;
         this.selector = selector;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
         }
      }

      public void onNext(T item) {
         if (this.done) {
            if (item instanceof Notification) {
               Notification<?> notification = (Notification<?>)item;
               if (notification.isOnError()) {
                  RxJavaPlugins.onError(notification.getError());
               }
            }
         } else {
            Notification<R> notification;
            try {
               notification = Objects.requireNonNull((Notification<R>)this.selector.apply(item), "The selector returned a null Notification");
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               this.upstream.cancel();
               this.onError(ex);
               return;
            }

            if (notification.isOnError()) {
               this.upstream.cancel();
               this.onError(notification.getError());
            } else if (notification.isOnComplete()) {
               this.upstream.cancel();
               this.onComplete();
            } else {
               this.downstream.onNext(notification.getValue());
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
            this.downstream.onComplete();
         }
      }

      public void request(long n) {
         this.upstream.request(n);
      }

      public void cancel() {
         this.upstream.cancel();
      }
   }
}
