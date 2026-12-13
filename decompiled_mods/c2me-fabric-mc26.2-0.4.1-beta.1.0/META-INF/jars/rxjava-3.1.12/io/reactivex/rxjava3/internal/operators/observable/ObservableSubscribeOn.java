package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import java.util.concurrent.atomic.AtomicReference;

public final class ObservableSubscribeOn<T> extends AbstractObservableWithUpstream<T, T> {
   final Scheduler scheduler;

   public ObservableSubscribeOn(ObservableSource<T> source, Scheduler scheduler) {
      super(source);
      this.scheduler = scheduler;
   }

   @Override
   public void subscribeActual(final Observer<? super T> observer) {
      ObservableSubscribeOn.SubscribeOnObserver<T> parent = new ObservableSubscribeOn.SubscribeOnObserver<>(observer);
      observer.onSubscribe(parent);
      parent.setDisposable(this.scheduler.scheduleDirect(new ObservableSubscribeOn.SubscribeTask(parent)));
   }

   static final class SubscribeOnObserver<T> extends AtomicReference<Disposable> implements Observer<T>, Disposable {
      private static final long serialVersionUID = 8094547886072529208L;
      final Observer<? super T> downstream;
      final AtomicReference<Disposable> upstream;

      SubscribeOnObserver(Observer<? super T> downstream) {
         this.downstream = downstream;
         this.upstream = new AtomicReference<>();
      }

      @Override
      public void onSubscribe(Disposable d) {
         DisposableHelper.setOnce(this.upstream, d);
      }

      @Override
      public void onNext(T t) {
         this.downstream.onNext(t);
      }

      @Override
      public void onError(Throwable t) {
         this.downstream.onError(t);
      }

      @Override
      public void onComplete() {
         this.downstream.onComplete();
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this.upstream);
         DisposableHelper.dispose(this);
      }

      @Override
      public boolean isDisposed() {
         return DisposableHelper.isDisposed(this.get());
      }

      void setDisposable(Disposable d) {
         DisposableHelper.setOnce(this, d);
      }
   }

   final class SubscribeTask implements Runnable {
      private final ObservableSubscribeOn.SubscribeOnObserver<T> parent;

      SubscribeTask(ObservableSubscribeOn.SubscribeOnObserver<T> parent) {
         this.parent = parent;
      }

      @Override
      public void run() {
         ObservableSubscribeOn.this.source.subscribe(this.parent);
      }
   }
}
