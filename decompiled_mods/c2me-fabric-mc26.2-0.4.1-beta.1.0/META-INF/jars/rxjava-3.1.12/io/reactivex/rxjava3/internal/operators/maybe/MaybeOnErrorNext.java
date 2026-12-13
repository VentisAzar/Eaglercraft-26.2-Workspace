package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

public final class MaybeOnErrorNext<T> extends AbstractMaybeWithUpstream<T, T> {
   final Function<? super Throwable, ? extends MaybeSource<? extends T>> resumeFunction;

   public MaybeOnErrorNext(MaybeSource<T> source, Function<? super Throwable, ? extends MaybeSource<? extends T>> resumeFunction) {
      super(source);
      this.resumeFunction = resumeFunction;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      this.source.subscribe(new MaybeOnErrorNext.OnErrorNextMaybeObserver<>(observer, this.resumeFunction));
   }

   static final class OnErrorNextMaybeObserver<T> extends AtomicReference<Disposable> implements MaybeObserver<T>, Disposable {
      private static final long serialVersionUID = 2026620218879969836L;
      final MaybeObserver<? super T> downstream;
      final Function<? super Throwable, ? extends MaybeSource<? extends T>> resumeFunction;

      OnErrorNextMaybeObserver(MaybeObserver<? super T> actual, Function<? super Throwable, ? extends MaybeSource<? extends T>> resumeFunction) {
         this.downstream = actual;
         this.resumeFunction = resumeFunction;
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this);
      }

      @Override
      public boolean isDisposed() {
         return DisposableHelper.isDisposed(this.get());
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.setOnce(this, d)) {
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onSuccess(T value) {
         this.downstream.onSuccess(value);
      }

      @Override
      public void onError(Throwable e) {
         MaybeSource<? extends T> m;
         try {
            m = Objects.requireNonNull((MaybeSource<? extends T>)this.resumeFunction.apply(e), "The resumeFunction returned a null MaybeSource");
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.downstream.onError(new CompositeException(e, ex));
            return;
         }

         DisposableHelper.replace(this, null);
         m.subscribe(new MaybeOnErrorNext.OnErrorNextMaybeObserver.NextMaybeObserver<>(this.downstream, this));
      }

      @Override
      public void onComplete() {
         this.downstream.onComplete();
      }

      static final class NextMaybeObserver<T> implements MaybeObserver<T> {
         final MaybeObserver<? super T> downstream;
         final AtomicReference<Disposable> upstream;

         NextMaybeObserver(MaybeObserver<? super T> actual, AtomicReference<Disposable> d) {
            this.downstream = actual;
            this.upstream = d;
         }

         @Override
         public void onSubscribe(Disposable d) {
            DisposableHelper.setOnce(this.upstream, d);
         }

         @Override
         public void onSuccess(T value) {
            this.downstream.onSuccess(value);
         }

         @Override
         public void onError(Throwable e) {
            this.downstream.onError(e);
         }

         @Override
         public void onComplete() {
            this.downstream.onComplete();
         }
      }
   }
}
