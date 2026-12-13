package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.BiFunction;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

public final class SingleFlatMapBiSelector<T, U, R> extends Single<R> {
   final SingleSource<T> source;
   final Function<? super T, ? extends SingleSource<? extends U>> mapper;
   final BiFunction<? super T, ? super U, ? extends R> resultSelector;

   public SingleFlatMapBiSelector(
      SingleSource<T> source, Function<? super T, ? extends SingleSource<? extends U>> mapper, BiFunction<? super T, ? super U, ? extends R> resultSelector
   ) {
      this.source = source;
      this.mapper = mapper;
      this.resultSelector = resultSelector;
   }

   @Override
   protected void subscribeActual(SingleObserver<? super R> observer) {
      this.source.subscribe(new SingleFlatMapBiSelector.FlatMapBiMainObserver<>(observer, this.mapper, this.resultSelector));
   }

   static final class FlatMapBiMainObserver<T, U, R> implements SingleObserver<T>, Disposable {
      final Function<? super T, ? extends SingleSource<? extends U>> mapper;
      final SingleFlatMapBiSelector.FlatMapBiMainObserver.InnerObserver<T, U, R> inner;

      FlatMapBiMainObserver(
         SingleObserver<? super R> actual,
         Function<? super T, ? extends SingleSource<? extends U>> mapper,
         BiFunction<? super T, ? super U, ? extends R> resultSelector
      ) {
         this.inner = new SingleFlatMapBiSelector.FlatMapBiMainObserver.InnerObserver<>(actual, resultSelector);
         this.mapper = mapper;
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this.inner);
      }

      @Override
      public boolean isDisposed() {
         return DisposableHelper.isDisposed(this.inner.get());
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.setOnce(this.inner, d)) {
            this.inner.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onSuccess(T value) {
         SingleSource<? extends U> next;
         try {
            next = Objects.requireNonNull((SingleSource<? extends U>)this.mapper.apply(value), "The mapper returned a null MaybeSource");
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.inner.downstream.onError(ex);
            return;
         }

         if (DisposableHelper.replace(this.inner, null)) {
            this.inner.value = value;
            next.subscribe(this.inner);
         }
      }

      @Override
      public void onError(Throwable e) {
         this.inner.downstream.onError(e);
      }

      static final class InnerObserver<T, U, R> extends AtomicReference<Disposable> implements SingleObserver<U> {
         private static final long serialVersionUID = -2897979525538174559L;
         final SingleObserver<? super R> downstream;
         final BiFunction<? super T, ? super U, ? extends R> resultSelector;
         T value;

         InnerObserver(SingleObserver<? super R> actual, BiFunction<? super T, ? super U, ? extends R> resultSelector) {
            this.downstream = actual;
            this.resultSelector = resultSelector;
         }

         @Override
         public void onSubscribe(Disposable d) {
            DisposableHelper.setOnce(this, d);
         }

         @Override
         public void onSuccess(U value) {
            T t = this.value;
            this.value = null;

            R r;
            try {
               r = Objects.requireNonNull((R)this.resultSelector.apply(t, value), "The resultSelector returned a null value");
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               this.downstream.onError(ex);
               return;
            }

            this.downstream.onSuccess(r);
         }

         @Override
         public void onError(Throwable e) {
            this.downstream.onError(e);
         }
      }
   }
}
