package io.reactivex.rxjava3.internal.jdk8;

import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.parallel.ParallelFlowable;
import java.util.stream.Stream;
import org.reactivestreams.Subscriber;

public final class ParallelFlatMapStream<T, R> extends ParallelFlowable<R> {
   final ParallelFlowable<T> source;
   final Function<? super T, ? extends Stream<? extends R>> mapper;
   final int prefetch;

   public ParallelFlatMapStream(ParallelFlowable<T> source, Function<? super T, ? extends Stream<? extends R>> mapper, int prefetch) {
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
      if (this.validate(subscribers)) {
         int n = subscribers.length;
         Subscriber<T>[] parents = new Subscriber[n];

         for (int i = 0; i < n; i++) {
            parents[i] = FlowableFlatMapStream.subscribe(subscribers[i], this.mapper, this.prefetch);
         }

         this.source.subscribe(parents);
      }
   }
}
