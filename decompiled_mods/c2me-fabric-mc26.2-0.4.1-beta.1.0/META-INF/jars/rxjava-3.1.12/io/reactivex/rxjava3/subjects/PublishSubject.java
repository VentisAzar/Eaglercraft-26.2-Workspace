package io.reactivex.rxjava3.subjects;

import io.reactivex.rxjava3.annotations.CheckReturnValue;
import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public final class PublishSubject<T> extends Subject<T> {
   static final PublishSubject.PublishDisposable[] TERMINATED = new PublishSubject.PublishDisposable[0];
   static final PublishSubject.PublishDisposable[] EMPTY = new PublishSubject.PublishDisposable[0];
   final AtomicReference<PublishSubject.PublishDisposable<T>[]> subscribers = new AtomicReference<>(EMPTY);
   Throwable error;

   @CheckReturnValue
   @NonNull
   public static <T> PublishSubject<T> create() {
      return new PublishSubject<>();
   }

   PublishSubject() {
   }

   @Override
   protected void subscribeActual(Observer<? super T> t) {
      PublishSubject.PublishDisposable<T> ps = new PublishSubject.PublishDisposable<>(t, this);
      t.onSubscribe(ps);
      if (this.add(ps)) {
         if (ps.isDisposed()) {
            this.remove(ps);
         }
      } else {
         Throwable ex = this.error;
         if (ex != null) {
            t.onError(ex);
         } else {
            t.onComplete();
         }
      }
   }

   boolean add(PublishSubject.PublishDisposable<T> ps) {
      PublishSubject.PublishDisposable<T>[] a;
      PublishSubject.PublishDisposable<T>[] b;
      do {
         a = this.subscribers.get();
         if (a == TERMINATED) {
            return false;
         }

         int n = a.length;
         b = new PublishSubject.PublishDisposable[n + 1];
         System.arraycopy(a, 0, b, 0, n);
         b[n] = ps;
      } while (!this.subscribers.compareAndSet(a, b));

      return true;
   }

   void remove(PublishSubject.PublishDisposable<T> ps) {
      while (true) {
         PublishSubject.PublishDisposable<T>[] a = this.subscribers.get();
         if (a != TERMINATED && a != EMPTY) {
            int n = a.length;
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

            PublishSubject.PublishDisposable<T>[] b;
            if (n == 1) {
               b = EMPTY;
            } else {
               b = new PublishSubject.PublishDisposable[n - 1];
               System.arraycopy(a, 0, b, 0, j);
               System.arraycopy(a, j + 1, b, j, n - j - 1);
            }

            if (!this.subscribers.compareAndSet(a, b)) {
               continue;
            }

            return;
         }

         return;
      }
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

      for (PublishSubject.PublishDisposable<T> pd : this.subscribers.get()) {
         pd.onNext(t);
      }
   }

   @Override
   public void onError(Throwable t) {
      ExceptionHelper.nullCheck(t, "onError called with a null Throwable.");
      if (this.subscribers.get() == TERMINATED) {
         RxJavaPlugins.onError(t);
      } else {
         this.error = t;

         for (PublishSubject.PublishDisposable<T> pd : this.subscribers.getAndSet(TERMINATED)) {
            pd.onError(t);
         }
      }
   }

   @Override
   public void onComplete() {
      if (this.subscribers.get() != TERMINATED) {
         for (PublishSubject.PublishDisposable<T> pd : this.subscribers.getAndSet(TERMINATED)) {
            pd.onComplete();
         }
      }
   }

   @CheckReturnValue
   @Override
   public boolean hasObservers() {
      return ((PublishSubject.PublishDisposable[])this.subscribers.get()).length != 0;
   }

   @CheckReturnValue
   @Nullable
   @Override
   public Throwable getThrowable() {
      return this.subscribers.get() == TERMINATED ? this.error : null;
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

   static final class PublishDisposable<T> extends AtomicBoolean implements Disposable {
      private static final long serialVersionUID = 3562861878281475070L;
      final Observer<? super T> downstream;
      final PublishSubject<T> parent;

      PublishDisposable(Observer<? super T> actual, PublishSubject<T> parent) {
         this.downstream = actual;
         this.parent = parent;
      }

      public void onNext(T t) {
         if (!this.get()) {
            this.downstream.onNext(t);
         }
      }

      public void onError(Throwable t) {
         if (this.get()) {
            RxJavaPlugins.onError(t);
         } else {
            this.downstream.onError(t);
         }
      }

      public void onComplete() {
         if (!this.get()) {
            this.downstream.onComplete();
         }
      }

      @Override
      public void dispose() {
         if (this.compareAndSet(false, true)) {
            this.parent.remove(this);
         }
      }

      @Override
      public boolean isDisposed() {
         return this.get();
      }
   }
}
