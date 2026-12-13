package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.CompletableSource;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.subscriptions.BasicIntQueueSubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableFlatMapCompletable<T> extends AbstractFlowableWithUpstream<T, T> {
   final Function<? super T, ? extends CompletableSource> mapper;
   final int maxConcurrency;
   final boolean delayErrors;

   public FlowableFlatMapCompletable(Flowable<T> source, Function<? super T, ? extends CompletableSource> mapper, boolean delayErrors, int maxConcurrency) {
      super(source);
      this.mapper = mapper;
      this.delayErrors = delayErrors;
      this.maxConcurrency = maxConcurrency;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> subscriber) {
      this.source.subscribe(new FlowableFlatMapCompletable.FlatMapCompletableMainSubscriber<>(subscriber, this.mapper, this.delayErrors, this.maxConcurrency));
   }

   static final class FlatMapCompletableMainSubscriber<T> extends BasicIntQueueSubscription<T> implements FlowableSubscriber<T> {
      private static final long serialVersionUID = 8443155186132538303L;
      final Subscriber<? super T> downstream;
      final AtomicThrowable errors;
      final Function<? super T, ? extends CompletableSource> mapper;
      final boolean delayErrors;
      final CompositeDisposable set;
      final int maxConcurrency;
      Subscription upstream;
      volatile boolean cancelled;

      FlatMapCompletableMainSubscriber(
         Subscriber<? super T> subscriber, Function<? super T, ? extends CompletableSource> mapper, boolean delayErrors, int maxConcurrency
      ) {
         this.downstream = subscriber;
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
         FlowableFlatMapCompletable.FlatMapCompletableMainSubscriber<T>.InnerConsumer inner = new FlowableFlatMapCompletable.FlatMapCompletableMainSubscriber.InnerConsumer(
            
         );
         if (!this.cancelled && this.set.add(inner)) {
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
               this.cancelled = true;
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

      public void cancel() {
         this.cancelled = true;
         this.upstream.cancel();
         this.set.dispose();
         this.errors.tryTerminateAndReport();
      }

      public void request(long n) {
      }

      @Nullable
      @Override
      public T poll() {
         return null;
      }

      @Override
      public boolean isEmpty() {
         return true;
      }

      @Override
      public void clear() {
      }

      @Override
      public int requestFusion(int mode) {
         return mode & 2;
      }

      void innerComplete(FlowableFlatMapCompletable.FlatMapCompletableMainSubscriber<T>.InnerConsumer inner) {
         this.set.delete(inner);
         this.onComplete();
      }

      void innerError(FlowableFlatMapCompletable.FlatMapCompletableMainSubscriber<T>.InnerConsumer inner, Throwable e) {
         this.set.delete(inner);
         this.onError(e);
      }

      final class InnerConsumer extends AtomicReference<Disposable> implements CompletableObserver, Disposable {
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
