package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.BiFunction;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.observers.SerializedObserver;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

public final class ObservableWithLatestFrom<T, U, R> extends AbstractObservableWithUpstream<T, R> {
   final BiFunction<? super T, ? super U, ? extends R> combiner;
   final ObservableSource<? extends U> other;

   public ObservableWithLatestFrom(ObservableSource<T> source, BiFunction<? super T, ? super U, ? extends R> combiner, ObservableSource<? extends U> other) {
      super(source);
      this.combiner = combiner;
      this.other = other;
   }

   @Override
   public void subscribeActual(Observer<? super R> t) {
      SerializedObserver<R> serial = new SerializedObserver<>(t);
      ObservableWithLatestFrom.WithLatestFromObserver<T, U, R> wlf = new ObservableWithLatestFrom.WithLatestFromObserver<>(serial, this.combiner);
      serial.onSubscribe(wlf);
      this.other.subscribe(new ObservableWithLatestFrom.WithLatestFromOtherObserver(wlf));
      this.source.subscribe(wlf);
   }

   static final class WithLatestFromObserver<T, U, R> extends AtomicReference<U> implements Observer<T>, Disposable {
      private static final long serialVersionUID = -312246233408980075L;
      final Observer<? super R> downstream;
      final BiFunction<? super T, ? super U, ? extends R> combiner;
      final AtomicReference<Disposable> upstream = new AtomicReference<>();
      final AtomicReference<Disposable> other = new AtomicReference<>();

      WithLatestFromObserver(Observer<? super R> actual, BiFunction<? super T, ? super U, ? extends R> combiner) {
         this.downstream = actual;
         this.combiner = combiner;
      }

      @Override
      public void onSubscribe(Disposable d) {
         DisposableHelper.setOnce(this.upstream, d);
      }

      @Override
      public void onNext(T t) {
         U u = this.get();
         if (u != null) {
            R r;
            try {
               r = Objects.requireNonNull((R)this.combiner.apply(t, u), "The combiner returned a null value");
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.dispose();
               this.downstream.onError(e);
               return;
            }

            this.downstream.onNext(r);
         }
      }

      @Override
      public void onError(Throwable t) {
         DisposableHelper.dispose(this.other);
         this.downstream.onError(t);
      }

      @Override
      public void onComplete() {
         DisposableHelper.dispose(this.other);
         this.downstream.onComplete();
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this.upstream);
         DisposableHelper.dispose(this.other);
      }

      @Override
      public boolean isDisposed() {
         return DisposableHelper.isDisposed(this.upstream.get());
      }

      public boolean setOther(Disposable o) {
         return DisposableHelper.setOnce(this.other, o);
      }

      public void otherError(Throwable e) {
         DisposableHelper.dispose(this.upstream);
         this.downstream.onError(e);
      }
   }

   final class WithLatestFromOtherObserver implements Observer<U> {
      private final ObservableWithLatestFrom.WithLatestFromObserver<T, U, R> parent;

      WithLatestFromOtherObserver(ObservableWithLatestFrom.WithLatestFromObserver<T, U, R> parent) {
         this.parent = parent;
      }

      @Override
      public void onSubscribe(Disposable d) {
         this.parent.setOther(d);
      }

      @Override
      public void onNext(U t) {
         this.parent.lazySet(t);
      }

      @Override
      public void onError(Throwable t) {
         this.parent.otherError(t);
      }

      @Override
      public void onComplete() {
      }
   }
}
