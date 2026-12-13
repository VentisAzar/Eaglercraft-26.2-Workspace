package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Action;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.observers.BasicIntQueueDisposable;
import io.reactivex.rxjava3.operators.QueueDisposable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;

public final class ObservableDoFinally<T> extends AbstractObservableWithUpstream<T, T> {
   final Action onFinally;

   public ObservableDoFinally(ObservableSource<T> source, Action onFinally) {
      super(source);
      this.onFinally = onFinally;
   }

   @Override
   protected void subscribeActual(Observer<? super T> observer) {
      this.source.subscribe(new ObservableDoFinally.DoFinallyObserver<>(observer, this.onFinally));
   }

   static final class DoFinallyObserver<T> extends BasicIntQueueDisposable<T> implements Observer<T> {
      private static final long serialVersionUID = 4109457741734051389L;
      final Observer<? super T> downstream;
      final Action onFinally;
      Disposable upstream;
      QueueDisposable<T> qd;
      boolean syncFused;

      DoFinallyObserver(Observer<? super T> actual, Action onFinally) {
         this.downstream = actual;
         this.onFinally = onFinally;
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            if (d instanceof QueueDisposable) {
               this.qd = (QueueDisposable<T>)d;
            }

            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onNext(T t) {
         this.downstream.onNext(t);
      }

      @Override
      public void onError(Throwable t) {
         this.downstream.onError(t);
         this.runFinally();
      }

      @Override
      public void onComplete() {
         this.downstream.onComplete();
         this.runFinally();
      }

      @Override
      public void dispose() {
         this.upstream.dispose();
         this.runFinally();
      }

      @Override
      public boolean isDisposed() {
         return this.upstream.isDisposed();
      }

      @Override
      public int requestFusion(int mode) {
         QueueDisposable<T> qd = this.qd;
         if (qd != null && (mode & 4) == 0) {
            int m = qd.requestFusion(mode);
            if (m != 0) {
               this.syncFused = m == 1;
            }

            return m;
         } else {
            return 0;
         }
      }

      @Override
      public void clear() {
         this.qd.clear();
      }

      @Override
      public boolean isEmpty() {
         return this.qd.isEmpty();
      }

      @Nullable
      @Override
      public T poll() throws Throwable {
         T v = this.qd.poll();
         if (v == null && this.syncFused) {
            this.runFinally();
         }

         return v;
      }

      void runFinally() {
         if (this.compareAndSet(0, 1)) {
            try {
               this.onFinally.run();
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               RxJavaPlugins.onError(ex);
            }
         }
      }
   }
}
