package io.reactivex.rxjava3.internal.operators.completable;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.CompletableSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public final class CompletableTakeUntilCompletable extends Completable {
   final Completable source;
   final CompletableSource other;

   public CompletableTakeUntilCompletable(Completable source, CompletableSource other) {
      this.source = source;
      this.other = other;
   }

   @Override
   protected void subscribeActual(CompletableObserver observer) {
      CompletableTakeUntilCompletable.TakeUntilMainObserver parent = new CompletableTakeUntilCompletable.TakeUntilMainObserver(observer);
      observer.onSubscribe(parent);
      this.other.subscribe(parent.other);
      this.source.subscribe(parent);
   }

   static final class TakeUntilMainObserver extends AtomicReference<Disposable> implements CompletableObserver, Disposable {
      private static final long serialVersionUID = 3533011714830024923L;
      final CompletableObserver downstream;
      final CompletableTakeUntilCompletable.TakeUntilMainObserver.OtherObserver other;
      final AtomicBoolean once;

      TakeUntilMainObserver(CompletableObserver downstream) {
         this.downstream = downstream;
         this.other = new CompletableTakeUntilCompletable.TakeUntilMainObserver.OtherObserver(this);
         this.once = new AtomicBoolean();
      }

      @Override
      public void dispose() {
         if (this.once.compareAndSet(false, true)) {
            DisposableHelper.dispose(this);
            DisposableHelper.dispose(this.other);
         }
      }

      @Override
      public boolean isDisposed() {
         return this.once.get();
      }

      @Override
      public void onSubscribe(Disposable d) {
         DisposableHelper.setOnce(this, d);
      }

      @Override
      public void onComplete() {
         if (this.once.compareAndSet(false, true)) {
            DisposableHelper.dispose(this.other);
            this.downstream.onComplete();
         }
      }

      @Override
      public void onError(Throwable e) {
         if (this.once.compareAndSet(false, true)) {
            DisposableHelper.dispose(this.other);
            this.downstream.onError(e);
         } else {
            RxJavaPlugins.onError(e);
         }
      }

      void innerComplete() {
         if (this.once.compareAndSet(false, true)) {
            DisposableHelper.dispose(this);
            this.downstream.onComplete();
         }
      }

      void innerError(Throwable e) {
         if (this.once.compareAndSet(false, true)) {
            DisposableHelper.dispose(this);
            this.downstream.onError(e);
         } else {
            RxJavaPlugins.onError(e);
         }
      }

      static final class OtherObserver extends AtomicReference<Disposable> implements CompletableObserver {
         private static final long serialVersionUID = 5176264485428790318L;
         final CompletableTakeUntilCompletable.TakeUntilMainObserver parent;

         OtherObserver(CompletableTakeUntilCompletable.TakeUntilMainObserver parent) {
            this.parent = parent;
         }

         @Override
         public void onSubscribe(Disposable d) {
            DisposableHelper.setOnce(this, d);
         }

         @Override
         public void onComplete() {
            this.parent.innerComplete();
         }

         @Override
         public void onError(Throwable e) {
            this.parent.innerError(e);
         }
      }
   }
}
