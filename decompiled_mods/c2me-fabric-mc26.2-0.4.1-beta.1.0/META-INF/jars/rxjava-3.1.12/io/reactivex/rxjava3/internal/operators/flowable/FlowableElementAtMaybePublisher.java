package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.MaybeObserver;
import org.reactivestreams.Publisher;

public final class FlowableElementAtMaybePublisher<T> extends Maybe<T> {
   final Publisher<T> source;
   final long index;

   public FlowableElementAtMaybePublisher(Publisher<T> source, long index) {
      this.source = source;
      this.index = index;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      this.source.subscribe(new FlowableElementAtMaybe.ElementAtSubscriber<>(observer, this.index));
   }
}
