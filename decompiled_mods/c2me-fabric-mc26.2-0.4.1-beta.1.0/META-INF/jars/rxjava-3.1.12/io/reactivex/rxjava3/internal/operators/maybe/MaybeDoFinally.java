package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Action;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicInteger;

public final class MaybeDoFinally<T> extends AbstractMaybeWithUpstream<T, T> {
   final Action onFinally;

   public MaybeDoFinally(MaybeSource<T> source, Action onFinally) {
      super(source);
      this.onFinally = onFinally;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      this.source.subscribe(new MaybeDoFinally.DoFinallyObserver<>(observer, this.onFinally));
   }

   static final class DoFinallyObserver<T> extends AtomicInteger implements MaybeObserver<T>, Disposable {
      private static final long serialVersionUID = 4109457741734051389L;
      final MaybeObserver<? super T> downstream;
      final Action onFinally;
      Disposable upstream;

      DoFinallyObserver(MaybeObserver<? super T> actual, Action onFinally) {
         this.downstream = actual;
         this.onFinally = onFinally;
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
         this.runFinally();
      }

      @Override
      public void onError(Throwable t) {
         this.downstream.onError(t);
         this.runFinally();
      }

      @Override
      public void onComplete() {
         this.downstream.onComplete();
         this.runFinally();
      }

      @Override
      public void dispose() {
         this.upstream.dispose();
         this.runFinally();
      }

      @Override
      public boolean isDisposed() {
         return this.upstream.isDisposed();
      }

      void runFinally() {
         if (this.compareAndSet(0, 1)) {
            try {
               this.onFinally.run();
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               RxJavaPlugins.onError(ex);
            }
         }
      }
   }
}
