package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Consumer;

public final class SingleDoOnError<T> extends Single<T> {
   final SingleSource<T> source;
   final Consumer<? super Throwable> onError;

   public SingleDoOnError(SingleSource<T> source, Consumer<? super Throwable> onError) {
      this.source = source;
      this.onError = onError;
   }

   @Override
   protected void subscribeActual(final SingleObserver<? super T> observer) {
      this.source.subscribe(new SingleDoOnError.DoOnError(observer));
   }

   final class DoOnError implements SingleObserver<T> {
      private final SingleObserver<? super T> downstream;

      DoOnError(SingleObserver<? super T> observer) {
         this.downstream = observer;
      }

      @Override
      public void onSubscribe(Disposable d) {
         this.downstream.onSubscribe(d);
      }

      @Override
      public void onSuccess(T value) {
         this.downstream.onSuccess(value);
      }

      @Override
      public void onError(Throwable e) {
         try {
            SingleDoOnError.this.onError.accept(e);
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            e = new CompositeException(e, ex);
         }

         this.downstream.onError(e);
      }
   }
}
