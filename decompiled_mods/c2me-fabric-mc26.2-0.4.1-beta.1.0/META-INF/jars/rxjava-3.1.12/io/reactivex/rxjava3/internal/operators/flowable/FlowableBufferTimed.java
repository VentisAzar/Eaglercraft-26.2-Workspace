package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.queue.MpscLinkedQueue;
import io.reactivex.rxjava3.internal.subscribers.QueueDrainSubscriber;
import io.reactivex.rxjava3.internal.subscriptions.EmptySubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.QueueDrainHelper;
import io.reactivex.rxjava3.subscribers.SerializedSubscriber;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableBufferTimed<T, U extends Collection<? super T>> extends AbstractFlowableWithUpstream<T, U> {
   final long timespan;
   final long timeskip;
   final TimeUnit unit;
   final Scheduler scheduler;
   final Supplier<U> bufferSupplier;
   final int maxSize;
   final boolean restartTimerOnMaxSize;

   public FlowableBufferTimed(
      Flowable<T> source,
      long timespan,
      long timeskip,
      TimeUnit unit,
      Scheduler scheduler,
      Supplier<U> bufferSupplier,
      int maxSize,
      boolean restartTimerOnMaxSize
   ) {
      super(source);
      this.timespan = timespan;
      this.timeskip = timeskip;
      this.unit = unit;
      this.scheduler = scheduler;
      this.bufferSupplier = bufferSupplier;
      this.maxSize = maxSize;
      this.restartTimerOnMaxSize = restartTimerOnMaxSize;
   }

   @Override
   protected void subscribeActual(Subscriber<? super U> s) {
      if (this.timespan == this.timeskip && this.maxSize == Integer.MAX_VALUE) {
         this.source
            .subscribe(
               new FlowableBufferTimed.BufferExactUnboundedSubscriber<>(
                  new SerializedSubscriber(s), this.bufferSupplier, this.timespan, this.unit, this.scheduler
               )
            );
      } else {
         Scheduler.Worker w = this.scheduler.createWorker();
         if (this.timespan == this.timeskip) {
            this.source
               .subscribe(
                  new FlowableBufferTimed.BufferExactBoundedSubscriber<>(
                     new SerializedSubscriber(s), this.bufferSupplier, this.timespan, this.unit, this.maxSize, this.restartTimerOnMaxSize, w
                  )
               );
         } else {
            this.source
               .subscribe(
                  new FlowableBufferTimed.BufferSkipBoundedSubscriber<>(
                     new SerializedSubscriber(s), this.bufferSupplier, this.timespan, this.timeskip, this.unit, w
                  )
               );
         }
      }
   }

   static final class BufferExactBoundedSubscriber<T, U extends Collection<? super T>>
      extends QueueDrainSubscriber<T, U, U>
      implements Subscription,
      Runnable,
      Disposable {
      final Supplier<U> bufferSupplier;
      final long timespan;
      final TimeUnit unit;
      final int maxSize;
      final boolean restartTimerOnMaxSize;
      final Scheduler.Worker w;
      U buffer;
      Disposable timer;
      Subscription upstream;
      long producerIndex;
      long consumerIndex;

      BufferExactBoundedSubscriber(
         Subscriber<? super U> actual, Supplier<U> bufferSupplier, long timespan, TimeUnit unit, int maxSize, boolean restartOnMaxSize, Scheduler.Worker w
      ) {
         super(actual, new MpscLinkedQueue());
         this.bufferSupplier = bufferSupplier;
         this.timespan = timespan;
         this.unit = unit;
         this.maxSize = maxSize;
         this.restartTimerOnMaxSize = restartOnMaxSize;
         this.w = w;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;

            U b;
            try {
               b = Objects.requireNonNull(this.bufferSupplier.get(), "The supplied buffer is null");
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.w.dispose();
               s.cancel();
               EmptySubscription.error(e, this.downstream);
               return;
            }

            this.buffer = b;
            this.downstream.onSubscribe(this);
            this.timer = this.w.schedulePeriodically(this, this.timespan, this.timespan, this.unit);
            s.request(Long.MAX_VALUE);
         }
      }

      public void onNext(T t) {
         U b;
         synchronized (this) {
            b = this.buffer;
            if (b == null) {
               return;
            }

            b.add(t);
            if (b.size() < this.maxSize) {
               return;
            }

            this.buffer = null;
            this.producerIndex++;
         }

         if (this.restartTimerOnMaxSize) {
            this.timer.dispose();
         }

         this.fastPathOrderedEmitMax(b, false, this);

         try {
            b = Objects.requireNonNull(this.bufferSupplier.get(), "The supplied buffer is null");
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            this.cancel();
            this.downstream.onError(e);
            return;
         }

         synchronized (this) {
            this.buffer = b;
            this.consumerIndex++;
         }

         if (this.restartTimerOnMaxSize) {
            this.timer = this.w.schedulePeriodically(this, this.timespan, this.timespan, this.unit);
         }
      }

      public void onError(Throwable t) {
         synchronized (this) {
            this.buffer = null;
         }

         this.downstream.onError(t);
         this.w.dispose();
      }

      public void onComplete() {
         U b;
         synchronized (this) {
            b = this.buffer;
            this.buffer = null;
         }

         if (b != null) {
            this.queue.offer(b);
            this.done = true;
            if (this.enter()) {
               QueueDrainHelper.drainMaxLoop(this.queue, this.downstream, false, this, this);
            }

            this.w.dispose();
         }
      }

      public boolean accept(Subscriber<? super U> a, U v) {
         a.onNext(v);
         return true;
      }

      public void request(long n) {
         this.requested(n);
      }

      public void cancel() {
         if (!this.cancelled) {
            this.cancelled = true;
            this.dispose();
         }
      }

      @Override
      public void dispose() {
         synchronized (this) {
            this.buffer = null;
         }

         this.upstream.cancel();
         this.w.dispose();
      }

      @Override
      public boolean isDisposed() {
         return this.w.isDisposed();
      }

      @Override
      public void run() {
         U next;
         try {
            next = Objects.requireNonNull(this.bufferSupplier.get(), "The supplied buffer is null");
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            this.cancel();
            this.downstream.onError(e);
            return;
         }

         U current;
         synchronized (this) {
            current = this.buffer;
            if (current == null || this.producerIndex != this.consumerIndex) {
               return;
            }

            this.buffer = next;
         }

         this.fastPathOrderedEmitMax(current, false, this);
      }
   }

   static final class BufferExactUnboundedSubscriber<T, U extends Collection<? super T>>
      extends QueueDrainSubscriber<T, U, U>
      implements Subscription,
      Runnable,
      Disposable {
      final Supplier<U> bufferSupplier;
      final long timespan;
      final TimeUnit unit;
      final Scheduler scheduler;
      Subscription upstream;
      U buffer;
      final AtomicReference<Disposable> timer = new AtomicReference<>();

      BufferExactUnboundedSubscriber(Subscriber<? super U> actual, Supplier<U> bufferSupplier, long timespan, TimeUnit unit, Scheduler scheduler) {
         super(actual, new MpscLinkedQueue());
         this.bufferSupplier = bufferSupplier;
         this.timespan = timespan;
         this.unit = unit;
         this.scheduler = scheduler;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;

            U b;
            try {
               b = Objects.requireNonNull(this.bufferSupplier.get(), "The supplied buffer is null");
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.cancel();
               EmptySubscription.error(e, this.downstream);
               return;
            }

            this.buffer = b;
            this.downstream.onSubscribe(this);
            if (!this.cancelled) {
               s.request(Long.MAX_VALUE);
               Disposable d = this.scheduler.schedulePeriodicallyDirect(this, this.timespan, this.timespan, this.unit);
               if (!this.timer.compareAndSet(null, d)) {
                  d.dispose();
               }
            }
         }
      }

      public void onNext(T t) {
         synchronized (this) {
            U b = this.buffer;
            if (b != null) {
               b.add(t);
            }
         }
      }

      public void onError(Throwable t) {
         DisposableHelper.dispose(this.timer);
         synchronized (this) {
            this.buffer = null;
         }

         this.downstream.onError(t);
      }

      public void onComplete() {
         DisposableHelper.dispose(this.timer);
         U b;
         synchronized (this) {
            b = this.buffer;
            if (b == null) {
               return;
            }

            this.buffer = null;
         }

         this.queue.offer(b);
         this.done = true;
         if (this.enter()) {
            QueueDrainHelper.drainMaxLoop(this.queue, this.downstream, false, null, this);
         }
      }

      public void request(long n) {
         this.requested(n);
      }

      public void cancel() {
         this.cancelled = true;
         this.upstream.cancel();
         DisposableHelper.dispose(this.timer);
      }

      @Override
      public void run() {
         U next;
         try {
            next = Objects.requireNonNull(this.bufferSupplier.get(), "The supplied buffer is null");
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            this.cancel();
            this.downstream.onError(e);
            return;
         }

         U current;
         synchronized (this) {
            current = this.buffer;
            if (current == null) {
               return;
            }

            this.buffer = next;
         }

         this.fastPathEmitMax(current, false, this);
      }

      public boolean accept(Subscriber<? super U> a, U v) {
         this.downstream.onNext(v);
         return true;
      }

      @Override
      public void dispose() {
         this.cancel();
      }

      @Override
      public boolean isDisposed() {
         return this.timer.get() == DisposableHelper.DISPOSED;
      }
   }

   static final class BufferSkipBoundedSubscriber<T, U extends Collection<? super T>> extends QueueDrainSubscriber<T, U, U> implements Subscription, Runnable {
      final Supplier<U> bufferSupplier;
      final long timespan;
      final long timeskip;
      final TimeUnit unit;
      final Scheduler.Worker w;
      final List<U> buffers;
      Subscription upstream;

      BufferSkipBoundedSubscriber(Subscriber<? super U> actual, Supplier<U> bufferSupplier, long timespan, long timeskip, TimeUnit unit, Scheduler.Worker w) {
         super(actual, new MpscLinkedQueue());
         this.bufferSupplier = bufferSupplier;
         this.timespan = timespan;
         this.timeskip = timeskip;
         this.unit = unit;
         this.w = w;
         this.buffers = new LinkedList<>();
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;

            U b;
            try {
               b = Objects.requireNonNull(this.bufferSupplier.get(), "The supplied buffer is null");
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.w.dispose();
               s.cancel();
               EmptySubscription.error(e, this.downstream);
               return;
            }

            this.buffers.add(b);
            this.downstream.onSubscribe(this);
            s.request(Long.MAX_VALUE);
            this.w.schedulePeriodically(this, this.timeskip, this.timeskip, this.unit);
            this.w.schedule(new FlowableBufferTimed.BufferSkipBoundedSubscriber.RemoveFromBuffer(b), this.timespan, this.unit);
         }
      }

      public void onNext(T t) {
         synchronized (this) {
            for (U b : this.buffers) {
               b.add(t);
            }
         }
      }

      public void onError(Throwable t) {
         this.done = true;
         this.w.dispose();
         this.clear();
         this.downstream.onError(t);
      }

      public void onComplete() {
         List<U> bs;
         synchronized (this) {
            bs = new ArrayList<>(this.buffers);
            this.buffers.clear();
         }

         for (U b : bs) {
            this.queue.offer(b);
         }

         this.done = true;
         if (this.enter()) {
            QueueDrainHelper.drainMaxLoop(this.queue, this.downstream, false, this.w, this);
         }
      }

      public void request(long n) {
         this.requested(n);
      }

      public void cancel() {
         this.cancelled = true;
         this.upstream.cancel();
         this.w.dispose();
         this.clear();
      }

      void clear() {
         synchronized (this) {
            this.buffers.clear();
         }
      }

      @Override
      public void run() {
         if (!this.cancelled) {
            U b;
            try {
               b = Objects.requireNonNull(this.bufferSupplier.get(), "The supplied buffer is null");
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.cancel();
               this.downstream.onError(e);
               return;
            }

            synchronized (this) {
               if (this.cancelled) {
                  return;
               }

               this.buffers.add(b);
            }

            this.w.schedule(new FlowableBufferTimed.BufferSkipBoundedSubscriber.RemoveFromBuffer(b), this.timespan, this.unit);
         }
      }

      public boolean accept(Subscriber<? super U> a, U v) {
         a.onNext(v);
         return true;
      }

      final class RemoveFromBuffer implements Runnable {
         private final U buffer;

         RemoveFromBuffer(U buffer) {
            this.buffer = buffer;
         }

         @Override
         public void run() {
            synchronized (BufferSkipBoundedSubscriber.this) {
               BufferSkipBoundedSubscriber.this.buffers.remove(this.buffer);
            }

            BufferSkipBoundedSubscriber.this.fastPathOrderedEmitMax(this.buffer, false, BufferSkipBoundedSubscriber.this.w);
         }
      }
   }
}
