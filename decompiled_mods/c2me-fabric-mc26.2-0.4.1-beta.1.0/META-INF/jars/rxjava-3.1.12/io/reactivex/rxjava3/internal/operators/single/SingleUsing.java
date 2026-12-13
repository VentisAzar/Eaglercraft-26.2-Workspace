package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

public final class SingleUsing<T, U> extends Single<T> {
   final Supplier<U> resourceSupplier;
   final Function<? super U, ? extends SingleSource<? extends T>> singleFunction;
   final Consumer<? super U> disposer;
   final boolean eager;

   public SingleUsing(
      Supplier<U> resourceSupplier, Function<? super U, ? extends SingleSource<? extends T>> singleFunction, Consumer<? super U> disposer, boolean eager
   ) {
      this.resourceSupplier = resourceSupplier;
      this.singleFunction = singleFunction;
      this.disposer = disposer;
      this.eager = eager;
   }

   @Override
   protected void subscribeActual(final SingleObserver<? super T> observer) {
      U resource;
      try {
         resource = this.resourceSupplier.get();
      } catch (Throwable ex) {
         Exceptions.throwIfFatal(ex);
         EmptyDisposable.error(ex, observer);
         return;
      }

      SingleSource<? extends T> source;
      try {
         source = Objects.requireNonNull((SingleSource<? extends T>)this.singleFunction.apply(resource), "The singleFunction returned a null SingleSource");
      } catch (Throwable var9) {
         Throwable ex = var9;
         Exceptions.throwIfFatal(var9);
         if (this.eager) {
            try {
               this.disposer.accept(resource);
            } catch (Throwable exc) {
               Exceptions.throwIfFatal(exc);
               ex = new CompositeException(var9, exc);
            }
         }

         EmptyDisposable.error(ex, observer);
         if (!this.eager) {
            try {
               this.disposer.accept(resource);
            } catch (Throwable exc) {
               Exceptions.throwIfFatal(exc);
               RxJavaPlugins.onError(exc);
            }
         }

         return;
      }

      source.subscribe(new SingleUsing.UsingSingleObserver<>(observer, resource, this.eager, this.disposer));
   }

   static final class UsingSingleObserver<T, U> extends AtomicReference<Object> implements SingleObserver<T>, Disposable {
      private static final long serialVersionUID = -5331524057054083935L;
      final SingleObserver<? super T> downstream;
      final Consumer<? super U> disposer;
      final boolean eager;
      Disposable upstream;

      UsingSingleObserver(SingleObserver<? super T> actual, U resource, boolean eager, Consumer<? super U> disposer) {
         super(resource);
         this.downstream = actual;
         this.eager = eager;
         this.disposer = disposer;
      }

      @Override
      public void dispose() {
         if (this.eager) {
            this.disposeResource();
            this.upstream.dispose();
            this.upstream = DisposableHelper.DISPOSED;
         } else {
            this.upstream.dispose();
            this.upstream = DisposableHelper.DISPOSED;
            this.disposeResource();
         }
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
         if (this.eager) {
            Object u = this.getAndSet(this);
            if (u == this) {
               return;
            }

            try {
               this.disposer.accept((U)u);
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               this.downstream.onError(ex);
               return;
            }
         }

         this.downstream.onSuccess(value);
         if (!this.eager) {
            this.disposeResource();
         }
      }

      @Override
      public void onError(Throwable e) {
         this.upstream = DisposableHelper.DISPOSED;
         if (this.eager) {
            Object u = this.getAndSet(this);
            if (u == this) {
               return;
            }

            try {
               this.disposer.accept((U)u);
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               e = new CompositeException(e, ex);
            }
         }

         this.downstream.onError(e);
         if (!this.eager) {
            this.disposeResource();
         }
      }

      void disposeResource() {
         Object u = this.getAndSet(this);
         if (u != this) {
            try {
               this.disposer.accept((U)u);
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               RxJavaPlugins.onError(ex);
            }
         }
      }
   }
}
