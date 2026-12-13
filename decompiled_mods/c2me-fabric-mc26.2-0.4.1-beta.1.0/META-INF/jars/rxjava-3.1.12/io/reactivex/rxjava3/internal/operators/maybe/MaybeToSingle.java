package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.fuseable.HasUpstreamMaybeSource;
import java.util.NoSuchElementException;

public final class MaybeToSingle<T> extends Single<T> implements HasUpstreamMaybeSource<T> {
   final MaybeSource<T> source;
   final T defaultValue;

   public MaybeToSingle(MaybeSource<T> source, T defaultValue) {
      this.source = source;
      this.defaultValue = defaultValue;
   }

   @Override
   public MaybeSource<T> source() {
      return this.source;
   }

   @Override
   protected void subscribeActual(SingleObserver<? super T> observer) {
      this.source.subscribe(new MaybeToSingle.ToSingleMaybeSubscriber<>(observer, this.defaultValue));
   }

   static final class ToSingleMaybeSubscriber<T> implements MaybeObserver<T>, Disposable {
      final SingleObserver<? super T> downstream;
      final T defaultValue;
      Disposable upstream;

      ToSingleMaybeSubscriber(SingleObserver<? super T> actual, T defaultValue) {
         this.downstream = actual;
         this.defaultValue = defaultValue;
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
         this.downstream.onSuccess(value);
      }

      @Override
      public void onError(Throwable e) {
         this.upstream = DisposableHelper.DISPOSED;
         this.downstream.onError(e);
      }

      @Override
      public void onComplete() {
         this.upstream = DisposableHelper.DISPOSED;
         if (this.defaultValue != null) {
            this.downstream.onSuccess(this.defaultValue);
         } else {
            this.downstream.onError(new NoSuchElementException("The MaybeSource is empty"));
         }
      }
   }
}
