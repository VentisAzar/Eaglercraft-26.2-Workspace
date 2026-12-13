package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.BiConsumer;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;

public final class MaybeDoOnEvent<T> extends AbstractMaybeWithUpstream<T, T> {
   final BiConsumer<? super T, ? super Throwable> onEvent;

   public MaybeDoOnEvent(MaybeSource<T> source, BiConsumer<? super T, ? super Throwable> onEvent) {
      super(source);
      this.onEvent = onEvent;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      this.source.subscribe(new MaybeDoOnEvent.DoOnEventMaybeObserver<>(observer, this.onEvent));
   }

   static final class DoOnEventMaybeObserver<T> implements MaybeObserver<T>, Disposable {
      final MaybeObserver<? super T> downstream;
      final BiConsumer<? super T, ? super Throwable> onEvent;
      Disposable upstream;

      DoOnEventMaybeObserver(MaybeObserver<? super T> actual, BiConsumer<? super T, ? super Throwable> onEvent) {
         this.downstream = actual;
         this.onEvent = onEvent;
      }

      @Override
      public void dispose() {
         this.upstream.dispose();
         this.upstream = DisposableHelper.DISPOSED;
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
         this.upstream = DisposableHelper.DISPOSED;

         try {
            this.onEvent.accept(value, null);
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.downstream.onError(ex);
            return;
         }

         this.downstream.onSuccess(value);
      }

      @Override
      public void onError(Throwable e) {
         this.upstream = DisposableHelper.DISPOSED;

         try {
            this.onEvent.accept(null, e);
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            e = new CompositeException(e, ex);
         }

         this.downstream.onError(e);
      }

      @Override
      public void onComplete() {
         this.upstream = DisposableHelper.DISPOSED;

         try {
            this.onEvent.accept(null, null);
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.downstream.onError(ex);
            return;
         }

         this.downstream.onComplete();
      }
   }
}
