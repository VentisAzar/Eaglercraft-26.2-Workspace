package io.reactivex.rxjava3.internal.operators.completable;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.CompletableSource;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Iterator;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public final class CompletableMergeIterable extends Completable {
   final Iterable<? extends CompletableSource> sources;

   public CompletableMergeIterable(Iterable<? extends CompletableSource> sources) {
      this.sources = sources;
   }

   @Override
   public void subscribeActual(final CompletableObserver observer) {
      CompositeDisposable set = new CompositeDisposable();
      AtomicInteger wip = new AtomicInteger(1);
      CompletableMergeIterable.MergeCompletableObserver shared = new CompletableMergeIterable.MergeCompletableObserver(observer, set, wip);
      observer.onSubscribe(shared);

      Iterator<? extends CompletableSource> iterator;
      try {
         iterator = Objects.requireNonNull(this.sources.iterator(), "The source iterator returned is null");
      } catch (Throwable e) {
         Exceptions.throwIfFatal(e);
         observer.onError(e);
         return;
      }

      while (!set.isDisposed()) {
         boolean b;
         try {
            b = iterator.hasNext();
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            set.dispose();
            shared.onError(e);
            return;
         }

         if (!b) {
            shared.onComplete();
            return;
         }

         if (set.isDisposed()) {
            return;
         }

         CompletableSource c;
         try {
            c = Objects.requireNonNull(iterator.next(), "The iterator returned a null CompletableSource");
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            set.dispose();
            shared.onError(e);
            return;
         }

         if (set.isDisposed()) {
            return;
         }

         wip.getAndIncrement();
         c.subscribe(shared);
      }
   }

   static final class MergeCompletableObserver extends AtomicBoolean implements CompletableObserver, Disposable {
      private static final long serialVersionUID = -7730517613164279224L;
      final CompositeDisposable set;
      final CompletableObserver downstream;
      final AtomicInteger wip;

      MergeCompletableObserver(CompletableObserver actual, CompositeDisposable set, AtomicInteger wip) {
         this.downstream = actual;
         this.set = set;
         this.wip = wip;
      }

      @Override
      public void onSubscribe(Disposable d) {
         this.set.add(d);
      }

      @Override
      public void onError(Throwable e) {
         this.set.dispose();
         if (this.compareAndSet(false, true)) {
            this.downstream.onError(e);
         } else {
            RxJavaPlugins.onError(e);
         }
      }

      @Override
      public void onComplete() {
         if (this.wip.decrementAndGet() == 0) {
            this.downstream.onComplete();
         }
      }

      @Override
      public void dispose() {
         this.set.dispose();
         this.set(true);
      }

      @Override
      public boolean isDisposed() {
         return this.set.isDisposed();
      }
   }
}
