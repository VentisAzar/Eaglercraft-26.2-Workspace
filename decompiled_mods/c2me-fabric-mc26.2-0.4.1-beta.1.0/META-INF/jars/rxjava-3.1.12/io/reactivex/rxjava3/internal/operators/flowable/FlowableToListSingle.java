package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.internal.fuseable.FuseToFlowable;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.ArrayListSupplier;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Collection;
import org.reactivestreams.Subscription;

public final class FlowableToListSingle<T, U extends Collection<? super T>> extends Single<U> implements FuseToFlowable<U> {
   final Flowable<T> source;
   final Supplier<U> collectionSupplier;

   public FlowableToListSingle(Flowable<T> source) {
      this(source, ArrayListSupplier.asSupplier());
   }

   public FlowableToListSingle(Flowable<T> source, Supplier<U> collectionSupplier) {
      this.source = source;
      this.collectionSupplier = collectionSupplier;
   }

   @Override
   protected void subscribeActual(SingleObserver<? super U> observer) {
      U coll;
      try {
         coll = ExceptionHelper.nullCheck(this.collectionSupplier.get(), "The collectionSupplier returned a null Collection.");
      } catch (Throwable e) {
         Exceptions.throwIfFatal(e);
         EmptyDisposable.error(e, observer);
         return;
      }

      this.source.subscribe(new FlowableToListSingle.ToListSubscriber<>(observer, coll));
   }

   @Override
   public Flowable<U> fuseToFlowable() {
      return RxJavaPlugins.onAssembly(new FlowableToList<>(this.source, this.collectionSupplier));
   }

   static final class ToListSubscriber<T, U extends Collection<? super T>> implements FlowableSubscriber<T>, Disposable {
      final SingleObserver<? super U> downstream;
      Subscription upstream;
      U value;

      ToListSubscriber(SingleObserver<? super U> actual, U collection) {
         this.downstream = actual;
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
         this.value.add(t);
      }

      public void onError(Throwable t) {
         this.value = null;
         this.upstream = SubscriptionHelper.CANCELLED;
         this.downstream.onError(t);
      }

      public void onComplete() {
         this.upstream = SubscriptionHelper.CANCELLED;
         this.downstream.onSuccess(this.value);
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
