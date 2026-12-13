package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import java.util.Objects;

public final class MaybeDefer<T> extends Maybe<T> {
   final Supplier<? extends MaybeSource<? extends T>> maybeSupplier;

   public MaybeDefer(Supplier<? extends MaybeSource<? extends T>> maybeSupplier) {
      this.maybeSupplier = maybeSupplier;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      MaybeSource<? extends T> source;
      try {
         source = Objects.requireNonNull((MaybeSource<? extends T>)this.maybeSupplier.get(), "The maybeSupplier returned a null MaybeSource");
      } catch (Throwable ex) {
         Exceptions.throwIfFatal(ex);
         EmptyDisposable.error(ex, observer);
         return;
      }

      source.subscribe(observer);
   }
}
