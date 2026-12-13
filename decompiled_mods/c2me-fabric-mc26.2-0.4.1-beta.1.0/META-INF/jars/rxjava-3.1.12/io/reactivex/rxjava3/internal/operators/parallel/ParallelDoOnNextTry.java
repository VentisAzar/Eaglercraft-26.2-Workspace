package io.reactivex.rxjava3.internal.operators.parallel;

import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.BiFunction;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.operators.ConditionalSubscriber;
import io.reactivex.rxjava3.parallel.ParallelFailureHandling;
import io.reactivex.rxjava3.parallel.ParallelFlowable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class ParallelDoOnNextTry<T> extends ParallelFlowable<T> {
   final ParallelFlowable<T> source;
   final Consumer<? super T> onNext;
   final BiFunction<? super Long, ? super Throwable, ParallelFailureHandling> errorHandler;

   public ParallelDoOnNextTry(
      ParallelFlowable<T> source, Consumer<? super T> onNext, BiFunction<? super Long, ? super Throwable, ParallelFailureHandling> errorHandler
   ) {
      this.source = source;
      this.onNext = onNext;
      this.errorHandler = errorHandler;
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
               parents[i] = new ParallelDoOnNextTry.ParallelDoOnNextConditionalSubscriber<>((ConditionalSubscriber<? super T>)a, this.onNext, this.errorHandler);
            } else {
               parents[i] = new ParallelDoOnNextTry.ParallelDoOnNextSubscriber<>(a, this.onNext, this.errorHandler);
            }
         }

         this.source.subscribe(parents);
      }
   }

   @Override
   public int parallelism() {
      return this.source.parallelism();
   }

   static final class ParallelDoOnNextConditionalSubscriber<T> implements ConditionalSubscriber<T>, Subscription {
      final ConditionalSubscriber<? super T> downstream;
      final Consumer<? super T> onNext;
      final BiFunction<? super Long, ? super Throwable, ParallelFailureHandling> errorHandler;
      Subscription upstream;
      boolean done;

      ParallelDoOnNextConditionalSubscriber(
         ConditionalSubscriber<? super T> actual, Consumer<? super T> onNext, BiFunction<? super Long, ? super Throwable, ParallelFailureHandling> errorHandler
      ) {
         this.downstream = actual;
         this.onNext = onNext;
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
               this.onNext.accept(t);
               return this.downstream.tryOnNext(t);
            } catch (Throwable var8) {
               Throwable ex = var8;
               Exceptions.throwIfFatal(var8);

               ParallelFailureHandling h;
               try {
                  h = Objects.requireNonNull(this.errorHandler.apply(++retries, ex), "The errorHandler returned a null ParallelFailureHandling");
               } catch (Throwable exc) {
                  Exceptions.throwIfFatal(exc);
                  this.cancel();
                  this.onError(new CompositeException(var8, exc));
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
                     this.onError(var8);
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

   static final class ParallelDoOnNextSubscriber<T> implements ConditionalSubscriber<T>, Subscription {
      final Subscriber<? super T> downstream;
      final Consumer<? super T> onNext;
      final BiFunction<? super Long, ? super Throwable, ParallelFailureHandling> errorHandler;
      Subscription upstream;
      boolean done;

      ParallelDoOnNextSubscriber(
         Subscriber<? super T> actual, Consumer<? super T> onNext, BiFunction<? super Long, ? super Throwable, ParallelFailureHandling> errorHandler
      ) {
         this.downstream = actual;
         this.onNext = onNext;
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
         if (!this.tryOnNext(t)) {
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
               this.onNext.accept(t);
               break;
            } catch (Throwable var8) {
               Throwable ex = var8;
               Exceptions.throwIfFatal(var8);

               ParallelFailureHandling h;
               try {
                  h = Objects.requireNonNull(this.errorHandler.apply(++retries, ex), "The errorHandler returned a null ParallelFailureHandling");
               } catch (Throwable exc) {
                  Exceptions.throwIfFatal(exc);
                  this.cancel();
                  this.onError(new CompositeException(var8, exc));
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
                     this.onError(var8);
                     return false;
               }
            }
         }

         this.downstream.onNext(t);
         return true;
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
