package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicBoolean;

public final class SingleAmb<T> extends Single<T> {
   private final SingleSource<? extends T>[] sources;
   private final Iterable<? extends SingleSource<? extends T>> sourcesIterable;

   public SingleAmb(SingleSource<? extends T>[] sources, Iterable<? extends SingleSource<? extends T>> sourcesIterable) {
      this.sources = sources;
      this.sourcesIterable = sourcesIterable;
   }

   @Override
   protected void subscribeActual(final SingleObserver<? super T> observer) {
      SingleSource<? extends T>[] sources = this.sources;
      int count = 0;
      if (sources == null) {
         sources = new SingleSource[8];

         try {
            for (SingleSource<? extends T> element : this.sourcesIterable) {
               if (element == null) {
                  EmptyDisposable.error(new NullPointerException("One of the sources is null"), observer);
                  return;
               }

               if (count == sources.length) {
                  SingleSource<? extends T>[] b = new SingleSource[count + (count >> 2)];
                  System.arraycopy(sources, 0, b, 0, count);
                  sources = b;
               }

               sources[count++] = element;
            }
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            EmptyDisposable.error(e, observer);
            return;
         }
      } else {
         count = sources.length;
      }

      AtomicBoolean winner = new AtomicBoolean();
      CompositeDisposable set = new CompositeDisposable();
      observer.onSubscribe(set);

      for (int i = 0; i < count; i++) {
         SingleSource<? extends T> s1 = sources[i];
         if (set.isDisposed()) {
            return;
         }

         if (s1 == null) {
            set.dispose();
            Throwable e = new NullPointerException("One of the sources is null");
            if (winner.compareAndSet(false, true)) {
               observer.onError(e);
            } else {
               RxJavaPlugins.onError(e);
            }

            return;
         }

         s1.subscribe(new SingleAmb.AmbSingleObserver<>(observer, set, winner));
      }
   }

   static final class AmbSingleObserver<T> implements SingleObserver<T> {
      final CompositeDisposable set;
      final SingleObserver<? super T> downstream;
      final AtomicBoolean winner;
      Disposable upstream;

      AmbSingleObserver(SingleObserver<? super T> observer, CompositeDisposable set, AtomicBoolean winner) {
         this.downstream = observer;
         this.set = set;
         this.winner = winner;
      }

      @Override
      public void onSubscribe(Disposable d) {
         this.upstream = d;
         this.set.add(d);
      }

      @Override
      public void onSuccess(T value) {
         if (this.winner.compareAndSet(false, true)) {
            this.set.delete(this.upstream);
            this.set.dispose();
            this.downstream.onSuccess(value);
         }
      }

      @Override
      public void onError(Throwable e) {
         if (this.winner.compareAndSet(false, true)) {
            this.set.delete(this.upstream);
            this.set.dispose();
            this.downstream.onError(e);
         } else {
            RxJavaPlugins.onError(e);
         }
      }
   }
}
