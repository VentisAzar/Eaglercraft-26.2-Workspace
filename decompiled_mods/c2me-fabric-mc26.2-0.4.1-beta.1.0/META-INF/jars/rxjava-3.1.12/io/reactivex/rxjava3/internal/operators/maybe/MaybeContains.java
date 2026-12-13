package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.fuseable.HasUpstreamMaybeSource;
import java.util.Objects;

public final class MaybeContains<T> extends Single<Boolean> implements HasUpstreamMaybeSource<T> {
   final MaybeSource<T> source;
   final Object value;

   public MaybeContains(MaybeSource<T> source, Object value) {
      this.source = source;
      this.value = value;
   }

   @Override
   public MaybeSource<T> source() {
      return this.source;
   }

   @Override
   protected void subscribeActual(SingleObserver<? super Boolean> observer) {
      this.source.subscribe(new MaybeContains.ContainsMaybeObserver(observer, this.value));
   }

   static final class ContainsMaybeObserver implements MaybeObserver<Object>, Disposable {
      final SingleObserver<? super Boolean> downstream;
      final Object value;
      Disposable upstream;

      ContainsMaybeObserver(SingleObserver<? super Boolean> actual, Object value) {
         this.downstream = actual;
         this.value = value;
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
      public void onSuccess(Object value) {
         this.upstream = DisposableHelper.DISPOSED;
         this.downstream.onSuccess(Objects.equals(value, this.value));
      }

      @Override
      public void onError(Throwable e) {
         this.upstream = DisposableHelper.DISPOSED;
         this.downstream.onError(e);
      }

      @Override
      public void onComplete() {
         this.upstream = DisposableHelper.DISPOSED;
         this.downstream.onSuccess(false);
      }
   }
}
