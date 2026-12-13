package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.observers.DeferredScalarDisposable;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.Callable;

public final class ObservableFromCallable<T> extends Observable<T> implements Supplier<T> {
   final Callable<? extends T> callable;

   public ObservableFromCallable(Callable<? extends T> callable) {
      this.callable = callable;
   }

   @Override
   public void subscribeActual(Observer<? super T> observer) {
      DeferredScalarDisposable<T> d = new DeferredScalarDisposable<>(observer);
      observer.onSubscribe(d);
      if (!d.isDisposed()) {
         T value;
         try {
            value = ExceptionHelper.nullCheck((T)this.callable.call(), "Callable returned a null value.");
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
      return ExceptionHelper.nullCheck((T)this.callable.call(), "The Callable returned a null value.");
   }
}
