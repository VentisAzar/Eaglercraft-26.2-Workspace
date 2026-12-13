package io.reactivex.rxjava3.internal.operators.completable;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import java.util.Objects;

public final class CompletableErrorSupplier extends Completable {
   final Supplier<? extends Throwable> errorSupplier;

   public CompletableErrorSupplier(Supplier<? extends Throwable> errorSupplier) {
      this.errorSupplier = errorSupplier;
   }

   @Override
   protected void subscribeActual(CompletableObserver observer) {
      Throwable error;
      try {
         error = Objects.requireNonNull(this.errorSupplier.get(), "The error returned is null");
      } catch (Throwable e) {
         Exceptions.throwIfFatal(e);
         error = e;
      }

      EmptyDisposable.error(error, observer);
   }
}
