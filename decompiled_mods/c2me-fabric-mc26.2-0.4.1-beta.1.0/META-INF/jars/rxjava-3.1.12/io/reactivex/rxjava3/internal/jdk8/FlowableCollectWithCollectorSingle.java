package io.reactivex.rxjava3.internal.jdk8;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.internal.fuseable.FuseToFlowable;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collector;
import org.reactivestreams.Subscription;

public final class FlowableCollectWithCollectorSingle<T, A, R> extends Single<R> implements FuseToFlowable<R> {
   final Flowable<T> source;
   final Collector<? super T, A, R> collector;

   public FlowableCollectWithCollectorSingle(Flowable<T> source, Collector<? super T, A, R> collector) {
      this.source = source;
      this.collector = collector;
   }

   @Override
   public Flowable<R> fuseToFlowable() {
      return new FlowableCollectWithCollector<>(this.source, this.collector);
   }

   @Override
   protected void subscribeActual(@NonNull SingleObserver<? super R> observer) {
      A container;
      BiConsumer<A, ? super T> accumulator;
      Function<A, R> finisher;
      try {
         container = this.collector.supplier().get();
         accumulator = this.collector.accumulator();
         finisher = this.collector.finisher();
      } catch (Throwable ex) {
         Exceptions.throwIfFatal(ex);
         EmptyDisposable.error(ex, observer);
         return;
      }

      this.source.subscribe(new FlowableCollectWithCollectorSingle.CollectorSingleObserver<>(observer, container, accumulator, finisher));
   }

   static final class CollectorSingleObserver<T, A, R> implements FlowableSubscriber<T>, Disposable {
      final SingleObserver<? super R> downstream;
      final BiConsumer<A, T> accumulator;
      final Function<A, R> finisher;
      Subscription upstream;
      boolean done;
      A container;

      CollectorSingleObserver(SingleObserver<? super R> downstream, A container, BiConsumer<A, T> accumulator, Function<A, R> finisher) {
         this.downstream = downstream;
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

            this.downstream.onSuccess(result);
         }
      }

      @Override
      public void dispose() {
         this.upstream.cancel();
         this.upstream = SubscriptionHelper.CANCELLED;
      }

      @Override
      public boolean isDisposed() {
         return this.upstream == SubscriptionHelper.CANCELLED;
      }
   }
}
