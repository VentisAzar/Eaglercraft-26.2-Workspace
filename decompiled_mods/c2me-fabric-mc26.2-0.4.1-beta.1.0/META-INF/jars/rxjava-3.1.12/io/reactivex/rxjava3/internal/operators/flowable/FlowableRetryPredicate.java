package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Predicate;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionArbiter;
import java.util.concurrent.atomic.AtomicInteger;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableRetryPredicate<T> extends AbstractFlowableWithUpstream<T, T> {
   final Predicate<? super Throwable> predicate;
   final long count;

   public FlowableRetryPredicate(Flowable<T> source, long count, Predicate<? super Throwable> predicate) {
      super(source);
      this.predicate = predicate;
      this.count = count;
   }

   @Override
   public void subscribeActual(Subscriber<? super T> s) {
      SubscriptionArbiter sa = new SubscriptionArbiter(false);
      s.onSubscribe(sa);
      FlowableRetryPredicate.RetrySubscriber<T> rs = new FlowableRetryPredicate.RetrySubscriber<>(s, this.count, this.predicate, sa, this.source);
      rs.subscribeNext();
   }

   static final class RetrySubscriber<T> extends AtomicInteger implements FlowableSubscriber<T> {
      private static final long serialVersionUID = -7098360935104053232L;
      final Subscriber<? super T> downstream;
      final SubscriptionArbiter sa;
      final Publisher<? extends T> source;
      final Predicate<? super Throwable> predicate;
      long remaining;
      long produced;

      RetrySubscriber(Subscriber<? super T> actual, long count, Predicate<? super Throwable> predicate, SubscriptionArbiter sa, Publisher<? extends T> source) {
         this.downstream = actual;
         this.sa = sa;
         this.source = source;
         this.predicate = predicate;
         this.remaining = count;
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
         long r = this.remaining;
         if (r != Long.MAX_VALUE) {
            this.remaining = r - 1L;
         }

         if (r == 0L) {
            this.downstream.onError(t);
         } else {
            boolean b;
            try {
               b = this.predicate.test(t);
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.downstream.onError(new CompositeException(t, e));
               return;
            }

            if (!b) {
               this.downstream.onError(t);
               return;
            }

            this.subscribeNext();
         }
      }

      public void onComplete() {
         this.downstream.onComplete();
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
