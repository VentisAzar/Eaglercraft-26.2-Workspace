package io.reactivex.rxjava3.internal.operators.parallel;

import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableConcatMap;
import io.reactivex.rxjava3.internal.util.ErrorMode;
import io.reactivex.rxjava3.parallel.ParallelFlowable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;

public final class ParallelConcatMap<T, R> extends ParallelFlowable<R> {
   final ParallelFlowable<T> source;
   final Function<? super T, ? extends Publisher<? extends R>> mapper;
   final int prefetch;
   final ErrorMode errorMode;

   public ParallelConcatMap(ParallelFlowable<T> source, Function<? super T, ? extends Publisher<? extends R>> mapper, int prefetch, ErrorMode errorMode) {
      this.source = source;
      this.mapper = Objects.requireNonNull(mapper, "mapper");
      this.prefetch = prefetch;
      this.errorMode = Objects.requireNonNull(errorMode, "errorMode");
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
            parents[i] = FlowableConcatMap.subscribe(subscribers[i], this.mapper, this.prefetch, this.errorMode);
         }

         this.source.subscribe(parents);
      }
   }
}
