package io.reactivex.rxjava3.internal.operators.completable;

import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.CompletableSource;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import java.util.Objects;

public final class CompletableOnErrorReturn<T> extends Maybe<T> {
   final CompletableSource source;
   final Function<? super Throwable, ? extends T> valueSupplier;

   public CompletableOnErrorReturn(CompletableSource source, Function<? super Throwable, ? extends T> valueSupplier) {
      this.source = source;
      this.valueSupplier = valueSupplier;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      this.source.subscribe(new CompletableOnErrorReturn.OnErrorReturnMaybeObserver<>(observer, this.valueSupplier));
   }

   static final class OnErrorReturnMaybeObserver<T> implements CompletableObserver, Disposable {
      final MaybeObserver<? super T> downstream;
      final Function<? super Throwable, ? extends T> itemSupplier;
      Disposable upstream;

      OnErrorReturnMaybeObserver(MaybeObserver<? super T> actual, Function<? super Throwable, ? extends T> itemSupplier) {
         this.downstream = actual;
         this.itemSupplier = itemSupplier;
      }

      @Override
      public void dispose() {
         this.upstream.dispose();
      }

      @Override
      public boolean isDisposed() {
         return this.upstream.isDisposed();
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onError(Throwable e) {
         T v;
         try {
            v = Objects.requireNonNull((T)this.itemSupplier.apply(e), "The itemSupplier returned a null value");
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.downstream.onError(new CompositeException(e, ex));
            return;
         }

         this.downstream.onSuccess(v);
      }

      @Override
      public void onComplete() {
         this.downstream.onComplete();
      }
   }
}
