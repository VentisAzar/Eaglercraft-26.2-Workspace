package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.subscriptions.DeferredScalarSubscription;
import io.reactivex.rxjava3.internal.subscriptions.EmptySubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import java.util.Collection;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableToList<T, U extends Collection<? super T>> extends AbstractFlowableWithUpstream<T, U> {
   final Supplier<U> collectionSupplier;

   public FlowableToList(Flowable<T> source, Supplier<U> collectionSupplier) {
      super(source);
      this.collectionSupplier = collectionSupplier;
   }

   @Override
   protected void subscribeActual(Subscriber<? super U> s) {
      U coll;
      try {
         coll = ExceptionHelper.nullCheck(this.collectionSupplier.get(), "The collectionSupplier returned a null Collection.");
      } catch (Throwable e) {
         Exceptions.throwIfFatal(e);
         EmptySubscription.error(e, s);
         return;
      }

      this.source.subscribe(new FlowableToList.ToListSubscriber<>(s, coll));
   }

   static final class ToListSubscriber<T, U extends Collection<? super T>> extends DeferredScalarSubscription<U> implements FlowableSubscriber<T> {
      private static final long serialVersionUID = -8134157938864266736L;
      Subscription upstream;

      ToListSubscriber(Subscriber<? super U> actual, U collection) {
         super(actual);
         this.value = collection;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
            s.request(Long.MAX_VALUE);
         }
      }

      public void onNext(T t) {
         U v = this.value;
         if (v != null) {
            v.add(t);
         }
      }

      public void onError(Throwable t) {
         this.value = null;
         this.downstream.onError(t);
      }

      public void onComplete() {
         this.complete(this.value);
      }

      @Override
      public void cancel() {
         super.cancel();
         this.upstream.cancel();
      }
   }
}
