package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;

public final class MaybeFromSupplier<T> extends Maybe<T> implements Supplier<T> {
   final Supplier<? extends T> supplier;

   public MaybeFromSupplier(Supplier<? extends T> supplier) {
      this.supplier = supplier;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      Disposable d = Disposable.empty();
      observer.onSubscribe(d);
      if (!d.isDisposed()) {
         T v;
         try {
            v = (T)this.supplier.get();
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
            if (v == null) {
               observer.onComplete();
            } else {
               observer.onSuccess(v);
            }
         }
      }
   }

   @Override
   public T get() throws Throwable {
      return (T)this.supplier.get();
   }
}
