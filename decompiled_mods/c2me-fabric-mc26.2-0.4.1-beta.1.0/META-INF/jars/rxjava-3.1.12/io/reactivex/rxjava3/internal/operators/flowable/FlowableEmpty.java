package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.internal.subscriptions.EmptySubscription;
import io.reactivex.rxjava3.operators.ScalarSupplier;
import org.reactivestreams.Subscriber;

public final class FlowableEmpty extends Flowable<Object> implements ScalarSupplier<Object> {
   public static final Flowable<Object> INSTANCE = new FlowableEmpty();

   private FlowableEmpty() {
   }

   @Override
   public void subscribeActual(Subscriber<? super Object> s) {
      EmptySubscription.complete(s);
   }

   @Override
   public Object get() {
      return null;
   }
}
