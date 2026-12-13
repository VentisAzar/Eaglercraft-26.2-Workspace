package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import java.util.Objects;

public final class ObservableDefer<T> extends Observable<T> {
   final Supplier<? extends ObservableSource<? extends T>> supplier;

   public ObservableDefer(Supplier<? extends ObservableSource<? extends T>> supplier) {
      this.supplier = supplier;
   }

   @Override
   public void subscribeActual(Observer<? super T> observer) {
      ObservableSource<? extends T> pub;
      try {
         pub = Objects.requireNonNull((ObservableSource<? extends T>)this.supplier.get(), "The supplier returned a null ObservableSource");
      } catch (Throwable t) {
         Exceptions.throwIfFatal(t);
         EmptyDisposable.error(t, observer);
         return;
      }

      pub.subscribe(observer);
   }
}
