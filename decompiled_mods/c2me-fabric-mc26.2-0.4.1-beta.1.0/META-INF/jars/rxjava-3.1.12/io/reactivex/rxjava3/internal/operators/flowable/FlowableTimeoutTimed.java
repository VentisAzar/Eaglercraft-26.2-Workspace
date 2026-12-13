package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.internal.disposables.SequentialDisposable;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionArbiter;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableTimeoutTimed<T> extends AbstractFlowableWithUpstream<T, T> {
   final long timeout;
   final TimeUnit unit;
   final Scheduler scheduler;
   final Publisher<? extends T> other;

   public FlowableTimeoutTimed(Flowable<T> source, long timeout, TimeUnit unit, Scheduler scheduler, Publisher<? extends T> other) {
      super(source);
      this.timeout = timeout;
      this.unit = unit;
      this.scheduler = scheduler;
      this.other = other;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      if (this.other == null) {
         FlowableTimeoutTimed.TimeoutSubscriber<T> parent = new FlowableTimeoutTimed.TimeoutSubscriber<>(
            s, this.timeout, this.unit, this.scheduler.createWorker()
         );
         s.onSubscribe(parent);
         parent.startTimeout(0L);
         this.source.subscribe(parent);
      } else {
         FlowableTimeoutTimed.TimeoutFallbackSubscriber<T> parent = new FlowableTimeoutTimed.TimeoutFallbackSubscriber<>(
            s, this.timeout, this.unit, this.scheduler.createWorker(), this.other
         );
         s.onSubscribe(parent);
         parent.startTimeout(0L);
         this.source.subscribe(parent);
      }
   }

   static final class FallbackSubscriber<T> implements FlowableSubscriber<T> {
      final Subscriber<? super T> downstream;
      final SubscriptionArbiter arbiter;

      FallbackSubscriber(Subscriber<? super T> actual, SubscriptionArbiter arbiter) {
         this.downstream = actual;
         this.arbiter = arbiter;
      }

      @Override
      public void onSubscribe(Subscription s) {
         this.arbiter.setSubscription(s);
      }

      public void onNext(T t) {
         this.downstream.onNext(t);
      }

      public void onError(Throwable t) {
         this.downstream.onError(t);
      }

      public void onComplete() {
         this.downstream.onComplete();
      }
   }

   static final class TimeoutFallbackSubscriber<T> extends SubscriptionArbiter implements FlowableSubscriber<T>, FlowableTimeoutTimed.TimeoutSupport {
      private static final long serialVersionUID = 3764492702657003550L;
      final Subscriber<? super T> downstream;
      final long timeout;
      final TimeUnit unit;
      final Scheduler.Worker worker;
      final SequentialDisposable task;
      final AtomicReference<Subscription> upstream;
      final AtomicLong index;
      long consumed;
      Publisher<? extends T> fallback;

      TimeoutFallbackSubscriber(Subscriber<? super T> actual, long timeout, TimeUnit unit, Scheduler.Worker worker, Publisher<? extends T> fallback) {
         super(true);
         this.downstream = actual;
         this.timeout = timeout;
         this.unit = unit;
         this.worker = worker;
         this.fallback = fallback;
         this.task = new SequentialDisposable();
         this.upstream = new AtomicReference<>();
         this.index = new AtomicLong();
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.setOnce(this.upstream, s)) {
            this.setSubscription(s);
         }
      }

      public void onNext(T t) {
         long idx = this.index.get();
         if (idx != Long.MAX_VALUE && this.index.compareAndSet(idx, idx + 1L)) {
            this.task.get().dispose();
            this.consumed++;
            this.downstream.onNext(t);
            this.startTimeout(idx + 1L);
         }
      }

      void startTimeout(long nextIndex) {
         this.task.replace(this.worker.schedule(new FlowableTimeoutTimed.TimeoutTask(nextIndex, this), this.timeout, this.unit));
      }

      public void onError(Throwable t) {
         if (this.index.getAndSet(Long.MAX_VALUE) != Long.MAX_VALUE) {
            this.task.dispose();
            this.downstream.onError(t);
            this.worker.dispose();
         } else {
            RxJavaPlugins.onError(t);
         }
      }

      public void onComplete() {
         if (this.index.getAndSet(Long.MAX_VALUE) != Long.MAX_VALUE) {
            this.task.dispose();
            this.downstream.onComplete();
            this.worker.dispose();
         }
      }

      @Override
      public void onTimeout(long idx) {
         if (this.index.compareAndSet(idx, Long.MAX_VALUE)) {
            SubscriptionHelper.cancel(this.upstream);
            long c = this.consumed;
            if (c != 0L) {
               this.produced(c);
            }

            Publisher<? extends T> f = this.fallback;
            this.fallback = null;
            f.subscribe(new FlowableTimeoutTimed.FallbackSubscriber(this.downstream, this));
            this.worker.dispose();
         }
      }

      @Override
      public void cancel() {
         super.cancel();
         this.worker.dispose();
      }
   }

   static final class TimeoutSubscriber<T> extends AtomicLong implements FlowableSubscriber<T>, Subscription, FlowableTimeoutTimed.TimeoutSupport {
      private static final long serialVersionUID = 3764492702657003550L;
      final Subscriber<? super T> downstream;
      final long timeout;
      final TimeUnit unit;
      final Scheduler.Worker worker;
      final SequentialDisposable task;
      final AtomicReference<Subscription> upstream;
      final AtomicLong requested;

      TimeoutSubscriber(Subscriber<? super T> actual, long timeout, TimeUnit unit, Scheduler.Worker worker) {
         this.downstream = actual;
         this.timeout = timeout;
         this.unit = unit;
         this.worker = worker;
         this.task = new SequentialDisposable();
         this.upstream = new AtomicReference<>();
         this.requested = new AtomicLong();
      }

      @Override
      public void onSubscribe(Subscription s) {
         SubscriptionHelper.deferredSetOnce(this.upstream, this.requested, s);
      }

      public void onNext(T t) {
         long idx = this.get();
         if (idx != Long.MAX_VALUE && this.compareAndSet(idx, idx + 1L)) {
            this.task.get().dispose();
            this.downstream.onNext(t);
            this.startTimeout(idx + 1L);
         }
      }

      void startTimeout(long nextIndex) {
         this.task.replace(this.worker.schedule(new FlowableTimeoutTimed.TimeoutTask(nextIndex, this), this.timeout, this.unit));
      }

      public void onError(Throwable t) {
         if (this.getAndSet(Long.MAX_VALUE) != Long.MAX_VALUE) {
            this.task.dispose();
            this.downstream.onError(t);
            this.worker.dispose();
         } else {
            RxJavaPlugins.onError(t);
         }
      }

      public void onComplete() {
         if (this.getAndSet(Long.MAX_VALUE) != Long.MAX_VALUE) {
            this.task.dispose();
            this.downstream.onComplete();
            this.worker.dispose();
         }
      }

      @Override
      public void onTimeout(long idx) {
         if (this.compareAndSet(idx, Long.MAX_VALUE)) {
            SubscriptionHelper.cancel(this.upstream);
            this.downstream.onError(new TimeoutException(ExceptionHelper.timeoutMessage(this.timeout, this.unit)));
            this.worker.dispose();
         }
      }

      public void request(long n) {
         SubscriptionHelper.deferredRequest(this.upstream, this.requested, n);
      }

      public void cancel() {
         SubscriptionHelper.cancel(this.upstream);
         this.worker.dispose();
      }
   }

   interface TimeoutSupport {
      void onTimeout(long idx);
   }

   static final class TimeoutTask implements Runnable {
      final FlowableTimeoutTimed.TimeoutSupport parent;
      final long idx;

      TimeoutTask(long idx, FlowableTimeoutTimed.TimeoutSupport parent) {
         this.idx = idx;
         this.parent = parent;
      }

      @Override
      public void run() {
         this.parent.onTimeout(this.idx);
      }
   }
}
