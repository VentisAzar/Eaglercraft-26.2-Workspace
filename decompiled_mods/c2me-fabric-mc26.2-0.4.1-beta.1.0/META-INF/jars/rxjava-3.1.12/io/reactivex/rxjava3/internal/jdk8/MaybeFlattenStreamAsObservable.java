package io.reactivex.rxjava3.internal.jdk8;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.observers.BasicIntQueueDisposable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Iterator;
import java.util.Objects;
import java.util.stream.Stream;

public final class MaybeFlattenStreamAsObservable<T, R> extends Observable<R> {
   final Maybe<T> source;
   final Function<? super T, ? extends Stream<? extends R>> mapper;

   public MaybeFlattenStreamAsObservable(Maybe<T> source, Function<? super T, ? extends Stream<? extends R>> mapper) {
      this.source = source;
      this.mapper = mapper;
   }

   @Override
   protected void subscribeActual(@NonNull Observer<? super R> s) {
      this.source.subscribe(new MaybeFlattenStreamAsObservable.FlattenStreamMultiObserver<>(s, this.mapper));
   }

   static final class FlattenStreamMultiObserver<T, R> extends BasicIntQueueDisposable<R> implements MaybeObserver<T>, SingleObserver<T> {
      private static final long serialVersionUID = 7363336003027148283L;
      final Observer<? super R> downstream;
      final Function<? super T, ? extends Stream<? extends R>> mapper;
      Disposable upstream;
      volatile Iterator<? extends R> iterator;
      AutoCloseable close;
      boolean once;
      volatile boolean disposed;
      boolean outputFused;

      FlattenStreamMultiObserver(Observer<? super R> downstream, Function<? super T, ? extends Stream<? extends R>> mapper) {
         this.downstream = downstream;
         this.mapper = mapper;
      }

      @Override
      public void onSubscribe(@NonNull Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onSuccess(@NonNull T t) {
         try {
            Stream<? extends R> stream = Objects.requireNonNull((Stream<? extends R>)this.mapper.apply(t), "The mapper returned a null Stream");
            Iterator<? extends R> iterator = stream.iterator();
            AutoCloseable c = stream;
            if (!iterator.hasNext()) {
               this.downstream.onComplete();
               this.close(c);
               return;
            }

            this.iterator = iterator;
            this.close = stream;
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.downstream.onError(ex);
            return;
         }

         this.drain();
      }

      @Override
      public void onError(@NonNull Throwable e) {
         this.downstream.onError(e);
      }

      @Override
      public void onComplete() {
         this.downstream.onComplete();
      }

      @Override
      public void dispose() {
         this.disposed = true;
         this.upstream.dispose();
         if (!this.outputFused) {
            this.drain();
         }
      }

      @Override
      public boolean isDisposed() {
         return this.disposed;
      }

      @Override
      public int requestFusion(int mode) {
         if ((mode & 2) != 0) {
            this.outputFused = true;
            return 2;
         } else {
            return 0;
         }
      }

      @Nullable
      @Override
      public R poll() throws Throwable {
         Iterator<? extends R> it = this.iterator;
         if (it != null) {
            if (this.once) {
               if (!it.hasNext()) {
                  this.clear();
                  return null;
               }
            } else {
               this.once = true;
            }

            return (R)it.next();
         } else {
            return null;
         }
      }

      @Override
      public boolean isEmpty() {
         Iterator<? extends R> it = this.iterator;
         if (it != null) {
            if (!this.once) {
               return false;
            }

            if (it.hasNext()) {
               return false;
            }

            this.clear();
         }

         return true;
      }

      @Override
      public void clear() {
         this.iterator = null;
         AutoCloseable close = this.close;
         this.close = null;
         this.close(close);
      }

      void close(AutoCloseable c) {
         try {
            if (c != null) {
               c.close();
            }
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            RxJavaPlugins.onError(ex);
         }
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            int missed = 1;
            Observer<? super R> downstream = this.downstream;
            Iterator<? extends R> it = this.iterator;

            while (true) {
               while (true) {
                  if (this.disposed) {
                     this.clear();
                     break;
                  }

                  if (this.outputFused) {
                     downstream.onNext(null);
                     downstream.onComplete();
                     break;
                  }

                  R item;
                  try {
                     item = (R)it.next();
                  } catch (Throwable ex) {
                     Exceptions.throwIfFatal(ex);
                     downstream.onError(ex);
                     this.disposed = true;
                     continue;
                  }

                  if (!this.disposed) {
                     downstream.onNext(item);
                     if (!this.disposed) {
                        boolean has;
                        try {
                           has = it.hasNext();
                        } catch (Throwable ex) {
                           Exceptions.throwIfFatal(ex);
                           downstream.onError(ex);
                           this.disposed = true;
                           continue;
                        }

                        if (!this.disposed && !has) {
                           downstream.onComplete();
                           this.disposed = true;
                        }
                     }
                  }
               }

               missed = this.addAndGet(-missed);
               if (missed == 0) {
                  return;
               }
            }
         }
      }
   }
}
