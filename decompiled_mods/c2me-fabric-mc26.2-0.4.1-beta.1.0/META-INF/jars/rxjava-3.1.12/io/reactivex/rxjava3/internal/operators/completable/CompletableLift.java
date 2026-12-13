package io.reactivex.rxjava3.internal.operators.completable;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.CompletableOperator;
import io.reactivex.rxjava3.core.CompletableSource;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;

public final class CompletableLift extends Completable {
   final CompletableSource source;
   final CompletableOperator onLift;

   public CompletableLift(CompletableSource source, CompletableOperator onLift) {
      this.source = source;
      this.onLift = onLift;
   }

   @Override
   protected void subscribeActual(CompletableObserver observer) {
      try {
         CompletableObserver sw = this.onLift.apply(observer);
         this.source.subscribe(sw);
      } catch (NullPointerException ex) {
         throw ex;
      } catch (Throwable ex) {
         Exceptions.throwIfFatal(ex);
         RxJavaPlugins.onError(ex);
      }
   }
}
