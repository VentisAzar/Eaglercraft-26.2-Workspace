package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;

public final class SingleDoAfterSuccess<T> extends Single<T> {
   final SingleSource<T> source;
   final Consumer<? super T> onAfterSuccess;

   public SingleDoAfterSuccess(SingleSource<T> source, Consumer<? super T> onAfterSuccess) {
      this.source = source;
      this.onAfterSuccess = onAfterSuccess;
   }

   @Override
   protected void subscribeActual(SingleObserver<? super T> observer) {
      this.source.subscribe(new SingleDoAfterSuccess.DoAfterObserver<>(observer, this.onAfterSuccess));
   }

   static final class DoAfterObserver<T> implements SingleObserver<T>, Disposable {
      final SingleObserver<? super T> downstream;
      final Consumer<? super T> onAfterSuccess;
      Disposable upstream;

      DoAfterObserver(SingleObserver<? super T> actual, Consumer<? super T> onAfterSuccess) {
         this.downstream = actual;
         this.onAfterSuccess = onAfterSuccess;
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

         try {
            this.onAfterSuccess.accept(t);
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            RxJavaPlugins.onError(ex);
         }
      }

      @Override
      public void onError(Throwable e) {
         this.downstream.onError(e);
      }

      @Override
      public void dispose() {
         this.upstream.dispose();
      }

      @Override
      public boolean isDisposed() {
         return this.upstream.isDisposed();
      }
   }
}
