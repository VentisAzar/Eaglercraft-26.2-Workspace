package io.reactivex.rxjava3.subjects;

import io.reactivex.rxjava3.annotations.CheckReturnValue;
import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public final class SingleSubject<T> extends Single<T> implements SingleObserver<T> {
   final AtomicReference<SingleSubject.SingleDisposable<T>[]> observers;
   static final SingleSubject.SingleDisposable[] EMPTY = new SingleSubject.SingleDisposable[0];
   static final SingleSubject.SingleDisposable[] TERMINATED = new SingleSubject.SingleDisposable[0];
   final AtomicBoolean once = new AtomicBoolean();
   T value;
   Throwable error;

   @CheckReturnValue
   @NonNull
   public static <T> SingleSubject<T> create() {
      return new SingleSubject<>();
   }

   SingleSubject() {
      this.observers = new AtomicReference<>(EMPTY);
   }

   @Override
   public void onSubscribe(@NonNull Disposable d) {
      if (this.observers.get() == TERMINATED) {
         d.dispose();
      }
   }

   @Override
   public void onSuccess(@NonNull T value) {
      ExceptionHelper.nullCheck(value, "onSuccess called with a null value.");
      if (this.once.compareAndSet(false, true)) {
         this.value = value;

         for (SingleSubject.SingleDisposable<T> md : this.observers.getAndSet(TERMINATED)) {
            md.downstream.onSuccess(value);
         }
      }
   }

   @Override
   public void onError(@NonNull Throwable e) {
      ExceptionHelper.nullCheck(e, "onError called with a null Throwable.");
      if (this.once.compareAndSet(false, true)) {
         this.error = e;

         for (SingleSubject.SingleDisposable<T> md : this.observers.getAndSet(TERMINATED)) {
            md.downstream.onError(e);
         }
      } else {
         RxJavaPlugins.onError(e);
      }
   }

   @Override
   protected void subscribeActual(@NonNull SingleObserver<? super T> observer) {
      SingleSubject.SingleDisposable<T> md = new SingleSubject.SingleDisposable<>(observer, this);
      observer.onSubscribe(md);
      if (this.add(md)) {
         if (md.isDisposed()) {
            this.remove(md);
         }
      } else {
         Throwable ex = this.error;
         if (ex != null) {
            observer.onError(ex);
         } else {
            observer.onSuccess(this.value);
         }
      }
   }

   boolean add(@NonNull SingleSubject.SingleDisposable<T> inner) {
      SingleSubject.SingleDisposable<T>[] a;
      SingleSubject.SingleDisposable<T>[] b;
      do {
         a = this.observers.get();
         if (a == TERMINATED) {
            return false;
         }

         int n = a.length;
         b = new SingleSubject.SingleDisposable[n + 1];
         System.arraycopy(a, 0, b, 0, n);
         b[n] = inner;
      } while (!this.observers.compareAndSet(a, b));

      return true;
   }

   void remove(@NonNull SingleSubject.SingleDisposable<T> inner) {
      SingleSubject.SingleDisposable<T>[] a;
      SingleSubject.SingleDisposable<T>[] b;
      do {
         a = this.observers.get();
         int n = a.length;
         if (n == 0) {
            return;
         }

         int j = -1;

         for (int i = 0; i < n; i++) {
            if (a[i] == inner) {
               j = i;
               break;
            }
         }

         if (j < 0) {
            return;
         }

         if (n == 1) {
            b = EMPTY;
         } else {
            b = new SingleSubject.SingleDisposable[n - 1];
            System.arraycopy(a, 0, b, 0, j);
            System.arraycopy(a, j + 1, b, j, n - j - 1);
         }
      } while (!this.observers.compareAndSet(a, b));
   }

   @Nullable
   public T getValue() {
      return this.observers.get() == TERMINATED ? this.value : null;
   }

   public boolean hasValue() {
      return this.observers.get() == TERMINATED && this.value != null;
   }

   @Nullable
   public Throwable getThrowable() {
      return this.observers.get() == TERMINATED ? this.error : null;
   }

   public boolean hasThrowable() {
      return this.observers.get() == TERMINATED && this.error != null;
   }

   public boolean hasObservers() {
      return ((SingleSubject.SingleDisposable[])this.observers.get()).length != 0;
   }

   int observerCount() {
      return ((SingleSubject.SingleDisposable[])this.observers.get()).length;
   }

   static final class SingleDisposable<T> extends AtomicReference<SingleSubject<T>> implements Disposable {
      private static final long serialVersionUID = -7650903191002190468L;
      final SingleObserver<? super T> downstream;

      SingleDisposable(SingleObserver<? super T> actual, SingleSubject<T> parent) {
         this.downstream = actual;
         this.lazySet(parent);
      }

      @Override
      public void dispose() {
         SingleSubject<T> parent = this.getAndSet(null);
         if (parent != null) {
            parent.remove(this);
         }
      }

      @Override
      public boolean isDisposed() {
         return this.get() == null;
      }
   }
}
