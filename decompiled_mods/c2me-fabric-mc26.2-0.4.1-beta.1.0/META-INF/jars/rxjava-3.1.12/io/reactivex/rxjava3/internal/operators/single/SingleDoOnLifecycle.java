package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Action;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;

public final class SingleDoOnLifecycle<T> extends Single<T> {
   final Single<T> source;
   final Consumer<? super Disposable> onSubscribe;
   final Action onDispose;

   public SingleDoOnLifecycle(Single<T> upstream, Consumer<? super Disposable> onSubscribe, Action onDispose) {
      this.source = upstream;
      this.onSubscribe = onSubscribe;
      this.onDispose = onDispose;
   }

   @Override
   protected void subscribeActual(SingleObserver<? super T> observer) {
      this.source.subscribe(new SingleDoOnLifecycle.SingleLifecycleObserver<>(observer, this.onSubscribe, this.onDispose));
   }

   static final class SingleLifecycleObserver<T> implements SingleObserver<T>, Disposable {
      final SingleObserver<? super T> downstream;
      final Consumer<? super Disposable> onSubscribe;
      final Action onDispose;
      Disposable upstream;

      SingleLifecycleObserver(SingleObserver<? super T> downstream, Consumer<? super Disposable> onSubscribe, Action onDispose) {
         this.downstream = downstream;
         this.onSubscribe = onSubscribe;
         this.onDispose = onDispose;
      }

      @Override
      public void onSubscribe(@NonNull Disposable d) {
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
      public void onSuccess(@NonNull T t) {
         if (this.upstream != DisposableHelper.DISPOSED) {
            this.upstream = DisposableHelper.DISPOSED;
            this.downstream.onSuccess(t);
         }
      }

      @Override
      public void onError(@NonNull Throwable e) {
         if (this.upstream != DisposableHelper.DISPOSED) {
            this.upstream = DisposableHelper.DISPOSED;
            this.downstream.onError(e);
         } else {
            RxJavaPlugins.onError(e);
         }
      }

      @Override
      public void dispose() {
         try {
            this.onDispose.run();
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            RxJavaPlugins.onError(e);
         }

         this.upstream.dispose();
         this.upstream = DisposableHelper.DISPOSED;
      }

      @Override
      public boolean isDisposed() {
         return this.upstream.isDisposed();
      }
   }
}
