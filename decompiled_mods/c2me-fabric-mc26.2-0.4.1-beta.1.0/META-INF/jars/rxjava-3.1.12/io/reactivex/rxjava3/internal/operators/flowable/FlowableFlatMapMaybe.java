package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.operators.SpscLinkedArrayQueue;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableFlatMapMaybe<T, R> extends AbstractFlowableWithUpstream<T, R> {
   final Function<? super T, ? extends MaybeSource<? extends R>> mapper;
   final boolean delayErrors;
   final int maxConcurrency;

   public FlowableFlatMapMaybe(Flowable<T> source, Function<? super T, ? extends MaybeSource<? extends R>> mapper, boolean delayError, int maxConcurrency) {
      super(source);
      this.mapper = mapper;
      this.delayErrors = delayError;
      this.maxConcurrency = maxConcurrency;
   }

   @Override
   protected void subscribeActual(Subscriber<? super R> s) {
      this.source.subscribe(new FlowableFlatMapMaybe.FlatMapMaybeSubscriber<>(s, this.mapper, this.delayErrors, this.maxConcurrency));
   }

   static final class FlatMapMaybeSubscriber<T, R> extends AtomicInteger implements FlowableSubscriber<T>, Subscription {
      private static final long serialVersionUID = 8600231336733376951L;
      final Subscriber<? super R> downstream;
      final boolean delayErrors;
      final int maxConcurrency;
      final AtomicLong requested;
      final CompositeDisposable set;
      final AtomicInteger active;
      final AtomicThrowable errors;
      final Function<? super T, ? extends MaybeSource<? extends R>> mapper;
      final AtomicReference<SpscLinkedArrayQueue<R>> queue;
      Subscription upstream;
      volatile boolean cancelled;

      FlatMapMaybeSubscriber(
         Subscriber<? super R> actual, Function<? super T, ? extends MaybeSource<? extends R>> mapper, boolean delayErrors, int maxConcurrency
      ) {
         this.downstream = actual;
         this.mapper = mapper;
         this.delayErrors = delayErrors;
         this.maxConcurrency = maxConcurrency;
         this.requested = new AtomicLong();
         this.set = new CompositeDisposable();
         this.errors = new AtomicThrowable();
         this.active = new AtomicInteger(1);
         this.queue = new AtomicReference<>();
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
               s.request(this.maxConcurrency);
            }
         }
      }

      public void onNext(T t) {
         MaybeSource<? extends R> ms;
         try {
            ms = Objects.requireNonNull((MaybeSource<? extends R>)this.mapper.apply(t), "The mapper returned a null MaybeSource");
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.upstream.cancel();
            this.onError(ex);
            return;
         }

         this.active.getAndIncrement();
         FlowableFlatMapMaybe.FlatMapMaybeSubscriber<T, R>.InnerObserver inner = new FlowableFlatMapMaybe.FlatMapMaybeSubscriber.InnerObserver();
         if (!this.cancelled && this.set.add(inner)) {
            ms.subscribe(inner);
         }
      }

      public void onError(Throwable t) {
         this.active.decrementAndGet();
         if (this.errors.tryAddThrowableOrReport(t)) {
            if (!this.delayErrors) {
               this.set.dispose();
            }

            this.drain();
         }
      }

      public void onComplete() {
         this.active.decrementAndGet();
         this.drain();
      }

      public void cancel() {
         this.cancelled = true;
         this.upstream.cancel();
         this.set.dispose();
         this.errors.tryTerminateAndReport();
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            BackpressureHelper.add(this.requested, n);
            this.drain();
         }
      }

      void innerSuccess(FlowableFlatMapMaybe.FlatMapMaybeSubscriber<T, R>.InnerObserver inner, R value) {
         this.set.delete(inner);
         if (this.get() == 0 && this.compareAndSet(0, 1)) {
            boolean d = this.active.decrementAndGet() == 0;
            if (this.requested.get() != 0L) {
               this.downstream.onNext(value);
               SpscLinkedArrayQueue<R> q = this.queue.get();
               if (checkTerminate(d, q)) {
                  this.errors.tryTerminateConsumer(this.downstream);
                  return;
               }

               BackpressureHelper.produced(this.requested, 1L);
               if (this.maxConcurrency != Integer.MAX_VALUE) {
                  this.upstream.request(1L);
               }
            } else {
               SpscLinkedArrayQueue<R> q = this.getOrCreateQueue();
               synchronized (q) {
                  q.offer(value);
               }
            }

            if (this.decrementAndGet() == 0) {
               return;
            }
         } else {
            SpscLinkedArrayQueue<R> q = this.getOrCreateQueue();
            synchronized (q) {
               q.offer(value);
            }

            this.active.decrementAndGet();
            if (this.getAndIncrement() != 0) {
               return;
            }
         }

         this.drainLoop();
      }

      SpscLinkedArrayQueue<R> getOrCreateQueue() {
         SpscLinkedArrayQueue<R> current = this.queue.get();
         if (current != null) {
            return current;
         }

         current = new SpscLinkedArrayQueue(Flowable.bufferSize());
         return this.queue.compareAndSet(null, current) ? current : this.queue.get();
      }

      void innerError(FlowableFlatMapMaybe.FlatMapMaybeSubscriber<T, R>.InnerObserver inner, Throwable e) {
         this.set.delete(inner);
         if (this.errors.tryAddThrowableOrReport(e)) {
            if (!this.delayErrors) {
               this.upstream.cancel();
               this.set.dispose();
            } else if (this.maxConcurrency != Integer.MAX_VALUE) {
               this.upstream.request(1L);
            }

            this.active.decrementAndGet();
            this.drain();
         }
      }

      void innerComplete(FlowableFlatMapMaybe.FlatMapMaybeSubscriber<T, R>.InnerObserver inner) {
         this.set.delete(inner);
         if (this.get() == 0 && this.compareAndSet(0, 1)) {
            boolean d = this.active.decrementAndGet() == 0;
            SpscLinkedArrayQueue<R> q = this.queue.get();
            if (checkTerminate(d, q)) {
               this.errors.tryTerminateConsumer(this.downstream);
               return;
            }

            if (this.maxConcurrency != Integer.MAX_VALUE) {
               this.upstream.request(1L);
            }

            if (this.decrementAndGet() == 0) {
               return;
            }

            this.drainLoop();
         } else {
            this.active.decrementAndGet();
            if (this.maxConcurrency != Integer.MAX_VALUE) {
               this.upstream.request(1L);
            }

            this.drain();
         }
      }

      static boolean checkTerminate(boolean d, SpscLinkedArrayQueue<?> q) {
         return d && (q == null || q.isEmpty());
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            this.drainLoop();
         }
      }

      void clear() {
         SpscLinkedArrayQueue<R> q = this.queue.get();
         if (q != null) {
            q.clear();
         }
      }

      void drainLoop() {
         int missed = 1;
         Subscriber<? super R> a = this.downstream;
         AtomicInteger n = this.active;
         AtomicReference<SpscLinkedArrayQueue<R>> qr = this.queue;

         do {
            long r = this.requested.get();

            long e;
            for (e = 0L; e != r; e++) {
               if (this.cancelled) {
                  this.clear();
                  return;
               }

               if (!this.delayErrors) {
                  Throwable ex = this.errors.get();
                  if (ex != null) {
                     this.clear();
                     this.errors.tryTerminateConsumer(a);
                     return;
                  }
               }

               boolean d = n.get() == 0;
               SpscLinkedArrayQueue<R> q = qr.get();
               R v = q != null ? q.poll() : null;
               boolean empty = v == null;
               if (d && empty) {
                  this.errors.tryTerminateConsumer(a);
                  return;
               }

               if (empty) {
                  break;
               }

               a.onNext(v);
            }

            if (e == r) {
               if (this.cancelled) {
                  this.clear();
                  return;
               }

               if (!this.delayErrors) {
                  Throwable ex = this.errors.get();
                  if (ex != null) {
                     this.clear();
                     this.errors.tryTerminateConsumer(a);
                     return;
                  }
               }

               boolean d = n.get() == 0;
               SpscLinkedArrayQueue<R> q = qr.get();
               boolean empty = q == null || q.isEmpty();
               if (d && empty) {
                  this.errors.tryTerminateConsumer(a);
                  return;
               }
            }

            if (e != 0L) {
               BackpressureHelper.produced(this.requested, e);
               if (this.maxConcurrency != Integer.MAX_VALUE) {
                  this.upstream.request(e);
               }
            }

            missed = this.addAndGet(-missed);
         } while (missed != 0);
      }

      final class InnerObserver extends AtomicReference<Disposable> implements MaybeObserver<R>, Disposable {
         private static final long serialVersionUID = -502562646270949838L;

         @Override
         public void onSubscribe(Disposable d) {
            DisposableHelper.setOnce(this, d);
         }

         @Override
         public void onSuccess(R value) {
            FlatMapMaybeSubscriber.this.innerSuccess(this, value);
         }

         @Override
         public void onError(Throwable e) {
            FlatMapMaybeSubscriber.this.innerError(this, e);
         }

         @Override
         public void onComplete() {
            FlatMapMaybeSubscriber.this.innerComplete(this);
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
