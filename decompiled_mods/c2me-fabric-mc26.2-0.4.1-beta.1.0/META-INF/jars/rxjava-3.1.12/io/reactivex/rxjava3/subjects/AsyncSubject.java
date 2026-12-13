package io.reactivex.rxjava3.subjects;

import io.reactivex.rxjava3.annotations.CheckReturnValue;
import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.observers.DeferredScalarDisposable;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicReference;

public final class AsyncSubject<T> extends Subject<T> {
   static final AsyncSubject.AsyncDisposable[] EMPTY = new AsyncSubject.AsyncDisposable[0];
   static final AsyncSubject.AsyncDisposable[] TERMINATED = new AsyncSubject.AsyncDisposable[0];
   final AtomicReference<AsyncSubject.AsyncDisposable<T>[]> subscribers = new AtomicReference<>(EMPTY);
   Throwable error;
   T value;

   @CheckReturnValue
   @NonNull
   public static <T> AsyncSubject<T> create() {
      return new AsyncSubject<>();
   }

   AsyncSubject() {
   }

   @Override
   public void onSubscribe(Disposable d) {
      if (this.subscribers.get() == TERMINATED) {
         d.dispose();
      }
   }

   @Override
   public void onNext(T t) {
      ExceptionHelper.nullCheck(t, "onNext called with a null value.");
      if (this.subscribers.get() != TERMINATED) {
         this.value = t;
      }
   }

   @Override
   public void onError(Throwable t) {
      ExceptionHelper.nullCheck(t, "onError called with a null Throwable.");
      if (this.subscribers.get() == TERMINATED) {
         RxJavaPlugins.onError(t);
      } else {
         this.value = null;
         this.error = t;

         for (AsyncSubject.AsyncDisposable<T> as : this.subscribers.getAndSet(TERMINATED)) {
            as.onError(t);
         }
      }
   }

   @Override
   public void onComplete() {
      if (this.subscribers.get() != TERMINATED) {
         T v = this.value;
         AsyncSubject.AsyncDisposable<T>[] array = this.subscribers.getAndSet(TERMINATED);
         if (v == null) {
            for (AsyncSubject.AsyncDisposable<T> as : array) {
               as.onComplete();
            }
         } else {
            for (AsyncSubject.AsyncDisposable<T> as : array) {
               as.complete(v);
            }
         }
      }
   }

   @CheckReturnValue
   @Override
   public boolean hasObservers() {
      return ((AsyncSubject.AsyncDisposable[])this.subscribers.get()).length != 0;
   }

   @CheckReturnValue
   @Override
   public boolean hasThrowable() {
      return this.subscribers.get() == TERMINATED && this.error != null;
   }

   @CheckReturnValue
   @Override
   public boolean hasComplete() {
      return this.subscribers.get() == TERMINATED && this.error == null;
   }

   @CheckReturnValue
   @Override
   public Throwable getThrowable() {
      return this.subscribers.get() == TERMINATED ? this.error : null;
   }

   @Override
   protected void subscribeActual(Observer<? super T> observer) {
      AsyncSubject.AsyncDisposable<T> as = new AsyncSubject.AsyncDisposable<>(observer, this);
      observer.onSubscribe(as);
      if (this.add(as)) {
         if (as.isDisposed()) {
            this.remove(as);
         }
      } else {
         Throwable ex = this.error;
         if (ex != null) {
            observer.onError(ex);
         } else {
            T v = this.value;
            if (v != null) {
               as.complete(v);
            } else {
               as.onComplete();
            }
         }
      }
   }

   boolean add(AsyncSubject.AsyncDisposable<T> ps) {
      AsyncSubject.AsyncDisposable<T>[] a;
      AsyncSubject.AsyncDisposable<T>[] b;
      do {
         a = this.subscribers.get();
         if (a == TERMINATED) {
            return false;
         }

         int n = a.length;
         b = new AsyncSubject.AsyncDisposable[n + 1];
         System.arraycopy(a, 0, b, 0, n);
         b[n] = ps;
      } while (!this.subscribers.compareAndSet(a, b));

      return true;
   }

   void remove(AsyncSubject.AsyncDisposable<T> ps) {
      AsyncSubject.AsyncDisposable<T>[] a;
      AsyncSubject.AsyncDisposable<T>[] b;
      do {
         a = this.subscribers.get();
         int n = a.length;
         if (n == 0) {
            return;
         }

         int j = -1;

         for (int i = 0; i < n; i++) {
            if (a[i] == ps) {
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
            b = new AsyncSubject.AsyncDisposable[n - 1];
            System.arraycopy(a, 0, b, 0, j);
            System.arraycopy(a, j + 1, b, j, n - j - 1);
         }
      } while (!this.subscribers.compareAndSet(a, b));
   }

   @CheckReturnValue
   public boolean hasValue() {
      return this.subscribers.get() == TERMINATED && this.value != null;
   }

   @CheckReturnValue
   @Nullable
   public T getValue() {
      return this.subscribers.get() == TERMINATED ? this.value : null;
   }

   static final class AsyncDisposable<T> extends DeferredScalarDisposable<T> {
      private static final long serialVersionUID = 5629876084736248016L;
      final AsyncSubject<T> parent;

      AsyncDisposable(Observer<? super T> actual, AsyncSubject<T> parent) {
         super(actual);
         this.parent = parent;
      }

      @Override
      public void dispose() {
         if (super.tryDispose()) {
            this.parent.remove(this);
         }
      }

      void onComplete() {
         if (!this.isDisposed()) {
            this.downstream.onComplete();
         }
      }

      void onError(Throwable t) {
         if (this.isDisposed()) {
            RxJavaPlugins.onError(t);
         } else {
            this.downstream.onError(t);
         }
      }
   }
}
