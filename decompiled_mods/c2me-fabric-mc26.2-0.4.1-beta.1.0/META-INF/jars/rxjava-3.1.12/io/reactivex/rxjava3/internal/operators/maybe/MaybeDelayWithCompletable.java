package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.CompletableSource;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import java.util.concurrent.atomic.AtomicReference;

public final class MaybeDelayWithCompletable<T> extends Maybe<T> {
   final MaybeSource<T> source;
   final CompletableSource other;

   public MaybeDelayWithCompletable(MaybeSource<T> source, CompletableSource other) {
      this.source = source;
      this.other = other;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      this.other.subscribe(new MaybeDelayWithCompletable.OtherObserver<>(observer, this.source));
   }

   static final class DelayWithMainObserver<T> implements MaybeObserver<T> {
      final AtomicReference<Disposable> parent;
      final MaybeObserver<? super T> downstream;

      DelayWithMainObserver(AtomicReference<Disposable> parent, MaybeObserver<? super T> downstream) {
         this.parent = parent;
         this.downstream = downstream;
      }

      @Override
      public void onSubscribe(Disposable d) {
         DisposableHelper.replace(this.parent, d);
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

   static final class OtherObserver<T> extends AtomicReference<Disposable> implements CompletableObserver, Disposable {
      private static final long serialVersionUID = 703409937383992161L;
      final MaybeObserver<? super T> downstream;
      final MaybeSource<T> source;

      OtherObserver(MaybeObserver<? super T> actual, MaybeSource<T> source) {
         this.downstream = actual;
         this.source = source;
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.setOnce(this, d)) {
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onError(Throwable e) {
         this.downstream.onError(e);
      }

      @Override
      public void onComplete() {
         this.source.subscribe(new MaybeDelayWithCompletable.DelayWithMainObserver<>(this, this.downstream));
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this);
      }

      @Override
      public boolean isDisposed() {
         return DisposableHelper.isDisposed(this.get());
      }
   }
}
