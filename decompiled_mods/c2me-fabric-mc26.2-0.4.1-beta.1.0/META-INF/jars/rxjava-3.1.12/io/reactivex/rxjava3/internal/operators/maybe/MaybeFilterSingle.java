package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Predicate;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;

public final class MaybeFilterSingle<T> extends Maybe<T> {
   final SingleSource<T> source;
   final Predicate<? super T> predicate;

   public MaybeFilterSingle(SingleSource<T> source, Predicate<? super T> predicate) {
      this.source = source;
      this.predicate = predicate;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      this.source.subscribe(new MaybeFilterSingle.FilterMaybeObserver<>(observer, this.predicate));
   }

   static final class FilterMaybeObserver<T> implements SingleObserver<T>, Disposable {
      final MaybeObserver<? super T> downstream;
      final Predicate<? super T> predicate;
      Disposable upstream;

      FilterMaybeObserver(MaybeObserver<? super T> actual, Predicate<? super T> predicate) {
         this.downstream = actual;
         this.predicate = predicate;
      }

      @Override
      public void dispose() {
         Disposable d = this.upstream;
         this.upstream = DisposableHelper.DISPOSED;
         d.dispose();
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
         boolean b;
         try {
            b = this.predicate.test(value);
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.downstream.onError(ex);
            return;
         }

         if (b) {
            this.downstream.onSuccess(value);
         } else {
            this.downstream.onComplete();
         }
      }

      @Override
      public void onError(Throwable e) {
         this.downstream.onError(e);
      }
   }
}
