package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import java.util.ArrayDeque;

public final class ObservableTakeLast<T> extends AbstractObservableWithUpstream<T, T> {
   final int count;

   public ObservableTakeLast(ObservableSource<T> source, int count) {
      super(source);
      this.count = count;
   }

   @Override
   public void subscribeActual(Observer<? super T> t) {
      this.source.subscribe(new ObservableTakeLast.TakeLastObserver<>(t, this.count));
   }

   static final class TakeLastObserver<T> extends ArrayDeque<T> implements Observer<T>, Disposable {
      private static final long serialVersionUID = 7240042530241604978L;
      final Observer<? super T> downstream;
      final int count;
      Disposable upstream;
      volatile boolean cancelled;

      TakeLastObserver(Observer<? super T> actual, int count) {
         this.downstream = actual;
         this.count = count;
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onNext(T t) {
         if (this.count == this.size()) {
            this.poll();
         }

         this.offer(t);
      }

      @Override
      public void onError(Throwable t) {
         this.downstream.onError(t);
      }

      @Override
      public void onComplete() {
         Observer<? super T> a = this.downstream;

         while (!this.cancelled) {
            T v = this.poll();
            if (v == null) {
               a.onComplete();
               return;
            }

            a.onNext(v);
         }
      }

      @Override
      public void dispose() {
         if (!this.cancelled) {
            this.cancelled = true;
            this.upstream.dispose();
         }
      }

      @Override
      public boolean isDisposed() {
         return this.cancelled;
      }
   }
}
