package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableCache<T> extends AbstractFlowableWithUpstream<T, T> implements FlowableSubscriber<T> {
   final AtomicBoolean once;
   final int capacityHint;
   final AtomicReference<FlowableCache.CacheSubscription<T>[]> subscribers;
   static final FlowableCache.CacheSubscription[] EMPTY = new FlowableCache.CacheSubscription[0];
   static final FlowableCache.CacheSubscription[] TERMINATED = new FlowableCache.CacheSubscription[0];
   volatile long size;
   final FlowableCache.Node<T> head;
   FlowableCache.Node<T> tail;
   int tailOffset;
   Throwable error;
   volatile boolean done;

   public FlowableCache(Flowable<T> source, int capacityHint) {
      super(source);
      this.capacityHint = capacityHint;
      this.once = new AtomicBoolean();
      FlowableCache.Node<T> n = new FlowableCache.Node<>(capacityHint);
      this.head = n;
      this.tail = n;
      this.subscribers = new AtomicReference<>(EMPTY);
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> t) {
      FlowableCache.CacheSubscription<T> consumer = new FlowableCache.CacheSubscription<>(t, this);
      t.onSubscribe(consumer);
      this.add(consumer);
      if (!this.once.get() && this.once.compareAndSet(false, true)) {
         this.source.subscribe(this);
      } else {
         this.replay(consumer);
      }
   }

   boolean isConnected() {
      return this.once.get();
   }

   boolean hasSubscribers() {
      return ((FlowableCache.CacheSubscription[])this.subscribers.get()).length != 0;
   }

   long cachedEventCount() {
      return this.size;
   }

   void add(FlowableCache.CacheSubscription<T> consumer) {
      FlowableCache.CacheSubscription<T>[] current;
      FlowableCache.CacheSubscription<T>[] next;
      do {
         current = this.subscribers.get();
         if (current == TERMINATED) {
            return;
         }

         int n = current.length;
         next = new FlowableCache.CacheSubscription[n + 1];
         System.arraycopy(current, 0, next, 0, n);
         next[n] = consumer;
      } while (!this.subscribers.compareAndSet(current, next));
   }

   void remove(FlowableCache.CacheSubscription<T> consumer) {
      FlowableCache.CacheSubscription<T>[] current;
      FlowableCache.CacheSubscription<T>[] next;
      do {
         current = this.subscribers.get();
         int n = current.length;
         if (n == 0) {
            return;
         }

         int j = -1;

         for (int i = 0; i < n; i++) {
            if (current[i] == consumer) {
               j = i;
               break;
            }
         }

         if (j < 0) {
            return;
         }

         if (n == 1) {
            next = EMPTY;
         } else {
            next = new FlowableCache.CacheSubscription[n - 1];
            System.arraycopy(current, 0, next, 0, j);
            System.arraycopy(current, j + 1, next, j, n - j - 1);
         }
      } while (!this.subscribers.compareAndSet(current, next));
   }

   void replay(FlowableCache.CacheSubscription<T> consumer) {
      if (consumer.getAndIncrement() == 0) {
         int missed = 1;
         long index = consumer.index;
         int offset = consumer.offset;
         FlowableCache.Node<T> node = consumer.node;
         AtomicLong requested = consumer.requested;
         Subscriber<? super T> downstream = consumer.downstream;
         int capacity = this.capacityHint;

         while (true) {
            boolean sourceDone = this.done;
            boolean empty = this.size == index;
            if (sourceDone && empty) {
               consumer.node = null;
               Throwable ex = this.error;
               if (ex != null) {
                  downstream.onError(ex);
               } else {
                  downstream.onComplete();
               }

               return;
            }

            if (!empty) {
               long consumerRequested = requested.get();
               if (consumerRequested == Long.MIN_VALUE) {
                  consumer.node = null;
                  return;
               }

               if (consumerRequested != index) {
                  if (offset == capacity) {
                     node = node.next;
                     offset = 0;
                  }

                  downstream.onNext(node.values[offset]);
                  offset++;
                  index++;
                  continue;
               }
            }

            consumer.index = index;
            consumer.offset = offset;
            consumer.node = node;
            missed = consumer.addAndGet(-missed);
            if (missed == 0) {
               return;
            }
         }
      }
   }

   @Override
   public void onSubscribe(Subscription s) {
      s.request(Long.MAX_VALUE);
   }

   public void onNext(T t) {
      int tailOffset = this.tailOffset;
      if (tailOffset == this.capacityHint) {
         FlowableCache.Node<T> n = new FlowableCache.Node<>(tailOffset);
         n.values[0] = t;
         this.tailOffset = 1;
         this.tail.next = n;
         this.tail = n;
      } else {
         this.tail.values[tailOffset] = t;
         this.tailOffset = tailOffset + 1;
      }

      this.size++;

      for (FlowableCache.CacheSubscription<T> consumer : this.subscribers.get()) {
         this.replay(consumer);
      }
   }

   public void onError(Throwable t) {
      if (this.done) {
         RxJavaPlugins.onError(t);
      } else {
         this.error = t;
         this.done = true;

         for (FlowableCache.CacheSubscription<T> consumer : this.subscribers.getAndSet(TERMINATED)) {
            this.replay(consumer);
         }
      }
   }

   public void onComplete() {
      this.done = true;

      for (FlowableCache.CacheSubscription<T> consumer : this.subscribers.getAndSet(TERMINATED)) {
         this.replay(consumer);
      }
   }

   static final class CacheSubscription<T> extends AtomicInteger implements Subscription {
      private static final long serialVersionUID = 6770240836423125754L;
      final Subscriber<? super T> downstream;
      final FlowableCache<T> parent;
      final AtomicLong requested;
      FlowableCache.Node<T> node;
      int offset;
      long index;

      CacheSubscription(Subscriber<? super T> downstream, FlowableCache<T> parent) {
         this.downstream = downstream;
         this.parent = parent;
         this.node = parent.head;
         this.requested = new AtomicLong();
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            BackpressureHelper.addCancel(this.requested, n);
            this.parent.replay(this);
         }
      }

      public void cancel() {
         if (this.requested.getAndSet(Long.MIN_VALUE) != Long.MIN_VALUE) {
            this.parent.remove(this);
         }
      }
   }

   static final class Node<T> {
      final T[] values;
      volatile FlowableCache.Node<T> next;

      Node(int capacityHint) {
         this.values = (T[])(new Object[capacityHint]);
      }
   }
}
