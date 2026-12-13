package io.reactivex.rxjava3.internal.operators.completable;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;

public final class CompletableFromSingle<T> extends Completable {
   final SingleSource<T> single;

   public CompletableFromSingle(SingleSource<T> single) {
      this.single = single;
   }

   @Override
   protected void subscribeActual(final CompletableObserver observer) {
      this.single.subscribe(new CompletableFromSingle.CompletableFromSingleObserver<>(observer));
   }

   static final class CompletableFromSingleObserver<T> implements SingleObserver<T> {
      final CompletableObserver co;

      CompletableFromSingleObserver(CompletableObserver co) {
         this.co = co;
      }

      @Override
      public void onError(Throwable e) {
         this.co.onError(e);
      }

      @Override
      public void onSubscribe(Disposable d) {
         this.co.onSubscribe(d);
      }

      @Override
      public void onSuccess(T value) {
         this.co.onComplete();
      }
   }
}
