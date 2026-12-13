package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicBoolean;

public final class ObservableUnsubscribeOn<T> extends AbstractObservableWithUpstream<T, T> {
   final Scheduler scheduler;

   public ObservableUnsubscribeOn(ObservableSource<T> source, Scheduler scheduler) {
      super(source);
      this.scheduler = scheduler;
   }

   @Override
   public void subscribeActual(Observer<? super T> t) {
      this.source.subscribe(new ObservableUnsubscribeOn.UnsubscribeObserver<>(t, this.scheduler));
   }

   static final class UnsubscribeObserver<T> extends AtomicBoolean implements Observer<T>, Disposable {
      private static final long serialVersionUID = 1015244841293359600L;
      final Observer<? super T> downstream;
      final Scheduler scheduler;
      Disposable upstream;

      UnsubscribeObserver(Observer<? super T> actual, Scheduler scheduler) {
         this.downstream = actual;
         this.scheduler = scheduler;
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onNext(T t) {
         if (!this.get()) {
            this.downstream.onNext(t);
         }
      }

      @Override
      public void onError(Throwable t) {
         if (this.get()) {
            RxJavaPlugins.onError(t);
         } else {
            this.downstream.onError(t);
         }
      }

      @Override
      public void onComplete() {
         if (!this.get()) {
            this.downstream.onComplete();
         }
      }

      @Override
      public void dispose() {
         if (this.compareAndSet(false, true)) {
            this.scheduler.scheduleDirect(new ObservableUnsubscribeOn.UnsubscribeObserver.DisposeTask());
         }
      }

      @Override
      public boolean isDisposed() {
         return this.get();
      }

      final class DisposeTask implements Runnable {
         @Override
         public void run() {
            UnsubscribeObserver.this.upstream.dispose();
         }
      }
   }
}
