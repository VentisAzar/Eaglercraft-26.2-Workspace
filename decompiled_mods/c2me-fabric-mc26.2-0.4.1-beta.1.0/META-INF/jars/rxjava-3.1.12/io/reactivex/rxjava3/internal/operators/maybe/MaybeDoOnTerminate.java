package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Action;

public final class MaybeDoOnTerminate<T> extends Maybe<T> {
   final MaybeSource<T> source;
   final Action onTerminate;

   public MaybeDoOnTerminate(MaybeSource<T> source, Action onTerminate) {
      this.source = source;
      this.onTerminate = onTerminate;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      this.source.subscribe(new MaybeDoOnTerminate.DoOnTerminate(observer));
   }

   final class DoOnTerminate implements MaybeObserver<T> {
      final MaybeObserver<? super T> downstream;

      DoOnTerminate(MaybeObserver<? super T> observer) {
         this.downstream = observer;
      }

      @Override
      public void onSubscribe(Disposable d) {
         this.downstream.onSubscribe(d);
      }

      @Override
      public void onSuccess(T value) {
         try {
            MaybeDoOnTerminate.this.onTerminate.run();
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.downstream.onError(ex);
            return;
         }

         this.downstream.onSuccess(value);
      }

      @Override
      public void onError(Throwable e) {
         try {
            MaybeDoOnTerminate.this.onTerminate.run();
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            e = new CompositeException(e, ex);
         }

         this.downstream.onError(e);
      }

      @Override
      public void onComplete() {
         try {
            MaybeDoOnTerminate.this.onTerminate.run();
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.downstream.onError(ex);
            return;
         }

         this.downstream.onComplete();
      }
   }
}
