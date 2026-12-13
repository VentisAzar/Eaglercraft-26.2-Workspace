package io.reactivex.rxjava3.internal.jdk8;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.operators.QueueDisposable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Iterator;
import java.util.Objects;
import java.util.stream.Stream;

public final class ObservableFromStream<T> extends Observable<T> {
   final Stream<T> stream;

   public ObservableFromStream(Stream<T> stream) {
      this.stream = stream;
   }

   @Override
   protected void subscribeActual(Observer<? super T> observer) {
      subscribeStream(observer, this.stream);
   }

   public static <T> void subscribeStream(Observer<? super T> observer, Stream<T> stream) {
      Iterator<T> iterator;
      try {
         iterator = stream.iterator();
         if (!iterator.hasNext()) {
            EmptyDisposable.complete(observer);
            closeSafely(stream);
            return;
         }
      } catch (Throwable ex) {
         Exceptions.throwIfFatal(ex);
         EmptyDisposable.error(ex, observer);
         closeSafely(stream);
         return;
      }

      ObservableFromStream.StreamDisposable<T> disposable = new ObservableFromStream.StreamDisposable<>(observer, iterator, stream);
      observer.onSubscribe(disposable);
      disposable.run();
   }

   static void closeSafely(AutoCloseable c) {
      try {
         c.close();
      } catch (Throwable ex) {
         Exceptions.throwIfFatal(ex);
         RxJavaPlugins.onError(ex);
      }
   }

   static final class StreamDisposable<T> implements QueueDisposable<T> {
      final Observer<? super T> downstream;
      Iterator<T> iterator;
      AutoCloseable closeable;
      volatile boolean disposed;
      boolean once;
      boolean outputFused;

      StreamDisposable(Observer<? super T> downstream, Iterator<T> iterator, AutoCloseable closeable) {
         this.downstream = downstream;
         this.iterator = iterator;
         this.closeable = closeable;
      }

      @Override
      public void dispose() {
         this.disposed = true;
         this.run();
      }

      @Override
      public boolean isDisposed() {
         return this.disposed;
      }

      @Override
      public int requestFusion(int mode) {
         if ((mode & 1) != 0) {
            this.outputFused = true;
            return 1;
         } else {
            return 0;
         }
      }

      @Override
      public boolean offer(@NonNull T value) {
         throw new UnsupportedOperationException();
      }

      @Override
      public boolean offer(@NonNull T v1, @NonNull T v2) {
         throw new UnsupportedOperationException();
      }

      @Nullable
      @Override
      public T poll() {
         if (this.iterator == null) {
            return null;
         }

         if (!this.once) {
            this.once = true;
         } else if (!this.iterator.hasNext()) {
            this.clear();
            return null;
         }

         return Objects.requireNonNull(this.iterator.next(), "The Stream's Iterator.next() returned a null value");
      }

      @Override
      public boolean isEmpty() {
         Iterator<T> it = this.iterator;
         if (it != null) {
            if (!this.once || it.hasNext()) {
               return false;
            }

            this.clear();
         }

         return true;
      }

      @Override
      public void clear() {
         this.iterator = null;
         AutoCloseable c = this.closeable;
         this.closeable = null;
         if (c != null) {
            ObservableFromStream.closeSafely(c);
         }
      }

      public void run() {
         if (!this.outputFused) {
            Iterator<T> iterator = this.iterator;
            Observer<? super T> downstream = this.downstream;

            while (!this.disposed) {
               T next;
               try {
                  next = Objects.requireNonNull(iterator.next(), "The Stream's Iterator.next returned a null value");
               } catch (Throwable ex) {
                  Exceptions.throwIfFatal(ex);
                  downstream.onError(ex);
                  this.disposed = true;
                  continue;
               }

               if (!this.disposed) {
                  downstream.onNext(next);
                  if (!this.disposed) {
                     try {
                        if (iterator.hasNext()) {
                           continue;
                        }
                     } catch (Throwable ex) {
                        Exceptions.throwIfFatal(ex);
                        downstream.onError(ex);
                        this.disposed = true;
                        continue;
                     }

                     downstream.onComplete();
                     this.disposed = true;
                  }
               }
            }

            this.clear();
         }
      }
   }
}
