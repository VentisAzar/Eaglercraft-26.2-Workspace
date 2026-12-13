package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.fuseable.FuseToMaybe;
import io.reactivex.rxjava3.internal.fuseable.HasUpstreamMaybeSource;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;

public final class MaybeIsEmptySingle<T> extends Single<Boolean> implements HasUpstreamMaybeSource<T>, FuseToMaybe<Boolean> {
   final MaybeSource<T> source;

   public MaybeIsEmptySingle(MaybeSource<T> source) {
      this.source = source;
   }

   @Override
   public MaybeSource<T> source() {
      return this.source;
   }

   @Override
   public Maybe<Boolean> fuseToMaybe() {
      return RxJavaPlugins.onAssembly(new MaybeIsEmpty<>(this.source));
   }

   @Override
   protected void subscribeActual(SingleObserver<? super Boolean> observer) {
      this.source.subscribe(new MaybeIsEmptySingle.IsEmptyMaybeObserver<>(observer));
   }

   static final class IsEmptyMaybeObserver<T> implements MaybeObserver<T>, Disposable {
      final SingleObserver<? super Boolean> downstream;
      Disposable upstream;

      IsEmptyMaybeObserver(SingleObserver<? super Boolean> downstream) {
         this.downstream = downstream;
      }

      @Override
      public void dispose() {
         this.upstream.dispose();
         this.upstream = DisposableHelper.DISPOSED;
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
         this.upstream = DisposableHelper.DISPOSED;
         this.downstream.onSuccess(false);
      }

      @Override
      public void onError(Throwable e) {
         this.upstream = DisposableHelper.DISPOSED;
         this.downstream.onError(e);
      }

      @Override
      public void onComplete() {
         this.upstream = DisposableHelper.DISPOSED;
         this.downstream.onSuccess(true);
      }
   }
}
