package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.subscriptions.EmptySubscription;
import java.util.Objects;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;

public final class FlowableDefer<T> extends Flowable<T> {
   final Supplier<? extends Publisher<? extends T>> supplier;

   public FlowableDefer(Supplier<? extends Publisher<? extends T>> supplier) {
      this.supplier = supplier;
   }

   @Override
   public void subscribeActual(Subscriber<? super T> s) {
      Publisher<? extends T> pub;
      try {
         pub = Objects.requireNonNull((Publisher<? extends T>)this.supplier.get(), "The publisher supplied is null");
      } catch (Throwable t) {
         Exceptions.throwIfFatal(t);
         EmptySubscription.error(t, s);
         return;
      }

      pub.subscribe(s);
   }
}
