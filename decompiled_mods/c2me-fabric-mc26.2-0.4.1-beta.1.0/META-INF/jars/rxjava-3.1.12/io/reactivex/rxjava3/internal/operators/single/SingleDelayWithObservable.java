package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.observers.ResumeSingleObserver;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicReference;

public final class SingleDelayWithObservable<T, U> extends Single<T> {
   final SingleSource<T> source;
   final ObservableSource<U> other;

   public SingleDelayWithObservable(SingleSource<T> source, ObservableSource<U> other) {
      this.source = source;
      this.other = other;
   }

   @Override
   protected void subscribeActual(SingleObserver<? super T> observer) {
      this.other.subscribe(new SingleDelayWithObservable.OtherSubscriber<>(observer, this.source));
   }

   static final class OtherSubscriber<T, U> extends AtomicReference<Disposable> implements Observer<U>, Disposable {
      private static final long serialVersionUID = -8565274649390031272L;
      final SingleObserver<? super T> downstream;
      final SingleSource<T> source;
      boolean done;

      OtherSubscriber(SingleObserver<? super T> actual, SingleSource<T> source) {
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
      public void onNext(U value) {
         this.get().dispose();
         this.onComplete();
      }

      @Override
      public void onError(Throwable e) {
         if (this.done) {
            RxJavaPlugins.onError(e);
         } else {
            this.done = true;
            this.downstream.onError(e);
         }
      }

      @Override
      public void onComplete() {
         if (!this.done) {
            this.done = true;
            this.source.subscribe(new ResumeSingleObserver<>(this, this.downstream));
         }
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
