package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import java.util.ArrayDeque;

public final class ObservableSkipLast<T> extends AbstractObservableWithUpstream<T, T> {
   final int skip;

   public ObservableSkipLast(ObservableSource<T> source, int skip) {
      super(source);
      this.skip = skip;
   }

   @Override
   public void subscribeActual(Observer<? super T> observer) {
      this.source.subscribe(new ObservableSkipLast.SkipLastObserver<>(observer, this.skip));
   }

   static final class SkipLastObserver<T> extends ArrayDeque<T> implements Observer<T>, Disposable {
      private static final long serialVersionUID = -3807491841935125653L;
      final Observer<? super T> downstream;
      final int skip;
      Disposable upstream;

      SkipLastObserver(Observer<? super T> actual, int skip) {
         super(skip);
         this.downstream = actual;
         this.skip = skip;
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void dispose() {
         this.upstream.dispose();
      }

      @Override
      public boolean isDisposed() {
         return this.upstream.isDisposed();
      }

      @Override
      public void onNext(T t) {
         if (this.skip == this.size()) {
            this.downstream.onNext(this.poll());
         }

         this.offer(t);
      }

      @Override
      public void onError(Throwable t) {
         this.downstream.onError(t);
      }

      @Override
      public void onComplete() {
         this.downstream.onComplete();
      }
   }
}
