package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionArbiter;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableOnErrorNext<T> extends AbstractFlowableWithUpstream<T, T> {
   final Function<? super Throwable, ? extends Publisher<? extends T>> nextSupplier;

   public FlowableOnErrorNext(Flowable<T> source, Function<? super Throwable, ? extends Publisher<? extends T>> nextSupplier) {
      super(source);
      this.nextSupplier = nextSupplier;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      FlowableOnErrorNext.OnErrorNextSubscriber<T> parent = new FlowableOnErrorNext.OnErrorNextSubscriber<>(s, this.nextSupplier);
      s.onSubscribe(parent);
      this.source.subscribe(parent);
   }

   static final class OnErrorNextSubscriber<T> extends SubscriptionArbiter implements FlowableSubscriber<T> {
      private static final long serialVersionUID = 4063763155303814625L;
      final Subscriber<? super T> downstream;
      final Function<? super Throwable, ? extends Publisher<? extends T>> nextSupplier;
      boolean once;
      boolean done;
      long produced;

      OnErrorNextSubscriber(Subscriber<? super T> actual, Function<? super Throwable, ? extends Publisher<? extends T>> nextSupplier) {
         super(false);
         this.downstream = actual;
         this.nextSupplier = nextSupplier;
      }

      @Override
      public void onSubscribe(Subscription s) {
         this.setSubscription(s);
      }

      public void onNext(T t) {
         if (!this.done) {
            if (!this.once) {
               this.produced++;
            }

            this.downstream.onNext(t);
         }
      }

      public void onError(Throwable t) {
         if (this.once) {
            if (this.done) {
               RxJavaPlugins.onError(t);
            } else {
               this.downstream.onError(t);
            }
         } else {
            this.once = true;

            Publisher<? extends T> p;
            try {
               p = Objects.requireNonNull((Publisher<? extends T>)this.nextSupplier.apply(t), "The nextSupplier returned a null Publisher");
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.downstream.onError(new CompositeException(t, e));
               return;
            }

            long mainProduced = this.produced;
            if (mainProduced != 0L) {
               this.produced(mainProduced);
            }

            p.subscribe(this);
         }
      }

      public void onComplete() {
         if (!this.done) {
            this.done = true;
            this.once = true;
            this.downstream.onComplete();
         }
      }
   }
}
