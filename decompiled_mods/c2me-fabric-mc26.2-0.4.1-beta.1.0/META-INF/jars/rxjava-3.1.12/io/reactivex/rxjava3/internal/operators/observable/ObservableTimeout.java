package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.disposables.SequentialDisposable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

public final class ObservableTimeout<T, U, V> extends AbstractObservableWithUpstream<T, T> {
   final ObservableSource<U> firstTimeoutIndicator;
   final Function<? super T, ? extends ObservableSource<V>> itemTimeoutIndicator;
   final ObservableSource<? extends T> other;

   public ObservableTimeout(
      Observable<T> source,
      ObservableSource<U> firstTimeoutIndicator,
      Function<? super T, ? extends ObservableSource<V>> itemTimeoutIndicator,
      ObservableSource<? extends T> other
   ) {
      super(source);
      this.firstTimeoutIndicator = firstTimeoutIndicator;
      this.itemTimeoutIndicator = itemTimeoutIndicator;
      this.other = other;
   }

   @Override
   protected void subscribeActual(Observer<? super T> observer) {
      if (this.other == null) {
         ObservableTimeout.TimeoutObserver<T> parent = new ObservableTimeout.TimeoutObserver<>(observer, this.itemTimeoutIndicator);
         observer.onSubscribe(parent);
         parent.startFirstTimeout(this.firstTimeoutIndicator);
         this.source.subscribe(parent);
      } else {
         ObservableTimeout.TimeoutFallbackObserver<T> parent = new ObservableTimeout.TimeoutFallbackObserver<>(observer, this.itemTimeoutIndicator, this.other);
         observer.onSubscribe(parent);
         parent.startFirstTimeout(this.firstTimeoutIndicator);
         this.source.subscribe(parent);
      }
   }

   static final class TimeoutConsumer extends AtomicReference<Disposable> implements Observer<Object>, Disposable {
      private static final long serialVersionUID = 8708641127342403073L;
      final ObservableTimeout.TimeoutSelectorSupport parent;
      final long idx;

      TimeoutConsumer(long idx, ObservableTimeout.TimeoutSelectorSupport parent) {
         this.idx = idx;
         this.parent = parent;
      }

      @Override
      public void onSubscribe(Disposable d) {
         DisposableHelper.setOnce(this, d);
      }

      @Override
      public void onNext(Object t) {
         Disposable upstream = (Disposable)this.get();
         if (upstream != DisposableHelper.DISPOSED) {
            upstream.dispose();
            this.lazySet(DisposableHelper.DISPOSED);
            this.parent.onTimeout(this.idx);
         }
      }

      @Override
      public void onError(Throwable t) {
         if (this.get() != DisposableHelper.DISPOSED) {
            this.lazySet(DisposableHelper.DISPOSED);
            this.parent.onTimeoutError(this.idx, t);
         } else {
            RxJavaPlugins.onError(t);
         }
      }

      @Override
      public void onComplete() {
         if (this.get() != DisposableHelper.DISPOSED) {
            this.lazySet(DisposableHelper.DISPOSED);
            this.parent.onTimeout(this.idx);
         }
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this);
      }

      @Override
      public boolean isDisposed() {
         return DisposableHelper.isDisposed((Disposable)this.get());
      }
   }

   static final class TimeoutFallbackObserver<T>
      extends AtomicReference<Disposable>
      implements Observer<T>,
      Disposable,
      ObservableTimeout.TimeoutSelectorSupport {
      private static final long serialVersionUID = -7508389464265974549L;
      final Observer<? super T> downstream;
      final Function<? super T, ? extends ObservableSource<?>> itemTimeoutIndicator;
      final SequentialDisposable task;
      final AtomicLong index;
      final AtomicReference<Disposable> upstream;
      ObservableSource<? extends T> fallback;

      TimeoutFallbackObserver(
         Observer<? super T> actual, Function<? super T, ? extends ObservableSource<?>> itemTimeoutIndicator, ObservableSource<? extends T> fallback
      ) {
         this.downstream = actual;
         this.itemTimeoutIndicator = itemTimeoutIndicator;
         this.task = new SequentialDisposable();
         this.fallback = fallback;
         this.index = new AtomicLong();
         this.upstream = new AtomicReference<>();
      }

      @Override
      public void onSubscribe(Disposable d) {
         DisposableHelper.setOnce(this.upstream, d);
      }

      @Override
      public void onNext(T t) {
         long idx = this.index.get();
         if (idx != Long.MAX_VALUE && this.index.compareAndSet(idx, idx + 1L)) {
            Disposable d = this.task.get();
            if (d != null) {
               d.dispose();
            }

            this.downstream.onNext(t);

            ObservableSource<?> itemTimeoutObservableSource;
            try {
               itemTimeoutObservableSource = Objects.requireNonNull(
                  (ObservableSource<?>)this.itemTimeoutIndicator.apply(t), "The itemTimeoutIndicator returned a null ObservableSource."
               );
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               this.upstream.get().dispose();
               this.index.getAndSet(Long.MAX_VALUE);
               this.downstream.onError(ex);
               return;
            }

            ObservableTimeout.TimeoutConsumer consumer = new ObservableTimeout.TimeoutConsumer(idx + 1L, this);
            if (this.task.replace(consumer)) {
               itemTimeoutObservableSource.subscribe(consumer);
            }
         }
      }

      void startFirstTimeout(ObservableSource<?> firstTimeoutIndicator) {
         if (firstTimeoutIndicator != null) {
            ObservableTimeout.TimeoutConsumer consumer = new ObservableTimeout.TimeoutConsumer(0L, this);
            if (this.task.replace(consumer)) {
               firstTimeoutIndicator.subscribe(consumer);
            }
         }
      }

      @Override
      public void onError(Throwable t) {
         if (this.index.getAndSet(Long.MAX_VALUE) != Long.MAX_VALUE) {
            this.task.dispose();
            this.downstream.onError(t);
            this.task.dispose();
         } else {
            RxJavaPlugins.onError(t);
         }
      }

      @Override
      public void onComplete() {
         if (this.index.getAndSet(Long.MAX_VALUE) != Long.MAX_VALUE) {
            this.task.dispose();
            this.downstream.onComplete();
            this.task.dispose();
         }
      }

      @Override
      public void onTimeout(long idx) {
         if (this.index.compareAndSet(idx, Long.MAX_VALUE)) {
            DisposableHelper.dispose(this.upstream);
            ObservableSource<? extends T> f = this.fallback;
            this.fallback = null;
            f.subscribe(new ObservableTimeoutTimed.FallbackObserver<>(this.downstream, this));
         }
      }

      @Override
      public void onTimeoutError(long idx, Throwable ex) {
         if (this.index.compareAndSet(idx, Long.MAX_VALUE)) {
            DisposableHelper.dispose(this);
            this.downstream.onError(ex);
         } else {
            RxJavaPlugins.onError(ex);
         }
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this.upstream);
         DisposableHelper.dispose(this);
         this.task.dispose();
      }

      @Override
      public boolean isDisposed() {
         return DisposableHelper.isDisposed(this.get());
      }
   }

   static final class TimeoutObserver<T> extends AtomicLong implements Observer<T>, Disposable, ObservableTimeout.TimeoutSelectorSupport {
      private static final long serialVersionUID = 3764492702657003550L;
      final Observer<? super T> downstream;
      final Function<? super T, ? extends ObservableSource<?>> itemTimeoutIndicator;
      final SequentialDisposable task;
      final AtomicReference<Disposable> upstream;

      TimeoutObserver(Observer<? super T> actual, Function<? super T, ? extends ObservableSource<?>> itemTimeoutIndicator) {
         this.downstream = actual;
         this.itemTimeoutIndicator = itemTimeoutIndicator;
         this.task = new SequentialDisposable();
         this.upstream = new AtomicReference<>();
      }

      @Override
      public void onSubscribe(Disposable d) {
         DisposableHelper.setOnce(this.upstream, d);
      }

      @Override
      public void onNext(T t) {
         long idx = this.get();
         if (idx != Long.MAX_VALUE && this.compareAndSet(idx, idx + 1L)) {
            Disposable d = this.task.get();
            if (d != null) {
               d.dispose();
            }

            this.downstream.onNext(t);

            ObservableSource<?> itemTimeoutObservableSource;
            try {
               itemTimeoutObservableSource = Objects.requireNonNull(
                  (ObservableSource<?>)this.itemTimeoutIndicator.apply(t), "The itemTimeoutIndicator returned a null ObservableSource."
               );
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               this.upstream.get().dispose();
               this.getAndSet(Long.MAX_VALUE);
               this.downstream.onError(ex);
               return;
            }

            ObservableTimeout.TimeoutConsumer consumer = new ObservableTimeout.TimeoutConsumer(idx + 1L, this);
            if (this.task.replace(consumer)) {
               itemTimeoutObservableSource.subscribe(consumer);
            }
         }
      }

      void startFirstTimeout(ObservableSource<?> firstTimeoutIndicator) {
         if (firstTimeoutIndicator != null) {
            ObservableTimeout.TimeoutConsumer consumer = new ObservableTimeout.TimeoutConsumer(0L, this);
            if (this.task.replace(consumer)) {
               firstTimeoutIndicator.subscribe(consumer);
            }
         }
      }

      @Override
      public void onError(Throwable t) {
         if (this.getAndSet(Long.MAX_VALUE) != Long.MAX_VALUE) {
            this.task.dispose();
            this.downstream.onError(t);
         } else {
            RxJavaPlugins.onError(t);
         }
      }

      @Override
      public void onComplete() {
         if (this.getAndSet(Long.MAX_VALUE) != Long.MAX_VALUE) {
            this.task.dispose();
            this.downstream.onComplete();
         }
      }

      @Override
      public void onTimeout(long idx) {
         if (this.compareAndSet(idx, Long.MAX_VALUE)) {
            DisposableHelper.dispose(this.upstream);
            this.downstream.onError(new TimeoutException());
         }
      }

      @Override
      public void onTimeoutError(long idx, Throwable ex) {
         if (this.compareAndSet(idx, Long.MAX_VALUE)) {
            DisposableHelper.dispose(this.upstream);
            this.downstream.onError(ex);
         } else {
            RxJavaPlugins.onError(ex);
         }
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this.upstream);
         this.task.dispose();
      }

      @Override
      public boolean isDisposed() {
         return DisposableHelper.isDisposed(this.upstream.get());
      }
   }

   interface TimeoutSelectorSupport extends ObservableTimeoutTimed.TimeoutSupport {
      void onTimeoutError(long idx, Throwable ex);
   }
}
