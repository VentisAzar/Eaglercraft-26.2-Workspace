package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.observers.BasicIntQueueDisposable;
import java.util.Iterator;
import java.util.Objects;

public final class SingleFlatMapIterableObservable<T, R> extends Observable<R> {
   final SingleSource<T> source;
   final Function<? super T, ? extends Iterable<? extends R>> mapper;

   public SingleFlatMapIterableObservable(SingleSource<T> source, Function<? super T, ? extends Iterable<? extends R>> mapper) {
      this.source = source;
      this.mapper = mapper;
   }

   @Override
   protected void subscribeActual(Observer<? super R> observer) {
      this.source.subscribe(new SingleFlatMapIterableObservable.FlatMapIterableObserver<>(observer, this.mapper));
   }

   static final class FlatMapIterableObserver<T, R> extends BasicIntQueueDisposable<R> implements SingleObserver<T> {
      private static final long serialVersionUID = -8938804753851907758L;
      final Observer<? super R> downstream;
      final Function<? super T, ? extends Iterable<? extends R>> mapper;
      Disposable upstream;
      volatile Iterator<? extends R> it;
      volatile boolean cancelled;
      boolean outputFused;

      FlatMapIterableObserver(Observer<? super R> actual, Function<? super T, ? extends Iterable<? extends R>> mapper) {
         this.downstream = actual;
         this.mapper = mapper;
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onSuccess(T value) {
         Observer<? super R> a = this.downstream;

         Iterator<? extends R> iterator;
         boolean has;
         try {
            iterator = this.mapper.apply(value).iterator();
            has = iterator.hasNext();
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.downstream.onError(ex);
            return;
         }

         if (!has) {
            a.onComplete();
         } else if (this.outputFused) {
            this.it = iterator;
            a.onNext(null);
            a.onComplete();
         } else {
            while (!this.cancelled) {
               R v;
               try {
                  v = (R)iterator.next();
               } catch (Throwable ex) {
                  Exceptions.throwIfFatal(ex);
                  a.onError(ex);
                  return;
               }

               a.onNext(v);
               if (this.cancelled) {
                  return;
               }

               boolean b;
               try {
                  b = iterator.hasNext();
               } catch (Throwable ex) {
                  Exceptions.throwIfFatal(ex);
                  a.onError(ex);
                  return;
               }

               if (!b) {
                  a.onComplete();
                  return;
               }
            }
         }
      }

      @Override
      public void onError(Throwable e) {
         this.upstream = DisposableHelper.DISPOSED;
         this.downstream.onError(e);
      }

      @Override
      public void dispose() {
         this.cancelled = true;
         this.upstream.dispose();
         this.upstream = DisposableHelper.DISPOSED;
      }

      @Override
      public boolean isDisposed() {
         return this.cancelled;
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

      @Override
      public void clear() {
         this.it = null;
      }

      @Override
      public boolean isEmpty() {
         return this.it == null;
      }

      @Nullable
      @Override
      public R poll() {
         Iterator<? extends R> iterator = this.it;
         if (iterator != null) {
            R v = Objects.requireNonNull((R)iterator.next(), "The iterator returned a null value");
            if (!iterator.hasNext()) {
               this.it = null;
            }

            return v;
         } else {
            return null;
         }
      }
   }
}
