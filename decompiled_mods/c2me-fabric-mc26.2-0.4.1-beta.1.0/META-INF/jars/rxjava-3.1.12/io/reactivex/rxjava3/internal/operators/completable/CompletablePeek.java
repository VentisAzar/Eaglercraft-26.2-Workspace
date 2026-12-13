package io.reactivex.rxjava3.internal.operators.completable;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.CompletableSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Action;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;

public final class CompletablePeek extends Completable {
   final CompletableSource source;
   final Consumer<? super Disposable> onSubscribe;
   final Consumer<? super Throwable> onError;
   final Action onComplete;
   final Action onTerminate;
   final Action onAfterTerminate;
   final Action onDispose;

   public CompletablePeek(
      CompletableSource source,
      Consumer<? super Disposable> onSubscribe,
      Consumer<? super Throwable> onError,
      Action onComplete,
      Action onTerminate,
      Action onAfterTerminate,
      Action onDispose
   ) {
      this.source = source;
      this.onSubscribe = onSubscribe;
      this.onError = onError;
      this.onComplete = onComplete;
      this.onTerminate = onTerminate;
      this.onAfterTerminate = onAfterTerminate;
      this.onDispose = onDispose;
   }

   @Override
   protected void subscribeActual(final CompletableObserver observer) {
      this.source.subscribe(new CompletablePeek.CompletableObserverImplementation(observer));
   }

   final class CompletableObserverImplementation implements CompletableObserver, Disposable {
      final CompletableObserver downstream;
      Disposable upstream;

      CompletableObserverImplementation(CompletableObserver downstream) {
         this.downstream = downstream;
      }

      @Override
      public void onSubscribe(final Disposable d) {
         try {
            CompletablePeek.this.onSubscribe.accept(d);
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            d.dispose();
            this.upstream = DisposableHelper.DISPOSED;
            EmptyDisposable.error(ex, this.downstream);
            return;
         }

         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onError(Throwable e) {
         if (this.upstream == DisposableHelper.DISPOSED) {
            RxJavaPlugins.onError(e);
         } else {
            try {
               CompletablePeek.this.onError.accept(e);
               CompletablePeek.this.onTerminate.run();
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               e = new CompositeException(e, ex);
            }

            this.downstream.onError(e);
            this.doAfter();
         }
      }

      @Override
      public void onComplete() {
         if (this.upstream != DisposableHelper.DISPOSED) {
            try {
               CompletablePeek.this.onComplete.run();
               CompletablePeek.this.onTerminate.run();
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.downstream.onError(e);
               return;
            }

            this.downstream.onComplete();
            this.doAfter();
         }
      }

      void doAfter() {
         try {
            CompletablePeek.this.onAfterTerminate.run();
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            RxJavaPlugins.onError(ex);
         }
      }

      @Override
      public void dispose() {
         try {
            CompletablePeek.this.onDispose.run();
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            RxJavaPlugins.onError(e);
         }

         this.upstream.dispose();
      }

      @Override
      public boolean isDisposed() {
         return this.upstream.isDisposed();
      }
   }
}
