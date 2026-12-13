package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.CompletableSource;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import java.util.concurrent.atomic.AtomicReference;

public final class ObservableConcatWithCompletable<T> extends AbstractObservableWithUpstream<T, T> {
   final CompletableSource other;

   public ObservableConcatWithCompletable(Observable<T> source, CompletableSource other) {
      super(source);
      this.other = other;
   }

   @Override
   protected void subscribeActual(Observer<? super T> observer) {
      this.source.subscribe(new ObservableConcatWithCompletable.ConcatWithObserver<>(observer, this.other));
   }

   static final class ConcatWithObserver<T> extends AtomicReference<Disposable> implements Observer<T>, CompletableObserver, Disposable {
      private static final long serialVersionUID = -1953724749712440952L;
      final Observer<? super T> downstream;
      CompletableSource other;
      boolean inCompletable;

      ConcatWithObserver(Observer<? super T> actual, CompletableSource other) {
         this.downstream = actual;
         this.other = other;
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.setOnce(this, d) && !this.inCompletable) {
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onNext(T t) {
         this.downstream.onNext(t);
      }

      @Override
      public void onError(Throwable e) {
         this.downstream.onError(e);
      }

      @Override
      public void onComplete() {
         if (this.inCompletable) {
            this.downstream.onComplete();
         } else {
            this.inCompletable = true;
            DisposableHelper.replace(this, null);
            CompletableSource cs = this.other;
            this.other = null;
            cs.subscribe(this);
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
