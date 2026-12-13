package io.reactivex.rxjava3.internal.jdk8;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.internal.subscriptions.DeferredScalarSubscription;
import io.reactivex.rxjava3.internal.subscriptions.EmptySubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collector;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableCollectWithCollector<T, A, R> extends Flowable<R> {
   final Flowable<T> source;
   final Collector<? super T, A, R> collector;

   public FlowableCollectWithCollector(Flowable<T> source, Collector<? super T, A, R> collector) {
      this.source = source;
      this.collector = collector;
   }

   @Override
   protected void subscribeActual(@NonNull Subscriber<? super R> s) {
      A container;
      BiConsumer<A, ? super T> accumulator;
      Function<A, R> finisher;
      try {
         container = this.collector.supplier().get();
         accumulator = this.collector.accumulator();
         finisher = this.collector.finisher();
      } catch (Throwable ex) {
         Exceptions.throwIfFatal(ex);
         EmptySubscription.error(ex, s);
         return;
      }

      this.source.subscribe(new FlowableCollectWithCollector.CollectorSubscriber<>(s, container, accumulator, finisher));
   }

   static final class CollectorSubscriber<T, A, R> extends DeferredScalarSubscription<R> implements FlowableSubscriber<T> {
      private static final long serialVersionUID = -229544830565448758L;
      final BiConsumer<A, T> accumulator;
      final Function<A, R> finisher;
      Subscription upstream;
      boolean done;
      A container;

      CollectorSubscriber(Subscriber<? super R> downstream, A container, BiConsumer<A, T> accumulator, Function<A, R> finisher) {
         super(downstream);
         this.container = container;
         this.accumulator = accumulator;
         this.finisher = finisher;
      }

      @Override
      public void onSubscribe(@NonNull Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
            s.request(Long.MAX_VALUE);
         }
      }

      public void onNext(T t) {
         if (!this.done) {
            try {
               this.accumulator.accept(this.container, t);
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               this.upstream.cancel();
               this.onError(ex);
            }
         }
      }

      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.done = true;
            this.upstream = SubscriptionHelper.CANCELLED;
            this.container = null;
            this.downstream.onError(t);
         }
      }

      public void onComplete() {
         if (!this.done) {
            this.done = true;
            this.upstream = SubscriptionHelper.CANCELLED;
            A container = this.container;
            this.container = null;

            R result;
            try {
               result = Objects.requireNonNull(this.finisher.apply(container), "The finisher returned a null value");
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               this.downstream.onError(ex);
               return;
            }

            this.complete(result);
         }
      }

      @Override
      public void cancel() {
         super.cancel();
         this.upstream.cancel();
      }
   }
}
