package io.reactivex.rxjava3.internal.jdk8;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.internal.fuseable.FuseToObservable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collector;

public final class ObservableCollectWithCollectorSingle<T, A, R> extends Single<R> implements FuseToObservable<R> {
   final Observable<T> source;
   final Collector<? super T, A, R> collector;

   public ObservableCollectWithCollectorSingle(Observable<T> source, Collector<? super T, A, R> collector) {
      this.source = source;
      this.collector = collector;
   }

   @Override
   public Observable<R> fuseToObservable() {
      return new ObservableCollectWithCollector<>(this.source, this.collector);
   }

   @Override
   protected void subscribeActual(@NonNull SingleObserver<? super R> observer) {
      A container;
      BiConsumer<A, ? super T> accumulator;
      Function<A, R> finisher;
      try {
         container = this.collector.supplier().get();
         accumulator = this.collector.accumulator();
         finisher = this.collector.finisher();
      } catch (Throwable ex) {
         Exceptions.throwIfFatal(ex);
         EmptyDisposable.error(ex, observer);
         return;
      }

      this.source.subscribe(new ObservableCollectWithCollectorSingle.CollectorSingleObserver<>(observer, container, accumulator, finisher));
   }

   static final class CollectorSingleObserver<T, A, R> implements Observer<T>, Disposable {
      final SingleObserver<? super R> downstream;
      final BiConsumer<A, T> accumulator;
      final Function<A, R> finisher;
      Disposable upstream;
      boolean done;
      A container;

      CollectorSingleObserver(SingleObserver<? super R> downstream, A container, BiConsumer<A, T> accumulator, Function<A, R> finisher) {
         this.downstream = downstream;
         this.container = container;
         this.accumulator = accumulator;
         this.finisher = finisher;
      }

      @Override
      public void onSubscribe(@NonNull Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onNext(T t) {
         if (!this.done) {
            try {
               this.accumulator.accept(this.container, t);
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               this.upstream.dispose();
               this.onError(ex);
            }
         }
      }

      @Override
      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.done = true;
            this.upstream = DisposableHelper.DISPOSED;
            this.container = null;
            this.downstream.onError(t);
         }
      }

      @Override
      public void onComplete() {
         if (!this.done) {
            this.done = true;
            this.upstream = DisposableHelper.DISPOSED;
            A container = this.container;
            this.container = null;

            R result;
            try {
               result = Objects.requireNonNull(this.finisher.apply(container), "The finisher returned a null value");
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               this.downstream.onError(ex);
               return;
            }

            this.downstream.onSuccess(result);
         }
      }

      @Override
      public void dispose() {
         this.upstream.dispose();
         this.upstream = DisposableHelper.DISPOSED;
      }

      @Override
      public boolean isDisposed() {
         return this.upstream == DisposableHelper.DISPOSED;
      }
   }
}
