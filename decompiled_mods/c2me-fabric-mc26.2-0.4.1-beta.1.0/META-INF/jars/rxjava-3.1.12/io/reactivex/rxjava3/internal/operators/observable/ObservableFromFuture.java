package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.internal.observers.DeferredScalarDisposable;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public final class ObservableFromFuture<T> extends Observable<T> {
   final Future<? extends T> future;
   final long timeout;
   final TimeUnit unit;

   public ObservableFromFuture(Future<? extends T> future, long timeout, TimeUnit unit) {
      this.future = future;
      this.timeout = timeout;
      this.unit = unit;
   }

   @Override
   public void subscribeActual(Observer<? super T> observer) {
      DeferredScalarDisposable<T> d = new DeferredScalarDisposable<>(observer);
      observer.onSubscribe(d);
      if (!d.isDisposed()) {
         T v;
         try {
            v = ExceptionHelper.nullCheck(
               (T)(this.unit != null ? this.future.get(this.timeout, this.unit) : this.future.get()), "Future returned a null value."
            );
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            if (!d.isDisposed()) {
               observer.onError(ex);
            }

            return;
         }

         d.complete(v);
      }
   }
}
