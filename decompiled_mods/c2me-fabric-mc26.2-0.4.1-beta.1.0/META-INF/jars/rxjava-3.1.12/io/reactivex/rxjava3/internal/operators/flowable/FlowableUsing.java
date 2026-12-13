package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.subscriptions.EmptySubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableUsing<T, D> extends Flowable<T> {
   final Supplier<? extends D> resourceSupplier;
   final Function<? super D, ? extends Publisher<? extends T>> sourceSupplier;
   final Consumer<? super D> disposer;
   final boolean eager;

   public FlowableUsing(
      Supplier<? extends D> resourceSupplier, Function<? super D, ? extends Publisher<? extends T>> sourceSupplier, Consumer<? super D> disposer, boolean eager
   ) {
      this.resourceSupplier = resourceSupplier;
      this.sourceSupplier = sourceSupplier;
      this.disposer = disposer;
      this.eager = eager;
   }

   @Override
   public void subscribeActual(Subscriber<? super T> s) {
      D resource;
      try {
         resource = (D)this.resourceSupplier.get();
      } catch (Throwable e) {
         Exceptions.throwIfFatal(e);
         EmptySubscription.error(e, s);
         return;
      }

      Publisher<? extends T> source;
      try {
         source = Objects.requireNonNull((Publisher<? extends T>)this.sourceSupplier.apply(resource), "The sourceSupplier returned a null Publisher");
      } catch (Throwable e) {
         Exceptions.throwIfFatal(e);

         try {
            this.disposer.accept(resource);
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            EmptySubscription.error(new CompositeException(e, ex), s);
            return;
         }

         EmptySubscription.error(e, s);
         return;
      }

      FlowableUsing.UsingSubscriber<T, D> us = new FlowableUsing.UsingSubscriber<>(s, resource, this.disposer, this.eager);
      source.subscribe(us);
   }

   static final class UsingSubscriber<T, D> extends AtomicBoolean implements FlowableSubscriber<T>, Subscription {
      private static final long serialVersionUID = 5904473792286235046L;
      final Subscriber<? super T> downstream;
      final D resource;
      final Consumer<? super D> disposer;
      final boolean eager;
      Subscription upstream;

      UsingSubscriber(Subscriber<? super T> actual, D resource, Consumer<? super D> disposer, boolean eager) {
         this.downstream = actual;
         this.resource = resource;
         this.disposer = disposer;
         this.eager = eager;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
         }
      }

      public void onNext(T t) {
         this.downstream.onNext(t);
      }

      public void onError(Throwable t) {
         if (this.eager) {
            Throwable innerError = null;
            if (this.compareAndSet(false, true)) {
               try {
                  this.disposer.accept(this.resource);
               } catch (Throwable e) {
                  Exceptions.throwIfFatal(e);
                  innerError = e;
               }
            }

            if (innerError != null) {
               this.downstream.onError(new CompositeException(t, innerError));
            } else {
               this.downstream.onError(t);
            }
         } else {
            this.downstream.onError(t);
            this.disposeResource();
         }
      }

      public void onComplete() {
         if (this.eager) {
            if (this.compareAndSet(false, true)) {
               try {
                  this.disposer.accept(this.resource);
               } catch (Throwable e) {
                  Exceptions.throwIfFatal(e);
                  this.downstream.onError(e);
                  return;
               }
            }

            this.downstream.onComplete();
         } else {
            this.downstream.onComplete();
            this.disposeResource();
         }
      }

      public void request(long n) {
         this.upstream.request(n);
      }

      public void cancel() {
         if (this.eager) {
            this.disposeResource();
            this.upstream.cancel();
            this.upstream = SubscriptionHelper.CANCELLED;
         } else {
            this.upstream.cancel();
            this.upstream = SubscriptionHelper.CANCELLED;
            this.disposeResource();
         }
      }

      void disposeResource() {
         if (this.compareAndSet(false, true)) {
            try {
               this.disposer.accept(this.resource);
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               RxJavaPlugins.onError(e);
            }
         }
      }
   }
}
