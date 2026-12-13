package io.reactivex.rxjava3.internal.operators.parallel;

import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableFlattenIterable;
import io.reactivex.rxjava3.parallel.ParallelFlowable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import org.reactivestreams.Subscriber;

public final class ParallelFlatMapIterable<T, R> extends ParallelFlowable<R> {
   final ParallelFlowable<T> source;
   final Function<? super T, ? extends Iterable<? extends R>> mapper;
   final int prefetch;

   public ParallelFlatMapIterable(ParallelFlowable<T> source, Function<? super T, ? extends Iterable<? extends R>> mapper, int prefetch) {
      this.source = source;
      this.mapper = mapper;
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
            parents[i] = FlowableFlattenIterable.subscribe(subscribers[i], this.mapper, this.prefetch);
         }

         this.source.subscribe(parents);
      }
   }
}
