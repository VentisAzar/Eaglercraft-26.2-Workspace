package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.CompletableSource;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.observers.ResumeSingleObserver;
import java.util.concurrent.atomic.AtomicReference;

public final class SingleDelayWithCompletable<T> extends Single<T> {
   final SingleSource<T> source;
   final CompletableSource other;

   public SingleDelayWithCompletable(SingleSource<T> source, CompletableSource other) {
      this.source = source;
      this.other = other;
   }

   @Override
   protected void subscribeActual(SingleObserver<? super T> observer) {
      this.other.subscribe(new SingleDelayWithCompletable.OtherObserver<>(observer, this.source));
   }

   static final class OtherObserver<T> extends AtomicReference<Disposable> implements CompletableObserver, Disposable {
      private static final long serialVersionUID = -8565274649390031272L;
      final SingleObserver<? super T> downstream;
      final SingleSource<T> source;

      OtherObserver(SingleObserver<? super T> actual, SingleSource<T> source) {
         this.downstream = actual;
         this.source = source;
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.setOnce(this, d)) {
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onError(Throwable e) {
         this.downstream.onError(e);
      }

      @Override
      public void onComplete() {
         this.source.subscribe(new ResumeSingleObserver<>(this, this.downstream));
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this);
      }

      @Override
      public boolean isDisposed() {
         return DisposableHelper.isDisposed(this.get());
      }
   }
}
