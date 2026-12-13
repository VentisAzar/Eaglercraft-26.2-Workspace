package io.reactivex.rxjava3.subjects;

import io.reactivex.rxjava3.annotations.CheckReturnValue;
import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public final class MaybeSubject<T> extends Maybe<T> implements MaybeObserver<T> {
   final AtomicReference<MaybeSubject.MaybeDisposable<T>[]> observers;
   static final MaybeSubject.MaybeDisposable[] EMPTY = new MaybeSubject.MaybeDisposable[0];
   static final MaybeSubject.MaybeDisposable[] TERMINATED = new MaybeSubject.MaybeDisposable[0];
   final AtomicBoolean once = new AtomicBoolean();
   T value;
   Throwable error;

   @CheckReturnValue
   @NonNull
   public static <T> MaybeSubject<T> create() {
      return new MaybeSubject<>();
   }

   MaybeSubject() {
      this.observers = new AtomicReference<>(EMPTY);
   }

   @Override
   public void onSubscribe(Disposable d) {
      if (this.observers.get() == TERMINATED) {
         d.dispose();
      }
   }

   @Override
   public void onSuccess(T value) {
      ExceptionHelper.nullCheck(value, "onSuccess called with a null value.");
      if (this.once.compareAndSet(false, true)) {
         this.value = value;

         for (MaybeSubject.MaybeDisposable<T> md : this.observers.getAndSet(TERMINATED)) {
            md.downstream.onSuccess(value);
         }
      }
   }

   @Override
   public void onError(Throwable e) {
      ExceptionHelper.nullCheck(e, "onError called with a null Throwable.");
      if (this.once.compareAndSet(false, true)) {
         this.error = e;

         for (MaybeSubject.MaybeDisposable<T> md : this.observers.getAndSet(TERMINATED)) {
            md.downstream.onError(e);
         }
      } else {
         RxJavaPlugins.onError(e);
      }
   }

   @Override
   public void onComplete() {
      if (this.once.compareAndSet(false, true)) {
         for (MaybeSubject.MaybeDisposable<T> md : this.observers.getAndSet(TERMINATED)) {
            md.downstream.onComplete();
         }
      }
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      MaybeSubject.MaybeDisposable<T> md = new MaybeSubject.MaybeDisposable<>(observer, this);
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
            T v = this.value;
            if (v == null) {
               observer.onComplete();
            } else {
               observer.onSuccess(v);
            }
         }
      }
   }

   boolean add(MaybeSubject.MaybeDisposable<T> inner) {
      MaybeSubject.MaybeDisposable<T>[] a;
      MaybeSubject.MaybeDisposable<T>[] b;
      do {
         a = this.observers.get();
         if (a == TERMINATED) {
            return false;
         }

         int n = a.length;
         b = new MaybeSubject.MaybeDisposable[n + 1];
         System.arraycopy(a, 0, b, 0, n);
         b[n] = inner;
      } while (!this.observers.compareAndSet(a, b));

      return true;
   }

   void remove(MaybeSubject.MaybeDisposable<T> inner) {
      MaybeSubject.MaybeDisposable<T>[] a;
      MaybeSubject.MaybeDisposable<T>[] b;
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
            b = new MaybeSubject.MaybeDisposable[n - 1];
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

   public boolean hasComplete() {
      return this.observers.get() == TERMINATED && this.value == null && this.error == null;
   }

   public boolean hasObservers() {
      return ((MaybeSubject.MaybeDisposable[])this.observers.get()).length != 0;
   }

   int observerCount() {
      return ((MaybeSubject.MaybeDisposable[])this.observers.get()).length;
   }

   static final class MaybeDisposable<T> extends AtomicReference<MaybeSubject<T>> implements Disposable {
      private static final long serialVersionUID = -7650903191002190468L;
      final MaybeObserver<? super T> downstream;

      MaybeDisposable(MaybeObserver<? super T> actual, MaybeSubject<T> parent) {
         this.downstream = actual;
         this.lazySet(parent);
      }

      @Override
      public void dispose() {
         MaybeSubject<T> parent = this.getAndSet(null);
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
