package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;

public final class FlowableTakePublisher<T> extends Flowable<T> {
   final Publisher<T> source;
   final long limit;

   public FlowableTakePublisher(Publisher<T> source, long limit) {
      this.source = source;
      this.limit = limit;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      this.source.subscribe(new FlowableTake.TakeSubscriber(s, this.limit));
   }
}
