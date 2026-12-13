package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Action;

public final class SingleDoOnTerminate<T> extends Single<T> {
   final SingleSource<T> source;
   final Action onTerminate;

   public SingleDoOnTerminate(SingleSource<T> source, Action onTerminate) {
      this.source = source;
      this.onTerminate = onTerminate;
   }

   @Override
   protected void subscribeActual(final SingleObserver<? super T> observer) {
      this.source.subscribe(new SingleDoOnTerminate.DoOnTerminate(observer));
   }

   final class DoOnTerminate implements SingleObserver<T> {
      final SingleObserver<? super T> downstream;

      DoOnTerminate(SingleObserver<? super T> observer) {
         this.downstream = observer;
      }

      @Override
      public void onSubscribe(Disposable d) {
         this.downstream.onSubscribe(d);
      }

      @Override
      public void onSuccess(T value) {
         try {
            SingleDoOnTerminate.this.onTerminate.run();
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.downstream.onError(ex);
            return;
         }

         this.downstream.onSuccess(value);
      }

      @Override
      public void onError(Throwable e) {
         try {
            SingleDoOnTerminate.this.onTerminate.run();
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            e = new CompositeException(e, ex);
         }

         this.downstream.onError(e);
      }
   }
}
