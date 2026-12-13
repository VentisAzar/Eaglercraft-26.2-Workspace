package io.reactivex.rxjava3.internal.operators.parallel;

import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableFlatMap;
import io.reactivex.rxjava3.parallel.ParallelFlowable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;

public final class ParallelFlatMap<T, R> extends ParallelFlowable<R> {
   final ParallelFlowable<T> source;
   final Function<? super T, ? extends Publisher<? extends R>> mapper;
   final boolean delayError;
   final int maxConcurrency;
   final int prefetch;

   public ParallelFlatMap(
      ParallelFlowable<T> source, Function<? super T, ? extends Publisher<? extends R>> mapper, boolean delayError, int maxConcurrency, int prefetch
   ) {
      this.source = source;
      this.mapper = mapper;
      this.delayError = delayError;
      this.maxConcurrency = maxConcurrency;
      this.prefetch = prefetch;
   }

   @Override
   public int parallelism() {
      return this.source.parallelism();
   }

   @Override
   public void subscribe(Subscriber<? super R>[] subscribers) {
      subscribers = RxJavaPlugins.onSubscribe(this, subscribers);
      if (this.validate(subscribers)) {
         int n = subscribers.length;
         Subscriber<T>[] parents = new Subscriber[n];

         for (int i = 0; i < n; i++) {
            parents[i] = FlowableFlatMap.subscribe(subscribers[i], this.mapper, this.delayError, this.maxConcurrency, this.prefetch);
         }

         this.source.subscribe(parents);
      }
   }
}
