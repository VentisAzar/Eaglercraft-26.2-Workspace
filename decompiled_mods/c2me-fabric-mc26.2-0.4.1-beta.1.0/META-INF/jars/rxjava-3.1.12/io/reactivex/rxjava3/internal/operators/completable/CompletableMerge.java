package io.reactivex.rxjava3.internal.operators.completable;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.CompletableSource;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscription;

public final class CompletableMerge extends Completable {
   final Publisher<? extends CompletableSource> source;
   final int maxConcurrency;
   final boolean delayErrors;

   public CompletableMerge(Publisher<? extends CompletableSource> source, int maxConcurrency, boolean delayErrors) {
      this.source = source;
      this.maxConcurrency = maxConcurrency;
      this.delayErrors = delayErrors;
   }

   @Override
   public void subscribeActual(CompletableObserver observer) {
      CompletableMerge.CompletableMergeSubscriber parent = new CompletableMerge.CompletableMergeSubscriber(observer, this.maxConcurrency, this.delayErrors);
      this.source.subscribe(parent);
   }

   static final class CompletableMergeSubscriber extends AtomicInteger implements FlowableSubscriber<CompletableSource>, Disposable {
      private static final long serialVersionUID = -2108443387387077490L;
      final CompletableObserver downstream;
      final int maxConcurrency;
      final boolean delayErrors;
      final AtomicThrowable errors;
      final CompositeDisposable set;
      Subscription upstream;

      CompletableMergeSubscriber(CompletableObserver actual, int maxConcurrency, boolean delayErrors) {
         this.downstream = actual;
         this.maxConcurrency = maxConcurrency;
         this.delayErrors = delayErrors;
         this.set = new CompositeDisposable();
         this.errors = new AtomicThrowable();
         this.lazySet(1);
      }

      @Override
      public void dispose() {
         this.upstream.cancel();
         this.set.dispose();
         this.errors.tryTerminateAndReport();
      }

      @Override
      public boolean isDisposed() {
         return this.set.isDisposed();
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
            if (this.maxConcurrency == Integer.MAX_VALUE) {
               s.request(Long.MAX_VALUE);
            } else {
               s.request(this.maxConcurrency);
            }
         }
      }

      public void onNext(CompletableSource t) {
         this.getAndIncrement();
         CompletableMerge.CompletableMergeSubscriber.MergeInnerObserver inner = new CompletableMerge.CompletableMergeSubscriber.MergeInnerObserver();
         this.set.add(inner);
         t.subscribe(inner);
      }

      public void onError(Throwable t) {
         if (!this.delayErrors) {
            this.set.dispose();
            if (this.errors.tryAddThrowableOrReport(t) && this.getAndSet(0) > 0) {
               this.errors.tryTerminateConsumer(this.downstream);
            }
         } else if (this.errors.tryAddThrowableOrReport(t) && this.decrementAndGet() == 0) {
            this.errors.tryTerminateConsumer(this.downstream);
         }
      }

      public void onComplete() {
         if (this.decrementAndGet() == 0) {
            this.errors.tryTerminateConsumer(this.downstream);
         }
      }

      void innerError(CompletableMerge.CompletableMergeSubscriber.MergeInnerObserver inner, Throwable t) {
         this.set.delete(inner);
         if (!this.delayErrors) {
            this.upstream.cancel();
            this.set.dispose();
            if (this.errors.tryAddThrowableOrReport(t) && this.getAndSet(0) > 0) {
               this.errors.tryTerminateConsumer(this.downstream);
            }
         } else if (this.errors.tryAddThrowableOrReport(t)) {
            if (this.decrementAndGet() == 0) {
               this.errors.tryTerminateConsumer(this.downstream);
            } else if (this.maxConcurrency != Integer.MAX_VALUE) {
               this.upstream.request(1L);
            }
         }
      }

      void innerComplete(CompletableMerge.CompletableMergeSubscriber.MergeInnerObserver inner) {
         this.set.delete(inner);
         if (this.decrementAndGet() == 0) {
            this.errors.tryTerminateConsumer(this.downstream);
         } else if (this.maxConcurrency != Integer.MAX_VALUE) {
            this.upstream.request(1L);
         }
      }

      final class MergeInnerObserver extends AtomicReference<Disposable> implements CompletableObserver, Disposable {
         private static final long serialVersionUID = 251330541679988317L;

         @Override
         public void onSubscribe(Disposable d) {
            DisposableHelper.setOnce(this, d);
         }

         @Override
         public void onError(Throwable e) {
            CompletableMergeSubscriber.this.innerError(this, e);
         }

         @Override
         public void onComplete() {
            CompletableMergeSubscriber.this.innerComplete(this);
         }

         @Override
         public boolean isDisposed() {
            return DisposableHelper.isDisposed(this.get());
         }

         @Override
         public void dispose() {
            DisposableHelper.dispose(this);
         }
      }
   }
}
