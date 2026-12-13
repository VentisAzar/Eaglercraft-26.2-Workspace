package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;

public final class SingleJust<T> extends Single<T> {
   final T value;

   public SingleJust(T value) {
      this.value = value;
   }

   @Override
   protected void subscribeActual(SingleObserver<? super T> observer) {
      observer.onSubscribe(Disposable.disposed());
      observer.onSuccess(this.value);
   }
}
