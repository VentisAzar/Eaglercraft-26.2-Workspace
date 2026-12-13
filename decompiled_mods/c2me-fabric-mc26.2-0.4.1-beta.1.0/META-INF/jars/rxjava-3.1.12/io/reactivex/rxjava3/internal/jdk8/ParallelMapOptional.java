package io.reactivex.rxjava3.internal.jdk8;

import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.operators.ConditionalSubscriber;
import io.reactivex.rxjava3.parallel.ParallelFlowable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import java.util.Optional;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class ParallelMapOptional<T, R> extends ParallelFlowable<R> {
   final ParallelFlowable<T> source;
   final Function<? super T, Optional<? extends R>> mapper;

   public ParallelMapOptional(ParallelFlowable<T> source, Function<? super T, Optional<? extends R>> mapper) {
      this.source = source;
      this.mapper = mapper;
   }

   @Override
   public void subscribe(Subscriber<? super R>[] subscribers) {
      if (this.validate(subscribers)) {
         int n = subscribers.length;
         Subscriber<? super T>[] parents = new Subscriber[n];

         for (int i = 0; i < n; i++) {
            Subscriber<? super R> a = subscribers[i];
            if (a instanceof ConditionalSubscriber) {
               parents[i] = new ParallelMapOptional.ParallelMapConditionalSubscriber<>((ConditionalSubscriber<? super R>)a, this.mapper);
            } else {
               parents[i] = new ParallelMapOptional.ParallelMapSubscriber<>(a, this.mapper);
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
      final Function<? super T, Optional<? extends R>> mapper;
      Subscription upstream;
      boolean done;

      ParallelMapConditionalSubscriber(ConditionalSubscriber<? super R> actual, Function<? super T, Optional<? extends R>> mapper) {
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
         if (!this.tryOnNext(t)) {
            this.upstream.request(1L);
         }
      }

      @Override
      public boolean tryOnNext(T t) {
         if (this.done) {
            return false;
         }

         Optional<? extends R> v;
         try {
            v = Objects.requireNonNull(this.mapper.apply(t), "The mapper returned a null value");
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.cancel();
            this.onError(ex);
            return false;
         }

         return v.isPresent() && this.downstream.tryOnNext((R)v.get());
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

   static final class ParallelMapSubscriber<T, R> implements ConditionalSubscriber<T>, Subscription {
      final Subscriber<? super R> downstream;
      final Function<? super T, Optional<? extends R>> mapper;
      Subscription upstream;
      boolean done;

      ParallelMapSubscriber(Subscriber<? super R> actual, Function<? super T, Optional<? extends R>> mapper) {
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
         if (!this.tryOnNext(t)) {
            this.upstream.request(1L);
         }
      }

      @Override
      public boolean tryOnNext(T t) {
         if (this.done) {
            return true;
         }

         Optional<? extends R> v;
         try {
            v = Objects.requireNonNull(this.mapper.apply(t), "The mapper returned a null Optional");
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.cancel();
            this.onError(ex);
            return true;
         }

         if (v.isPresent()) {
            this.downstream.onNext(v.get());
            return true;
         } else {
            return false;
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
