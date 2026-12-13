package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;

public final class MaybeDetach<T> extends AbstractMaybeWithUpstream<T, T> {
   public MaybeDetach(MaybeSource<T> source) {
      super(source);
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      this.source.subscribe(new MaybeDetach.DetachMaybeObserver<>(observer));
   }

   static final class DetachMaybeObserver<T> implements MaybeObserver<T>, Disposable {
      MaybeObserver<? super T> downstream;
      Disposable upstream;

      DetachMaybeObserver(MaybeObserver<? super T> downstream) {
         this.downstream = downstream;
      }

      @Override
      public void dispose() {
         this.downstream = null;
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
         MaybeObserver<? super T> a = this.downstream;
         if (a != null) {
            this.downstream = null;
            a.onSuccess(value);
         }
      }

      @Override
      public void onError(Throwable e) {
         this.upstream = DisposableHelper.DISPOSED;
         MaybeObserver<? super T> a = this.downstream;
         if (a != null) {
            this.downstream = null;
            a.onError(e);
         }
      }

      @Override
      public void onComplete() {
         this.upstream = DisposableHelper.DISPOSED;
         MaybeObserver<? super T> a = this.downstream;
         if (a != null) {
            this.downstream = null;
            a.onComplete();
         }
      }
   }
}
