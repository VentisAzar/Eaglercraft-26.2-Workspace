package io.reactivex.rxjava3.internal.jdk8;

import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.BiFunction;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.operators.ConditionalSubscriber;
import io.reactivex.rxjava3.parallel.ParallelFailureHandling;
import io.reactivex.rxjava3.parallel.ParallelFlowable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import java.util.Optional;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class ParallelMapTryOptional<T, R> extends ParallelFlowable<R> {
   final ParallelFlowable<T> source;
   final Function<? super T, Optional<? extends R>> mapper;
   final BiFunction<? super Long, ? super Throwable, ParallelFailureHandling> errorHandler;

   public ParallelMapTryOptional(
      ParallelFlowable<T> source,
      Function<? super T, Optional<? extends R>> mapper,
      BiFunction<? super Long, ? super Throwable, ParallelFailureHandling> errorHandler
   ) {
      this.source = source;
      this.mapper = mapper;
      this.errorHandler = errorHandler;
   }

   @Override
   public void subscribe(Subscriber<? super R>[] subscribers) {
      if (this.validate(subscribers)) {
         int n = subscribers.length;
         Subscriber<? super T>[] parents = new Subscriber[n];

         for (int i = 0; i < n; i++) {
            Subscriber<? super R> a = subscribers[i];
            if (a instanceof ConditionalSubscriber) {
               parents[i] = new ParallelMapTryOptional.ParallelMapTryConditionalSubscriber<>(
                  (ConditionalSubscriber<? super R>)a, this.mapper, this.errorHandler
               );
            } else {
               parents[i] = new ParallelMapTryOptional.ParallelMapTrySubscriber<>(a, this.mapper, this.errorHandler);
            }
         }

         this.source.subscribe(parents);
      }
   }

   @Override
   public int parallelism() {
      return this.source.parallelism();
   }

   static final class ParallelMapTryConditionalSubscriber<T, R> implements ConditionalSubscriber<T>, Subscription {
      final ConditionalSubscriber<? super R> downstream;
      final Function<? super T, Optional<? extends R>> mapper;
      final BiFunction<? super Long, ? super Throwable, ParallelFailureHandling> errorHandler;
      Subscription upstream;
      boolean done;

      ParallelMapTryConditionalSubscriber(
         ConditionalSubscriber<? super R> actual,
         Function<? super T, Optional<? extends R>> mapper,
         BiFunction<? super Long, ? super Throwable, ParallelFailureHandling> errorHandler
      ) {
         this.downstream = actual;
         this.mapper = mapper;
         this.errorHandler = errorHandler;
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
         if (!this.tryOnNext(t) && !this.done) {
            this.upstream.request(1L);
         }
      }

      @Override
      public boolean tryOnNext(T t) {
         if (this.done) {
            return false;
         }

         long retries = 0L;

         while (true) {
            try {
               Optional<? extends R> v = Objects.requireNonNull(this.mapper.apply(t), "The mapper returned a null Optional");
               return v.isPresent() && this.downstream.tryOnNext((R)v.get());
            } catch (Throwable var9) {
               Throwable ex = var9;
               Exceptions.throwIfFatal(var9);

               ParallelFailureHandling h;
               try {
                  h = Objects.requireNonNull(this.errorHandler.apply(++retries, ex), "The errorHandler returned a null ParallelFailureHandling");
               } catch (Throwable exc) {
                  Exceptions.throwIfFatal(exc);
                  this.cancel();
                  this.onError(new CompositeException(var9, exc));
                  return false;
               }

               switch (h) {
                  case RETRY:
                     break;
                  case SKIP:
                     return false;
                  case STOP:
                     this.cancel();
                     this.onComplete();
                     return false;
                  default:
                     this.cancel();
                     this.onError(var9);
                     return false;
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
   }

   static final class ParallelMapTrySubscriber<T, R> implements ConditionalSubscriber<T>, Subscription {
      final Subscriber<? super R> downstream;
      final Function<? super T, Optional<? extends R>> mapper;
      final BiFunction<? super Long, ? super Throwable, ParallelFailureHandling> errorHandler;
      Subscription upstream;
      boolean done;

      ParallelMapTrySubscriber(
         Subscriber<? super R> actual,
         Function<? super T, Optional<? extends R>> mapper,
         BiFunction<? super Long, ? super Throwable, ParallelFailureHandling> errorHandler
      ) {
         this.downstream = actual;
         this.mapper = mapper;
         this.errorHandler = errorHandler;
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
         if (!this.tryOnNext(t) && !this.done) {
            this.upstream.request(1L);
         }
      }

      @Override
      public boolean tryOnNext(T t) {
         if (this.done) {
            return false;
         }

         long retries = 0L;

         Optional<? extends R> v;
         while (true) {
            try {
               v = Objects.requireNonNull(this.mapper.apply(t), "The mapper returned a null Optional");
               break;
            } catch (Throwable var9) {
               Throwable ex = var9;
               Exceptions.throwIfFatal(var9);

               ParallelFailureHandling h;
               try {
                  h = Objects.requireNonNull(this.errorHandler.apply(++retries, ex), "The errorHandler returned a null ParallelFailureHandling");
               } catch (Throwable exc) {
                  Exceptions.throwIfFatal(exc);
                  this.cancel();
                  this.onError(new CompositeException(var9, exc));
                  return false;
               }

               switch (h) {
                  case RETRY:
                     break;
                  case SKIP:
                     return false;
                  case STOP:
                     this.cancel();
                     this.onComplete();
                     return false;
                  default:
                     this.cancel();
                     this.onError(var9);
                     return false;
               }
            }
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
