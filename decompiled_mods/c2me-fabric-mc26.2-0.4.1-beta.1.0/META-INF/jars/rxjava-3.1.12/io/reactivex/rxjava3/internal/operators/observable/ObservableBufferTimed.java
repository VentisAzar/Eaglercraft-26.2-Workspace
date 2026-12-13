package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.internal.observers.QueueDrainObserver;
import io.reactivex.rxjava3.internal.queue.MpscLinkedQueue;
import io.reactivex.rxjava3.internal.util.QueueDrainHelper;
import io.reactivex.rxjava3.observers.SerializedObserver;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public final class ObservableBufferTimed<T, U extends Collection<? super T>> extends AbstractObservableWithUpstream<T, U> {
   final long timespan;
   final long timeskip;
   final TimeUnit unit;
   final Scheduler scheduler;
   final Supplier<U> bufferSupplier;
   final int maxSize;
   final boolean restartTimerOnMaxSize;

   public ObservableBufferTimed(
      ObservableSource<T> source,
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
   protected void subscribeActual(Observer<? super U> t) {
      if (this.timespan == this.timeskip && this.maxSize == Integer.MAX_VALUE) {
         this.source
            .subscribe(
               new ObservableBufferTimed.BufferExactUnboundedObserver<>(
                  new SerializedObserver<>(t), this.bufferSupplier, this.timespan, this.unit, this.scheduler
               )
            );
      } else {
         Scheduler.Worker w = this.scheduler.createWorker();
         if (this.timespan == this.timeskip) {
            this.source
               .subscribe(
                  new ObservableBufferTimed.BufferExactBoundedObserver<>(
                     new SerializedObserver<>(t), this.bufferSupplier, this.timespan, this.unit, this.maxSize, this.restartTimerOnMaxSize, w
                  )
               );
         } else {
            this.source
               .subscribe(
                  new ObservableBufferTimed.BufferSkipBoundedObserver<>(
                     new SerializedObserver<>(t), this.bufferSupplier, this.timespan, this.timeskip, this.unit, w
                  )
               );
         }
      }
   }

   static final class BufferExactBoundedObserver<T, U extends Collection<? super T>> extends QueueDrainObserver<T, U, U> implements Runnable, Disposable {
      final Supplier<U> bufferSupplier;
      final long timespan;
      final TimeUnit unit;
      final int maxSize;
      final boolean restartTimerOnMaxSize;
      final Scheduler.Worker w;
      U buffer;
      Disposable timer;
      Disposable upstream;
      long producerIndex;
      long consumerIndex;

      BufferExactBoundedObserver(
         Observer<? super U> actual, Supplier<U> bufferSupplier, long timespan, TimeUnit unit, int maxSize, boolean restartOnMaxSize, Scheduler.Worker w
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
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;

            U b;
            try {
               b = Objects.requireNonNull(this.bufferSupplier.get(), "The buffer supplied is null");
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               d.dispose();
               EmptyDisposable.error(e, this.downstream);
               this.w.dispose();
               return;
            }

            this.buffer = b;
            this.downstream.onSubscribe(this);
            this.timer = this.w.schedulePeriodically(this, this.timespan, this.timespan, this.unit);
         }
      }

      @Override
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

         this.fastPathOrderedEmit(b, false, this);

         try {
            b = Objects.requireNonNull(this.bufferSupplier.get(), "The buffer supplied is null");
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            this.downstream.onError(e);
            this.dispose();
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

      @Override
      public void onError(Throwable t) {
         synchronized (this) {
            this.buffer = null;
         }

         this.downstream.onError(t);
         this.w.dispose();
      }

      @Override
      public void onComplete() {
         this.w.dispose();
         U b;
         synchronized (this) {
            b = this.buffer;
            this.buffer = null;
         }

         if (b != null) {
            this.queue.offer(b);
            this.done = true;
            if (this.enter()) {
               QueueDrainHelper.drainLoop(this.queue, this.downstream, false, this, this);
            }
         }
      }

      public void accept(Observer<? super U> a, U v) {
         a.onNext(v);
      }

      @Override
      public void dispose() {
         if (!this.cancelled) {
            this.cancelled = true;
            this.upstream.dispose();
            this.w.dispose();
            synchronized (this) {
               this.buffer = null;
            }
         }
      }

      @Override
      public boolean isDisposed() {
         return this.cancelled;
      }

      @Override
      public void run() {
         U next;
         try {
            next = Objects.requireNonNull(this.bufferSupplier.get(), "The bufferSupplier returned a null buffer");
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            this.dispose();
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

         this.fastPathOrderedEmit(current, false, this);
      }
   }

   static final class BufferExactUnboundedObserver<T, U extends Collection<? super T>> extends QueueDrainObserver<T, U, U> implements Runnable, Disposable {
      final Supplier<U> bufferSupplier;
      final long timespan;
      final TimeUnit unit;
      final Scheduler scheduler;
      Disposable upstream;
      U buffer;
      final AtomicReference<Disposable> timer = new AtomicReference<>();

      BufferExactUnboundedObserver(Observer<? super U> actual, Supplier<U> bufferSupplier, long timespan, TimeUnit unit, Scheduler scheduler) {
         super(actual, new MpscLinkedQueue());
         this.bufferSupplier = bufferSupplier;
         this.timespan = timespan;
         this.unit = unit;
         this.scheduler = scheduler;
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;

            U b;
            try {
               b = Objects.requireNonNull(this.bufferSupplier.get(), "The buffer supplied is null");
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.dispose();
               EmptyDisposable.error(e, this.downstream);
               return;
            }

            this.buffer = b;
            this.downstream.onSubscribe(this);
            if (!DisposableHelper.isDisposed(this.timer.get())) {
               Disposable task = this.scheduler.schedulePeriodicallyDirect(this, this.timespan, this.timespan, this.unit);
               DisposableHelper.set(this.timer, task);
            }
         }
      }

      @Override
      public void onNext(T t) {
         synchronized (this) {
            U b = this.buffer;
            if (b != null) {
               b.add(t);
            }
         }
      }

      @Override
      public void onError(Throwable t) {
         synchronized (this) {
            this.buffer = null;
         }

         this.downstream.onError(t);
         DisposableHelper.dispose(this.timer);
      }

      @Override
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
               QueueDrainHelper.drainLoop(this.queue, this.downstream, false, null, this);
            }
         }

         DisposableHelper.dispose(this.timer);
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this.timer);
         this.upstream.dispose();
      }

      @Override
      public boolean isDisposed() {
         return this.timer.get() == DisposableHelper.DISPOSED;
      }

      @Override
      public void run() {
         U next;
         try {
            next = Objects.requireNonNull(this.bufferSupplier.get(), "The bufferSupplier returned a null buffer");
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            this.downstream.onError(e);
            this.dispose();
            return;
         }

         U current;
         synchronized (this) {
            current = this.buffer;
            if (current != null) {
               this.buffer = next;
            }
         }

         if (current == null) {
            DisposableHelper.dispose(this.timer);
         } else {
            this.fastPathEmit(current, false, this);
         }
      }

      public void accept(Observer<? super U> a, U v) {
         this.downstream.onNext(v);
      }
   }

   static final class BufferSkipBoundedObserver<T, U extends Collection<? super T>> extends QueueDrainObserver<T, U, U> implements Runnable, Disposable {
      final Supplier<U> bufferSupplier;
      final long timespan;
      final long timeskip;
      final TimeUnit unit;
      final Scheduler.Worker w;
      final List<U> buffers;
      Disposable upstream;

      BufferSkipBoundedObserver(Observer<? super U> actual, Supplier<U> bufferSupplier, long timespan, long timeskip, TimeUnit unit, Scheduler.Worker w) {
         super(actual, new MpscLinkedQueue());
         this.bufferSupplier = bufferSupplier;
         this.timespan = timespan;
         this.timeskip = timeskip;
         this.unit = unit;
         this.w = w;
         this.buffers = new LinkedList<>();
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;

            U b;
            try {
               b = Objects.requireNonNull(this.bufferSupplier.get(), "The buffer supplied is null");
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               d.dispose();
               EmptyDisposable.error(e, this.downstream);
               this.w.dispose();
               return;
            }

            this.buffers.add(b);
            this.downstream.onSubscribe(this);
            this.w.schedulePeriodically(this, this.timeskip, this.timeskip, this.unit);
            this.w.schedule(new ObservableBufferTimed.BufferSkipBoundedObserver.RemoveFromBufferEmit(b), this.timespan, this.unit);
         }
      }

      @Override
      public void onNext(T t) {
         synchronized (this) {
            for (U b : this.buffers) {
               b.add(t);
            }
         }
      }

      @Override
      public void onError(Throwable t) {
         this.done = true;
         this.clear();
         this.downstream.onError(t);
         this.w.dispose();
      }

      @Override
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
            QueueDrainHelper.drainLoop(this.queue, this.downstream, false, this.w, this);
         }
      }

      @Override
      public void dispose() {
         if (!this.cancelled) {
            this.cancelled = true;
            this.clear();
            this.upstream.dispose();
            this.w.dispose();
         }
      }

      @Override
      public boolean isDisposed() {
         return this.cancelled;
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
               b = Objects.requireNonNull(this.bufferSupplier.get(), "The bufferSupplier returned a null buffer");
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.downstream.onError(e);
               this.dispose();
               return;
            }

            synchronized (this) {
               if (this.cancelled) {
                  return;
               }

               this.buffers.add(b);
            }

            this.w.schedule(new ObservableBufferTimed.BufferSkipBoundedObserver.RemoveFromBuffer(b), this.timespan, this.unit);
         }
      }

      public void accept(Observer<? super U> a, U v) {
         a.onNext(v);
      }

      final class RemoveFromBuffer implements Runnable {
         private final U b;

         RemoveFromBuffer(U b) {
            this.b = b;
         }

         @Override
         public void run() {
            synchronized (BufferSkipBoundedObserver.this) {
               BufferSkipBoundedObserver.this.buffers.remove(this.b);
            }

            BufferSkipBoundedObserver.this.fastPathOrderedEmit(this.b, false, BufferSkipBoundedObserver.this.w);
         }
      }

      final class RemoveFromBufferEmit implements Runnable {
         private final U buffer;

         RemoveFromBufferEmit(U buffer) {
            this.buffer = buffer;
         }

         @Override
         public void run() {
            synchronized (BufferSkipBoundedObserver.this) {
               BufferSkipBoundedObserver.this.buffers.remove(this.buffer);
            }

            BufferSkipBoundedObserver.this.fastPathOrderedEmit(this.buffer, false, BufferSkipBoundedObserver.this.w);
         }
      }
   }
}
