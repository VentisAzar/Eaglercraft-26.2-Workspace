package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.operators.SpscLinkedArrayQueue;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableBufferBoundary<T, U extends Collection<? super T>, Open, Close> extends AbstractFlowableWithUpstream<T, U> {
   final Supplier<U> bufferSupplier;
   final Publisher<? extends Open> bufferOpen;
   final Function<? super Open, ? extends Publisher<? extends Close>> bufferClose;

   public FlowableBufferBoundary(
      Flowable<T> source,
      Publisher<? extends Open> bufferOpen,
      Function<? super Open, ? extends Publisher<? extends Close>> bufferClose,
      Supplier<U> bufferSupplier
   ) {
      super(source);
      this.bufferOpen = bufferOpen;
      this.bufferClose = bufferClose;
      this.bufferSupplier = bufferSupplier;
   }

   @Override
   protected void subscribeActual(Subscriber<? super U> s) {
      FlowableBufferBoundary.BufferBoundarySubscriber<T, U, Open, Close> parent = new FlowableBufferBoundary.BufferBoundarySubscriber<>(
         s, this.bufferOpen, this.bufferClose, this.bufferSupplier
      );
      s.onSubscribe(parent);
      this.source.subscribe(parent);
   }

   static final class BufferBoundarySubscriber<T, C extends Collection<? super T>, Open, Close>
      extends AtomicInteger
      implements FlowableSubscriber<T>,
      Subscription {
      private static final long serialVersionUID = -8466418554264089604L;
      final Subscriber<? super C> downstream;
      final Supplier<C> bufferSupplier;
      final Publisher<? extends Open> bufferOpen;
      final Function<? super Open, ? extends Publisher<? extends Close>> bufferClose;
      final CompositeDisposable subscribers;
      final AtomicLong requested;
      final AtomicReference<Subscription> upstream;
      final AtomicThrowable errors;
      volatile boolean done;
      final SpscLinkedArrayQueue<C> queue;
      volatile boolean cancelled;
      long index;
      Map<Long, C> buffers;
      long emitted;

      BufferBoundarySubscriber(
         Subscriber<? super C> actual,
         Publisher<? extends Open> bufferOpen,
         Function<? super Open, ? extends Publisher<? extends Close>> bufferClose,
         Supplier<C> bufferSupplier
      ) {
         this.downstream = actual;
         this.bufferSupplier = bufferSupplier;
         this.bufferOpen = bufferOpen;
         this.bufferClose = bufferClose;
         this.queue = new SpscLinkedArrayQueue(Flowable.bufferSize());
         this.subscribers = new CompositeDisposable();
         this.requested = new AtomicLong();
         this.upstream = new AtomicReference<>();
         this.buffers = new LinkedHashMap<>();
         this.errors = new AtomicThrowable();
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.setOnce(this.upstream, s)) {
            FlowableBufferBoundary.BufferBoundarySubscriber.BufferOpenSubscriber<Open> open = new FlowableBufferBoundary.BufferBoundarySubscriber.BufferOpenSubscriber<>(
               this
            );
            this.subscribers.add(open);
            this.bufferOpen.subscribe(open);
            s.request(Long.MAX_VALUE);
         }
      }

      public void onNext(T t) {
         synchronized (this) {
            Map<Long, C> bufs = this.buffers;
            if (bufs != null) {
               for (C b : bufs.values()) {
                  b.add(t);
               }
            }
         }
      }

      public void onError(Throwable t) {
         if (this.errors.tryAddThrowableOrReport(t)) {
            this.subscribers.dispose();
            synchronized (this) {
               this.buffers = null;
            }

            this.done = true;
            this.drain();
         }
      }

      public void onComplete() {
         this.subscribers.dispose();
         synchronized (this) {
            Map<Long, C> bufs = this.buffers;
            if (bufs == null) {
               return;
            }

            for (C b : bufs.values()) {
               this.queue.offer(b);
            }

            this.buffers = null;
         }

         this.done = true;
         this.drain();
      }

      public void request(long n) {
         BackpressureHelper.add(this.requested, n);
         this.drain();
      }

      public void cancel() {
         if (SubscriptionHelper.cancel(this.upstream)) {
            this.cancelled = true;
            this.subscribers.dispose();
            synchronized (this) {
               this.buffers = null;
            }

            if (this.getAndIncrement() != 0) {
               this.queue.clear();
            }
         }
      }

      void open(Open token) {
         Publisher<? extends Close> p;
         C buf;
         try {
            buf = Objects.requireNonNull(this.bufferSupplier.get(), "The bufferSupplier returned a null Collection");
            p = Objects.requireNonNull((Publisher<? extends Close>)this.bufferClose.apply(token), "The bufferClose returned a null Publisher");
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            SubscriptionHelper.cancel(this.upstream);
            this.onError(ex);
            return;
         }

         long idx = (long)(this.index++);
         synchronized (this) {
            Map<Long, C> bufs = this.buffers;
            if (bufs == null) {
               return;
            }

            bufs.put(idx, buf);
         }

         FlowableBufferBoundary.BufferCloseSubscriber<T, C> bc = new FlowableBufferBoundary.BufferCloseSubscriber<>(this, idx);
         this.subscribers.add(bc);
         p.subscribe(bc);
      }

      void openComplete(FlowableBufferBoundary.BufferBoundarySubscriber.BufferOpenSubscriber<Open> os) {
         this.subscribers.delete(os);
         if (this.subscribers.size() == 0) {
            SubscriptionHelper.cancel(this.upstream);
            this.done = true;
            this.drain();
         }
      }

      void close(FlowableBufferBoundary.BufferCloseSubscriber<T, C> closer, long idx) {
         this.subscribers.delete(closer);
         boolean makeDone = false;
         if (this.subscribers.size() == 0) {
            makeDone = true;
            SubscriptionHelper.cancel(this.upstream);
         }

         synchronized (this) {
            Map<Long, C> bufs = this.buffers;
            if (bufs == null) {
               return;
            }

            this.queue.offer(this.buffers.remove(idx));
         }

         if (makeDone) {
            this.done = true;
         }

         this.drain();
      }

      void boundaryError(Disposable subscriber, Throwable ex) {
         SubscriptionHelper.cancel(this.upstream);
         this.subscribers.delete(subscriber);
         this.onError(ex);
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            int missed = 1;
            long e = this.emitted;
            Subscriber<? super C> a = this.downstream;
            SpscLinkedArrayQueue<C> q = this.queue;

            do {
               long r;
               for (r = this.requested.get(); e != r; e++) {
                  if (this.cancelled) {
                     q.clear();
                     return;
                  }

                  boolean d = this.done;
                  if (d && this.errors.get() != null) {
                     q.clear();
                     this.errors.tryTerminateConsumer(a);
                     return;
                  }

                  C v = q.poll();
                  boolean empty = v == null;
                  if (d && empty) {
                     a.onComplete();
                     return;
                  }

                  if (empty) {
                     break;
                  }

                  a.onNext(v);
               }

               if (e == r) {
                  if (this.cancelled) {
                     q.clear();
                     return;
                  }

                  if (this.done) {
                     if (this.errors.get() != null) {
                        q.clear();
                        this.errors.tryTerminateConsumer(a);
                        return;
                     }

                     if (q.isEmpty()) {
                        a.onComplete();
                        return;
                     }
                  }
               }

               this.emitted = e;
               missed = this.addAndGet(-missed);
            } while (missed != 0);
         }
      }

      static final class BufferOpenSubscriber<Open> extends AtomicReference<Subscription> implements FlowableSubscriber<Open>, Disposable {
         private static final long serialVersionUID = -8498650778633225126L;
         final FlowableBufferBoundary.BufferBoundarySubscriber<?, ?, Open, ?> parent;

         BufferOpenSubscriber(FlowableBufferBoundary.BufferBoundarySubscriber<?, ?, Open, ?> parent) {
            this.parent = parent;
         }

         @Override
         public void onSubscribe(Subscription s) {
            SubscriptionHelper.setOnce(this, s, Long.MAX_VALUE);
         }

         public void onNext(Open t) {
            this.parent.open(t);
         }

         public void onError(Throwable t) {
            this.lazySet(SubscriptionHelper.CANCELLED);
            this.parent.boundaryError(this, t);
         }

         public void onComplete() {
            this.lazySet(SubscriptionHelper.CANCELLED);
            this.parent.openComplete(this);
         }

         @Override
         public void dispose() {
            SubscriptionHelper.cancel(this);
         }

         @Override
         public boolean isDisposed() {
            return this.get() == SubscriptionHelper.CANCELLED;
         }
      }
   }

   static final class BufferCloseSubscriber<T, C extends Collection<? super T>>
      extends AtomicReference<Subscription>
      implements FlowableSubscriber<Object>,
      Disposable {
      private static final long serialVersionUID = -8498650778633225126L;
      final FlowableBufferBoundary.BufferBoundarySubscriber<T, C, ?, ?> parent;
      final long index;

      BufferCloseSubscriber(FlowableBufferBoundary.BufferBoundarySubscriber<T, C, ?, ?> parent, long index) {
         this.parent = parent;
         this.index = index;
      }

      @Override
      public void onSubscribe(Subscription s) {
         SubscriptionHelper.setOnce(this, s, Long.MAX_VALUE);
      }

      public void onNext(Object t) {
         Subscription s = this.get();
         if (s != SubscriptionHelper.CANCELLED) {
            this.lazySet(SubscriptionHelper.CANCELLED);
            s.cancel();
            this.parent.close(this, this.index);
         }
      }

      public void onError(Throwable t) {
         if (this.get() != SubscriptionHelper.CANCELLED) {
            this.lazySet(SubscriptionHelper.CANCELLED);
            this.parent.boundaryError(this, t);
         } else {
            RxJavaPlugins.onError(t);
         }
      }

      public void onComplete() {
         if (this.get() != SubscriptionHelper.CANCELLED) {
            this.lazySet(SubscriptionHelper.CANCELLED);
            this.parent.close(this, this.index);
         }
      }

      @Override
      public void dispose() {
         SubscriptionHelper.cancel(this);
      }

      @Override
      public boolean isDisposed() {
         return this.get() == SubscriptionHelper.CANCELLED;
      }
   }
}
