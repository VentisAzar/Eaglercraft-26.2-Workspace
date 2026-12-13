package io.reactivex.rxjava3.internal.observers;

import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.OnErrorNotImplementedException;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.observers.LambdaConsumerIntrospection;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicReference;

public final class EmptyCompletableObserver extends AtomicReference<Disposable> implements CompletableObserver, Disposable, LambdaConsumerIntrospection {
   private static final long serialVersionUID = -7545121636549663526L;

   @Override
   public void dispose() {
      DisposableHelper.dispose(this);
   }

   @Override
   public boolean isDisposed() {
      return this.get() == DisposableHelper.DISPOSED;
   }

   @Override
   public void onComplete() {
      this.lazySet(DisposableHelper.DISPOSED);
   }

   @Override
   public void onError(Throwable e) {
      this.lazySet(DisposableHelper.DISPOSED);
      RxJavaPlugins.onError(new OnErrorNotImplementedException(e));
   }

   @Override
   public void onSubscribe(Disposable d) {
      DisposableHelper.setOnce(this, d);
   }

   @Override
   public boolean hasCustomOnError() {
      return false;
   }
}
