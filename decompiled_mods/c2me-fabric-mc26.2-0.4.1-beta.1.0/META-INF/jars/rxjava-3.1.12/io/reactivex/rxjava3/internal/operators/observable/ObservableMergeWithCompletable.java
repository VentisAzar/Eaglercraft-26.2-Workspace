package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.CompletableSource;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.internal.util.HalfSerializer;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class ObservableMergeWithCompletable<T> extends AbstractObservableWithUpstream<T, T> {
   final CompletableSource other;

   public ObservableMergeWithCompletable(Observable<T> source, CompletableSource other) {
      super(source);
      this.other = other;
   }

   @Override
   protected void subscribeActual(Observer<? super T> observer) {
      ObservableMergeWithCompletable.MergeWithObserver<T> parent = new ObservableMergeWithCompletable.MergeWithObserver<>(observer);
      observer.onSubscribe(parent);
      this.source.subscribe(parent);
      this.other.subscribe(parent.otherObserver);
   }

   static final class MergeWithObserver<T> extends AtomicInteger implements Observer<T>, Disposable {
      private static final long serialVersionUID = -4592979584110982903L;
      final Observer<? super T> downstream;
      final AtomicReference<Disposable> mainDisposable;
      final ObservableMergeWithCompletable.MergeWithObserver.OtherObserver otherObserver;
      final AtomicThrowable errors;
      volatile boolean mainDone;
      volatile boolean otherDone;

      MergeWithObserver(Observer<? super T> downstream) {
         this.downstream = downstream;
         this.mainDisposable = new AtomicReference<>();
         this.otherObserver = new ObservableMergeWithCompletable.MergeWithObserver.OtherObserver(this);
         this.errors = new AtomicThrowable();
      }

      @Override
      public void onSubscribe(Disposable d) {
         DisposableHelper.setOnce(this.mainDisposable, d);
      }

      @Override
      public void onNext(T t) {
         HalfSerializer.onNext(this.downstream, t, this, this.errors);
      }

      @Override
      public void onError(Throwable ex) {
         DisposableHelper.dispose(this.otherObserver);
         HalfSerializer.onError(this.downstream, ex, this, this.errors);
      }

      @Override
      public void onComplete() {
         this.mainDone = true;
         if (this.otherDone) {
            HalfSerializer.onComplete(this.downstream, this, this.errors);
         }
      }

      @Override
      public boolean isDisposed() {
         return DisposableHelper.isDisposed(this.mainDisposable.get());
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this.mainDisposable);
         DisposableHelper.dispose(this.otherObserver);
         this.errors.tryTerminateAndReport();
      }

      void otherError(Throwable ex) {
         DisposableHelper.dispose(this.mainDisposable);
         HalfSerializer.onError(this.downstream, ex, this, this.errors);
      }

      void otherComplete() {
         this.otherDone = true;
         if (this.mainDone) {
            HalfSerializer.onComplete(this.downstream, this, this.errors);
         }
      }

      static final class OtherObserver extends AtomicReference<Disposable> implements CompletableObserver {
         private static final long serialVersionUID = -2935427570954647017L;
         final ObservableMergeWithCompletable.MergeWithObserver<?> parent;

         OtherObserver(ObservableMergeWithCompletable.MergeWithObserver<?> parent) {
            this.parent = parent;
         }

         @Override
         public void onSubscribe(Disposable d) {
            DisposableHelper.setOnce(this, d);
         }

         @Override
         public void onError(Throwable e) {
            this.parent.otherError(e);
         }

         @Override
         public void onComplete() {
            this.parent.otherComplete();
         }
      }
   }
}
