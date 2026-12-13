package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.BiPredicate;

public final class SingleContains<T> extends Single<Boolean> {
   final SingleSource<T> source;
   final Object value;
   final BiPredicate<Object, Object> comparer;

   public SingleContains(SingleSource<T> source, Object value, BiPredicate<Object, Object> comparer) {
      this.source = source;
      this.value = value;
      this.comparer = comparer;
   }

   @Override
   protected void subscribeActual(final SingleObserver<? super Boolean> observer) {
      this.source.subscribe(new SingleContains.ContainsSingleObserver(observer));
   }

   final class ContainsSingleObserver implements SingleObserver<T> {
      private final SingleObserver<? super Boolean> downstream;

      ContainsSingleObserver(SingleObserver<? super Boolean> observer) {
         this.downstream = observer;
      }

      @Override
      public void onSubscribe(Disposable d) {
         this.downstream.onSubscribe(d);
      }

      @Override
      public void onSuccess(T v) {
         boolean b;
         try {
            b = SingleContains.this.comparer.test(v, SingleContains.this.value);
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.downstream.onError(ex);
            return;
         }

         this.downstream.onSuccess(b);
      }

      @Override
      public void onError(Throwable e) {
         this.downstream.onError(e);
      }
   }
}
