package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.processors.FlowableProcessor;
import java.util.concurrent.atomic.AtomicBoolean;
import org.reactivestreams.Subscriber;

final class FlowableWindowSubscribeIntercept<T> extends Flowable<T> {
   final FlowableProcessor<T> window;
   final AtomicBoolean once;

   FlowableWindowSubscribeIntercept(FlowableProcessor<T> source) {
      this.window = source;
      this.once = new AtomicBoolean();
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      this.window.subscribe(s);
      this.once.set(true);
   }

   boolean tryAbandon() {
      return !this.once.get() && this.once.compareAndSet(false, true);
   }
}
