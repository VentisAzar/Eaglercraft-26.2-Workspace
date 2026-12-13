package io.reactivex.rxjava3.internal.operators.completable;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.CompletableSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Predicate;

public final class CompletableOnErrorComplete extends Completable {
   final CompletableSource source;
   final Predicate<? super Throwable> predicate;

   public CompletableOnErrorComplete(CompletableSource source, Predicate<? super Throwable> predicate) {
      this.source = source;
      this.predicate = predicate;
   }

   @Override
   protected void subscribeActual(final CompletableObserver observer) {
      this.source.subscribe(new CompletableOnErrorComplete.OnError(observer, this.predicate));
   }

   static final class OnError implements CompletableObserver {
      private final CompletableObserver downstream;
      private final Predicate<? super Throwable> predicate;

      OnError(CompletableObserver observer, Predicate<? super Throwable> predicate) {
         this.downstream = observer;
         this.predicate = predicate;
      }

      @Override
      public void onComplete() {
         this.downstream.onComplete();
      }

      @Override
      public void onError(Throwable e) {
         boolean b;
         try {
            b = this.predicate.test(e);
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.downstream.onError(new CompositeException(e, ex));
            return;
         }

         if (b) {
            this.downstream.onComplete();
         } else {
            this.downstream.onError(e);
         }
      }

      @Override
      public void onSubscribe(Disposable d) {
         this.downstream.onSubscribe(d);
      }
   }
}
