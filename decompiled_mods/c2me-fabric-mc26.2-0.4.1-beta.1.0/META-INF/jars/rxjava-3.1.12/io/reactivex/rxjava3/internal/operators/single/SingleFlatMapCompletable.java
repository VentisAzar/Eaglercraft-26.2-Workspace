package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.CompletableSource;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

public final class SingleFlatMapCompletable<T> extends Completable {
   final SingleSource<T> source;
   final Function<? super T, ? extends CompletableSource> mapper;

   public SingleFlatMapCompletable(SingleSource<T> source, Function<? super T, ? extends CompletableSource> mapper) {
      this.source = source;
      this.mapper = mapper;
   }

   @Override
   protected void subscribeActual(CompletableObserver observer) {
      SingleFlatMapCompletable.FlatMapCompletableObserver<T> parent = new SingleFlatMapCompletable.FlatMapCompletableObserver<>(observer, this.mapper);
      observer.onSubscribe(parent);
      this.source.subscribe(parent);
   }

   static final class FlatMapCompletableObserver<T> extends AtomicReference<Disposable> implements SingleObserver<T>, CompletableObserver, Disposable {
      private static final long serialVersionUID = -2177128922851101253L;
      final CompletableObserver downstream;
      final Function<? super T, ? extends CompletableSource> mapper;

      FlatMapCompletableObserver(CompletableObserver actual, Function<? super T, ? extends CompletableSource> mapper) {
         this.downstream = actual;
         this.mapper = mapper;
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
      public void onSuccess(T value) {
         CompletableSource cs;
         try {
            cs = Objects.requireNonNull(this.mapper.apply(value), "The mapper returned a null CompletableSource");
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.onError(ex);
            return;
         }

         if (!this.isDisposed()) {
            cs.subscribe(this);
         }
      }

      @Override
      public void onError(Throwable e) {
         this.downstream.onError(e);
      }

      @Override
      public void onComplete() {
         this.downstream.onComplete();
      }
   }
}
