package io.reactivex.rxjava3.subjects;

import io.reactivex.rxjava3.annotations.CheckReturnValue;
import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public final class CompletableSubject extends Completable implements CompletableObserver {
   final AtomicReference<CompletableSubject.CompletableDisposable[]> observers;
   static final CompletableSubject.CompletableDisposable[] EMPTY = new CompletableSubject.CompletableDisposable[0];
   static final CompletableSubject.CompletableDisposable[] TERMINATED = new CompletableSubject.CompletableDisposable[0];
   final AtomicBoolean once = new AtomicBoolean();
   Throwable error;

   @CheckReturnValue
   @NonNull
   public static CompletableSubject create() {
      return new CompletableSubject();
   }

   CompletableSubject() {
      this.observers = new AtomicReference<>(EMPTY);
   }

   @Override
   public void onSubscribe(Disposable d) {
      if (this.observers.get() == TERMINATED) {
         d.dispose();
      }
   }

   @Override
   public void onError(Throwable e) {
      ExceptionHelper.nullCheck(e, "onError called with a null Throwable.");
      if (this.once.compareAndSet(false, true)) {
         this.error = e;

         for (CompletableSubject.CompletableDisposable md : this.observers.getAndSet(TERMINATED)) {
            md.downstream.onError(e);
         }
      } else {
         RxJavaPlugins.onError(e);
      }
   }

   @Override
   public void onComplete() {
      if (this.once.compareAndSet(false, true)) {
         for (CompletableSubject.CompletableDisposable md : this.observers.getAndSet(TERMINATED)) {
            md.downstream.onComplete();
         }
      }
   }

   @Override
   protected void subscribeActual(CompletableObserver observer) {
      CompletableSubject.CompletableDisposable md = new CompletableSubject.CompletableDisposable(observer, this);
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
            observer.onComplete();
         }
      }
   }

   boolean add(CompletableSubject.CompletableDisposable inner) {
      CompletableSubject.CompletableDisposable[] a;
      CompletableSubject.CompletableDisposable[] b;
      do {
         a = this.observers.get();
         if (a == TERMINATED) {
            return false;
         }

         int n = a.length;
         b = new CompletableSubject.CompletableDisposable[n + 1];
         System.arraycopy(a, 0, b, 0, n);
         b[n] = inner;
      } while (!this.observers.compareAndSet(a, b));

      return true;
   }

   void remove(CompletableSubject.CompletableDisposable inner) {
      CompletableSubject.CompletableDisposable[] a;
      CompletableSubject.CompletableDisposable[] b;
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
            b = new CompletableSubject.CompletableDisposable[n - 1];
            System.arraycopy(a, 0, b, 0, j);
            System.arraycopy(a, j + 1, b, j, n - j - 1);
         }
      } while (!this.observers.compareAndSet(a, b));
   }

   @Nullable
   public Throwable getThrowable() {
      return this.observers.get() == TERMINATED ? this.error : null;
   }

   public boolean hasThrowable() {
      return this.observers.get() == TERMINATED && this.error != null;
   }

   public boolean hasComplete() {
      return this.observers.get() == TERMINATED && this.error == null;
   }

   public boolean hasObservers() {
      return this.observers.get().length != 0;
   }

   int observerCount() {
      return this.observers.get().length;
   }

   static final class CompletableDisposable extends AtomicReference<CompletableSubject> implements Disposable {
      private static final long serialVersionUID = -7650903191002190468L;
      final CompletableObserver downstream;

      CompletableDisposable(CompletableObserver actual, CompletableSubject parent) {
         this.downstream = actual;
         this.lazySet(parent);
      }

      @Override
      public void dispose() {
         CompletableSubject parent = this.getAndSet(null);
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
