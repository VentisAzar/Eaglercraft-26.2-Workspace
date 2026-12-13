package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.BiFunction;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Iterator;
import java.util.Objects;

public final class ObservableZipIterable<T, U, V> extends Observable<V> {
   final Observable<? extends T> source;
   final Iterable<U> other;
   final BiFunction<? super T, ? super U, ? extends V> zipper;

   public ObservableZipIterable(Observable<? extends T> source, Iterable<U> other, BiFunction<? super T, ? super U, ? extends V> zipper) {
      this.source = source;
      this.other = other;
      this.zipper = zipper;
   }

   @Override
   public void subscribeActual(Observer<? super V> t) {
      Iterator<U> it;
      try {
         it = Objects.requireNonNull(this.other.iterator(), "The iterator returned by other is null");
      } catch (Throwable e) {
         Exceptions.throwIfFatal(e);
         EmptyDisposable.error(e, t);
         return;
      }

      boolean b;
      try {
         b = it.hasNext();
      } catch (Throwable e) {
         Exceptions.throwIfFatal(e);
         EmptyDisposable.error(e, t);
         return;
      }

      if (!b) {
         EmptyDisposable.complete(t);
      } else {
         this.source.subscribe(new ObservableZipIterable.ZipIterableObserver<>(t, it, this.zipper));
      }
   }

   static final class ZipIterableObserver<T, U, V> implements Observer<T>, Disposable {
      final Observer<? super V> downstream;
      final Iterator<U> iterator;
      final BiFunction<? super T, ? super U, ? extends V> zipper;
      Disposable upstream;
      boolean done;

      ZipIterableObserver(Observer<? super V> actual, Iterator<U> iterator, BiFunction<? super T, ? super U, ? extends V> zipper) {
         this.downstream = actual;
         this.iterator = iterator;
         this.zipper = zipper;
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void dispose() {
         this.upstream.dispose();
      }

      @Override
      public boolean isDisposed() {
         return this.upstream.isDisposed();
      }

      @Override
      public void onNext(T t) {
         if (!this.done) {
            U u;
            try {
               u = Objects.requireNonNull(this.iterator.next(), "The iterator returned a null value");
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.fail(e);
               return;
            }

            V v;
            try {
               v = Objects.requireNonNull((V)this.zipper.apply(t, u), "The zipper function returned a null value");
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.fail(e);
               return;
            }

            this.downstream.onNext(v);

            boolean b;
            try {
               b = this.iterator.hasNext();
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.fail(e);
               return;
            }

            if (!b) {
               this.done = true;
               this.upstream.dispose();
               this.downstream.onComplete();
            }
         }
      }

      void fail(Throwable e) {
         this.done = true;
         this.upstream.dispose();
         this.downstream.onError(e);
      }

      @Override
      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.done = true;
            this.downstream.onError(t);
         }
      }

      @Override
      public void onComplete() {
         if (!this.done) {
            this.done = true;
            this.downstream.onComplete();
         }
      }
   }
}
