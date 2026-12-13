package io.reactivex.rxjava3.internal.operators.parallel;

import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.BiConsumer;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.subscribers.DeferredScalarSubscriber;
import io.reactivex.rxjava3.internal.subscriptions.EmptySubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.parallel.ParallelFlowable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class ParallelCollect<T, C> extends ParallelFlowable<C> {
   final ParallelFlowable<? extends T> source;
   final Supplier<? extends C> initialCollection;
   final BiConsumer<? super C, ? super T> collector;

   public ParallelCollect(ParallelFlowable<? extends T> source, Supplier<? extends C> initialCollection, BiConsumer<? super C, ? super T> collector) {
      this.source = source;
      this.initialCollection = initialCollection;
      this.collector = collector;
   }

   @Override
   public void subscribe(Subscriber<? super C>[] subscribers) {
      subscribers = RxJavaPlugins.onSubscribe(this, subscribers);
      if (this.validate(subscribers)) {
         int n = subscribers.length;
         Subscriber<T>[] parents = new Subscriber[n];

         for (int i = 0; i < n; i++) {
            C initialValue;
            try {
               initialValue = Objects.requireNonNull((C)this.initialCollection.get(), "The initialSupplier returned a null value");
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               this.reportError(subscribers, ex);
               return;
            }

            parents[i] = new ParallelCollect.ParallelCollectSubscriber<>(subscribers[i], initialValue, this.collector);
         }

         this.source.subscribe(parents);
      }
   }

   void reportError(Subscriber<?>[] subscribers, Throwable ex) {
      for (Subscriber<?> s : subscribers) {
         EmptySubscription.error(ex, s);
      }
   }

   @Override
   public int parallelism() {
      return this.source.parallelism();
   }

   static final class ParallelCollectSubscriber<T, C> extends DeferredScalarSubscriber<T, C> {
      private static final long serialVersionUID = -4767392946044436228L;
      final BiConsumer<? super C, ? super T> collector;
      C collection;
      boolean done;

      ParallelCollectSubscriber(Subscriber<? super C> subscriber, C initialValue, BiConsumer<? super C, ? super T> collector) {
         super(subscriber);
         this.collection = initialValue;
         this.collector = collector;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
            s.request(Long.MAX_VALUE);
         }
      }

      public void onNext(T t) {
         if (!this.done) {
            try {
               this.collector.accept(this.collection, t);
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               this.cancel();
               this.onError(ex);
            }
         }
      }

      @Override
      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.done = true;
            this.collection = null;
            this.downstream.onError(t);
         }
      }

      @Override
      public void onComplete() {
         if (!this.done) {
            this.done = true;
            C c = this.collection;
            this.collection = null;
            this.complete(c);
         }
      }

      @Override
      public void cancel() {
         super.cancel();
         this.upstream.cancel();
      }
   }
}
