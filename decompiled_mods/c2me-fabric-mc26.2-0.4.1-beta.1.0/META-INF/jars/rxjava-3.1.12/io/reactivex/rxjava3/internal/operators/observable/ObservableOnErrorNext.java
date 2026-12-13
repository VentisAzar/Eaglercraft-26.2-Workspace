package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.SequentialDisposable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;

public final class ObservableOnErrorNext<T> extends AbstractObservableWithUpstream<T, T> {
   final Function<? super Throwable, ? extends ObservableSource<? extends T>> nextSupplier;

   public ObservableOnErrorNext(ObservableSource<T> source, Function<? super Throwable, ? extends ObservableSource<? extends T>> nextSupplier) {
      super(source);
      this.nextSupplier = nextSupplier;
   }

   @Override
   public void subscribeActual(Observer<? super T> t) {
      ObservableOnErrorNext.OnErrorNextObserver<T> parent = new ObservableOnErrorNext.OnErrorNextObserver<>(t, this.nextSupplier);
      t.onSubscribe(parent.arbiter);
      this.source.subscribe(parent);
   }

   static final class OnErrorNextObserver<T> implements Observer<T> {
      final Observer<? super T> downstream;
      final Function<? super Throwable, ? extends ObservableSource<? extends T>> nextSupplier;
      final SequentialDisposable arbiter;
      boolean once;
      boolean done;

      OnErrorNextObserver(Observer<? super T> actual, Function<? super Throwable, ? extends ObservableSource<? extends T>> nextSupplier) {
         this.downstream = actual;
         this.nextSupplier = nextSupplier;
         this.arbiter = new SequentialDisposable();
      }

      @Override
      public void onSubscribe(Disposable d) {
         this.arbiter.replace(d);
      }

      @Override
      public void onNext(T t) {
         if (!this.done) {
            this.downstream.onNext(t);
         }
      }

      @Override
      public void onError(Throwable t) {
         if (this.once) {
            if (this.done) {
               RxJavaPlugins.onError(t);
            } else {
               this.downstream.onError(t);
            }
         } else {
            this.once = true;

            ObservableSource<? extends T> p;
            try {
               p = (ObservableSource<? extends T>)this.nextSupplier.apply(t);
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.downstream.onError(new CompositeException(t, e));
               return;
            }

            if (p == null) {
               NullPointerException npe = new NullPointerException("Observable is null");
               npe.initCause(t);
               this.downstream.onError(npe);
            } else {
               p.subscribe(this);
            }
         }
      }

      @Override
      public void onComplete() {
         if (!this.done) {
            this.done = true;
            this.once = true;
            this.downstream.onComplete();
         }
      }
   }
}
