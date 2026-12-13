package io.reactivex.rxjava3.internal.operators.parallel;

import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Predicate;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.operators.ConditionalSubscriber;
import io.reactivex.rxjava3.parallel.ParallelFlowable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class ParallelFilter<T> extends ParallelFlowable<T> {
   final ParallelFlowable<T> source;
   final Predicate<? super T> predicate;

   public ParallelFilter(ParallelFlowable<T> source, Predicate<? super T> predicate) {
      this.source = source;
      this.predicate = predicate;
   }

   @Override
   public void subscribe(Subscriber<? super T>[] subscribers) {
      subscribers = RxJavaPlugins.onSubscribe(this, subscribers);
      if (this.validate(subscribers)) {
         int n = subscribers.length;
         Subscriber<? super T>[] parents = new Subscriber[n];

         for (int i = 0; i < n; i++) {
            Subscriber<? super T> a = subscribers[i];
            if (a instanceof ConditionalSubscriber) {
               parents[i] = new ParallelFilter.ParallelFilterConditionalSubscriber<>((ConditionalSubscriber<? super T>)a, this.predicate);
            } else {
               parents[i] = new ParallelFilter.ParallelFilterSubscriber<>(a, this.predicate);
            }
         }

         this.source.subscribe(parents);
      }
   }

   @Override
   public int parallelism() {
      return this.source.parallelism();
   }

   abstract static class BaseFilterSubscriber<T> implements ConditionalSubscriber<T>, Subscription {
      final Predicate<? super T> predicate;
      Subscription upstream;
      boolean done;

      BaseFilterSubscriber(Predicate<? super T> predicate) {
         this.predicate = predicate;
      }

      public final void request(long n) {
         this.upstream.request(n);
      }

      public final void cancel() {
         this.upstream.cancel();
      }

      public final void onNext(T t) {
         if (!this.tryOnNext(t) && !this.done) {
            this.upstream.request(1L);
         }
      }
   }

   static final class ParallelFilterConditionalSubscriber<T> extends ParallelFilter.BaseFilterSubscriber<T> {
      final ConditionalSubscriber<? super T> downstream;

      ParallelFilterConditionalSubscriber(ConditionalSubscriber<? super T> actual, Predicate<? super T> predicate) {
         super(predicate);
         this.downstream = actual;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public boolean tryOnNext(T t) {
         if (!this.done) {
            boolean b;
            try {
               b = this.predicate.test(t);
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               this.cancel();
               this.onError(ex);
               return false;
            }

            if (b) {
               return this.downstream.tryOnNext(t);
            }
         }

         return false;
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
   }

   static final class ParallelFilterSubscriber<T> extends ParallelFilter.BaseFilterSubscriber<T> {
      final Subscriber<? super T> downstream;

      ParallelFilterSubscriber(Subscriber<? super T> actual, Predicate<? super T> predicate) {
         super(predicate);
         this.downstream = actual;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public boolean tryOnNext(T t) {
         if (!this.done) {
            boolean b;
            try {
               b = this.predicate.test(t);
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               this.cancel();
               this.onError(ex);
               return false;
            }

            if (b) {
               this.downstream.onNext(t);
               return true;
            }
         }

         return false;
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
   }
}
