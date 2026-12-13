package io.reactivex.rxjava3.internal.operators.mixed;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.util.ErrorMode;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;

public final class FlowableConcatMapSinglePublisher<T, R> extends Flowable<R> {
   final Publisher<T> source;
   final Function<? super T, ? extends SingleSource<? extends R>> mapper;
   final ErrorMode errorMode;
   final int prefetch;

   public FlowableConcatMapSinglePublisher(
      Publisher<T> source, Function<? super T, ? extends SingleSource<? extends R>> mapper, ErrorMode errorMode, int prefetch
   ) {
      this.source = source;
      this.mapper = mapper;
      this.errorMode = errorMode;
      this.prefetch = prefetch;
   }

   @Override
   protected void subscribeActual(Subscriber<? super R> s) {
      this.source.subscribe(new FlowableConcatMapSingle.ConcatMapSingleSubscriber<>(s, this.mapper, this.prefetch, this.errorMode));
   }
}
