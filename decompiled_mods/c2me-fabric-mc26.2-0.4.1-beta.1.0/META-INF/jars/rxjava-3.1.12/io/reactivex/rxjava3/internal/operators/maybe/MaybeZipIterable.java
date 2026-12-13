package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import java.util.Arrays;
import java.util.Objects;

public final class MaybeZipIterable<T, R> extends Maybe<R> {
   final Iterable<? extends MaybeSource<? extends T>> sources;
   final Function<? super Object[], ? extends R> zipper;

   public MaybeZipIterable(Iterable<? extends MaybeSource<? extends T>> sources, Function<? super Object[], ? extends R> zipper) {
      this.sources = sources;
      this.zipper = zipper;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super R> observer) {
      MaybeSource<? extends T>[] a = new MaybeSource[8];
      int n = 0;

      try {
         for (MaybeSource<? extends T> source : this.sources) {
            if (source == null) {
               EmptyDisposable.error(new NullPointerException("One of the sources is null"), observer);
               return;
            }

            if (n == a.length) {
               a = Arrays.copyOf(a, n + (n >> 2));
            }

            a[n++] = source;
         }
      } catch (Throwable ex) {
         Exceptions.throwIfFatal(ex);
         EmptyDisposable.error(ex, observer);
         return;
      }

      if (n == 0) {
         EmptyDisposable.complete(observer);
      } else if (n == 1) {
         a[0].subscribe(new MaybeMap.MapMaybeObserver<>(observer, new MaybeZipIterable.SingletonArrayFunc()));
      } else {
         MaybeZipArray.ZipCoordinator<T, R> parent = new MaybeZipArray.ZipCoordinator<>(observer, n, this.zipper);
         observer.onSubscribe(parent);

         for (int i = 0; i < n; i++) {
            if (parent.isDisposed()) {
               return;
            }

            a[i].subscribe(parent.observers[i]);
         }
      }
   }

   final class SingletonArrayFunc implements Function<T, R> {
      @Override
      public R apply(T t) throws Throwable {
         return Objects.requireNonNull((R)MaybeZipIterable.this.zipper.apply(new Object[]{t}), "The zipper returned a null value");
      }
   }
}
