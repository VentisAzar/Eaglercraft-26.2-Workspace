package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Action;
import io.reactivex.rxjava3.internal.subscriptions.BasicIntQueueSubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.operators.ConditionalSubscriber;
import io.reactivex.rxjava3.operators.QueueSubscription;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableDoFinally<T> extends AbstractFlowableWithUpstream<T, T> {
   final Action onFinally;

   public FlowableDoFinally(Flowable<T> source, Action onFinally) {
      super(source);
      this.onFinally = onFinally;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      if (s instanceof ConditionalSubscriber) {
         this.source.subscribe(new FlowableDoFinally.DoFinallyConditionalSubscriber<>((ConditionalSubscriber<? super T>)s, this.onFinally));
      } else {
         this.source.subscribe(new FlowableDoFinally.DoFinallySubscriber<>(s, this.onFinally));
      }
   }

   static final class DoFinallyConditionalSubscriber<T> extends BasicIntQueueSubscription<T> implements ConditionalSubscriber<T> {
      private static final long serialVersionUID = 4109457741734051389L;
      final ConditionalSubscriber<? super T> downstream;
      final Action onFinally;
      Subscription upstream;
      QueueSubscription<T> qs;
      boolean syncFused;

      DoFinallyConditionalSubscriber(ConditionalSubscriber<? super T> actual, Action onFinally) {
         this.downstream = actual;
         this.onFinally = onFinally;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            if (s instanceof QueueSubscription) {
               this.qs = (QueueSubscription<T>)s;
            }

            this.downstream.onSubscribe(this);
         }
      }

      public void onNext(T t) {
         this.downstream.onNext(t);
      }

      @Override
      public boolean tryOnNext(T t) {
         return this.downstream.tryOnNext(t);
      }

      public void onError(Throwable t) {
         this.downstream.onError(t);
         this.runFinally();
      }

      public void onComplete() {
         this.downstream.onComplete();
         this.runFinally();
      }

      public void cancel() {
         this.upstream.cancel();
         this.runFinally();
      }

      public void request(long n) {
         this.upstream.request(n);
      }

      @Override
      public int requestFusion(int mode) {
         QueueSubscription<T> qs = this.qs;
         if (qs != null && (mode & 4) == 0) {
            int m = qs.requestFusion(mode);
            if (m != 0) {
               this.syncFused = m == 1;
            }

            return m;
         } else {
            return 0;
         }
      }

      @Override
      public void clear() {
         this.qs.clear();
      }

      @Override
      public boolean isEmpty() {
         return this.qs.isEmpty();
      }

      @Nullable
      @Override
      public T poll() throws Throwable {
         T v = this.qs.poll();
         if (v == null && this.syncFused) {
            this.runFinally();
         }

         return v;
      }

      void runFinally() {
         if (this.compareAndSet(0, 1)) {
            try {
               this.onFinally.run();
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               RxJavaPlugins.onError(ex);
            }
         }
      }
   }

   static final class DoFinallySubscriber<T> extends BasicIntQueueSubscription<T> implements FlowableSubscriber<T> {
      private static final long serialVersionUID = 4109457741734051389L;
      final Subscriber<? super T> downstream;
      final Action onFinally;
      Subscription upstream;
      QueueSubscription<T> qs;
      boolean syncFused;

      DoFinallySubscriber(Subscriber<? super T> actual, Action onFinally) {
         this.downstream = actual;
         this.onFinally = onFinally;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            if (s instanceof QueueSubscription) {
               this.qs = (QueueSubscription<T>)s;
            }

            this.downstream.onSubscribe(this);
         }
      }

      public void onNext(T t) {
         this.downstream.onNext(t);
      }

      public void onError(Throwable t) {
         this.downstream.onError(t);
         this.runFinally();
      }

      public void onComplete() {
         this.downstream.onComplete();
         this.runFinally();
      }

      public void cancel() {
         this.upstream.cancel();
         this.runFinally();
      }

      public void request(long n) {
         this.upstream.request(n);
      }

      @Override
      public int requestFusion(int mode) {
         QueueSubscription<T> qs = this.qs;
         if (qs != null && (mode & 4) == 0) {
            int m = qs.requestFusion(mode);
            if (m != 0) {
               this.syncFused = m == 1;
            }

            return m;
         } else {
            return 0;
         }
      }

      @Override
      public void clear() {
         this.qs.clear();
      }

      @Override
      public boolean isEmpty() {
         return this.qs.isEmpty();
      }

      @Nullable
      @Override
      public T poll() throws Throwable {
         T v = this.qs.poll();
         if (v == null && this.syncFused) {
            this.runFinally();
         }

         return v;
      }

      void runFinally() {
         if (this.compareAndSet(0, 1)) {
            try {
               this.onFinally.run();
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               RxJavaPlugins.onError(ex);
            }
         }
      }
   }
}
