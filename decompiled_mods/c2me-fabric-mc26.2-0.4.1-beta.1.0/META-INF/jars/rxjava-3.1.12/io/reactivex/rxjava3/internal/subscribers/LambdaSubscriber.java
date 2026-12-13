package io.reactivex.rxjava3.internal.subscribers;

import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.disposables.Disposable;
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

public final class LambdaSubscriber<T>
   extends AtomicReference<Subscription>
   implements FlowableSubscriber<T>,
   Subscription,
   Disposable,
   LambdaConsumerIntrospection {
   private static final long serialVersionUID = -7251123623727029452L;
   final Consumer<? super T> onNext;
   final Consumer<? super Throwable> onError;
   final Action onComplete;
   final Consumer<? super Subscription> onSubscribe;

   public LambdaSubscriber(Consumer<? super T> onNext, Consumer<? super Throwable> onError, Action onComplete, Consumer<? super Subscription> onSubscribe) {
      this.onNext = onNext;
      this.onError = onError;
      this.onComplete = onComplete;
      this.onSubscribe = onSubscribe;
   }

   @Override
   public void onSubscribe(Subscription s) {
      if (SubscriptionHelper.setOnce(this, s)) {
         try {
            this.onSubscribe.accept(this);
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            s.cancel();
            this.onError(ex);
         }
      }
   }

   public void onNext(T t) {
      if (!this.isDisposed()) {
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
   }

   @Override
   public void dispose() {
      this.cancel();
   }

   @Override
   public boolean isDisposed() {
      return this.get() == SubscriptionHelper.CANCELLED;
   }

   public void request(long n) {
      this.get().request(n);
   }

   public void cancel() {
      SubscriptionHelper.cancel(this);
   }

   @Override
   public boolean hasCustomOnError() {
      return this.onError != Functions.ON_ERROR_MISSING;
   }
}
