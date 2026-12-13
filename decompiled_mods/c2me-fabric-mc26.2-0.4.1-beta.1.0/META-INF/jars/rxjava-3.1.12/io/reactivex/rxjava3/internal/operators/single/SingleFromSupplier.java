package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;

public final class SingleFromSupplier<T> extends Single<T> {
   final Supplier<? extends T> supplier;

   public SingleFromSupplier(Supplier<? extends T> supplier) {
      this.supplier = supplier;
   }

   @Override
   protected void subscribeActual(SingleObserver<? super T> observer) {
      Disposable d = Disposable.empty();
      observer.onSubscribe(d);
      if (!d.isDisposed()) {
         T value;
         try {
            value = Objects.requireNonNull((T)this.supplier.get(), "The supplier returned a null value");
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            if (!d.isDisposed()) {
               observer.onError(ex);
            } else {
               RxJavaPlugins.onError(ex);
            }

            return;
         }

         if (!d.isDisposed()) {
            observer.onSuccess(value);
         }
      }
   }
}
