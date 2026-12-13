package io.reactivex.rxjava3.internal.operators.completable;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.CompletableSource;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.disposables.SequentialDisposable;
import java.util.concurrent.atomic.AtomicReference;

public final class CompletableSubscribeOn extends Completable {
   final CompletableSource source;
   final Scheduler scheduler;

   public CompletableSubscribeOn(CompletableSource source, Scheduler scheduler) {
      this.source = source;
      this.scheduler = scheduler;
   }

   @Override
   protected void subscribeActual(final CompletableObserver observer) {
      CompletableSubscribeOn.SubscribeOnObserver parent = new CompletableSubscribeOn.SubscribeOnObserver(observer, this.source);
      observer.onSubscribe(parent);
      Disposable f = this.scheduler.scheduleDirect(parent);
      parent.task.replace(f);
   }

   static final class SubscribeOnObserver extends AtomicReference<Disposable> implements CompletableObserver, Disposable, Runnable {
      private static final long serialVersionUID = 7000911171163930287L;
      final CompletableObserver downstream;
      final SequentialDisposable task;
      final CompletableSource source;

      SubscribeOnObserver(CompletableObserver actual, CompletableSource source) {
         this.downstream = actual;
         this.source = source;
         this.task = new SequentialDisposable();
      }

      @Override
      public void run() {
         this.source.subscribe(this);
      }

      @Override
      public void onSubscribe(Disposable d) {
         DisposableHelper.setOnce(this, d);
      }

      @Override
      public void onError(Throwable e) {
         this.downstream.onError(e);
      }

      @Override
      public void onComplete() {
         this.downstream.onComplete();
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this);
         this.task.dispose();
      }

      @Override
      public boolean isDisposed() {
         return DisposableHelper.isDisposed(this.get());
      }
   }
}
