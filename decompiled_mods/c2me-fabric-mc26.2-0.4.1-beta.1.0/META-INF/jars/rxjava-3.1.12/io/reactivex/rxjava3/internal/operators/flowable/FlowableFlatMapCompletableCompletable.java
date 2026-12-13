package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.CompletableSource;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.fuseable.FuseToFlowable;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Subscription;

public final class FlowableFlatMapCompletableCompletable<T> extends Completable implements FuseToFlowable<T> {
   final Flowable<T> source;
   final Function<? super T, ? extends CompletableSource> mapper;
   final int maxConcurrency;
   final boolean delayErrors;

   public FlowableFlatMapCompletableCompletable(
      Flowable<T> source, Function<? super T, ? extends CompletableSource> mapper, boolean delayErrors, int maxConcurrency
   ) {
      this.source = source;
      this.mapper = mapper;
      this.delayErrors = delayErrors;
      this.maxConcurrency = maxConcurrency;
   }

   @Override
   protected void subscribeActual(CompletableObserver observer) {
      this.source
         .subscribe(new FlowableFlatMapCompletableCompletable.FlatMapCompletableMainSubscriber<>(observer, this.mapper, this.delayErrors, this.maxConcurrency));
   }

   @Override
   public Flowable<T> fuseToFlowable() {
      return RxJavaPlugins.onAssembly(new FlowableFlatMapCompletable<>(this.source, this.mapper, this.delayErrors, this.maxConcurrency));
   }

   static final class FlatMapCompletableMainSubscriber<T> extends AtomicInteger implements FlowableSubscriber<T>, Disposable {
      private static final long serialVersionUID = 8443155186132538303L;
      final CompletableObserver downstream;
      final AtomicThrowable errors;
      final Function<? super T, ? extends CompletableSource> mapper;
      final boolean delayErrors;
      final CompositeDisposable set;
      final int maxConcurrency;
      Subscription upstream;
      volatile boolean disposed;

      FlatMapCompletableMainSubscriber(
         CompletableObserver observer, Function<? super T, ? extends CompletableSource> mapper, boolean delayErrors, int maxConcurrency
      ) {
         this.downstream = observer;
         this.mapper = mapper;
         this.delayErrors = delayErrors;
         this.errors = new AtomicThrowable();
         this.set = new CompositeDisposable();
         this.maxConcurrency = maxConcurrency;
         this.lazySet(1);
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
            int m = this.maxConcurrency;
            if (m == Integer.MAX_VALUE) {
               s.request(Long.MAX_VALUE);
            } else {
               s.request(m);
            }
         }
      }

      public void onNext(T value) {
         CompletableSource cs;
         try {
            cs = Objects.requireNonNull(this.mapper.apply(value), "The mapper returned a null CompletableSource");
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.upstream.cancel();
            this.onError(ex);
            return;
         }

         this.getAndIncrement();
         FlowableFlatMapCompletableCompletable.FlatMapCompletableMainSubscriber<T>.InnerObserver inner = new FlowableFlatMapCompletableCompletable.FlatMapCompletableMainSubscriber.InnerObserver(
            
         );
         if (!this.disposed && this.set.add(inner)) {
            cs.subscribe(inner);
         }
      }

      public void onError(Throwable e) {
         if (this.errors.tryAddThrowableOrReport(e)) {
            if (this.delayErrors) {
               if (this.decrementAndGet() == 0) {
                  this.errors.tryTerminateConsumer(this.downstream);
               } else if (this.maxConcurrency != Integer.MAX_VALUE) {
                  this.upstream.request(1L);
               }
            } else {
               this.disposed = true;
               this.upstream.cancel();
               this.set.dispose();
               this.errors.tryTerminateConsumer(this.downstream);
            }
         }
      }

      public void onComplete() {
         if (this.decrementAndGet() == 0) {
            this.errors.tryTerminateConsumer(this.downstream);
         } else if (this.maxConcurrency != Integer.MAX_VALUE) {
            this.upstream.request(1L);
         }
      }

      @Override
      public void dispose() {
         this.disposed = true;
         this.upstream.cancel();
         this.set.dispose();
         this.errors.tryTerminateAndReport();
      }

      @Override
      public boolean isDisposed() {
         return this.set.isDisposed();
      }

      void innerComplete(FlowableFlatMapCompletableCompletable.FlatMapCompletableMainSubscriber<T>.InnerObserver inner) {
         this.set.delete(inner);
         this.onComplete();
      }

      void innerError(FlowableFlatMapCompletableCompletable.FlatMapCompletableMainSubscriber<T>.InnerObserver inner, Throwable e) {
         this.set.delete(inner);
         this.onError(e);
      }

      final class InnerObserver extends AtomicReference<Disposable> implements CompletableObserver, Disposable {
         private static final long serialVersionUID = 8606673141535671828L;

         @Override
         public void onSubscribe(Disposable d) {
            DisposableHelper.setOnce(this, d);
         }

         @Override
         public void onComplete() {
            FlatMapCompletableMainSubscriber.this.innerComplete(this);
         }

         @Override
         public void onError(Throwable e) {
            FlatMapCompletableMainSubscriber.this.innerError(this, e);
         }

         @Override
         public void dispose() {
            DisposableHelper.dispose(this);
         }

         @Override
         public boolean isDisposed() {
            return DisposableHelper.isDisposed(this.get());
         }
      }
   }
}
