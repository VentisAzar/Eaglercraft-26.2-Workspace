package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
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
import java.util.concurrent.atomic.AtomicBoolean;

public final class ObservableUsing<T, D> extends Observable<T> {
   final Supplier<? extends D> resourceSupplier;
   final Function<? super D, ? extends ObservableSource<? extends T>> sourceSupplier;
   final Consumer<? super D> disposer;
   final boolean eager;

   public ObservableUsing(
      Supplier<? extends D> resourceSupplier,
      Function<? super D, ? extends ObservableSource<? extends T>> sourceSupplier,
      Consumer<? super D> disposer,
      boolean eager
   ) {
      this.resourceSupplier = resourceSupplier;
      this.sourceSupplier = sourceSupplier;
      this.disposer = disposer;
      this.eager = eager;
   }

   @Override
   public void subscribeActual(Observer<? super T> observer) {
      D resource;
      try {
         resource = (D)this.resourceSupplier.get();
      } catch (Throwable e) {
         Exceptions.throwIfFatal(e);
         EmptyDisposable.error(e, observer);
         return;
      }

      ObservableSource<? extends T> source;
      try {
         source = Objects.requireNonNull(
            (ObservableSource<? extends T>)this.sourceSupplier.apply(resource), "The sourceSupplier returned a null ObservableSource"
         );
      } catch (Throwable e) {
         Exceptions.throwIfFatal(e);

         try {
            this.disposer.accept(resource);
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            EmptyDisposable.error(new CompositeException(e, ex), observer);
            return;
         }

         EmptyDisposable.error(e, observer);
         return;
      }

      ObservableUsing.UsingObserver<T, D> us = new ObservableUsing.UsingObserver<>(observer, resource, this.disposer, this.eager);
      source.subscribe(us);
   }

   static final class UsingObserver<T, D> extends AtomicBoolean implements Observer<T>, Disposable {
      private static final long serialVersionUID = 5904473792286235046L;
      final Observer<? super T> downstream;
      final D resource;
      final Consumer<? super D> disposer;
      final boolean eager;
      Disposable upstream;

      UsingObserver(Observer<? super T> actual, D resource, Consumer<? super D> disposer, boolean eager) {
         this.downstream = actual;
         this.resource = resource;
         this.disposer = disposer;
         this.eager = eager;
      }

      @Override
      public void onSubscribe(Disposable d) {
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
         if (this.eager) {
            if (this.compareAndSet(false, true)) {
               try {
                  this.disposer.accept(this.resource);
               } catch (Throwable e) {
                  Exceptions.throwIfFatal(e);
                  t = new CompositeException(t, e);
               }
            }

            this.downstream.onError(t);
         } else {
            this.downstream.onError(t);
            this.disposeResource();
         }
      }

      @Override
      public void onComplete() {
         if (this.eager) {
            if (this.compareAndSet(false, true)) {
               try {
                  this.disposer.accept(this.resource);
               } catch (Throwable e) {
                  Exceptions.throwIfFatal(e);
                  this.downstream.onError(e);
                  return;
               }
            }

            this.downstream.onComplete();
         } else {
            this.downstream.onComplete();
            this.disposeResource();
         }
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
         return this.get();
      }

      void disposeResource() {
         if (this.compareAndSet(false, true)) {
            try {
               this.disposer.accept(this.resource);
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               RxJavaPlugins.onError(e);
            }
         }
      }
   }
}
