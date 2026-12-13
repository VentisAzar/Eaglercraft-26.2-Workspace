package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import java.util.concurrent.atomic.AtomicReference;

public final class ObserverResourceWrapper<T> extends AtomicReference<Disposable> implements Observer<T>, Disposable {
   private static final long serialVersionUID = -8612022020200669122L;
   final Observer<? super T> downstream;
   final AtomicReference<Disposable> upstream = new AtomicReference<>();

   public ObserverResourceWrapper(Observer<? super T> downstream) {
      this.downstream = downstream;
   }

   @Override
   public void onSubscribe(Disposable d) {
      if (DisposableHelper.setOnce(this.upstream, d)) {
         this.downstream.onSubscribe(this);
      }
   }

   @Override
   public void onNext(T t) {
      this.downstream.onNext(t);
   }

   @Override
   public void onError(Throwable t) {
      this.dispose();
      this.downstream.onError(t);
   }

   @Override
   public void onComplete() {
      this.dispose();
      this.downstream.onComplete();
   }

   @Override
   public void dispose() {
      DisposableHelper.dispose(this.upstream);
      DisposableHelper.dispose(this);
   }

   @Override
   public boolean isDisposed() {
      return this.upstream.get() == DisposableHelper.DISPOSED;
   }

   public void setResource(Disposable resource) {
      DisposableHelper.set(this, resource);
   }
}
