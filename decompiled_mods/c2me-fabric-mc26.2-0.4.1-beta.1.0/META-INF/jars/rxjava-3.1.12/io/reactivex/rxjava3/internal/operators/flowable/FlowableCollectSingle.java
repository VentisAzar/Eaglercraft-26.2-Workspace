package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.BiConsumer;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.internal.fuseable.FuseToFlowable;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import org.reactivestreams.Subscription;

public final class FlowableCollectSingle<T, U> extends Single<U> implements FuseToFlowable<U> {
   final Flowable<T> source;
   final Supplier<? extends U> initialSupplier;
   final BiConsumer<? super U, ? super T> collector;

   public FlowableCollectSingle(Flowable<T> source, Supplier<? extends U> initialSupplier, BiConsumer<? super U, ? super T> collector) {
      this.source = source;
      this.initialSupplier = initialSupplier;
      this.collector = collector;
   }

   @Override
   protected void subscribeActual(SingleObserver<? super U> observer) {
      U u;
      try {
         u = Objects.requireNonNull((U)this.initialSupplier.get(), "The initialSupplier returned a null value");
      } catch (Throwable e) {
         Exceptions.throwIfFatal(e);
         EmptyDisposable.error(e, observer);
         return;
      }

      this.source.subscribe(new FlowableCollectSingle.CollectSubscriber<>(observer, u, this.collector));
   }

   @Override
   public Flowable<U> fuseToFlowable() {
      return RxJavaPlugins.onAssembly(new FlowableCollect<>(this.source, this.initialSupplier, this.collector));
   }

   static final class CollectSubscriber<T, U> implements FlowableSubscriber<T>, Disposable {
      final SingleObserver<? super U> downstream;
      final BiConsumer<? super U, ? super T> collector;
      final U u;
      Subscription upstream;
      boolean done;

      CollectSubscriber(SingleObserver<? super U> actual, U u, BiConsumer<? super U, ? super T> collector) {
         this.downstream = actual;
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
            this.upstream = SubscriptionHelper.CANCELLED;
            this.downstream.onError(t);
         }
      }

      public void onComplete() {
         if (!this.done) {
            this.done = true;
            this.upstream = SubscriptionHelper.CANCELLED;
            this.downstream.onSuccess(this.u);
         }
      }

      @Override
      public void dispose() {
         this.upstream.cancel();
         this.upstream = SubscriptionHelper.CANCELLED;
      }

      @Override
      public boolean isDisposed() {
         return this.upstream == SubscriptionHelper.CANCELLED;
      }
   }
}
