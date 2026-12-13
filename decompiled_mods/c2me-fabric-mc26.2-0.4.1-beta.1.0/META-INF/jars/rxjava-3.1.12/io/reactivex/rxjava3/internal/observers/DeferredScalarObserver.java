package io.reactivex.rxjava3.internal.observers;

import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;

public abstract class DeferredScalarObserver<T, R> extends DeferredScalarDisposable<R> implements Observer<T> {
   private static final long serialVersionUID = -266195175408988651L;
   protected Disposable upstream;

   public DeferredScalarObserver(Observer<? super R> downstream) {
      super(downstream);
   }

   @Override
   public void onSubscribe(Disposable d) {
      if (DisposableHelper.validate(this.upstream, d)) {
         this.upstream = d;
         this.downstream.onSubscribe(this);
      }
   }

   @Override
   public void onError(Throwable t) {
      this.value = null;
      this.error(t);
   }

   @Override
   public void onComplete() {
      R v = this.value;
      if (v != null) {
         this.value = null;
         this.complete(v);
      } else {
         this.complete();
      }
   }

   @Override
   public void dispose() {
      super.dispose();
      this.upstream.dispose();
   }
}
