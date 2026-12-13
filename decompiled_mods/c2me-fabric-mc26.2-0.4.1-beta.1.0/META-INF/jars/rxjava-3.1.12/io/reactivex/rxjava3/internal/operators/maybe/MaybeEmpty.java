package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.operators.ScalarSupplier;

public final class MaybeEmpty extends Maybe<Object> implements ScalarSupplier<Object> {
   public static final MaybeEmpty INSTANCE = new MaybeEmpty();

   @Override
   protected void subscribeActual(MaybeObserver<? super Object> observer) {
      EmptyDisposable.complete(observer);
   }

   @Override
   public Object get() {
      return null;
   }
}
