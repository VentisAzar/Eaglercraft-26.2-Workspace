package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.observers.DeferredScalarDisposable;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;

public final class ObservableFromSupplier<T> extends Observable<T> implements Supplier<T> {
   final Supplier<? extends T> supplier;

   public ObservableFromSupplier(Supplier<? extends T> supplier) {
      this.supplier = supplier;
   }

   @Override
   public void subscribeActual(Observer<? super T> observer) {
      DeferredScalarDisposable<T> d = new DeferredScalarDisposable<>(observer);
      observer.onSubscribe(d);
      if (!d.isDisposed()) {
         T value;
         try {
            value = ExceptionHelper.nullCheck((T)this.supplier.get(), "Supplier returned a null value.");
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            if (!d.isDisposed()) {
               observer.onError(e);
            } else {
               RxJavaPlugins.onError(e);
            }

            return;
         }

         d.complete(value);
      }
   }

   @Override
   public T get() throws Throwable {
      return ExceptionHelper.nullCheck((T)this.supplier.get(), "The supplier returned a null value.");
   }
}
