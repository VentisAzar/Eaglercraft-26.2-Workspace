package io.reactivex.rxjava3.internal.observers;

import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import java.util.concurrent.atomic.AtomicReference;

public final class ResumeSingleObserver<T> implements SingleObserver<T> {
   final AtomicReference<Disposable> parent;
   final SingleObserver<? super T> downstream;

   public ResumeSingleObserver(AtomicReference<Disposable> parent, SingleObserver<? super T> downstream) {
      this.parent = parent;
      this.downstream = downstream;
   }

   @Override
   public void onSubscribe(Disposable d) {
      DisposableHelper.replace(this.parent, d);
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
