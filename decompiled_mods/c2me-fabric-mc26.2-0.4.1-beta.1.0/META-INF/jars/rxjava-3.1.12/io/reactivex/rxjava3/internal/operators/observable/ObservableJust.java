package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.operators.ScalarSupplier;

public final class ObservableJust<T> extends Observable<T> implements ScalarSupplier<T> {
   private final T value;

   public ObservableJust(final T value) {
      this.value = value;
   }

   @Override
   protected void subscribeActual(Observer<? super T> observer) {
      ObservableScalarXMap.ScalarDisposable<T> sd = new ObservableScalarXMap.ScalarDisposable<>(observer, this.value);
      observer.onSubscribe(sd);
      sd.run();
   }

   @Override
   public T get() {
      return this.value;
   }
}
