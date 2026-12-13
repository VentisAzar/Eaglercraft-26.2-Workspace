package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.subscribers.SinglePostCompleteSubscriber;
import java.util.Objects;
import org.reactivestreams.Subscriber;

public final class FlowableOnErrorReturn<T> extends AbstractFlowableWithUpstream<T, T> {
   final Function<? super Throwable, ? extends T> valueSupplier;

   public FlowableOnErrorReturn(Flowable<T> source, Function<? super Throwable, ? extends T> valueSupplier) {
      super(source);
      this.valueSupplier = valueSupplier;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      this.source.subscribe(new FlowableOnErrorReturn.OnErrorReturnSubscriber<>(s, this.valueSupplier));
   }

   static final class OnErrorReturnSubscriber<T> extends SinglePostCompleteSubscriber<T, T> {
      private static final long serialVersionUID = -3740826063558713822L;
      final Function<? super Throwable, ? extends T> valueSupplier;

      OnErrorReturnSubscriber(Subscriber<? super T> actual, Function<? super Throwable, ? extends T> valueSupplier) {
         super(actual);
         this.valueSupplier = valueSupplier;
      }

      public void onNext(T t) {
         this.produced++;
         this.downstream.onNext(t);
      }

      public void onError(Throwable t) {
         T v;
         try {
            v = Objects.requireNonNull((T)this.valueSupplier.apply(t), "The valueSupplier returned a null value");
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.downstream.onError(new CompositeException(t, ex));
            return;
         }

         this.complete(v);
      }

      public void onComplete() {
         this.downstream.onComplete();
      }
   }
}
