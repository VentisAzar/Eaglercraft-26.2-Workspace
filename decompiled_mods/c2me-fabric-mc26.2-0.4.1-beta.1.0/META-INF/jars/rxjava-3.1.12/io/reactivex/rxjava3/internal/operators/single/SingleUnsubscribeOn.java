package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import java.util.concurrent.atomic.AtomicReference;

public final class SingleUnsubscribeOn<T> extends Single<T> {
   final SingleSource<T> source;
   final Scheduler scheduler;

   public SingleUnsubscribeOn(SingleSource<T> source, Scheduler scheduler) {
      this.source = source;
      this.scheduler = scheduler;
   }

   @Override
   protected void subscribeActual(SingleObserver<? super T> observer) {
      this.source.subscribe(new SingleUnsubscribeOn.UnsubscribeOnSingleObserver<>(observer, this.scheduler));
   }

   static final class UnsubscribeOnSingleObserver<T> extends AtomicReference<Disposable> implements SingleObserver<T>, Disposable, Runnable {
      private static final long serialVersionUID = 3256698449646456986L;
      final SingleObserver<? super T> downstream;
      final Scheduler scheduler;
      Disposable ds;

      UnsubscribeOnSingleObserver(SingleObserver<? super T> actual, Scheduler scheduler) {
         this.downstream = actual;
         this.scheduler = scheduler;
      }

      @Override
      public void dispose() {
         Disposable d = this.getAndSet(DisposableHelper.DISPOSED);
         if (d != DisposableHelper.DISPOSED) {
            this.ds = d;
            this.scheduler.scheduleDirect(this);
         }
      }

      @Override
      public void run() {
         this.ds.dispose();
      }

      @Override
      public boolean isDisposed() {
         return DisposableHelper.isDisposed(this.get());
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.setOnce(this, d)) {
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onSuccess(T value) {
         this.downstream.onSuccess(value);
      }

      @Override
      public void onError(Throwable e) {
         this.downstream.onError(e);
      }
   }
}
