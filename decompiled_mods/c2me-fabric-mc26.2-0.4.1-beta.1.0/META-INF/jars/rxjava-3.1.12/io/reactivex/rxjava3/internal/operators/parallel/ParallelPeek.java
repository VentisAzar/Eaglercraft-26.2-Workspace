package io.reactivex.rxjava3.internal.operators.parallel;

import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Action;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.functions.LongConsumer;
import io.reactivex.rxjava3.internal.subscriptions.EmptySubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.parallel.ParallelFlowable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class ParallelPeek<T> extends ParallelFlowable<T> {
   final ParallelFlowable<T> source;
   final Consumer<? super T> onNext;
   final Consumer<? super T> onAfterNext;
   final Consumer<? super Throwable> onError;
   final Action onComplete;
   final Action onAfterTerminated;
   final Consumer<? super Subscription> onSubscribe;
   final LongConsumer onRequest;
   final Action onCancel;

   public ParallelPeek(
      ParallelFlowable<T> source,
      Consumer<? super T> onNext,
      Consumer<? super T> onAfterNext,
      Consumer<? super Throwable> onError,
      Action onComplete,
      Action onAfterTerminated,
      Consumer<? super Subscription> onSubscribe,
      LongConsumer onRequest,
      Action onCancel
   ) {
      this.source = source;
      this.onNext = Objects.requireNonNull(onNext, "onNext is null");
      this.onAfterNext = Objects.requireNonNull(onAfterNext, "onAfterNext is null");
      this.onError = Objects.requireNonNull(onError, "onError is null");
      this.onComplete = Objects.requireNonNull(onComplete, "onComplete is null");
      this.onAfterTerminated = Objects.requireNonNull(onAfterTerminated, "onAfterTerminated is null");
      this.onSubscribe = Objects.requireNonNull(onSubscribe, "onSubscribe is null");
      this.onRequest = Objects.requireNonNull(onRequest, "onRequest is null");
      this.onCancel = Objects.requireNonNull(onCancel, "onCancel is null");
   }

   @Override
   public void subscribe(Subscriber<? super T>[] subscribers) {
      subscribers = RxJavaPlugins.onSubscribe(this, subscribers);
      if (this.validate(subscribers)) {
         int n = subscribers.length;
         Subscriber<? super T>[] parents = new Subscriber[n];

         for (int i = 0; i < n; i++) {
            parents[i] = new ParallelPeek.ParallelPeekSubscriber<>(subscribers[i], this);
         }

         this.source.subscribe(parents);
      }
   }

   @Override
   public int parallelism() {
      return this.source.parallelism();
   }

   static final class ParallelPeekSubscriber<T> implements FlowableSubscriber<T>, Subscription {
      final Subscriber<? super T> downstream;
      final ParallelPeek<T> parent;
      Subscription upstream;
      boolean done;

      ParallelPeekSubscriber(Subscriber<? super T> actual, ParallelPeek<T> parent) {
         this.downstream = actual;
         this.parent = parent;
      }

      public void request(long n) {
         try {
            this.parent.onRequest.accept(n);
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            RxJavaPlugins.onError(ex);
         }

         this.upstream.request(n);
      }

      public void cancel() {
         try {
            this.parent.onCancel.run();
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            RxJavaPlugins.onError(ex);
         }

         this.upstream.cancel();
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;

            try {
               this.parent.onSubscribe.accept(s);
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               s.cancel();
               this.downstream.onSubscribe(EmptySubscription.INSTANCE);
               this.onError(ex);
               return;
            }

            this.downstream.onSubscribe(this);
         }
      }

      public void onNext(T t) {
         if (!this.done) {
            try {
               this.parent.onNext.accept(t);
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               this.onError(ex);
               return;
            }

            this.downstream.onNext(t);

            try {
               this.parent.onAfterNext.accept(t);
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               this.onError(ex);
            }
         }
      }

      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.done = true;

            try {
               this.parent.onError.accept(t);
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               t = new CompositeException(t, ex);
            }

            this.downstream.onError(t);

            try {
               this.parent.onAfterTerminated.run();
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               RxJavaPlugins.onError(ex);
            }
         }
      }

      public void onComplete() {
         if (!this.done) {
            this.done = true;

            try {
               this.parent.onComplete.run();
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               this.downstream.onError(ex);
               return;
            }

            this.downstream.onComplete();

            try {
               this.parent.onAfterTerminated.run();
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               RxJavaPlugins.onError(ex);
            }
         }
      }
   }
}
