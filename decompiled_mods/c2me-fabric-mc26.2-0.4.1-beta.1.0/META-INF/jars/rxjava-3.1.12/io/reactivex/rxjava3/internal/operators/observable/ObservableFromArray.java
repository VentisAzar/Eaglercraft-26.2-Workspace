package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.internal.observers.BasicQueueDisposable;
import java.util.Objects;

public final class ObservableFromArray<T> extends Observable<T> {
   final T[] array;

   public ObservableFromArray(T[] array) {
      this.array = array;
   }

   @Override
   public void subscribeActual(Observer<? super T> observer) {
      ObservableFromArray.FromArrayDisposable<T> d = new ObservableFromArray.FromArrayDisposable<>(observer, this.array);
      observer.onSubscribe(d);
      if (!d.fusionMode) {
         d.run();
      }
   }

   static final class FromArrayDisposable<T> extends BasicQueueDisposable<T> {
      final Observer<? super T> downstream;
      final T[] array;
      int index;
      boolean fusionMode;
      volatile boolean disposed;

      FromArrayDisposable(Observer<? super T> actual, T[] array) {
         this.downstream = actual;
         this.array = array;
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
         int i = this.index;
         T[] a = this.array;
         if (i != a.length) {
            this.index = i + 1;
            return Objects.requireNonNull(a[i], "The array element is null");
         } else {
            return null;
         }
      }

      @Override
      public boolean isEmpty() {
         return this.index == this.array.length;
      }

      @Override
      public void clear() {
         this.index = this.array.length;
      }

      @Override
      public void dispose() {
         this.disposed = true;
      }

      @Override
      public boolean isDisposed() {
         return this.disposed;
      }

      void run() {
         T[] a = this.array;
         int n = a.length;

         for (int i = 0; i < n && !this.isDisposed(); i++) {
            T value = a[i];
            if (value == null) {
               this.downstream.onError(new NullPointerException("The element at index " + i + " is null"));
               return;
            }

            this.downstream.onNext(value);
         }

         if (!this.isDisposed()) {
            this.downstream.onComplete();
         }
      }
   }
}
