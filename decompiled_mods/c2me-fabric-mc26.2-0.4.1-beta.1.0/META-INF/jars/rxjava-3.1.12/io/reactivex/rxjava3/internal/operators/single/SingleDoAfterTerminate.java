package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Action;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;

public final class SingleDoAfterTerminate<T> extends Single<T> {
   final SingleSource<T> source;
   final Action onAfterTerminate;

   public SingleDoAfterTerminate(SingleSource<T> source, Action onAfterTerminate) {
      this.source = source;
      this.onAfterTerminate = onAfterTerminate;
   }

   @Override
   protected void subscribeActual(SingleObserver<? super T> observer) {
      this.source.subscribe(new SingleDoAfterTerminate.DoAfterTerminateObserver<>(observer, this.onAfterTerminate));
   }

   static final class DoAfterTerminateObserver<T> implements SingleObserver<T>, Disposable {
      final SingleObserver<? super T> downstream;
      final Action onAfterTerminate;
      Disposable upstream;

      DoAfterTerminateObserver(SingleObserver<? super T> actual, Action onAfterTerminate) {
         this.downstream = actual;
         this.onAfterTerminate = onAfterTerminate;
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onSuccess(T t) {
         this.downstream.onSuccess(t);
         this.onAfterTerminate();
      }

      @Override
      public void onError(Throwable e) {
         this.downstream.onError(e);
         this.onAfterTerminate();
      }

      @Override
      public void dispose() {
         this.upstream.dispose();
      }

      @Override
      public boolean isDisposed() {
         return this.upstream.isDisposed();
      }

      private void onAfterTerminate() {
         try {
            this.onAfterTerminate.run();
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            RxJavaPlugins.onError(ex);
         }
      }
   }
}
