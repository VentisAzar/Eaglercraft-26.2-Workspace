package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.internal.observers.BasicQueueDisposable;
import java.util.Iterator;
import java.util.Objects;

public final class ObservableFromIterable<T> extends Observable<T> {
   final Iterable<? extends T> source;

   public ObservableFromIterable(Iterable<? extends T> source) {
      this.source = source;
   }

   @Override
   public void subscribeActual(Observer<? super T> observer) {
      Iterator<? extends T> it;
      try {
         it = this.source.iterator();
      } catch (Throwable e) {
         Exceptions.throwIfFatal(e);
         EmptyDisposable.error(e, observer);
         return;
      }

      boolean hasNext;
      try {
         hasNext = it.hasNext();
      } catch (Throwable e) {
         Exceptions.throwIfFatal(e);
         EmptyDisposable.error(e, observer);
         return;
      }

      if (!hasNext) {
         EmptyDisposable.complete(observer);
      } else {
         ObservableFromIterable.FromIterableDisposable<T> d = new ObservableFromIterable.FromIterableDisposable<>(observer, it);
         observer.onSubscribe(d);
         if (!d.fusionMode) {
            d.run();
         }
      }
   }

   static final class FromIterableDisposable<T> extends BasicQueueDisposable<T> {
      final Observer<? super T> downstream;
      final Iterator<? extends T> it;
      volatile boolean disposed;
      boolean fusionMode;
      boolean done;
      boolean checkNext;

      FromIterableDisposable(Observer<? super T> actual, Iterator<? extends T> it) {
         this.downstream = actual;
         this.it = it;
      }

      void run() {
         while (!this.isDisposed()) {
            T v;
            try {
               v = Objects.requireNonNull((T)this.it.next(), "The iterator returned a null value");
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.downstream.onError(e);
               return;
            }

            this.downstream.onNext(v);
            if (this.isDisposed()) {
               return;
            }

            boolean hasNext;
            try {
               hasNext = this.it.hasNext();
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.downstream.onError(e);
               return;
            }

            if (!hasNext) {
               if (!this.isDisposed()) {
                  this.downstream.onComplete();
               }

               return;
            }
         }
      }

      @Override
      public int requestFusion(int mode) {
         if ((mode & 1) != 0) {
            this.fusionMode = true;
            return 1;
         } else {
            return 0;
         }
      }

      @Nullable
      @Override
      public T poll() {
         if (this.done) {
            return null;
         }

         if (this.checkNext) {
            if (!this.it.hasNext()) {
               this.done = true;
               return null;
            }
         } else {
            this.checkNext = true;
         }

         return Objects.requireNonNull((T)this.it.next(), "The iterator returned a null value");
      }

      @Override
      public boolean isEmpty() {
         return this.done;
      }

      @Override
      public void clear() {
         this.done = true;
      }

      @Override
      public void dispose() {
         this.disposed = true;
      }

      @Override
      public boolean isDisposed() {
         return this.disposed;
      }
   }
}
