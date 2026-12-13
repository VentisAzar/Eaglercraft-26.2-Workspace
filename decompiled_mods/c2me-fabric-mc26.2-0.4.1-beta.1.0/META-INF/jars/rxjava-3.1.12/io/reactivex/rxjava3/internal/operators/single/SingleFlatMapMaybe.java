package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

public final class SingleFlatMapMaybe<T, R> extends Maybe<R> {
   final SingleSource<? extends T> source;
   final Function<? super T, ? extends MaybeSource<? extends R>> mapper;

   public SingleFlatMapMaybe(SingleSource<? extends T> source, Function<? super T, ? extends MaybeSource<? extends R>> mapper) {
      this.mapper = mapper;
      this.source = source;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super R> downstream) {
      this.source.subscribe(new SingleFlatMapMaybe.FlatMapSingleObserver<>(downstream, this.mapper));
   }

   static final class FlatMapMaybeObserver<R> implements MaybeObserver<R> {
      final AtomicReference<Disposable> parent;
      final MaybeObserver<? super R> downstream;

      FlatMapMaybeObserver(AtomicReference<Disposable> parent, MaybeObserver<? super R> downstream) {
         this.parent = parent;
         this.downstream = downstream;
      }

      @Override
      public void onSubscribe(final Disposable d) {
         DisposableHelper.replace(this.parent, d);
      }

      @Override
      public void onSuccess(final R value) {
         this.downstream.onSuccess(value);
      }

      @Override
      public void onError(final Throwable e) {
         this.downstream.onError(e);
      }

      @Override
      public void onComplete() {
         this.downstream.onComplete();
      }
   }

   static final class FlatMapSingleObserver<T, R> extends AtomicReference<Disposable> implements SingleObserver<T>, Disposable {
      private static final long serialVersionUID = -5843758257109742742L;
      final MaybeObserver<? super R> downstream;
      final Function<? super T, ? extends MaybeSource<? extends R>> mapper;

      FlatMapSingleObserver(MaybeObserver<? super R> actual, Function<? super T, ? extends MaybeSource<? extends R>> mapper) {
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
         if (DisposableHelper.setOnce(this, d)) {
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onSuccess(T value) {
         MaybeSource<? extends R> ms;
         try {
            ms = Objects.requireNonNull((MaybeSource<? extends R>)this.mapper.apply(value), "The mapper returned a null MaybeSource");
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.onError(ex);
            return;
         }

         if (!this.isDisposed()) {
            ms.subscribe(new SingleFlatMapMaybe.FlatMapMaybeObserver<>(this, this.downstream));
         }
      }

      @Override
      public void onError(Throwable e) {
         this.downstream.onError(e);
      }
   }
}
