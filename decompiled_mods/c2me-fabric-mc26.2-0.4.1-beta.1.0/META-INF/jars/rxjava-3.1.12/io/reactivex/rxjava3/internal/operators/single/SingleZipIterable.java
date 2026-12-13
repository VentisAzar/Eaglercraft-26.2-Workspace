package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

public final class SingleZipIterable<T, R> extends Single<R> {
   final Iterable<? extends SingleSource<? extends T>> sources;
   final Function<? super Object[], ? extends R> zipper;

   public SingleZipIterable(Iterable<? extends SingleSource<? extends T>> sources, Function<? super Object[], ? extends R> zipper) {
      this.sources = sources;
      this.zipper = zipper;
   }

   @Override
   protected void subscribeActual(SingleObserver<? super R> observer) {
      SingleSource<? extends T>[] a = new SingleSource[8];
      int n = 0;

      try {
         for (SingleSource<? extends T> source : this.sources) {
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
         EmptyDisposable.error(new NoSuchElementException(), observer);
      } else if (n == 1) {
         a[0].subscribe(new SingleMap.MapSingleObserver<>(observer, new SingleZipIterable.SingletonArrayFunc()));
      } else {
         SingleZipArray.ZipCoordinator<T, R> parent = new SingleZipArray.ZipCoordinator<>(observer, n, this.zipper);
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
         return Objects.requireNonNull((R)SingleZipIterable.this.zipper.apply(new Object[]{t}), "The zipper returned a null value");
      }
   }
}
