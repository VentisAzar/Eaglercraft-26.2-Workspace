package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import java.util.concurrent.atomic.AtomicReference;

public final class MaybeUnsubscribeOn<T> extends AbstractMaybeWithUpstream<T, T> {
   final Scheduler scheduler;

   public MaybeUnsubscribeOn(MaybeSource<T> source, Scheduler scheduler) {
      super(source);
      this.scheduler = scheduler;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      this.source.subscribe(new MaybeUnsubscribeOn.UnsubscribeOnMaybeObserver<>(observer, this.scheduler));
   }

   static final class UnsubscribeOnMaybeObserver<T> extends AtomicReference<Disposable> implements MaybeObserver<T>, Disposable, Runnable {
      private static final long serialVersionUID = 3256698449646456986L;
      final MaybeObserver<? super T> downstream;
      final Scheduler scheduler;
      Disposable ds;

      UnsubscribeOnMaybeObserver(MaybeObserver<? super T> actual, Scheduler scheduler) {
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

      @Override
      public void onComplete() {
         this.downstream.onComplete();
      }
   }
}
