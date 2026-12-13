package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.MaybeEmitter;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeOnSubscribe;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Cancellable;
import io.reactivex.rxjava3.internal.disposables.CancellableDisposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicReference;

public final class MaybeCreate<T> extends Maybe<T> {
   final MaybeOnSubscribe<T> source;

   public MaybeCreate(MaybeOnSubscribe<T> source) {
      this.source = source;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      MaybeCreate.Emitter<T> parent = new MaybeCreate.Emitter<>(observer);
      observer.onSubscribe(parent);

      try {
         this.source.subscribe(parent);
      } catch (Throwable ex) {
         Exceptions.throwIfFatal(ex);
         parent.onError(ex);
      }
   }

   static final class Emitter<T> extends AtomicReference<Disposable> implements MaybeEmitter<T>, Disposable {
      final MaybeObserver<? super T> downstream;
      private static final long serialVersionUID = -2467358622224974244L;

      Emitter(MaybeObserver<? super T> downstream) {
         this.downstream = downstream;
      }

      @Override
      public void onSuccess(T value) {
         if (this.get() != DisposableHelper.DISPOSED) {
            Disposable d = this.getAndSet(DisposableHelper.DISPOSED);
            if (d != DisposableHelper.DISPOSED) {
               try {
                  if (value == null) {
                     this.downstream.onError(ExceptionHelper.createNullPointerException("onSuccess called with a null value."));
                  } else {
                     this.downstream.onSuccess(value);
                  }
               } finally {
                  if (d != null) {
                     d.dispose();
                  }
               }
            }
         }
      }

      @Override
      public void onError(Throwable t) {
         if (!this.tryOnError(t)) {
            RxJavaPlugins.onError(t);
         }
      }

      @Override
      public boolean tryOnError(Throwable t) {
         if (t == null) {
            t = ExceptionHelper.createNullPointerException("onError called with a null Throwable.");
         }

         if (this.get() != DisposableHelper.DISPOSED) {
            Disposable d = this.getAndSet(DisposableHelper.DISPOSED);
            if (d != DisposableHelper.DISPOSED) {
               try {
                  this.downstream.onError(t);
               } finally {
                  if (d != null) {
                     d.dispose();
                  }
               }

               return true;
            }
         }

         return false;
      }

      @Override
      public void onComplete() {
         if (this.get() != DisposableHelper.DISPOSED) {
            Disposable d = this.getAndSet(DisposableHelper.DISPOSED);
            if (d != DisposableHelper.DISPOSED) {
               try {
                  this.downstream.onComplete();
               } finally {
                  if (d != null) {
                     d.dispose();
                  }
               }
            }
         }
      }

      @Override
      public void setDisposable(Disposable d) {
         DisposableHelper.set(this, d);
      }

      @Override
      public void setCancellable(Cancellable c) {
         this.setDisposable(new CancellableDisposable(c));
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
      public String toString() {
         return String.format("%s{%s}", this.getClass().getSimpleName(), super.toString());
      }
   }
}
