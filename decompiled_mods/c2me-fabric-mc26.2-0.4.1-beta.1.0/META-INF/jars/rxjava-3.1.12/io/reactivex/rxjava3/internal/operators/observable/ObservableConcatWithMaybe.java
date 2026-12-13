package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import java.util.concurrent.atomic.AtomicReference;

public final class ObservableConcatWithMaybe<T> extends AbstractObservableWithUpstream<T, T> {
   final MaybeSource<? extends T> other;

   public ObservableConcatWithMaybe(Observable<T> source, MaybeSource<? extends T> other) {
      super(source);
      this.other = other;
   }

   @Override
   protected void subscribeActual(Observer<? super T> observer) {
      this.source.subscribe(new ObservableConcatWithMaybe.ConcatWithObserver<>(observer, this.other));
   }

   static final class ConcatWithObserver<T> extends AtomicReference<Disposable> implements Observer<T>, MaybeObserver<T>, Disposable {
      private static final long serialVersionUID = -1953724749712440952L;
      final Observer<? super T> downstream;
      MaybeSource<? extends T> other;
      boolean inMaybe;

      ConcatWithObserver(Observer<? super T> actual, MaybeSource<? extends T> other) {
         this.downstream = actual;
         this.other = other;
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.setOnce(this, d) && !this.inMaybe) {
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onNext(T t) {
         this.downstream.onNext(t);
      }

      @Override
      public void onSuccess(T t) {
         this.downstream.onNext(t);
         this.downstream.onComplete();
      }

      @Override
      public void onError(Throwable e) {
         this.downstream.onError(e);
      }

      @Override
      public void onComplete() {
         if (this.inMaybe) {
            this.downstream.onComplete();
         } else {
            this.inMaybe = true;
            DisposableHelper.replace(this, null);
            MaybeSource<? extends T> ms = this.other;
            this.other = null;
            ms.subscribe(this);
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
