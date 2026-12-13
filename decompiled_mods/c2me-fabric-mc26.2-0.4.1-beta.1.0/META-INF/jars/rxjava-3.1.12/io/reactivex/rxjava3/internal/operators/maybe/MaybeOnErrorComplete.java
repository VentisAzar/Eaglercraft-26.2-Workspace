package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Predicate;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;

public final class MaybeOnErrorComplete<T> extends AbstractMaybeWithUpstream<T, T> {
   final Predicate<? super Throwable> predicate;

   public MaybeOnErrorComplete(MaybeSource<T> source, Predicate<? super Throwable> predicate) {
      super(source);
      this.predicate = predicate;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      this.source.subscribe(new MaybeOnErrorComplete.OnErrorCompleteMultiObserver<>(observer, this.predicate));
   }

   public static final class OnErrorCompleteMultiObserver<T> implements MaybeObserver<T>, SingleObserver<T>, Disposable {
      final MaybeObserver<? super T> downstream;
      final Predicate<? super Throwable> predicate;
      Disposable upstream;

      public OnErrorCompleteMultiObserver(MaybeObserver<? super T> actual, Predicate<? super Throwable> predicate) {
         this.downstream = actual;
         this.predicate = predicate;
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
         boolean b;
         try {
            b = this.predicate.test(e);
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.downstream.onError(new CompositeException(e, ex));
            return;
         }

         if (b) {
            this.downstream.onComplete();
         } else {
            this.downstream.onError(e);
         }
      }

      @Override
      public void onComplete() {
         this.downstream.onComplete();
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
