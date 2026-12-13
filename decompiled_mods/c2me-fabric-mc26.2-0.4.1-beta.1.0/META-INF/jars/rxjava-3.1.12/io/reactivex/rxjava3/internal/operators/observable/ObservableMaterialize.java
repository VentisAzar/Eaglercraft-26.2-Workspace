package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Notification;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;

public final class ObservableMaterialize<T> extends AbstractObservableWithUpstream<T, Notification<T>> {
   public ObservableMaterialize(ObservableSource<T> source) {
      super(source);
   }

   @Override
   public void subscribeActual(Observer<? super Notification<T>> t) {
      this.source.subscribe(new ObservableMaterialize.MaterializeObserver<>(t));
   }

   static final class MaterializeObserver<T> implements Observer<T>, Disposable {
      final Observer<? super Notification<T>> downstream;
      Disposable upstream;

      MaterializeObserver(Observer<? super Notification<T>> downstream) {
         this.downstream = downstream;
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void dispose() {
         this.upstream.dispose();
      }

      @Override
      public boolean isDisposed() {
         return this.upstream.isDisposed();
      }

      @Override
      public void onNext(T t) {
         this.downstream.onNext(Notification.createOnNext(t));
      }

      @Override
      public void onError(Throwable t) {
         Notification<T> v = Notification.createOnError(t);
         this.downstream.onNext(v);
         this.downstream.onComplete();
      }

      @Override
      public void onComplete() {
         Notification<T> v = Notification.createOnComplete();
         this.downstream.onNext(v);
         this.downstream.onComplete();
      }
   }
}
