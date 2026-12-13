package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Notification;
import io.reactivex.rxjava3.internal.subscribers.SinglePostCompleteSubscriber;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import org.reactivestreams.Subscriber;

public final class FlowableMaterialize<T> extends AbstractFlowableWithUpstream<T, Notification<T>> {
   public FlowableMaterialize(Flowable<T> source) {
      super(source);
   }

   @Override
   protected void subscribeActual(Subscriber<? super Notification<T>> s) {
      this.source.subscribe(new FlowableMaterialize.MaterializeSubscriber<>(s));
   }

   static final class MaterializeSubscriber<T> extends SinglePostCompleteSubscriber<T, Notification<T>> {
      private static final long serialVersionUID = -3740826063558713822L;

      MaterializeSubscriber(Subscriber<? super Notification<T>> downstream) {
         super(downstream);
      }

      public void onNext(T t) {
         this.produced++;
         this.downstream.onNext(Notification.createOnNext(t));
      }

      public void onError(Throwable t) {
         this.complete(Notification.createOnError(t));
      }

      public void onComplete() {
         this.complete(Notification.createOnComplete());
      }

      protected void onDrop(Notification<T> n) {
         if (n.isOnError()) {
            RxJavaPlugins.onError(n.getError());
         }
      }
   }
}
