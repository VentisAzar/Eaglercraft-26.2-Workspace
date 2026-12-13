package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Predicate;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.fuseable.FuseToObservable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;

public final class ObservableAllSingle<T> extends Single<Boolean> implements FuseToObservable<Boolean> {
   final ObservableSource<T> source;
   final Predicate<? super T> predicate;

   public ObservableAllSingle(ObservableSource<T> source, Predicate<? super T> predicate) {
      this.source = source;
      this.predicate = predicate;
   }

   @Override
   protected void subscribeActual(SingleObserver<? super Boolean> t) {
      this.source.subscribe(new ObservableAllSingle.AllObserver<>(t, this.predicate));
   }

   @Override
   public Observable<Boolean> fuseToObservable() {
      return RxJavaPlugins.onAssembly(new ObservableAll<>(this.source, this.predicate));
   }

   static final class AllObserver<T> implements Observer<T>, Disposable {
      final SingleObserver<? super Boolean> downstream;
      final Predicate<? super T> predicate;
      Disposable upstream;
      boolean done;

      AllObserver(SingleObserver<? super Boolean> actual, Predicate<? super T> predicate) {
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
      public void onNext(T t) {
         if (!this.done) {
            boolean b;
            try {
               b = this.predicate.test(t);
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.upstream.dispose();
               this.onError(e);
               return;
            }

            if (!b) {
               this.done = true;
               this.upstream.dispose();
               this.downstream.onSuccess(false);
            }
         }
      }

      @Override
      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.done = true;
            this.downstream.onError(t);
         }
      }

      @Override
      public void onComplete() {
         if (!this.done) {
            this.done = true;
            this.downstream.onSuccess(true);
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
   }
}
