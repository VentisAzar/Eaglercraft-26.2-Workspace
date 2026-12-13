package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.BiPredicate;
import io.reactivex.rxjava3.internal.disposables.SequentialDisposable;
import java.util.concurrent.atomic.AtomicInteger;

public final class ObservableRetryBiPredicate<T> extends AbstractObservableWithUpstream<T, T> {
   final BiPredicate<? super Integer, ? super Throwable> predicate;

   public ObservableRetryBiPredicate(Observable<T> source, BiPredicate<? super Integer, ? super Throwable> predicate) {
      super(source);
      this.predicate = predicate;
   }

   @Override
   public void subscribeActual(Observer<? super T> observer) {
      SequentialDisposable sa = new SequentialDisposable();
      observer.onSubscribe(sa);
      ObservableRetryBiPredicate.RetryBiObserver<T> rs = new ObservableRetryBiPredicate.RetryBiObserver<>(observer, this.predicate, sa, this.source);
      rs.subscribeNext();
   }

   static final class RetryBiObserver<T> extends AtomicInteger implements Observer<T> {
      private static final long serialVersionUID = -7098360935104053232L;
      final Observer<? super T> downstream;
      final SequentialDisposable upstream;
      final ObservableSource<? extends T> source;
      final BiPredicate<? super Integer, ? super Throwable> predicate;
      int retries;

      RetryBiObserver(
         Observer<? super T> actual, BiPredicate<? super Integer, ? super Throwable> predicate, SequentialDisposable sa, ObservableSource<? extends T> source
      ) {
         this.downstream = actual;
         this.upstream = sa;
         this.source = source;
         this.predicate = predicate;
      }

      @Override
      public void onSubscribe(Disposable d) {
         this.upstream.replace(d);
      }

      @Override
      public void onNext(T t) {
         this.downstream.onNext(t);
      }

      @Override
      public void onError(Throwable t) {
         boolean b;
         try {
            b = this.predicate.test(++this.retries, t);
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            this.downstream.onError(new CompositeException(t, e));
            return;
         }

         if (!b) {
            this.downstream.onError(t);
         } else {
            this.subscribeNext();
         }
      }

      @Override
      public void onComplete() {
         this.downstream.onComplete();
      }

      void subscribeNext() {
         if (this.getAndIncrement() == 0) {
            int missed = 1;

            do {
               if (this.upstream.isDisposed()) {
                  return;
               }

               this.source.subscribe(this);
               missed = this.addAndGet(-missed);
            } while (missed != 0);
         }
      }
   }
}
