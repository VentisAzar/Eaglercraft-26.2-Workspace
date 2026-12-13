package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Iterator;
import java.util.Objects;

public final class ObservableFlattenIterable<T, R> extends AbstractObservableWithUpstream<T, R> {
   final Function<? super T, ? extends Iterable<? extends R>> mapper;

   public ObservableFlattenIterable(ObservableSource<T> source, Function<? super T, ? extends Iterable<? extends R>> mapper) {
      super(source);
      this.mapper = mapper;
   }

   @Override
   protected void subscribeActual(Observer<? super R> observer) {
      this.source.subscribe(new ObservableFlattenIterable.FlattenIterableObserver<>(observer, this.mapper));
   }

   static final class FlattenIterableObserver<T, R> implements Observer<T>, Disposable {
      final Observer<? super R> downstream;
      final Function<? super T, ? extends Iterable<? extends R>> mapper;
      Disposable upstream;

      FlattenIterableObserver(Observer<? super R> actual, Function<? super T, ? extends Iterable<? extends R>> mapper) {
         this.downstream = actual;
         this.mapper = mapper;
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onNext(T value) {
         if (this.upstream != DisposableHelper.DISPOSED) {
            Iterator<? extends R> it;
            try {
               it = this.mapper.apply(value).iterator();
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               this.upstream.dispose();
               this.onError(ex);
               return;
            }

            Observer<? super R> a = this.downstream;

            while (true) {
               boolean b;
               try {
                  b = it.hasNext();
               } catch (Throwable ex) {
                  Exceptions.throwIfFatal(ex);
                  this.upstream.dispose();
                  this.onError(ex);
                  return;
               }

               if (!b) {
                  return;
               }

               R v;
               try {
                  v = Objects.requireNonNull((R)it.next(), "The iterator returned a null value");
               } catch (Throwable ex) {
                  Exceptions.throwIfFatal(ex);
                  this.upstream.dispose();
                  this.onError(ex);
                  return;
               }

               a.onNext(v);
            }
         }
      }

      @Override
      public void onError(Throwable e) {
         if (this.upstream == DisposableHelper.DISPOSED) {
            RxJavaPlugins.onError(e);
         } else {
            this.upstream = DisposableHelper.DISPOSED;
            this.downstream.onError(e);
         }
      }

      @Override
      public void onComplete() {
         if (this.upstream != DisposableHelper.DISPOSED) {
            this.upstream = DisposableHelper.DISPOSED;
            this.downstream.onComplete();
         }
      }

      @Override
      public boolean isDisposed() {
         return this.upstream.isDisposed();
      }

      @Override
      public void dispose() {
         this.upstream.dispose();
         this.upstream = DisposableHelper.DISPOSED;
      }
   }
}
