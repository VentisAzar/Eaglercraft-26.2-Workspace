package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.internal.subscriptions.DeferredScalarSubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.NoSuchElementException;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableElementAt<T> extends AbstractFlowableWithUpstream<T, T> {
   final long index;
   final T defaultValue;
   final boolean errorOnFewer;

   public FlowableElementAt(Flowable<T> source, long index, T defaultValue, boolean errorOnFewer) {
      super(source);
      this.index = index;
      this.defaultValue = defaultValue;
      this.errorOnFewer = errorOnFewer;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      this.source.subscribe(new FlowableElementAt.ElementAtSubscriber<>(s, this.index, this.defaultValue, this.errorOnFewer));
   }

   static final class ElementAtSubscriber<T> extends DeferredScalarSubscription<T> implements FlowableSubscriber<T> {
      private static final long serialVersionUID = 4066607327284737757L;
      final long index;
      final T defaultValue;
      final boolean errorOnFewer;
      Subscription upstream;
      long count;
      boolean done;

      ElementAtSubscriber(Subscriber<? super T> actual, long index, T defaultValue, boolean errorOnFewer) {
         super(actual);
         this.index = index;
         this.defaultValue = defaultValue;
         this.errorOnFewer = errorOnFewer;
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
            long c = this.count;
            if (c == this.index) {
               this.done = true;
               this.upstream.cancel();
               this.complete(t);
            } else {
               this.count = c + 1L;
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
            T v = this.defaultValue;
            if (v == null) {
               if (this.errorOnFewer) {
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
