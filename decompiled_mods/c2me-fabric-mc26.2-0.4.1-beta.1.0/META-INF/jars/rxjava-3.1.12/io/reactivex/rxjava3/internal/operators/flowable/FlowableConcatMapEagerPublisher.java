package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.util.ErrorMode;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;

public final class FlowableConcatMapEagerPublisher<T, R> extends Flowable<R> {
   final Publisher<T> source;
   final Function<? super T, ? extends Publisher<? extends R>> mapper;
   final int maxConcurrency;
   final int prefetch;
   final ErrorMode errorMode;

   public FlowableConcatMapEagerPublisher(
      Publisher<T> source, Function<? super T, ? extends Publisher<? extends R>> mapper, int maxConcurrency, int prefetch, ErrorMode errorMode
   ) {
      this.source = source;
      this.mapper = mapper;
      this.maxConcurrency = maxConcurrency;
      this.prefetch = prefetch;
      this.errorMode = errorMode;
   }

   @Override
   protected void subscribeActual(Subscriber<? super R> s) {
      this.source
         .subscribe(new FlowableConcatMapEager.ConcatMapEagerDelayErrorSubscriber<>(s, this.mapper, this.maxConcurrency, this.prefetch, this.errorMode));
   }
}
