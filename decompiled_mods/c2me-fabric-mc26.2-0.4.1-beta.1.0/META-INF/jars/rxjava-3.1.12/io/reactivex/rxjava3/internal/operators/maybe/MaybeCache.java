package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.disposables.Disposable;
import java.util.concurrent.atomic.AtomicReference;

public final class MaybeCache<T> extends Maybe<T> implements MaybeObserver<T> {
   static final MaybeCache.CacheDisposable[] EMPTY = new MaybeCache.CacheDisposable[0];
   static final MaybeCache.CacheDisposable[] TERMINATED = new MaybeCache.CacheDisposable[0];
   final AtomicReference<MaybeSource<T>> source;
   final AtomicReference<MaybeCache.CacheDisposable<T>[]> observers;
   T value;
   Throwable error;

   public MaybeCache(MaybeSource<T> source) {
      this.source = new AtomicReference<>(source);
      this.observers = new AtomicReference<>(EMPTY);
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      MaybeCache.CacheDisposable<T> parent = new MaybeCache.CacheDisposable<>(observer, this);
      observer.onSubscribe(parent);
      if (this.add(parent)) {
         if (parent.isDisposed()) {
            this.remove(parent);
         } else {
            MaybeSource<T> src = this.source.getAndSet(null);
            if (src != null) {
               src.subscribe(this);
            }
         }
      } else {
         if (!parent.isDisposed()) {
            Throwable ex = this.error;
            if (ex != null) {
               observer.onError(ex);
            } else {
               T v = this.value;
               if (v != null) {
                  observer.onSuccess(v);
               } else {
                  observer.onComplete();
               }
            }
         }
      }
   }

   @Override
   public void onSubscribe(Disposable d) {
   }

   @Override
   public void onSuccess(T value) {
      this.value = value;

      for (MaybeCache.CacheDisposable<T> inner : this.observers.getAndSet(TERMINATED)) {
         if (!inner.isDisposed()) {
            inner.downstream.onSuccess(value);
         }
      }
   }

   @Override
   public void onError(Throwable e) {
      this.error = e;

      for (MaybeCache.CacheDisposable<T> inner : this.observers.getAndSet(TERMINATED)) {
         if (!inner.isDisposed()) {
            inner.downstream.onError(e);
         }
      }
   }

   @Override
   public void onComplete() {
      for (MaybeCache.CacheDisposable<T> inner : this.observers.getAndSet(TERMINATED)) {
         if (!inner.isDisposed()) {
            inner.downstream.onComplete();
         }
      }
   }

   boolean add(MaybeCache.CacheDisposable<T> inner) {
      MaybeCache.CacheDisposable<T>[] a;
      MaybeCache.CacheDisposable<T>[] b;
      do {
         a = this.observers.get();
         if (a == TERMINATED) {
            return false;
         }

         int n = a.length;
         b = new MaybeCache.CacheDisposable[n + 1];
         System.arraycopy(a, 0, b, 0, n);
         b[n] = inner;
      } while (!this.observers.compareAndSet(a, b));

      return true;
   }

   void remove(MaybeCache.CacheDisposable<T> inner) {
      MaybeCache.CacheDisposable<T>[] a;
      MaybeCache.CacheDisposable<T>[] b;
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
            b = new MaybeCache.CacheDisposable[n - 1];
            System.arraycopy(a, 0, b, 0, j);
            System.arraycopy(a, j + 1, b, j, n - j - 1);
         }
      } while (!this.observers.compareAndSet(a, b));
   }

   static final class CacheDisposable<T> extends AtomicReference<MaybeCache<T>> implements Disposable {
      private static final long serialVersionUID = -5791853038359966195L;
      final MaybeObserver<? super T> downstream;

      CacheDisposable(MaybeObserver<? super T> actual, MaybeCache<T> parent) {
         super(parent);
         this.downstream = actual;
      }

      @Override
      public void dispose() {
         MaybeCache<T> mc = this.getAndSet(null);
         if (mc != null) {
            mc.remove(this);
         }
      }

      @Override
      public boolean isDisposed() {
         return this.get() == null;
      }
   }
}
