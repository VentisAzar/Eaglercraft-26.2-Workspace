package io.reactivex.rxjava3.internal.operators.completable;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.CompletableSource;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import java.util.Iterator;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

public final class CompletableMergeDelayErrorIterable extends Completable {
   final Iterable<? extends CompletableSource> sources;

   public CompletableMergeDelayErrorIterable(Iterable<? extends CompletableSource> sources) {
      this.sources = sources;
   }

   @Override
   public void subscribeActual(final CompletableObserver observer) {
      CompositeDisposable set = new CompositeDisposable();
      observer.onSubscribe(set);

      Iterator<? extends CompletableSource> iterator;
      try {
         iterator = Objects.requireNonNull(this.sources.iterator(), "The source iterator returned is null");
      } catch (Throwable e) {
         Exceptions.throwIfFatal(e);
         observer.onError(e);
         return;
      }

      AtomicInteger wip = new AtomicInteger(1);
      AtomicThrowable errors = new AtomicThrowable();
      set.add(new CompletableMergeArrayDelayError.TryTerminateAndReportDisposable(errors));

      while (!set.isDisposed()) {
         label48: {
            boolean b;
            try {
               b = iterator.hasNext();
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               errors.tryAddThrowableOrReport(e);
               break label48;
            }

            label45:
            if (b) {
               if (set.isDisposed()) {
                  return;
               }

               CompletableSource c;
               try {
                  c = Objects.requireNonNull(iterator.next(), "The iterator returned a null CompletableSource");
               } catch (Throwable e) {
                  Exceptions.throwIfFatal(e);
                  errors.tryAddThrowableOrReport(e);
                  break label45;
               }

               if (set.isDisposed()) {
                  return;
               }

               wip.getAndIncrement();
               c.subscribe(new CompletableMergeArrayDelayError.MergeInnerCompletableObserver(observer, set, errors, wip));
               continue;
            }
         }

         if (wip.decrementAndGet() == 0) {
            errors.tryTerminateConsumer(observer);
         }

         return;
      }
   }
}
