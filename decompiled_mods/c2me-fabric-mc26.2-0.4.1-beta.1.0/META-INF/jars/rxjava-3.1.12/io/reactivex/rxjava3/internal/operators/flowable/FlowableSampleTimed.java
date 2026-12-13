package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.exceptions.MissingBackpressureException;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.disposables.SequentialDisposable;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.subscribers.SerializedSubscriber;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableSampleTimed<T> extends AbstractFlowableWithUpstream<T, T> {
   final long period;
   final TimeUnit unit;
   final Scheduler scheduler;
   final boolean emitLast;
   final Consumer<? super T> onDropped;

   public FlowableSampleTimed(Flowable<T> source, long period, TimeUnit unit, Scheduler scheduler, boolean emitLast, Consumer<? super T> onDropped) {
      super(source);
      this.period = period;
      this.unit = unit;
      this.scheduler = scheduler;
      this.emitLast = emitLast;
      this.onDropped = onDropped;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      SerializedSubscriber<T> serial = new SerializedSubscriber<>(s);
      if (this.emitLast) {
         this.source.subscribe(new FlowableSampleTimed.SampleTimedEmitLast<>(serial, this.period, this.unit, this.scheduler, this.onDropped));
      } else {
         this.source.subscribe(new FlowableSampleTimed.SampleTimedNoLast<>(serial, this.period, this.unit, this.scheduler, this.onDropped));
      }
   }

   static final class SampleTimedEmitLast<T> extends FlowableSampleTimed.SampleTimedSubscriber<T> {
      private static final long serialVersionUID = -7139995637533111443L;
      final AtomicInteger wip = new AtomicInteger(1);

      SampleTimedEmitLast(Subscriber<? super T> actual, long period, TimeUnit unit, Scheduler scheduler, Consumer<? super T> onDropped) {
         super(actual, period, unit, scheduler, onDropped);
      }

      @Override
      void complete() {
         this.emit();
         if (this.wip.decrementAndGet() == 0) {
            this.downstream.onComplete();
         }
      }

      @Override
      public void run() {
         if (this.wip.incrementAndGet() == 2) {
            this.emit();
            if (this.wip.decrementAndGet() == 0) {
               this.downstream.onComplete();
            }
         }
      }
   }

   static final class SampleTimedNoLast<T> extends FlowableSampleTimed.SampleTimedSubscriber<T> {
      private static final long serialVersionUID = -7139995637533111443L;

      SampleTimedNoLast(Subscriber<? super T> actual, long period, TimeUnit unit, Scheduler scheduler, Consumer<? super T> onDropped) {
         super(actual, period, unit, scheduler, onDropped);
      }

      @Override
      void complete() {
         this.downstream.onComplete();
      }

      @Override
      public void run() {
         this.emit();
      }
   }

   abstract static class SampleTimedSubscriber<T> extends AtomicReference<T> implements FlowableSubscriber<T>, Subscription, Runnable {
      private static final long serialVersionUID = -3517602651313910099L;
      final Subscriber<? super T> downstream;
      final long period;
      final TimeUnit unit;
      final Scheduler scheduler;
      final Consumer<? super T> onDropped;
      final AtomicLong requested = new AtomicLong();
      final SequentialDisposable timer = new SequentialDisposable();
      Subscription upstream;

      SampleTimedSubscriber(Subscriber<? super T> actual, long period, TimeUnit unit, Scheduler scheduler, Consumer<? super T> onDropped) {
         this.downstream = actual;
         this.period = period;
         this.unit = unit;
         this.scheduler = scheduler;
         this.onDropped = onDropped;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
            this.timer.replace(this.scheduler.schedulePeriodicallyDirect(this, this.period, this.period, this.unit));
            s.request(Long.MAX_VALUE);
         }
      }

      public void onNext(T t) {
         T oldValue = this.getAndSet(t);
         if (oldValue != null && this.onDropped != null) {
            try {
               this.onDropped.accept(oldValue);
            } catch (Throwable throwable) {
               Exceptions.throwIfFatal(throwable);
               this.cancelTimer();
               this.upstream.cancel();
               this.downstream.onError(throwable);
            }
         }
      }

      public void onError(Throwable t) {
         this.cancelTimer();
         this.downstream.onError(t);
      }

      public void onComplete() {
         this.cancelTimer();
         this.complete();
      }

      void cancelTimer() {
         DisposableHelper.dispose(this.timer);
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            BackpressureHelper.add(this.requested, n);
         }
      }

      public void cancel() {
         this.cancelTimer();
         this.upstream.cancel();
      }

      void emit() {
         T value = this.getAndSet(null);
         if (value != null) {
            long r = this.requested.get();
            if (r != 0L) {
               this.downstream.onNext(value);
               BackpressureHelper.produced(this.requested, 1L);
            } else {
               this.cancel();
               this.downstream.onError(MissingBackpressureException.createDefault());
            }
         }
      }

      abstract void complete();
   }
}
