package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import java.util.Objects;

public final class MaybeMap<T, R> extends AbstractMaybeWithUpstream<T, R> {
   final Function<? super T, ? extends R> mapper;

   public MaybeMap(MaybeSource<T> source, Function<? super T, ? extends R> mapper) {
      super(source);
      this.mapper = mapper;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super R> observer) {
      this.source.subscribe(new MaybeMap.MapMaybeObserver<>(observer, this.mapper));
   }

   static final class MapMaybeObserver<T, R> implements MaybeObserver<T>, Disposable {
      final MaybeObserver<? super R> downstream;
      final Function<? super T, ? extends R> mapper;
      Disposable upstream;

      MapMaybeObserver(MaybeObserver<? super R> actual, Function<? super T, ? extends R> mapper) {
         this.downstream = actual;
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
         R v;
         try {
            v = Objects.requireNonNull((R)this.mapper.apply(value), "The mapper returned a null item");
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.downstream.onError(ex);
            return;
         }

         this.downstream.onSuccess(v);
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
