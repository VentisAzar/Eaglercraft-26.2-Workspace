package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import java.util.concurrent.atomic.AtomicReference;

public final class SingleObserveOn<T> extends Single<T> {
   final SingleSource<T> source;
   final Scheduler scheduler;

   public SingleObserveOn(SingleSource<T> source, Scheduler scheduler) {
      this.source = source;
      this.scheduler = scheduler;
   }

   @Override
   protected void subscribeActual(final SingleObserver<? super T> observer) {
      this.source.subscribe(new SingleObserveOn.ObserveOnSingleObserver<>(observer, this.scheduler));
   }

   static final class ObserveOnSingleObserver<T> extends AtomicReference<Disposable> implements SingleObserver<T>, Disposable, Runnable {
      private static final long serialVersionUID = 3528003840217436037L;
      final SingleObserver<? super T> downstream;
      final Scheduler scheduler;
      T value;
      Throwable error;

      ObserveOnSingleObserver(SingleObserver<? super T> actual, Scheduler scheduler) {
         this.downstream = actual;
         this.scheduler = scheduler;
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.setOnce(this, d)) {
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onSuccess(T value) {
         this.value = value;
         Disposable d = this.scheduler.scheduleDirect(this);
         DisposableHelper.replace(this, d);
      }

      @Override
      public void onError(Throwable e) {
         this.error = e;
         Disposable d = this.scheduler.scheduleDirect(this);
         DisposableHelper.replace(this, d);
      }

      @Override
      public void run() {
         Throwable ex = this.error;
         if (ex != null) {
            this.downstream.onError(ex);
         } else {
            this.downstream.onSuccess(this.value);
         }
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this);
      }

      @Override
      public boolean isDisposed() {
         return DisposableHelper.isDisposed(this.get());
      }
   }
}
