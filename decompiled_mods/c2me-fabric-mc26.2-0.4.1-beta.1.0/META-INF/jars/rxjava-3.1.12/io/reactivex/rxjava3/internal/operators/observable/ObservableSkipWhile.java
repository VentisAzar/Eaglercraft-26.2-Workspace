package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Predicate;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;

public final class ObservableSkipWhile<T> extends AbstractObservableWithUpstream<T, T> {
   final Predicate<? super T> predicate;

   public ObservableSkipWhile(ObservableSource<T> source, Predicate<? super T> predicate) {
      super(source);
      this.predicate = predicate;
   }

   @Override
   public void subscribeActual(Observer<? super T> observer) {
      this.source.subscribe(new ObservableSkipWhile.SkipWhileObserver<>(observer, this.predicate));
   }

   static final class SkipWhileObserver<T> implements Observer<T>, Disposable {
      final Observer<? super T> downstream;
      final Predicate<? super T> predicate;
      Disposable upstream;
      boolean notSkipping;

      SkipWhileObserver(Observer<? super T> actual, Predicate<? super T> predicate) {
         this.downstream = actual;
         this.predicate = predicate;
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void dispose() {
         this.upstream.dispose();
      }

      @Override
      public boolean isDisposed() {
         return this.upstream.isDisposed();
      }

      @Override
      public void onNext(T t) {
         if (this.notSkipping) {
            this.downstream.onNext(t);
         } else {
            boolean b;
            try {
               b = this.predicate.test(t);
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.upstream.dispose();
               this.downstream.onError(e);
               return;
            }

            if (!b) {
               this.notSkipping = true;
               this.downstream.onNext(t);
            }
         }
      }

      @Override
      public void onError(Throwable t) {
         this.downstream.onError(t);
      }

      @Override
      public void onComplete() {
         this.downstream.onComplete();
      }
   }
}
