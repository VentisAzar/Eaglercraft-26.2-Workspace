package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicLong;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableOnBackpressureDrop<T> extends AbstractFlowableWithUpstream<T, T> implements Consumer<T> {
   final Consumer<? super T> onDrop;

   public FlowableOnBackpressureDrop(Flowable<T> source) {
      super(source);
      this.onDrop = this;
   }

   public FlowableOnBackpressureDrop(Flowable<T> source, Consumer<? super T> onDrop) {
      super(source);
      this.onDrop = onDrop;
   }

   @Override
   public void accept(T t) {
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      this.source.subscribe(new FlowableOnBackpressureDrop.BackpressureDropSubscriber<>(s, this.onDrop));
   }

   static final class BackpressureDropSubscriber<T> extends AtomicLong implements FlowableSubscriber<T>, Subscription {
      private static final long serialVersionUID = -6246093802440953054L;
      final Subscriber<? super T> downstream;
      final Consumer<? super T> onDrop;
      Subscription upstream;
      boolean done;

      BackpressureDropSubscriber(Subscriber<? super T> actual, Consumer<? super T> onDrop) {
         this.downstream = actual;
         this.onDrop = onDrop;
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
            long r = this.get();
            if (r != 0L) {
               this.downstream.onNext(t);
               BackpressureHelper.produced(this, 1L);
            } else {
               try {
                  this.onDrop.accept(t);
               } catch (Throwable e) {
                  Exceptions.throwIfFatal(e);
                  this.cancel();
                  this.onError(e);
               }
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
         if (SubscriptionHelper.validate(n)) {
            BackpressureHelper.add(this, n);
         }
      }

      public void cancel() {
         this.upstream.cancel();
      }
   }
}
