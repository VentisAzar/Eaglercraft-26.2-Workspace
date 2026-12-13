package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.BooleanSupplier;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.internal.util.QueueDrainHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableBuffer<T, C extends Collection<? super T>> extends AbstractFlowableWithUpstream<T, C> {
   final int size;
   final int skip;
   final Supplier<C> bufferSupplier;

   public FlowableBuffer(Flowable<T> source, int size, int skip, Supplier<C> bufferSupplier) {
      super(source);
      this.size = size;
      this.skip = skip;
      this.bufferSupplier = bufferSupplier;
   }

   @Override
   public void subscribeActual(Subscriber<? super C> s) {
      if (this.size == this.skip) {
         this.source.subscribe(new FlowableBuffer.PublisherBufferExactSubscriber<>(s, this.size, this.bufferSupplier));
      } else if (this.skip > this.size) {
         this.source.subscribe(new FlowableBuffer.PublisherBufferSkipSubscriber<>(s, this.size, this.skip, this.bufferSupplier));
      } else {
         this.source.subscribe(new FlowableBuffer.PublisherBufferOverlappingSubscriber<>(s, this.size, this.skip, this.bufferSupplier));
      }
   }

   static final class PublisherBufferExactSubscriber<T, C extends Collection<? super T>> implements FlowableSubscriber<T>, Subscription {
      final Subscriber<? super C> downstream;
      final Supplier<C> bufferSupplier;
      final int size;
      C buffer;
      Subscription upstream;
      boolean done;
      int index;

      PublisherBufferExactSubscriber(Subscriber<? super C> actual, int size, Supplier<C> bufferSupplier) {
         this.downstream = actual;
         this.size = size;
         this.bufferSupplier = bufferSupplier;
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            this.upstream.request(BackpressureHelper.multiplyCap(n, this.size));
         }
      }

      public void cancel() {
         this.upstream.cancel();
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
         }
      }

      public void onNext(T t) {
         if (!this.done) {
            C b = this.buffer;
            if (b == null) {
               try {
                  b = Objects.requireNonNull(this.bufferSupplier.get(), "The bufferSupplier returned a null buffer");
               } catch (Throwable e) {
                  Exceptions.throwIfFatal(e);
                  this.cancel();
                  this.onError(e);
                  return;
               }

               this.buffer = b;
            }

            b.add(t);
            int i = this.index + 1;
            if (i == this.size) {
               this.index = 0;
               this.buffer = null;
               this.downstream.onNext(b);
            } else {
               this.index = i;
            }
         }
      }

      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.buffer = null;
            this.done = true;
            this.downstream.onError(t);
         }
      }

      public void onComplete() {
         if (!this.done) {
            this.done = true;
            C b = this.buffer;
            this.buffer = null;
            if (b != null) {
               this.downstream.onNext(b);
            }

            this.downstream.onComplete();
         }
      }
   }

   static final class PublisherBufferOverlappingSubscriber<T, C extends Collection<? super T>>
      extends AtomicLong
      implements FlowableSubscriber<T>,
      Subscription,
      BooleanSupplier {
      private static final long serialVersionUID = -7370244972039324525L;
      final Subscriber<? super C> downstream;
      final Supplier<C> bufferSupplier;
      final int size;
      final int skip;
      final ArrayDeque<C> buffers;
      final AtomicBoolean once;
      Subscription upstream;
      boolean done;
      int index;
      volatile boolean cancelled;
      long produced;

      PublisherBufferOverlappingSubscriber(Subscriber<? super C> actual, int size, int skip, Supplier<C> bufferSupplier) {
         this.downstream = actual;
         this.size = size;
         this.skip = skip;
         this.bufferSupplier = bufferSupplier;
         this.once = new AtomicBoolean();
         this.buffers = new ArrayDeque<>();
      }

      @Override
      public boolean getAsBoolean() {
         return this.cancelled;
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            if (QueueDrainHelper.postCompleteRequest(n, this.downstream, this.buffers, this, this)) {
               return;
            }

            if (!this.once.get() && this.once.compareAndSet(false, true)) {
               long u = BackpressureHelper.multiplyCap(this.skip, n - 1L);
               long r = BackpressureHelper.addCap(this.size, u);
               this.upstream.request(r);
            } else {
               long r = BackpressureHelper.multiplyCap(this.skip, n);
               this.upstream.request(r);
            }
         }
      }

      public void cancel() {
         this.cancelled = true;
         this.upstream.cancel();
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
         }
      }

      public void onNext(T t) {
         if (!this.done) {
            ArrayDeque<C> bs = this.buffers;
            int i = this.index;
            if (i++ == 0) {
               C b;
               try {
                  b = Objects.requireNonNull(this.bufferSupplier.get(), "The bufferSupplier returned a null buffer");
               } catch (Throwable e) {
                  Exceptions.throwIfFatal(e);
                  this.cancel();
                  this.onError(e);
                  return;
               }

               bs.offer(b);
            }

            C b = bs.peek();
            if (b.size() + 1 == this.size) {
               bs.poll();
               b.add(t);
               this.produced++;
               this.downstream.onNext(b);
            }

            for (C b0 : bs) {
               b0.add(t);
            }

            if (i == this.skip) {
               i = 0;
            }

            this.index = i;
         }
      }

      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.done = true;
            this.buffers.clear();
            this.downstream.onError(t);
         }
      }

      public void onComplete() {
         if (!this.done) {
            this.done = true;
            long p = this.produced;
            if (p != 0L) {
               BackpressureHelper.produced(this, p);
            }

            QueueDrainHelper.postComplete(this.downstream, this.buffers, this, this);
         }
      }
   }

   static final class PublisherBufferSkipSubscriber<T, C extends Collection<? super T>> extends AtomicInteger implements FlowableSubscriber<T>, Subscription {
      private static final long serialVersionUID = -5616169793639412593L;
      final Subscriber<? super C> downstream;
      final Supplier<C> bufferSupplier;
      final int size;
      final int skip;
      C buffer;
      Subscription upstream;
      boolean done;
      int index;

      PublisherBufferSkipSubscriber(Subscriber<? super C> actual, int size, int skip, Supplier<C> bufferSupplier) {
         this.downstream = actual;
         this.size = size;
         this.skip = skip;
         this.bufferSupplier = bufferSupplier;
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            if (this.get() == 0 && this.compareAndSet(0, 1)) {
               long u = BackpressureHelper.multiplyCap(n, this.size);
               long v = BackpressureHelper.multiplyCap(this.skip - this.size, n - 1L);
               this.upstream.request(BackpressureHelper.addCap(u, v));
            } else {
               this.upstream.request(BackpressureHelper.multiplyCap(this.skip, n));
            }
         }
      }

      public void cancel() {
         this.upstream.cancel();
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
         }
      }

      public void onNext(T t) {
         if (!this.done) {
            C b = this.buffer;
            int i = this.index;
            if (i++ == 0) {
               try {
                  b = Objects.requireNonNull(this.bufferSupplier.get(), "The bufferSupplier returned a null buffer");
               } catch (Throwable e) {
                  Exceptions.throwIfFatal(e);
                  this.cancel();
                  this.onError(e);
                  return;
               }

               this.buffer = b;
            }

            if (b != null) {
               b.add(t);
               if (b.size() == this.size) {
                  this.buffer = null;
                  this.downstream.onNext(b);
               }
            }

            if (i == this.skip) {
               i = 0;
            }

            this.index = i;
         }
      }

      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.done = true;
            this.buffer = null;
            this.downstream.onError(t);
         }
      }

      public void onComplete() {
         if (!this.done) {
            this.done = true;
            C b = this.buffer;
            this.buffer = null;
            if (b != null) {
               this.downstream.onNext(b);
            }

            this.downstream.onComplete();
         }
      }
   }
}
