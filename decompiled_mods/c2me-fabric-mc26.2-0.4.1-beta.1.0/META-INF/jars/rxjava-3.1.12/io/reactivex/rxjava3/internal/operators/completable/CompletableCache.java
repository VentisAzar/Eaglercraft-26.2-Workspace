package io.reactivex.rxjava3.internal.operators.completable;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.CompletableSource;
import io.reactivex.rxjava3.disposables.Disposable;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public final class CompletableCache extends Completable implements CompletableObserver {
   static final CompletableCache.InnerCompletableCache[] EMPTY = new CompletableCache.InnerCompletableCache[0];
   static final CompletableCache.InnerCompletableCache[] TERMINATED = new CompletableCache.InnerCompletableCache[0];
   final CompletableSource source;
   final AtomicReference<CompletableCache.InnerCompletableCache[]> observers;
   final AtomicBoolean once;
   Throwable error;

   public CompletableCache(CompletableSource source) {
      this.source = source;
      this.observers = new AtomicReference<>(EMPTY);
      this.once = new AtomicBoolean();
   }

   @Override
   protected void subscribeActual(CompletableObserver observer) {
      CompletableCache.InnerCompletableCache inner = new CompletableCache.InnerCompletableCache(observer);
      observer.onSubscribe(inner);
      if (this.add(inner)) {
         if (inner.isDisposed()) {
            this.remove(inner);
         }

         if (this.once.compareAndSet(false, true)) {
            this.source.subscribe(this);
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

   @Override
   public void onSubscribe(Disposable d) {
   }

   @Override
   public void onError(Throwable e) {
      this.error = e;

      for (CompletableCache.InnerCompletableCache inner : this.observers.getAndSet(TERMINATED)) {
         if (!inner.get()) {
            inner.downstream.onError(e);
         }
      }
   }

   @Override
   public void onComplete() {
      for (CompletableCache.InnerCompletableCache inner : this.observers.getAndSet(TERMINATED)) {
         if (!inner.get()) {
            inner.downstream.onComplete();
         }
      }
   }

   boolean add(CompletableCache.InnerCompletableCache inner) {
      CompletableCache.InnerCompletableCache[] a;
      CompletableCache.InnerCompletableCache[] b;
      do {
         a = this.observers.get();
         if (a == TERMINATED) {
            return false;
         }

         int n = a.length;
         b = new CompletableCache.InnerCompletableCache[n + 1];
         System.arraycopy(a, 0, b, 0, n);
         b[n] = inner;
      } while (!this.observers.compareAndSet(a, b));

      return true;
   }

   void remove(CompletableCache.InnerCompletableCache inner) {
      CompletableCache.InnerCompletableCache[] a;
      CompletableCache.InnerCompletableCache[] b;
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
            b = new CompletableCache.InnerCompletableCache[n - 1];
            System.arraycopy(a, 0, b, 0, j);
            System.arraycopy(a, j + 1, b, j, n - j - 1);
         }
      } while (!this.observers.compareAndSet(a, b));
   }

   final class InnerCompletableCache extends AtomicBoolean implements Disposable {
      private static final long serialVersionUID = 8943152917179642732L;
      final CompletableObserver downstream;

      InnerCompletableCache(CompletableObserver downstream) {
         this.downstream = downstream;
      }

      @Override
      public boolean isDisposed() {
         return this.get();
      }

      @Override
      public void dispose() {
         if (this.compareAndSet(false, true)) {
            CompletableCache.this.remove(this);
         }
      }
   }
}
