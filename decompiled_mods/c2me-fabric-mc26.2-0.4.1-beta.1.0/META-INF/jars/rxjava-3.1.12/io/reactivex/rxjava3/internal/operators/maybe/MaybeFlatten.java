package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

public final class MaybeFlatten<T, R> extends AbstractMaybeWithUpstream<T, R> {
   final Function<? super T, ? extends MaybeSource<? extends R>> mapper;

   public MaybeFlatten(MaybeSource<T> source, Function<? super T, ? extends MaybeSource<? extends R>> mapper) {
      super(source);
      this.mapper = mapper;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super R> observer) {
      this.source.subscribe(new MaybeFlatten.FlatMapMaybeObserver<>(observer, this.mapper));
   }

   static final class FlatMapMaybeObserver<T, R> extends AtomicReference<Disposable> implements MaybeObserver<T>, Disposable {
      private static final long serialVersionUID = 4375739915521278546L;
      final MaybeObserver<? super R> downstream;
      final Function<? super T, ? extends MaybeSource<? extends R>> mapper;
      Disposable upstream;

      FlatMapMaybeObserver(MaybeObserver<? super R> actual, Function<? super T, ? extends MaybeSource<? extends R>> mapper) {
         this.downstream = actual;
         this.mapper = mapper;
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this);
         this.upstream.dispose();
      }

      @Override
      public boolean isDisposed() {
         return DisposableHelper.isDisposed(this.get());
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onSuccess(T value) {
         MaybeSource<? extends R> source;
         try {
            source = Objects.requireNonNull((MaybeSource<? extends R>)this.mapper.apply(value), "The mapper returned a null MaybeSource");
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.downstream.onError(ex);
            return;
         }

         if (!this.isDisposed()) {
            source.subscribe(new MaybeFlatten.FlatMapMaybeObserver.InnerObserver());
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

      final class InnerObserver implements MaybeObserver<R> {
         @Override
         public void onSubscribe(Disposable d) {
            DisposableHelper.setOnce(FlatMapMaybeObserver.this, d);
         }

         @Override
         public void onSuccess(R value) {
            FlatMapMaybeObserver.this.downstream.onSuccess(value);
         }

         @Override
         public void onError(Throwable e) {
            FlatMapMaybeObserver.this.downstream.onError(e);
         }

         @Override
         public void onComplete() {
            FlatMapMaybeObserver.this.downstream.onComplete();
         }
      }
   }
}
