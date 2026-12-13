package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.operators.SpscLinkedArrayQueue;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class ObservableZip<T, R> extends Observable<R> {
   final ObservableSource<? extends T>[] sources;
   final Iterable<? extends ObservableSource<? extends T>> sourcesIterable;
   final Function<? super Object[], ? extends R> zipper;
   final int bufferSize;
   final boolean delayError;

   public ObservableZip(
      ObservableSource<? extends T>[] sources,
      Iterable<? extends ObservableSource<? extends T>> sourcesIterable,
      Function<? super Object[], ? extends R> zipper,
      int bufferSize,
      boolean delayError
   ) {
      this.sources = sources;
      this.sourcesIterable = sourcesIterable;
      this.zipper = zipper;
      this.bufferSize = bufferSize;
      this.delayError = delayError;
   }

   @Override
   public void subscribeActual(Observer<? super R> observer) {
      ObservableSource<? extends T>[] sources = this.sources;
      int count = 0;
      if (sources == null) {
         sources = new ObservableSource[8];

         for (ObservableSource<? extends T> p : this.sourcesIterable) {
            if (count == sources.length) {
               ObservableSource<? extends T>[] b = new ObservableSource[count + (count >> 2)];
               System.arraycopy(sources, 0, b, 0, count);
               sources = b;
            }

            sources[count++] = p;
         }
      } else {
         count = sources.length;
      }

      if (count == 0) {
         EmptyDisposable.complete(observer);
      } else {
         ObservableZip.ZipCoordinator<T, R> zc = new ObservableZip.ZipCoordinator<>(observer, this.zipper, count, this.delayError);
         zc.subscribe(sources, this.bufferSize);
      }
   }

   static final class ZipCoordinator<T, R> extends AtomicInteger implements Disposable {
      private static final long serialVersionUID = 2983708048395377667L;
      final Observer<? super R> downstream;
      final Function<? super Object[], ? extends R> zipper;
      final ObservableZip.ZipObserver<T, R>[] observers;
      final T[] row;
      final boolean delayError;
      volatile boolean cancelled;

      ZipCoordinator(Observer<? super R> actual, Function<? super Object[], ? extends R> zipper, int count, boolean delayError) {
         this.downstream = actual;
         this.zipper = zipper;
         this.observers = new ObservableZip.ZipObserver[count];
         this.row = (T[])(new Object[count]);
         this.delayError = delayError;
      }

      public void subscribe(ObservableSource<? extends T>[] sources, int bufferSize) {
         ObservableZip.ZipObserver<T, R>[] s = this.observers;
         int len = s.length;

         for (int i = 0; i < len; i++) {
            s[i] = new ObservableZip.ZipObserver<>(this, bufferSize);
         }

         this.lazySet(0);
         this.downstream.onSubscribe(this);

         for (int i = 0; i < len; i++) {
            if (this.cancelled) {
               return;
            }

            sources[i].subscribe(s[i]);
         }
      }

      @Override
      public void dispose() {
         if (!this.cancelled) {
            this.cancelled = true;
            this.cancelSources();
            if (this.getAndIncrement() == 0) {
               this.clear();
            }
         }
      }

      @Override
      public boolean isDisposed() {
         return this.cancelled;
      }

      void cancel() {
         this.clear();
         this.cancelSources();
      }

      void cancelSources() {
         for (ObservableZip.ZipObserver<?, ?> zs : this.observers) {
            zs.dispose();
         }
      }

      void clear() {
         for (ObservableZip.ZipObserver<?, ?> zs : this.observers) {
            zs.queue.clear();
         }
      }

      public void drain() {
         if (this.getAndIncrement() == 0) {
            int missing = 1;
            ObservableZip.ZipObserver<T, R>[] zs = this.observers;
            Observer<? super R> a = this.downstream;
            T[] os = this.row;
            boolean delayError = this.delayError;

            while (true) {
               int i = 0;
               int emptyCount = 0;

               for (ObservableZip.ZipObserver<T, R> z : zs) {
                  if (os[i] == null) {
                     boolean d = z.done;
                     T v = z.queue.poll();
                     boolean empty = v == null;
                     if (this.checkTerminated(d, empty, a, delayError, z)) {
                        return;
                     }

                     if (!empty) {
                        os[i] = v;
                     } else {
                        emptyCount++;
                     }
                  } else if (z.done && !delayError) {
                     Throwable ex = z.error;
                     if (ex != null) {
                        this.cancelled = true;
                        this.cancel();
                        a.onError(ex);
                        return;
                     }
                  }

                  i++;
               }

               if (emptyCount != 0) {
                  missing = this.addAndGet(-missing);
                  if (missing == 0) {
                     return;
                  }
               } else {
                  R v;
                  try {
                     v = Objects.requireNonNull((R)this.zipper.apply((Object[])os.clone()), "The zipper returned a null value");
                  } catch (Throwable ex) {
                     Exceptions.throwIfFatal(ex);
                     this.cancel();
                     a.onError(ex);
                     return;
                  }

                  a.onNext(v);
                  Arrays.fill(os, null);
               }
            }
         }
      }

      boolean checkTerminated(boolean d, boolean empty, Observer<? super R> a, boolean delayError, ObservableZip.ZipObserver<?, ?> source) {
         if (this.cancelled) {
            this.cancel();
            return true;
         }

         if (d) {
            if (delayError) {
               if (empty) {
                  Throwable e = source.error;
                  this.cancelled = true;
                  this.cancel();
                  if (e != null) {
                     a.onError(e);
                  } else {
                     a.onComplete();
                  }

                  return true;
               }
            } else {
               Throwable e = source.error;
               if (e != null) {
                  this.cancelled = true;
                  this.cancel();
                  a.onError(e);
                  return true;
               }

               if (empty) {
                  this.cancelled = true;
                  this.cancel();
                  a.onComplete();
                  return true;
               }
            }
         }

         return false;
      }
   }

   static final class ZipObserver<T, R> implements Observer<T> {
      final ObservableZip.ZipCoordinator<T, R> parent;
      final SpscLinkedArrayQueue<T> queue;
      volatile boolean done;
      Throwable error;
      final AtomicReference<Disposable> upstream = new AtomicReference<>();

      ZipObserver(ObservableZip.ZipCoordinator<T, R> parent, int bufferSize) {
         this.parent = parent;
         this.queue = new SpscLinkedArrayQueue<>(bufferSize);
      }

      @Override
      public void onSubscribe(Disposable d) {
         DisposableHelper.setOnce(this.upstream, d);
      }

      @Override
      public void onNext(T t) {
         this.queue.offer(t);
         this.parent.drain();
      }

      @Override
      public void onError(Throwable t) {
         this.error = t;
         this.done = true;
         this.parent.drain();
      }

      @Override
      public void onComplete() {
         this.done = true;
         this.parent.drain();
      }

      public void dispose() {
         DisposableHelper.dispose(this.upstream);
      }
   }
}
