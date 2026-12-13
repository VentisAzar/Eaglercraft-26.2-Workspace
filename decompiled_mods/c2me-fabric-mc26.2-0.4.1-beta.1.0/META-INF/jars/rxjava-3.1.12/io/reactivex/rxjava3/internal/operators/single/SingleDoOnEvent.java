package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.BiConsumer;

public final class SingleDoOnEvent<T> extends Single<T> {
   final SingleSource<T> source;
   final BiConsumer<? super T, ? super Throwable> onEvent;

   public SingleDoOnEvent(SingleSource<T> source, BiConsumer<? super T, ? super Throwable> onEvent) {
      this.source = source;
      this.onEvent = onEvent;
   }

   @Override
   protected void subscribeActual(final SingleObserver<? super T> observer) {
      this.source.subscribe(new SingleDoOnEvent.DoOnEvent(observer));
   }

   final class DoOnEvent implements SingleObserver<T> {
      private final SingleObserver<? super T> downstream;

      DoOnEvent(SingleObserver<? super T> observer) {
         this.downstream = observer;
      }

      @Override
      public void onSubscribe(Disposable d) {
         this.downstream.onSubscribe(d);
      }

      @Override
      public void onSuccess(T value) {
         try {
            SingleDoOnEvent.this.onEvent.accept(value, null);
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
            SingleDoOnEvent.this.onEvent.accept(null, e);
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            e = new CompositeException(e, ex);
         }

         this.downstream.onError(e);
      }
   }
}
