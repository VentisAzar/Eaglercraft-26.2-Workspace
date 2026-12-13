package io.reactivex.rxjava3.internal.observers;

import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Action;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;

public final class DisposableLambdaObserver<T> implements Observer<T>, Disposable {
   final Observer<? super T> downstream;
   final Consumer<? super Disposable> onSubscribe;
   final Action onDispose;
   Disposable upstream;

   public DisposableLambdaObserver(Observer<? super T> actual, Consumer<? super Disposable> onSubscribe, Action onDispose) {
      this.downstream = actual;
      this.onSubscribe = onSubscribe;
      this.onDispose = onDispose;
   }

   @Override
   public void onSubscribe(Disposable d) {
      try {
         this.onSubscribe.accept(d);
      } catch (Throwable e) {
         Exceptions.throwIfFatal(e);
         d.dispose();
         this.upstream = DisposableHelper.DISPOSED;
         EmptyDisposable.error(e, this.downstream);
         return;
      }

      if (DisposableHelper.validate(this.upstream, d)) {
         this.upstream = d;
         this.downstream.onSubscribe(this);
      }
   }

   @Override
   public void onNext(T t) {
      this.downstream.onNext(t);
   }

   @Override
   public void onError(Throwable t) {
      if (this.upstream != DisposableHelper.DISPOSED) {
         this.upstream = DisposableHelper.DISPOSED;
         this.downstream.onError(t);
      } else {
         RxJavaPlugins.onError(t);
      }
   }

   @Override
   public void onComplete() {
      if (this.upstream != DisposableHelper.DISPOSED) {
         this.upstream = DisposableHelper.DISPOSED;
         this.downstream.onComplete();
      }
   }

   @Override
   public void dispose() {
      Disposable d = this.upstream;
      if (d != DisposableHelper.DISPOSED) {
         this.upstream = DisposableHelper.DISPOSED;

         try {
            this.onDispose.run();
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            RxJavaPlugins.onError(e);
         }

         d.dispose();
      }
   }

   @Override
   public boolean isDisposed() {
      return this.upstream.isDisposed();
   }
}
