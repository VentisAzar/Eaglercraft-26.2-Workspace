package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.BiConsumer;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.subscriptions.DeferredScalarSubscription;
import io.reactivex.rxjava3.internal.subscriptions.EmptySubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableCollect<T, U> extends AbstractFlowableWithUpstream<T, U> {
   final Supplier<? extends U> initialSupplier;
   final BiConsumer<? super U, ? super T> collector;

   public FlowableCollect(Flowable<T> source, Supplier<? extends U> initialSupplier, BiConsumer<? super U, ? super T> collector) {
      super(source);
      this.initialSupplier = initialSupplier;
      this.collector = collector;
   }

   @Override
   protected void subscribeActual(Subscriber<? super U> s) {
      U u;
      try {
         u = Objects.requireNonNull((U)this.initialSupplier.get(), "The initial value supplied is null");
      } catch (Throwable e) {
         Exceptions.throwIfFatal(e);
         EmptySubscription.error(e, s);
         return;
      }

      this.source.subscribe(new FlowableCollect.CollectSubscriber<>(s, u, this.collector));
   }

   static final class CollectSubscriber<T, U> extends DeferredScalarSubscription<U> implements FlowableSubscriber<T> {
      private static final long serialVersionUID = -3589550218733891694L;
      final BiConsumer<? super U, ? super T> collector;
      final U u;
      Subscription upstream;
      boolean done;

      CollectSubscriber(Subscriber<? super U> actual, U u, BiConsumer<? super U, ? super T> collector) {
         super(actual);
         this.collector = collector;
         this.u = u;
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
         if (!this.done) {
            try {
               this.collector.accept(this.u, t);
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.upstream.cancel();
               this.onError(e);
            }
         }
      }

      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.done = true;
            this.downstream.onError(t);
         }
      }

      public void onComplete() {
         if (!this.done) {
            this.done = true;
            this.complete(this.u);
         }
      }

      @Override
      public void cancel() {
         super.cancel();
         this.upstream.cancel();
      }
   }
}
