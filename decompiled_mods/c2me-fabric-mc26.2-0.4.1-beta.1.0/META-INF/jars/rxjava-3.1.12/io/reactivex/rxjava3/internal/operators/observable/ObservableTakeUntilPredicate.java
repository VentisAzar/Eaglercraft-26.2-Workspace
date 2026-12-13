package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Predicate;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;

public final class ObservableTakeUntilPredicate<T> extends AbstractObservableWithUpstream<T, T> {
   final Predicate<? super T> predicate;

   public ObservableTakeUntilPredicate(ObservableSource<T> source, Predicate<? super T> predicate) {
      super(source);
      this.predicate = predicate;
   }

   @Override
   public void subscribeActual(Observer<? super T> observer) {
      this.source.subscribe(new ObservableTakeUntilPredicate.TakeUntilPredicateObserver<>(observer, this.predicate));
   }

   static final class TakeUntilPredicateObserver<T> implements Observer<T>, Disposable {
      final Observer<? super T> downstream;
      final Predicate<? super T> predicate;
      Disposable upstream;
      boolean done;

      TakeUntilPredicateObserver(Observer<? super T> downstream, Predicate<? super T> predicate) {
         this.downstream = downstream;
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
         if (!this.done) {
            this.downstream.onNext(t);

            boolean b;
            try {
               b = this.predicate.test(t);
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.upstream.dispose();
               this.onError(e);
               return;
            }

            if (b) {
               this.done = true;
               this.upstream.dispose();
               this.downstream.onComplete();
            }
         }
      }

      @Override
      public void onError(Throwable t) {
         if (!this.done) {
            this.done = true;
            this.downstream.onError(t);
         } else {
            RxJavaPlugins.onError(t);
         }
      }

      @Override
      public void onComplete() {
         if (!this.done) {
            this.done = true;
            this.downstream.onComplete();
         }
      }
   }
}
