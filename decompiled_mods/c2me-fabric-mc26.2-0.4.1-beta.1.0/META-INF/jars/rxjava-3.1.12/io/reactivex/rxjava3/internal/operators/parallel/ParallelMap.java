package io.reactivex.rxjava3.internal.operators.parallel;

import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.operators.ConditionalSubscriber;
import io.reactivex.rxjava3.parallel.ParallelFlowable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class ParallelMap<T, R> extends ParallelFlowable<R> {
   final ParallelFlowable<T> source;
   final Function<? super T, ? extends R> mapper;

   public ParallelMap(ParallelFlowable<T> source, Function<? super T, ? extends R> mapper) {
      this.source = source;
      this.mapper = mapper;
   }

   @Override
   public void subscribe(Subscriber<? super R>[] subscribers) {
      subscribers = RxJavaPlugins.onSubscribe(this, subscribers);
      if (this.validate(subscribers)) {
         int n = subscribers.length;
         Subscriber<? super T>[] parents = new Subscriber[n];

         for (int i = 0; i < n; i++) {
            Subscriber<? super R> a = subscribers[i];
            if (a instanceof ConditionalSubscriber) {
               parents[i] = new ParallelMap.ParallelMapConditionalSubscriber<>((ConditionalSubscriber<? super R>)a, this.mapper);
            } else {
               parents[i] = new ParallelMap.ParallelMapSubscriber<>(a, this.mapper);
            }
         }

         this.source.subscribe(parents);
      }
   }

   @Override
   public int parallelism() {
      return this.source.parallelism();
   }

   static final class ParallelMapConditionalSubscriber<T, R> implements ConditionalSubscriber<T>, Subscription {
      final ConditionalSubscriber<? super R> downstream;
      final Function<? super T, ? extends R> mapper;
      Subscription upstream;
      boolean done;

      ParallelMapConditionalSubscriber(ConditionalSubscriber<? super R> actual, Function<? super T, ? extends R> mapper) {
         this.downstream = actual;
         this.mapper = mapper;
      }

      public void request(long n) {
         this.upstream.request(n);
      }

      public void cancel() {
         this.upstream.cancel();
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
         }
      }

      public void onNext(T t) {
         if (!this.done) {
            R v;
            try {
               v = Objects.requireNonNull((R)this.mapper.apply(t), "The mapper returned a null value");
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               this.cancel();
               this.onError(ex);
               return;
            }

            this.downstream.onNext(v);
         }
      }

      @Override
      public boolean tryOnNext(T t) {
         if (this.done) {
            return false;
         }

         R v;
         try {
            v = Objects.requireNonNull((R)this.mapper.apply(t), "The mapper returned a null value");
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.cancel();
            this.onError(ex);
            return false;
         }

         return this.downstream.tryOnNext(v);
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

   static final class ParallelMapSubscriber<T, R> implements FlowableSubscriber<T>, Subscription {
      final Subscriber<? super R> downstream;
      final Function<? super T, ? extends R> mapper;
      Subscription upstream;
      boolean done;

      ParallelMapSubscriber(Subscriber<? super R> actual, Function<? super T, ? extends R> mapper) {
         this.downstream = actual;
         this.mapper = mapper;
      }

      public void request(long n) {
         this.upstream.request(n);
      }

      public void cancel() {
         this.upstream.cancel();
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
         }
      }

      public void onNext(T t) {
         if (!this.done) {
            R v;
            try {
               v = Objects.requireNonNull((R)this.mapper.apply(t), "The mapper returned a null value");
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               this.cancel();
               this.onError(ex);
               return;
            }

            this.downstream.onNext(v);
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
   }
}
