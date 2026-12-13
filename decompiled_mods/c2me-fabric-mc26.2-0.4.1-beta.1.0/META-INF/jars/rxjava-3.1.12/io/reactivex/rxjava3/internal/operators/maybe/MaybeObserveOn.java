package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import java.util.concurrent.atomic.AtomicReference;

public final class MaybeObserveOn<T> extends AbstractMaybeWithUpstream<T, T> {
   final Scheduler scheduler;

   public MaybeObserveOn(MaybeSource<T> source, Scheduler scheduler) {
      super(source);
      this.scheduler = scheduler;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      this.source.subscribe(new MaybeObserveOn.ObserveOnMaybeObserver<>(observer, this.scheduler));
   }

   static final class ObserveOnMaybeObserver<T> extends AtomicReference<Disposable> implements MaybeObserver<T>, Disposable, Runnable {
      private static final long serialVersionUID = 8571289934935992137L;
      final MaybeObserver<? super T> downstream;
      final Scheduler scheduler;
      T value;
      Throwable error;

      ObserveOnMaybeObserver(MaybeObserver<? super T> actual, Scheduler scheduler) {
         this.downstream = actual;
         this.scheduler = scheduler;
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this);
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
         this.value = value;
         DisposableHelper.replace(this, this.scheduler.scheduleDirect(this));
      }

      @Override
      public void onError(Throwable e) {
         this.error = e;
         DisposableHelper.replace(this, this.scheduler.scheduleDirect(this));
      }

      @Override
      public void onComplete() {
         DisposableHelper.replace(this, this.scheduler.scheduleDirect(this));
      }

      @Override
      public void run() {
         Throwable ex = this.error;
         if (ex != null) {
            this.error = null;
            this.downstream.onError(ex);
         } else {
            T v = this.value;
            if (v != null) {
               this.value = null;
               this.downstream.onSuccess(v);
            } else {
               this.downstream.onComplete();
            }
         }
      }
   }
}
