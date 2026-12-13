package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import java.util.Objects;

public final class MaybeOnErrorReturn<T> extends AbstractMaybeWithUpstream<T, T> {
   final Function<? super Throwable, ? extends T> itemSupplier;

   public MaybeOnErrorReturn(MaybeSource<T> source, Function<? super Throwable, ? extends T> itemSupplier) {
      super(source);
      this.itemSupplier = itemSupplier;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      this.source.subscribe(new MaybeOnErrorReturn.OnErrorReturnMaybeObserver<>(observer, this.itemSupplier));
   }

   static final class OnErrorReturnMaybeObserver<T> implements MaybeObserver<T>, Disposable {
      final MaybeObserver<? super T> downstream;
      final Function<? super Throwable, ? extends T> itemSupplier;
      Disposable upstream;

      OnErrorReturnMaybeObserver(MaybeObserver<? super T> actual, Function<? super Throwable, ? extends T> valueSupplier) {
         this.downstream = actual;
         this.itemSupplier = valueSupplier;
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
      public void onSuccess(T value) {
         this.downstream.onSuccess(value);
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
