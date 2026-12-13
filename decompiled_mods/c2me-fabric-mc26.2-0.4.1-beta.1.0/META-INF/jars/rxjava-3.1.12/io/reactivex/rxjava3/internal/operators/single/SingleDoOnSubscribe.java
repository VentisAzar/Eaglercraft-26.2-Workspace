package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;

public final class SingleDoOnSubscribe<T> extends Single<T> {
   final SingleSource<T> source;
   final Consumer<? super Disposable> onSubscribe;

   public SingleDoOnSubscribe(SingleSource<T> source, Consumer<? super Disposable> onSubscribe) {
      this.source = source;
      this.onSubscribe = onSubscribe;
   }

   @Override
   protected void subscribeActual(final SingleObserver<? super T> observer) {
      this.source.subscribe(new SingleDoOnSubscribe.DoOnSubscribeSingleObserver<>(observer, this.onSubscribe));
   }

   static final class DoOnSubscribeSingleObserver<T> implements SingleObserver<T> {
      final SingleObserver<? super T> downstream;
      final Consumer<? super Disposable> onSubscribe;
      boolean done;

      DoOnSubscribeSingleObserver(SingleObserver<? super T> actual, Consumer<? super Disposable> onSubscribe) {
         this.downstream = actual;
         this.onSubscribe = onSubscribe;
      }

      @Override
      public void onSubscribe(Disposable d) {
         try {
            this.onSubscribe.accept(d);
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.done = true;
            d.dispose();
            EmptyDisposable.error(ex, this.downstream);
            return;
         }

         this.downstream.onSubscribe(d);
      }

      @Override
      public void onSuccess(T value) {
         if (!this.done) {
            this.downstream.onSuccess(value);
         }
      }

      @Override
      public void onError(Throwable e) {
         if (this.done) {
            RxJavaPlugins.onError(e);
         } else {
            this.downstream.onError(e);
         }
      }
   }
}
