package io.reactivex.rxjava3.internal.operators.completable;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.CompletableSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.SequentialDisposable;
import java.util.concurrent.atomic.AtomicInteger;

public final class CompletableConcatArray extends Completable {
   final CompletableSource[] sources;

   public CompletableConcatArray(CompletableSource[] sources) {
      this.sources = sources;
   }

   @Override
   public void subscribeActual(CompletableObserver observer) {
      CompletableConcatArray.ConcatInnerObserver inner = new CompletableConcatArray.ConcatInnerObserver(observer, this.sources);
      observer.onSubscribe(inner.sd);
      inner.next();
   }

   static final class ConcatInnerObserver extends AtomicInteger implements CompletableObserver {
      private static final long serialVersionUID = -7965400327305809232L;
      final CompletableObserver downstream;
      final CompletableSource[] sources;
      int index;
      final SequentialDisposable sd;

      ConcatInnerObserver(CompletableObserver actual, CompletableSource[] sources) {
         this.downstream = actual;
         this.sources = sources;
         this.sd = new SequentialDisposable();
      }

      @Override
      public void onSubscribe(Disposable d) {
         this.sd.replace(d);
      }

      @Override
      public void onError(Throwable e) {
         this.downstream.onError(e);
      }

      @Override
      public void onComplete() {
         this.next();
      }

      void next() {
         if (!this.sd.isDisposed()) {
            if (this.getAndIncrement() == 0) {
               CompletableSource[] a = this.sources;

               while (!this.sd.isDisposed()) {
                  int idx = this.index++;
                  if (idx == a.length) {
                     this.downstream.onComplete();
                     return;
                  }

                  a[idx].subscribe(this);
                  if (this.decrementAndGet() == 0) {
                     return;
                  }
               }
            }
         }
      }
   }
}
