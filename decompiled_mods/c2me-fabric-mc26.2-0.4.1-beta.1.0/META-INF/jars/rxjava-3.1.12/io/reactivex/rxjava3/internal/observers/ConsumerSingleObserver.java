package io.reactivex.rxjava3.internal.observers;

import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.functions.Functions;
import io.reactivex.rxjava3.observers.LambdaConsumerIntrospection;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicReference;

public final class ConsumerSingleObserver<T> extends AtomicReference<Disposable> implements SingleObserver<T>, Disposable, LambdaConsumerIntrospection {
   private static final long serialVersionUID = -7012088219455310787L;
   final Consumer<? super T> onSuccess;
   final Consumer<? super Throwable> onError;

   public ConsumerSingleObserver(Consumer<? super T> onSuccess, Consumer<? super Throwable> onError) {
      this.onSuccess = onSuccess;
      this.onError = onError;
   }

   @Override
   public void onError(Throwable e) {
      this.lazySet(DisposableHelper.DISPOSED);

      try {
         this.onError.accept(e);
      } catch (Throwable ex) {
         Exceptions.throwIfFatal(ex);
         RxJavaPlugins.onError(new CompositeException(e, ex));
      }
   }

   @Override
   public void onSubscribe(Disposable d) {
      DisposableHelper.setOnce(this, d);
   }

   @Override
   public void onSuccess(T value) {
      this.lazySet(DisposableHelper.DISPOSED);

      try {
         this.onSuccess.accept(value);
      } catch (Throwable ex) {
         Exceptions.throwIfFatal(ex);
         RxJavaPlugins.onError(ex);
      }
   }

   @Override
   public void dispose() {
      DisposableHelper.dispose(this);
   }

   @Override
   public boolean isDisposed() {
      return this.get() == DisposableHelper.DISPOSED;
   }

   @Override
   public boolean hasCustomOnError() {
      return this.onError != Functions.ON_ERROR_MISSING;
   }
}
