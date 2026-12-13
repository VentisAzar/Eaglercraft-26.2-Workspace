package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.queue.MpscLinkedQueue;
import io.reactivex.rxjava3.internal.subscribers.QueueDrainSubscriber;
import io.reactivex.rxjava3.internal.subscriptions.EmptySubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.QueueDrainHelper;
import io.reactivex.rxjava3.subscribers.DisposableSubscriber;
import io.reactivex.rxjava3.subscribers.SerializedSubscriber;
import java.util.Collection;
import java.util.Objects;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableBufferExactBoundary<T, U extends Collection<? super T>, B> extends AbstractFlowableWithUpstream<T, U> {
   final Publisher<B> boundary;
   final Supplier<U> bufferSupplier;

   public FlowableBufferExactBoundary(Flowable<T> source, Publisher<B> boundary, Supplier<U> bufferSupplier) {
      super(source);
      this.boundary = boundary;
      this.bufferSupplier = bufferSupplier;
   }

   @Override
   protected void subscribeActual(Subscriber<? super U> s) {
      this.source.subscribe(new FlowableBufferExactBoundary.BufferExactBoundarySubscriber<>(new SerializedSubscriber(s), this.bufferSupplier, this.boundary));
   }

   static final class BufferBoundarySubscriber<T, U extends Collection<? super T>, B> extends DisposableSubscriber<B> {
      final FlowableBufferExactBoundary.BufferExactBoundarySubscriber<T, U, B> parent;

      BufferBoundarySubscriber(FlowableBufferExactBoundary.BufferExactBoundarySubscriber<T, U, B> parent) {
         this.parent = parent;
      }

      public void onNext(B t) {
         this.parent.next();
      }

      public void onError(Throwable t) {
         this.parent.onError(t);
      }

      public void onComplete() {
         this.parent.onComplete();
      }
   }

   static final class BufferExactBoundarySubscriber<T, U extends Collection<? super T>, B>
      extends QueueDrainSubscriber<T, U, U>
      implements Subscription,
      Disposable {
      final Supplier<U> bufferSupplier;
      final Publisher<B> boundary;
      Subscription upstream;
      Disposable other;
      U buffer;

      BufferExactBoundarySubscriber(Subscriber<? super U> actual, Supplier<U> bufferSupplier, Publisher<B> boundary) {
         super(actual, new MpscLinkedQueue());
         this.bufferSupplier = bufferSupplier;
         this.boundary = boundary;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;

            U b;
            try {
               b = Objects.requireNonNull(this.bufferSupplier.get(), "The buffer supplied is null");
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.cancelled = true;
               s.cancel();
               EmptySubscription.error(e, this.downstream);
               return;
            }

            this.buffer = b;
            FlowableBufferExactBoundary.BufferBoundarySubscriber<T, U, B> bs = new FlowableBufferExactBoundary.BufferBoundarySubscriber<>(this);
            this.other = bs;
            this.downstream.onSubscribe(this);
            if (!this.cancelled) {
               s.request(Long.MAX_VALUE);
               this.boundary.subscribe(bs);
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
         this.cancel();
         this.downstream.onError(t);
      }

      public void onComplete() {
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
            QueueDrainHelper.drainMaxLoop(this.queue, this.downstream, false, this, this);
         }
      }

      public void request(long n) {
         this.requested(n);
      }

      public void cancel() {
         if (!this.cancelled) {
            this.cancelled = true;
            this.other.dispose();
            this.upstream.cancel();
            if (this.enter()) {
               this.queue.clear();
            }
         }
      }

      void next() {
         U next;
         try {
            next = Objects.requireNonNull(this.bufferSupplier.get(), "The buffer supplied is null");
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            this.cancel();
            this.downstream.onError(e);
            return;
         }

         U b;
         synchronized (this) {
            b = this.buffer;
            if (b == null) {
               return;
            }

            this.buffer = next;
         }

         this.fastPathEmitMax(b, false, this);
      }

      @Override
      public void dispose() {
         this.cancel();
      }

      @Override
      public boolean isDisposed() {
         return this.cancelled;
      }

      public boolean accept(Subscriber<? super U> a, U v) {
         this.downstream.onNext(v);
         return true;
      }
   }
}
