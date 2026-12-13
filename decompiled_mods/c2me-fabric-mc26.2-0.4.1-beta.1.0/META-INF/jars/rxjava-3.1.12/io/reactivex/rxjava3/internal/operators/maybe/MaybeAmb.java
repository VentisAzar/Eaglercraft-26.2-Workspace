package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicBoolean;

public final class MaybeAmb<T> extends Maybe<T> {
   private final MaybeSource<? extends T>[] sources;
   private final Iterable<? extends MaybeSource<? extends T>> sourcesIterable;

   public MaybeAmb(MaybeSource<? extends T>[] sources, Iterable<? extends MaybeSource<? extends T>> sourcesIterable) {
      this.sources = sources;
      this.sourcesIterable = sourcesIterable;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      MaybeSource<? extends T>[] sources = this.sources;
      int count = 0;
      if (sources == null) {
         sources = new MaybeSource[8];

         try {
            for (MaybeSource<? extends T> element : this.sourcesIterable) {
               if (element == null) {
                  EmptyDisposable.error(new NullPointerException("One of the sources is null"), observer);
                  return;
               }

               if (count == sources.length) {
                  MaybeSource<? extends T>[] b = new MaybeSource[count + (count >> 2)];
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

      CompositeDisposable set = new CompositeDisposable();
      observer.onSubscribe(set);
      AtomicBoolean winner = new AtomicBoolean();

      for (int i = 0; i < count; i++) {
         MaybeSource<? extends T> s = sources[i];
         if (set.isDisposed()) {
            return;
         }

         if (s == null) {
            set.dispose();
            NullPointerException ex = new NullPointerException("One of the MaybeSources is null");
            if (winner.compareAndSet(false, true)) {
               observer.onError(ex);
            } else {
               RxJavaPlugins.onError(ex);
            }

            return;
         }

         s.subscribe(new MaybeAmb.AmbMaybeObserver<>(observer, set, winner));
      }

      if (count == 0) {
         observer.onComplete();
      }
   }

   static final class AmbMaybeObserver<T> implements MaybeObserver<T> {
      final MaybeObserver<? super T> downstream;
      final AtomicBoolean winner;
      final CompositeDisposable set;
      Disposable upstream;

      AmbMaybeObserver(MaybeObserver<? super T> downstream, CompositeDisposable set, AtomicBoolean winner) {
         this.downstream = downstream;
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

      @Override
      public void onComplete() {
         if (this.winner.compareAndSet(false, true)) {
            this.set.delete(this.upstream);
            this.set.dispose();
            this.downstream.onComplete();
         }
      }
   }
}
