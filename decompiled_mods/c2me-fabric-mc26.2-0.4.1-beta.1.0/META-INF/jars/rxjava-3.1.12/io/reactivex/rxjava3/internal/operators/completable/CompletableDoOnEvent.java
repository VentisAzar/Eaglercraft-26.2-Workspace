package io.reactivex.rxjava3.internal.operators.completable;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.CompletableSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Consumer;

public final class CompletableDoOnEvent extends Completable {
   final CompletableSource source;
   final Consumer<? super Throwable> onEvent;

   public CompletableDoOnEvent(final CompletableSource source, final Consumer<? super Throwable> onEvent) {
      this.source = source;
      this.onEvent = onEvent;
   }

   @Override
   protected void subscribeActual(final CompletableObserver observer) {
      this.source.subscribe(new CompletableDoOnEvent.DoOnEvent(observer));
   }

   final class DoOnEvent implements CompletableObserver {
      private final CompletableObserver observer;

      DoOnEvent(CompletableObserver observer) {
         this.observer = observer;
      }

      @Override
      public void onComplete() {
         try {
            CompletableDoOnEvent.this.onEvent.accept(null);
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            this.observer.onError(e);
            return;
         }

         this.observer.onComplete();
      }

      @Override
      public void onError(Throwable e) {
         try {
            CompletableDoOnEvent.this.onEvent.accept(e);
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            e = new CompositeException(e, ex);
         }

         this.observer.onError(e);
      }

      @Override
      public void onSubscribe(final Disposable d) {
         this.observer.onSubscribe(d);
      }
   }
}
