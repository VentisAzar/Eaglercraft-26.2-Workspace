package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.BiFunction;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import java.util.Objects;

public final class ObservableReduceWithSingle<T, R> extends Single<R> {
   final ObservableSource<T> source;
   final Supplier<R> seedSupplier;
   final BiFunction<R, ? super T, R> reducer;

   public ObservableReduceWithSingle(ObservableSource<T> source, Supplier<R> seedSupplier, BiFunction<R, ? super T, R> reducer) {
      this.source = source;
      this.seedSupplier = seedSupplier;
      this.reducer = reducer;
   }

   @Override
   protected void subscribeActual(SingleObserver<? super R> observer) {
      R seed;
      try {
         seed = Objects.requireNonNull(this.seedSupplier.get(), "The seedSupplier returned a null value");
      } catch (Throwable ex) {
         Exceptions.throwIfFatal(ex);
         EmptyDisposable.error(ex, observer);
         return;
      }

      this.source.subscribe(new ObservableReduceSeedSingle.ReduceSeedObserver<>(observer, this.reducer, seed));
   }
}
