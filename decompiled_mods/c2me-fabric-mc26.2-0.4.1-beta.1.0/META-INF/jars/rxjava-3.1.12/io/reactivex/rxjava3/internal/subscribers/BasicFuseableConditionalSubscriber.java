package io.reactivex.rxjava3.internal.subscribers;

import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.operators.ConditionalSubscriber;
import io.reactivex.rxjava3.operators.QueueSubscription;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import org.reactivestreams.Subscription;

public abstract class BasicFuseableConditionalSubscriber<T, R> implements ConditionalSubscriber<T>, QueueSubscription<R> {
   protected final ConditionalSubscriber<? super R> downstream;
   protected Subscription upstream;
   protected QueueSubscription<T> qs;
   protected boolean done;
   protected int sourceMode;

   public BasicFuseableConditionalSubscriber(ConditionalSubscriber<? super R> downstream) {
      this.downstream = downstream;
   }

   @Override
   public final void onSubscribe(Subscription s) {
      if (SubscriptionHelper.validate(this.upstream, s)) {
         this.upstream = s;
         if (s instanceof QueueSubscription) {
            this.qs = (QueueSubscription<T>)s;
         }

         if (this.beforeDownstream()) {
            this.downstream.onSubscribe(this);
            this.afterDownstream();
         }
      }
   }

   protected boolean beforeDownstream() {
      return true;
   }

   protected void afterDownstream() {
   }

   public void onError(Throwable t) {
      if (this.done) {
         RxJavaPlugins.onError(t);
      } else {
         this.done = true;
         this.downstream.onError(t);
      }
   }

   protected final void fail(Throwable t) {
      Exceptions.throwIfFatal(t);
      this.upstream.cancel();
      this.onError(t);
   }

   public void onComplete() {
      if (!this.done) {
         this.done = true;
         this.downstream.onComplete();
      }
   }

   protected final int transitiveBoundaryFusion(int mode) {
      QueueSubscription<T> qs = this.qs;
      if (qs != null && (mode & 4) == 0) {
         int m = qs.requestFusion(mode);
         if (m != 0) {
            this.sourceMode = m;
         }

         return m;
      } else {
         return 0;
      }
   }

   public void request(long n) {
      this.upstream.request(n);
   }

   public void cancel() {
      this.upstream.cancel();
   }

   @Override
   public boolean isEmpty() {
      return this.qs.isEmpty();
   }

   @Override
   public void clear() {
      this.qs.clear();
   }

   @Override
   public final boolean offer(R e) {
      throw new UnsupportedOperationException("Should not be called!");
   }

   @Override
   public final boolean offer(R v1, R v2) {
      throw new UnsupportedOperationException("Should not be called!");
   }
}
