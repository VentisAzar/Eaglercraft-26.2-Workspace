package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.operators.ScalarSupplier;

public final class MaybeJust<T> extends Maybe<T> implements ScalarSupplier<T> {
   final T value;

   public MaybeJust(T value) {
      this.value = value;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      observer.onSubscribe(Disposable.disposed());
      observer.onSuccess(this.value);
   }

   @Override
   public T get() {
      return this.value;
   }
}
