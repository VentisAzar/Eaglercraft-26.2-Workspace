package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.internal.util.HalfSerializer;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicReferenceArray;

public final class ObservableWithLatestFromMany<T, R> extends AbstractObservableWithUpstream<T, R> {
   @Nullable
   final ObservableSource<?>[] otherArray;
   @Nullable
   final Iterable<? extends ObservableSource<?>> otherIterable;
   @NonNull
   final Function<? super Object[], R> combiner;

   public ObservableWithLatestFromMany(
      @NonNull ObservableSource<T> source, @NonNull ObservableSource<?>[] otherArray, @NonNull Function<? super Object[], R> combiner
   ) {
      super(source);
      this.otherArray = otherArray;
      this.otherIterable = null;
      this.combiner = combiner;
   }

   public ObservableWithLatestFromMany(
      @NonNull ObservableSource<T> source, @NonNull Iterable<? extends ObservableSource<?>> otherIterable, @NonNull Function<? super Object[], R> combiner
   ) {
      super(source);
      this.otherArray = null;
      this.otherIterable = otherIterable;
      this.combiner = combiner;
   }

   @Override
   protected void subscribeActual(Observer<? super R> observer) {
      ObservableSource<?>[] others = this.otherArray;
      int n = 0;
      if (others == null) {
         others = new ObservableSource[8];

         try {
            for (ObservableSource<?> p : this.otherIterable) {
               if (n == others.length) {
                  others = Arrays.copyOf(others, n + (n >> 1));
               }

               others[n++] = p;
            }
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            EmptyDisposable.error(ex, observer);
            return;
         }
      } else {
         n = others.length;
      }

      if (n == 0) {
         new ObservableMap<>(this.source, new ObservableWithLatestFromMany.SingletonArrayFunc()).subscribeActual(observer);
      } else {
         ObservableWithLatestFromMany.WithLatestFromObserver<T, R> parent = new ObservableWithLatestFromMany.WithLatestFromObserver<>(
            observer, this.combiner, n
         );
         observer.onSubscribe(parent);
         parent.subscribe(others, n);
         this.source.subscribe(parent);
      }
   }

   final class SingletonArrayFunc implements Function<T, R> {
      @Override
      public R apply(T t) throws Throwable {
         return Objects.requireNonNull(ObservableWithLatestFromMany.this.combiner.apply(new Object[]{t}), "The combiner returned a null value");
      }
   }

   static final class WithLatestFromObserver<T, R> extends AtomicInteger implements Observer<T>, Disposable {
      private static final long serialVersionUID = 1577321883966341961L;
      final Observer<? super R> downstream;
      final Function<? super Object[], R> combiner;
      final ObservableWithLatestFromMany.WithLatestInnerObserver[] observers;
      final AtomicReferenceArray<Object> values;
      final AtomicReference<Disposable> upstream;
      final AtomicThrowable error;
      volatile boolean done;

      WithLatestFromObserver(Observer<? super R> actual, Function<? super Object[], R> combiner, int n) {
         this.downstream = actual;
         this.combiner = combiner;
         ObservableWithLatestFromMany.WithLatestInnerObserver[] s = new ObservableWithLatestFromMany.WithLatestInnerObserver[n];

         for (int i = 0; i < n; i++) {
            s[i] = new ObservableWithLatestFromMany.WithLatestInnerObserver(this, i);
         }

         this.observers = s;
         this.values = new AtomicReferenceArray<>(n);
         this.upstream = new AtomicReference<>();
         this.error = new AtomicThrowable();
      }

      void subscribe(ObservableSource<?>[] others, int n) {
         ObservableWithLatestFromMany.WithLatestInnerObserver[] observers = this.observers;
         AtomicReference<Disposable> upstream = this.upstream;

         for (int i = 0; i < n; i++) {
            if (DisposableHelper.isDisposed(upstream.get()) || this.done) {
               return;
            }

            others[i].subscribe(observers[i]);
         }
      }

      @Override
      public void onSubscribe(Disposable d) {
         DisposableHelper.setOnce(this.upstream, d);
      }

      @Override
      public void onNext(T t) {
         if (!this.done) {
            AtomicReferenceArray<Object> ara = this.values;
            int n = ara.length();
            Object[] objects = new Object[n + 1];
            objects[0] = t;

            for (int i = 0; i < n; i++) {
               Object o = ara.get(i);
               if (o == null) {
                  return;
               }

               objects[i + 1] = o;
            }

            R v;
            try {
               v = Objects.requireNonNull(this.combiner.apply(objects), "combiner returned a null value");
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               this.dispose();
               this.onError(ex);
               return;
            }

            HalfSerializer.onNext(this.downstream, v, this, this.error);
         }
      }

      @Override
      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.done = true;
            this.cancelAllBut(-1);
            HalfSerializer.onError(this.downstream, t, this, this.error);
         }
      }

      @Override
      public void onComplete() {
         if (!this.done) {
            this.done = true;
            this.cancelAllBut(-1);
            HalfSerializer.onComplete(this.downstream, this, this.error);
         }
      }

      @Override
      public boolean isDisposed() {
         return DisposableHelper.isDisposed(this.upstream.get());
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this.upstream);

         for (ObservableWithLatestFromMany.WithLatestInnerObserver observer : this.observers) {
            observer.dispose();
         }
      }

      void innerNext(int index, Object o) {
         this.values.set(index, o);
      }

      void innerError(int index, Throwable t) {
         this.done = true;
         DisposableHelper.dispose(this.upstream);
         this.cancelAllBut(index);
         HalfSerializer.onError(this.downstream, t, this, this.error);
      }

      void innerComplete(int index, boolean nonEmpty) {
         if (!nonEmpty) {
            this.done = true;
            this.cancelAllBut(index);
            HalfSerializer.onComplete(this.downstream, this, this.error);
         }
      }

      void cancelAllBut(int index) {
         ObservableWithLatestFromMany.WithLatestInnerObserver[] observers = this.observers;

         for (int i = 0; i < observers.length; i++) {
            if (i != index) {
               observers[i].dispose();
            }
         }
      }
   }

   static final class WithLatestInnerObserver extends AtomicReference<Disposable> implements Observer<Object> {
      private static final long serialVersionUID = 3256684027868224024L;
      final ObservableWithLatestFromMany.WithLatestFromObserver<?, ?> parent;
      final int index;
      boolean hasValue;

      WithLatestInnerObserver(ObservableWithLatestFromMany.WithLatestFromObserver<?, ?> parent, int index) {
         this.parent = parent;
         this.index = index;
      }

      @Override
      public void onSubscribe(Disposable d) {
         DisposableHelper.setOnce(this, d);
      }

      @Override
      public void onNext(Object t) {
         if (!this.hasValue) {
            this.hasValue = true;
         }

         this.parent.innerNext(this.index, t);
      }

      @Override
      public void onError(Throwable t) {
         this.parent.innerError(this.index, t);
      }

      @Override
      public void onComplete() {
         this.parent.innerComplete(this.index, this.hasValue);
      }

      public void dispose() {
         DisposableHelper.dispose(this);
      }
   }
}
