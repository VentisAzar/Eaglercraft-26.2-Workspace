package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import java.util.concurrent.atomic.AtomicReference;

public final class MaybeSwitchIfEmpty<T> extends AbstractMaybeWithUpstream<T, T> {
   final MaybeSource<? extends T> other;

   public MaybeSwitchIfEmpty(MaybeSource<T> source, MaybeSource<? extends T> other) {
      super(source);
      this.other = other;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      this.source.subscribe(new MaybeSwitchIfEmpty.SwitchIfEmptyMaybeObserver<>(observer, this.other));
   }

   static final class SwitchIfEmptyMaybeObserver<T> extends AtomicReference<Disposable> implements MaybeObserver<T>, Disposable {
      private static final long serialVersionUID = -2223459372976438024L;
      final MaybeObserver<? super T> downstream;
      final MaybeSource<? extends T> other;

      SwitchIfEmptyMaybeObserver(MaybeObserver<? super T> actual, MaybeSource<? extends T> other) {
         this.downstream = actual;
         this.other = other;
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
         this.downstream.onSuccess(value);
      }

      @Override
      public void onError(Throwable e) {
         this.downstream.onError(e);
      }

      @Override
      public void onComplete() {
         Disposable d = this.get();
         if (d != DisposableHelper.DISPOSED && this.compareAndSet(d, null)) {
            this.other.subscribe(new MaybeSwitchIfEmpty.SwitchIfEmptyMaybeObserver.OtherMaybeObserver<>(this.downstream, this));
         }
      }

      static final class OtherMaybeObserver<T> implements MaybeObserver<T> {
         final MaybeObserver<? super T> downstream;
         final AtomicReference<Disposable> parent;

         OtherMaybeObserver(MaybeObserver<? super T> actual, AtomicReference<Disposable> parent) {
            this.downstream = actual;
            this.parent = parent;
         }

         @Override
         public void onSubscribe(Disposable d) {
            DisposableHelper.setOnce(this.parent, d);
         }

         @Override
         public void onSuccess(T value) {
            this.downstream.onSuccess(value);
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
}
