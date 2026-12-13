package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.subscriptions.DeferredScalarSubscription;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import java.util.concurrent.Callable;
import org.reactivestreams.Subscriber;

public final class FlowableFromCallable<T> extends Flowable<T> implements Supplier<T> {
   final Callable<? extends T> callable;

   public FlowableFromCallable(Callable<? extends T> callable) {
      this.callable = callable;
   }

   @Override
   public void subscribeActual(Subscriber<? super T> s) {
      DeferredScalarSubscription<T> deferred = new DeferredScalarSubscription<>(s);
      s.onSubscribe(deferred);

      T t;
      try {
         t = Objects.requireNonNull((T)this.callable.call(), "The callable returned a null value");
      } catch (Throwable ex) {
         Exceptions.throwIfFatal(ex);
         if (deferred.isCancelled()) {
            RxJavaPlugins.onError(ex);
         } else {
            s.onError(ex);
         }

         return;
      }

      deferred.complete(t);
   }

   @Override
   public T get() throws Throwable {
      return Objects.requireNonNull((T)this.callable.call(), "The callable returned a null value");
   }
}
