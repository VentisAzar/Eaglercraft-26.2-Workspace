package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.subscriptions.BasicIntQueueSubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.internal.util.NotificationLite;
import io.reactivex.rxjava3.operators.SimpleQueue;
import java.util.Objects;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReferenceArray;
import org.reactivestreams.Subscriber;

public final class MaybeMergeArray<T> extends Flowable<T> {
   final MaybeSource<? extends T>[] sources;

   public MaybeMergeArray(MaybeSource<? extends T>[] sources) {
      this.sources = sources;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      MaybeSource<? extends T>[] maybes = this.sources;
      int n = maybes.length;
      MaybeMergeArray.SimpleQueueWithConsumerIndex<Object> queue;
      if (n <= bufferSize()) {
         queue = new MaybeMergeArray.MpscFillOnceSimpleQueue<>(n);
      } else {
         queue = new MaybeMergeArray.ClqSimpleQueue<>();
      }

      MaybeMergeArray.MergeMaybeObserver<T> parent = new MaybeMergeArray.MergeMaybeObserver<>(s, n, queue);
      s.onSubscribe(parent);
      AtomicThrowable e = parent.errors;

      for (MaybeSource<? extends T> source : maybes) {
         if (parent.isCancelled() || e.get() != null) {
            return;
         }

         source.subscribe(parent);
      }
   }

   static final class ClqSimpleQueue<T> extends ConcurrentLinkedQueue<T> implements MaybeMergeArray.SimpleQueueWithConsumerIndex<T> {
      private static final long serialVersionUID = -4025173261791142821L;
      int consumerIndex;
      final AtomicInteger producerIndex = new AtomicInteger();

      @Override
      public boolean offer(T v1, T v2) {
         throw new UnsupportedOperationException();
      }

      @Override
      public boolean offer(T e) {
         this.producerIndex.getAndIncrement();
         return super.offer(e);
      }

      @Nullable
      @Override
      public T poll() {
         T v = (T)super.poll();
         if (v != null) {
            this.consumerIndex++;
         }

         return v;
      }

      @Override
      public int consumerIndex() {
         return this.consumerIndex;
      }

      @Override
      public int producerIndex() {
         return this.producerIndex.get();
      }

      @Override
      public void drop() {
         this.poll();
      }
   }

   static final class MergeMaybeObserver<T> extends BasicIntQueueSubscription<T> implements MaybeObserver<T> {
      private static final long serialVersionUID = -660395290758764731L;
      final Subscriber<? super T> downstream;
      final CompositeDisposable set;
      final AtomicLong requested;
      final MaybeMergeArray.SimpleQueueWithConsumerIndex<Object> queue;
      final AtomicThrowable errors;
      final int sourceCount;
      volatile boolean cancelled;
      boolean outputFused;
      long consumed;

      MergeMaybeObserver(Subscriber<? super T> actual, int sourceCount, MaybeMergeArray.SimpleQueueWithConsumerIndex<Object> queue) {
         this.downstream = actual;
         this.sourceCount = sourceCount;
         this.set = new CompositeDisposable();
         this.requested = new AtomicLong();
         this.errors = new AtomicThrowable();
         this.queue = queue;
      }

      @Override
      public int requestFusion(int mode) {
         if ((mode & 2) != 0) {
            this.outputFused = true;
            return 2;
         } else {
            return 0;
         }
      }

      @Nullable
      @Override
      public T poll() {
         Object o;
         do {
            o = this.queue.poll();
         } while (o == NotificationLite.COMPLETE);

         return (T)o;
      }

      @Override
      public boolean isEmpty() {
         return this.queue.isEmpty();
      }

      @Override
      public void clear() {
         this.queue.clear();
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            BackpressureHelper.add(this.requested, n);
            this.drain();
         }
      }

      public void cancel() {
         if (!this.cancelled) {
            this.cancelled = true;
            this.set.dispose();
            if (this.getAndIncrement() == 0) {
               this.queue.clear();
            }
         }
      }

      @Override
      public void onSubscribe(Disposable d) {
         this.set.add(d);
      }

      @Override
      public void onSuccess(T value) {
         this.queue.offer(value);
         this.drain();
      }

      @Override
      public void onError(Throwable e) {
         if (this.errors.tryAddThrowableOrReport(e)) {
            this.set.dispose();
            this.queue.offer(NotificationLite.COMPLETE);
            this.drain();
         }
      }

      @Override
      public void onComplete() {
         this.queue.offer(NotificationLite.COMPLETE);
         this.drain();
      }

      boolean isCancelled() {
         return this.cancelled;
      }

      void drainNormal() {
         int missed = 1;
         Subscriber<? super T> a = this.downstream;
         MaybeMergeArray.SimpleQueueWithConsumerIndex<Object> q = this.queue;
         long e = this.consumed;

         do {
            long r = this.requested.get();

            while (e != r) {
               if (this.cancelled) {
                  q.clear();
                  return;
               }

               Throwable ex = this.errors.get();
               if (ex != null) {
                  q.clear();
                  this.errors.tryTerminateConsumer(this.downstream);
                  return;
               }

               if (q.consumerIndex() == this.sourceCount) {
                  a.onComplete();
                  return;
               }

               Object v = q.poll();
               if (v == null) {
                  break;
               }

               if (v != NotificationLite.COMPLETE) {
                  a.onNext(v);
                  e++;
               }
            }

            if (e == r) {
               Throwable ex = this.errors.get();
               if (ex != null) {
                  q.clear();
                  this.errors.tryTerminateConsumer(this.downstream);
                  return;
               }

               while (q.peek() == NotificationLite.COMPLETE) {
                  q.drop();
               }

               if (q.consumerIndex() == this.sourceCount) {
                  a.onComplete();
                  return;
               }
            }

            this.consumed = e;
            missed = this.addAndGet(-missed);
         } while (missed != 0);
      }

      void drainFused() {
         int missed = 1;
         Subscriber<? super T> a = this.downstream;
         MaybeMergeArray.SimpleQueueWithConsumerIndex<Object> q = this.queue;

         while (!this.cancelled) {
            Throwable ex = this.errors.get();
            if (ex != null) {
               q.clear();
               a.onError(ex);
               return;
            }

            boolean d = q.producerIndex() == this.sourceCount;
            if (!q.isEmpty()) {
               a.onNext(null);
            }

            if (d) {
               a.onComplete();
               return;
            }

            missed = this.addAndGet(-missed);
            if (missed == 0) {
               return;
            }
         }

         q.clear();
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            if (this.outputFused) {
               this.drainFused();
            } else {
               this.drainNormal();
            }
         }
      }
   }

   static final class MpscFillOnceSimpleQueue<T> extends AtomicReferenceArray<T> implements MaybeMergeArray.SimpleQueueWithConsumerIndex<T> {
      private static final long serialVersionUID = -7969063454040569579L;
      final AtomicInteger producerIndex = new AtomicInteger();
      int consumerIndex;

      MpscFillOnceSimpleQueue(int length) {
         super(length);
      }

      @Override
      public boolean offer(T value) {
         Objects.requireNonNull(value, "value is null");
         int idx = this.producerIndex.getAndIncrement();
         if (idx < this.length()) {
            this.lazySet(idx, value);
            return true;
         } else {
            return false;
         }
      }

      @Override
      public boolean offer(T v1, T v2) {
         throw new UnsupportedOperationException();
      }

      @Nullable
      @Override
      public T poll() {
         int ci = this.consumerIndex;
         if (ci == this.length()) {
            return null;
         }

         AtomicInteger pi = this.producerIndex;

         do {
            T v = this.get(ci);
            if (v != null) {
               this.consumerIndex = ci + 1;
               this.lazySet(ci, null);
               return v;
            }
         } while (pi.get() != ci);

         return null;
      }

      @Override
      public T peek() {
         int ci = this.consumerIndex;
         return ci == this.length() ? null : this.get(ci);
      }

      @Override
      public void drop() {
         int ci = this.consumerIndex;
         this.lazySet(ci, null);
         this.consumerIndex = ci + 1;
      }

      @Override
      public boolean isEmpty() {
         return this.consumerIndex == this.producerIndex();
      }

      @Override
      public void clear() {
         while (this.poll() != null && !this.isEmpty()) {
         }
      }

      @Override
      public int consumerIndex() {
         return this.consumerIndex;
      }

      @Override
      public int producerIndex() {
         return this.producerIndex.get();
      }
   }

   interface SimpleQueueWithConsumerIndex<T> extends SimpleQueue<T> {
      @Nullable
      @Override
      T poll();

      T peek();

      void drop();

      int consumerIndex();

      int producerIndex();
   }
}
