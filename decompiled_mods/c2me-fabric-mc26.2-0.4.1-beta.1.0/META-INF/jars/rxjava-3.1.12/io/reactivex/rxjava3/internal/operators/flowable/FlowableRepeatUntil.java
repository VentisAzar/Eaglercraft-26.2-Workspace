package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.BooleanSupplier;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionArbiter;
import java.util.concurrent.atomic.AtomicInteger;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableRepeatUntil<T> extends AbstractFlowableWithUpstream<T, T> {
   final BooleanSupplier until;

   public FlowableRepeatUntil(Flowable<T> source, BooleanSupplier until) {
      super(source);
      this.until = until;
   }

   @Override
   public void subscribeActual(Subscriber<? super T> s) {
      SubscriptionArbiter sa = new SubscriptionArbiter(false);
      s.onSubscribe(sa);
      FlowableRepeatUntil.RepeatSubscriber<T> rs = new FlowableRepeatUntil.RepeatSubscriber<>(s, this.until, sa, this.source);
      rs.subscribeNext();
   }

   static final class RepeatSubscriber<T> extends AtomicInteger implements FlowableSubscriber<T> {
      private static final long serialVersionUID = -7098360935104053232L;
      final Subscriber<? super T> downstream;
      final SubscriptionArbiter sa;
      final Publisher<? extends T> source;
      final BooleanSupplier stop;
      long produced;

      RepeatSubscriber(Subscriber<? super T> actual, BooleanSupplier until, SubscriptionArbiter sa, Publisher<? extends T> source) {
         this.downstream = actual;
         this.sa = sa;
         this.source = source;
         this.stop = until;
      }

      @Override
      public void onSubscribe(Subscription s) {
         this.sa.setSubscription(s);
      }

      public void onNext(T t) {
         this.produced++;
         this.downstream.onNext(t);
      }

      public void onError(Throwable t) {
         this.downstream.onError(t);
      }

      public void onComplete() {
         boolean b;
         try {
            b = this.stop.getAsBoolean();
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            this.downstream.onError(e);
            return;
         }

         if (b) {
            this.downstream.onComplete();
         } else {
            this.subscribeNext();
         }
      }

      void subscribeNext() {
         if (this.getAndIncrement() == 0) {
            int missed = 1;

            do {
               if (this.sa.isCancelled()) {
                  return;
               }

               long p = this.produced;
               if (p != 0L) {
                  this.produced = 0L;
                  this.sa.produced(p);
               }

               this.source.subscribe(this);
               missed = this.addAndGet(-missed);
            } while (missed != 0);
         }
      }
   }
}
