package io.reactivex.rxjava3.internal.subscribers;

import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.disposables.DisposableContainer;
import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Action;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.internal.functions.Functions;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.observers.LambdaConsumerIntrospection;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Subscription;

public final class DisposableAutoReleaseSubscriber<T>
   extends AtomicReference<Subscription>
   implements FlowableSubscriber<T>,
   Disposable,
   LambdaConsumerIntrospection {
   private static final long serialVersionUID = 8924480688481408726L;
   final AtomicReference<DisposableContainer> composite;
   final Consumer<? super T> onNext;
   final Consumer<? super Throwable> onError;
   final Action onComplete;

   public DisposableAutoReleaseSubscriber(DisposableContainer composite, Consumer<? super T> onNext, Consumer<? super Throwable> onError, Action onComplete) {
      this.onNext = onNext;
      this.onError = onError;
      this.onComplete = onComplete;
      this.composite = new AtomicReference<>(composite);
   }

   public void onNext(T t) {
      if (this.get() != SubscriptionHelper.CANCELLED) {
         try {
            this.onNext.accept(t);
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            this.get().cancel();
            this.onError(e);
         }
      }
   }

   public void onError(Throwable t) {
      if (this.get() != SubscriptionHelper.CANCELLED) {
         this.lazySet(SubscriptionHelper.CANCELLED);

         try {
            this.onError.accept(t);
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            RxJavaPlugins.onError(new CompositeException(t, e));
         }
      } else {
         RxJavaPlugins.onError(t);
      }

      this.removeSelf();
   }

   public void onComplete() {
      if (this.get() != SubscriptionHelper.CANCELLED) {
         this.lazySet(SubscriptionHelper.CANCELLED);

         try {
            this.onComplete.run();
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            RxJavaPlugins.onError(e);
         }
      }

      this.removeSelf();
   }

   @Override
   public void dispose() {
      SubscriptionHelper.cancel(this);
      this.removeSelf();
   }

   void removeSelf() {
      DisposableContainer c = this.composite.getAndSet(null);
      if (c != null) {
         c.delete(this);
      }
   }

   @Override
   public boolean isDisposed() {
      return SubscriptionHelper.CANCELLED == this.get();
   }

   @Override
   public void onSubscribe(Subscription s) {
      if (SubscriptionHelper.setOnce(this, s)) {
         s.request(Long.MAX_VALUE);
      }
   }

   @Override
   public boolean hasCustomOnError() {
      return this.onError != Functions.ON_ERROR_MISSING;
   }
}
