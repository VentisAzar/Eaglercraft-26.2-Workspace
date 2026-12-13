package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.internal.subscriptions.ScalarSubscription;
import io.reactivex.rxjava3.operators.ScalarSupplier;
import org.reactivestreams.Subscriber;

public final class FlowableJust<T> extends Flowable<T> implements ScalarSupplier<T> {
   private final T value;

   public FlowableJust(final T value) {
      this.value = value;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      s.onSubscribe(new ScalarSubscription(s, this.value));
   }

   @Override
   public T get() {
      return this.value;
   }
}
