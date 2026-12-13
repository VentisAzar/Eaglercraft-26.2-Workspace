package io.reactivex.rxjava3.internal.operators.mixed;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.functions.Function;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;

public final class FlowableSwitchMapSinglePublisher<T, R> extends Flowable<R> {
   final Publisher<T> source;
   final Function<? super T, ? extends SingleSource<? extends R>> mapper;
   final boolean delayErrors;

   public FlowableSwitchMapSinglePublisher(Publisher<T> source, Function<? super T, ? extends SingleSource<? extends R>> mapper, boolean delayErrors) {
      this.source = source;
      this.mapper = mapper;
      this.delayErrors = delayErrors;
   }

   @Override
   protected void subscribeActual(Subscriber<? super R> s) {
      this.source.subscribe(new FlowableSwitchMapSingle.SwitchMapSingleSubscriber<>(s, this.mapper, this.delayErrors));
   }
}
