package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.fuseable.HasUpstreamMaybeSource;
import java.util.concurrent.atomic.AtomicReference;

public final class MaybeSwitchIfEmptySingle<T> extends Single<T> implements HasUpstreamMaybeSource<T> {
   final MaybeSource<T> source;
   final SingleSource<? extends T> other;

   public MaybeSwitchIfEmptySingle(MaybeSource<T> source, SingleSource<? extends T> other) {
      this.source = source;
      this.other = other;
   }

   @Override
   public MaybeSource<T> source() {
      return this.source;
   }

   @Override
   protected void subscribeActual(SingleObserver<? super T> observer) {
      this.source.subscribe(new MaybeSwitchIfEmptySingle.SwitchIfEmptyMaybeObserver<>(observer, this.other));
   }

   static final class SwitchIfEmptyMaybeObserver<T> extends AtomicReference<Disposable> implements MaybeObserver<T>, Disposable {
      private static final long serialVersionUID = 4603919676453758899L;
      final SingleObserver<? super T> downstream;
      final SingleSource<? extends T> other;

      SwitchIfEmptyMaybeObserver(SingleObserver<? super T> actual, SingleSource<? extends T> other) {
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
            this.other.subscribe(new MaybeSwitchIfEmptySingle.SwitchIfEmptyMaybeObserver.OtherSingleObserver<>(this.downstream, this));
         }
      }

      static final class OtherSingleObserver<T> implements SingleObserver<T> {
         final SingleObserver<? super T> downstream;
         final AtomicReference<Disposable> parent;

         OtherSingleObserver(SingleObserver<? super T> actual, AtomicReference<Disposable> parent) {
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
      }
   }
}
