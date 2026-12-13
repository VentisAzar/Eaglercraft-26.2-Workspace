package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public final class MaybeFromFuture<T> extends Maybe<T> {
   final Future<? extends T> future;
   final long timeout;
   final TimeUnit unit;

   public MaybeFromFuture(Future<? extends T> future, long timeout, TimeUnit unit) {
      this.future = future;
      this.timeout = timeout;
      this.unit = unit;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      Disposable d = Disposable.empty();
      observer.onSubscribe(d);
      if (!d.isDisposed()) {
         T v;
         try {
            if (this.timeout <= 0L) {
               v = (T)this.future.get();
            } else {
               v = (T)this.future.get(this.timeout, this.unit);
            }
         } catch (Throwable var5) {
            Throwable ex = var5;
            Exceptions.throwIfFatal(var5);
            if (var5 instanceof ExecutionException) {
               ex = var5.getCause();
            }

            Exceptions.throwIfFatal(ex);
            if (!d.isDisposed()) {
               observer.onError(ex);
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
}
