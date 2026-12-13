package io.reactivex.rxjava3.internal.jdk8;

import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import java.util.Objects;
import java.util.Optional;

public final class SingleMapOptional<T, R> extends Maybe<R> {
   final Single<T> source;
   final Function<? super T, Optional<? extends R>> mapper;

   public SingleMapOptional(Single<T> source, Function<? super T, Optional<? extends R>> mapper) {
      this.source = source;
      this.mapper = mapper;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super R> observer) {
      this.source.subscribe(new SingleMapOptional.MapOptionalSingleObserver<>(observer, this.mapper));
   }

   static final class MapOptionalSingleObserver<T, R> implements SingleObserver<T>, Disposable {
      final MaybeObserver<? super R> downstream;
      final Function<? super T, Optional<? extends R>> mapper;
      Disposable upstream;

      MapOptionalSingleObserver(MaybeObserver<? super R> downstream, Function<? super T, Optional<? extends R>> mapper) {
         this.downstream = downstream;
         this.mapper = mapper;
      }

      @Override
      public void dispose() {
         Disposable d = this.upstream;
         this.upstream = DisposableHelper.DISPOSED;
         d.dispose();
      }

      @Override
      public boolean isDisposed() {
         return this.upstream.isDisposed();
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
         Optional<? extends R> v;
         try {
            v = Objects.requireNonNull(this.mapper.apply(value), "The mapper returned a null item");
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.downstream.onError(ex);
            return;
         }

         if (v.isPresent()) {
            this.downstream.onSuccess((R)v.get());
         } else {
            this.downstream.onComplete();
         }
      }

      @Override
      public void onError(Throwable e) {
         this.downstream.onError(e);
      }
   }
}
