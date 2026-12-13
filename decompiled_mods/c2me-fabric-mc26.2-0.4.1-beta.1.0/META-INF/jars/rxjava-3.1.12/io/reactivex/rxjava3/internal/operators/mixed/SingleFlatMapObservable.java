package io.reactivex.rxjava3.internal.operators.mixed;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

public final class SingleFlatMapObservable<T, R> extends Observable<R> {
   final SingleSource<T> source;
   final Function<? super T, ? extends ObservableSource<? extends R>> mapper;

   public SingleFlatMapObservable(SingleSource<T> source, Function<? super T, ? extends ObservableSource<? extends R>> mapper) {
      this.source = source;
      this.mapper = mapper;
   }

   @Override
   protected void subscribeActual(Observer<? super R> observer) {
      SingleFlatMapObservable.FlatMapObserver<T, R> parent = new SingleFlatMapObservable.FlatMapObserver<>(observer, this.mapper);
      observer.onSubscribe(parent);
      this.source.subscribe(parent);
   }

   static final class FlatMapObserver<T, R> extends AtomicReference<Disposable> implements Observer<R>, SingleObserver<T>, Disposable {
      private static final long serialVersionUID = -8948264376121066672L;
      final Observer<? super R> downstream;
      final Function<? super T, ? extends ObservableSource<? extends R>> mapper;

      FlatMapObserver(Observer<? super R> downstream, Function<? super T, ? extends ObservableSource<? extends R>> mapper) {
         this.downstream = downstream;
         this.mapper = mapper;
      }

      @Override
      public void onNext(R t) {
         this.downstream.onNext(t);
      }

      @Override
      public void onError(Throwable t) {
         this.downstream.onError(t);
      }

      @Override
      public void onComplete() {
         this.downstream.onComplete();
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
      public void onSubscribe(Disposable d) {
         DisposableHelper.replace(this, d);
      }

      @Override
      public void onSuccess(T t) {
         ObservableSource<? extends R> o;
         try {
            o = Objects.requireNonNull((ObservableSource<? extends R>)this.mapper.apply(t), "The mapper returned a null Publisher");
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.downstream.onError(ex);
            return;
         }

         if (!this.isDisposed()) {
            o.subscribe(this);
         }
      }
   }
}
