package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.CompletableSource;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

public final class MaybeFlatMapCompletable<T> extends Completable {
   final MaybeSource<T> source;
   final Function<? super T, ? extends CompletableSource> mapper;

   public MaybeFlatMapCompletable(MaybeSource<T> source, Function<? super T, ? extends CompletableSource> mapper) {
      this.source = source;
      this.mapper = mapper;
   }

   @Override
   protected void subscribeActual(CompletableObserver observer) {
      MaybeFlatMapCompletable.FlatMapCompletableObserver<T> parent = new MaybeFlatMapCompletable.FlatMapCompletableObserver<>(observer, this.mapper);
      observer.onSubscribe(parent);
      this.source.subscribe(parent);
   }

   static final class FlatMapCompletableObserver<T> extends AtomicReference<Disposable> implements MaybeObserver<T>, CompletableObserver, Disposable {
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
