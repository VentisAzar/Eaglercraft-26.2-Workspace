package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.exceptions.MissingBackpressureException;
import io.reactivex.rxjava3.flowables.GroupedFlowable;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.subscriptions.BasicIntQueueSubscription;
import io.reactivex.rxjava3.internal.subscriptions.EmptySubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.internal.util.EmptyComponent;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.operators.SpscLinkedArrayQueue;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableGroupBy<T, K, V> extends AbstractFlowableWithUpstream<T, GroupedFlowable<K, V>> {
   final Function<? super T, ? extends K> keySelector;
   final Function<? super T, ? extends V> valueSelector;
   final int bufferSize;
   final boolean delayError;
   final Function<? super Consumer<Object>, ? extends Map<K, Object>> mapFactory;

   public FlowableGroupBy(
      Flowable<T> source,
      Function<? super T, ? extends K> keySelector,
      Function<? super T, ? extends V> valueSelector,
      int bufferSize,
      boolean delayError,
      Function<? super Consumer<Object>, ? extends Map<K, Object>> mapFactory
   ) {
      super(source);
      this.keySelector = keySelector;
      this.valueSelector = valueSelector;
      this.bufferSize = bufferSize;
      this.delayError = delayError;
      this.mapFactory = mapFactory;
   }

   @Override
   protected void subscribeActual(Subscriber<? super GroupedFlowable<K, V>> s) {
      Map<Object, FlowableGroupBy.GroupedUnicast<K, V>> groups;
      Queue<FlowableGroupBy.GroupedUnicast<K, V>> evictedGroups;
      try {
         if (this.mapFactory == null) {
            evictedGroups = null;
            groups = new ConcurrentHashMap<>();
         } else {
            evictedGroups = new ConcurrentLinkedQueue<>();
            Consumer<Object> evictionAction = new FlowableGroupBy.EvictionAction<>(evictedGroups);
            groups = (Map<Object, FlowableGroupBy.GroupedUnicast<K, V>>)this.mapFactory.apply(evictionAction);
         }
      } catch (Throwable e) {
         Exceptions.throwIfFatal(e);
         s.onSubscribe(EmptyComponent.INSTANCE);
         s.onError(e);
         return;
      }

      FlowableGroupBy.GroupBySubscriber<T, K, V> subscriber = new FlowableGroupBy.GroupBySubscriber<>(
         s, this.keySelector, this.valueSelector, this.bufferSize, this.delayError, groups, evictedGroups
      );
      this.source.subscribe(subscriber);
   }

   static final class EvictionAction<K, V> implements Consumer<FlowableGroupBy.GroupedUnicast<K, V>> {
      final Queue<FlowableGroupBy.GroupedUnicast<K, V>> evictedGroups;

      EvictionAction(Queue<FlowableGroupBy.GroupedUnicast<K, V>> evictedGroups) {
         this.evictedGroups = evictedGroups;
      }

      public void accept(FlowableGroupBy.GroupedUnicast<K, V> value) {
         this.evictedGroups.offer(value);
      }
   }

   public static final class GroupBySubscriber<T, K, V> extends AtomicLong implements FlowableSubscriber<T>, Subscription {
      private static final long serialVersionUID = -3688291656102519502L;
      final Subscriber<? super GroupedFlowable<K, V>> downstream;
      final Function<? super T, ? extends K> keySelector;
      final Function<? super T, ? extends V> valueSelector;
      final int bufferSize;
      final int limit;
      final boolean delayError;
      final Map<Object, FlowableGroupBy.GroupedUnicast<K, V>> groups;
      final Queue<FlowableGroupBy.GroupedUnicast<K, V>> evictedGroups;
      static final Object NULL_KEY = new Object();
      Subscription upstream;
      final AtomicBoolean cancelled = new AtomicBoolean();
      long emittedGroups;
      final AtomicInteger groupCount = new AtomicInteger(1);
      final AtomicLong groupConsumed = new AtomicLong();
      boolean done;

      public GroupBySubscriber(
         Subscriber<? super GroupedFlowable<K, V>> actual,
         Function<? super T, ? extends K> keySelector,
         Function<? super T, ? extends V> valueSelector,
         int bufferSize,
         boolean delayError,
         Map<Object, FlowableGroupBy.GroupedUnicast<K, V>> groups,
         Queue<FlowableGroupBy.GroupedUnicast<K, V>> evictedGroups
      ) {
         this.downstream = actual;
         this.keySelector = keySelector;
         this.valueSelector = valueSelector;
         this.bufferSize = bufferSize;
         this.limit = bufferSize - (bufferSize >> 2);
         this.delayError = delayError;
         this.groups = groups;
         this.evictedGroups = evictedGroups;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
            s.request(this.bufferSize);
         }
      }

      public void onNext(T t) {
         if (!this.done) {
            K key;
            try {
               key = (K)this.keySelector.apply(t);
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               this.upstream.cancel();
               this.onError(ex);
               return;
            }

            boolean newGroup = false;
            Object mapKey = key != null ? key : NULL_KEY;
            FlowableGroupBy.GroupedUnicast<K, V> group = this.groups.get(mapKey);
            if (group == null) {
               if (this.cancelled.get()) {
                  return;
               }

               group = FlowableGroupBy.GroupedUnicast.createWith(key, this.bufferSize, this, this.delayError);
               this.groups.put(mapKey, group);
               this.groupCount.getAndIncrement();
               newGroup = true;
            }

            V v;
            try {
               v = ExceptionHelper.nullCheck((V)this.valueSelector.apply(t), "The valueSelector returned a null value.");
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               this.upstream.cancel();
               if (newGroup) {
                  if (this.emittedGroups == this.get()) {
                     MissingBackpressureException mbe = groupHangWarning(this.emittedGroups);
                     mbe.initCause(ex);
                     this.onError(mbe);
                     return;
                  }

                  this.downstream.onNext(group);
               }

               this.onError(ex);
               return;
            }

            group.onNext(v);
            this.completeEvictions();
            if (newGroup) {
               if (this.emittedGroups != this.get()) {
                  this.emittedGroups++;
                  this.downstream.onNext(group);
                  if (group.state.tryAbandon()) {
                     this.cancel(key);
                     group.onComplete();
                     this.requestGroup(1L);
                  }
               } else {
                  this.upstream.cancel();
                  this.onError(groupHangWarning(this.emittedGroups));
               }
            }
         }
      }

      static MissingBackpressureException groupHangWarning(long n) {
         return new MissingBackpressureException(
            "Unable to emit a new group (#"
               + n
               + ") due to lack of requests. Please make sure the downstream can always accept a new group as well as each group is consumed in order for the whole operator to be able to proceed."
         );
      }

      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.done = true;

            for (FlowableGroupBy.GroupedUnicast<K, V> g : this.groups.values()) {
               g.onError(t);
            }

            this.groups.clear();
            this.completeEvictions();
            this.downstream.onError(t);
         }
      }

      public void onComplete() {
         if (!this.done) {
            for (FlowableGroupBy.GroupedUnicast<K, V> g : this.groups.values()) {
               g.onComplete();
            }

            this.groups.clear();
            this.completeEvictions();
            this.done = true;
            this.downstream.onComplete();
         }
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            BackpressureHelper.add(this, n);
         }
      }

      public void cancel() {
         if (this.cancelled.compareAndSet(false, true)) {
            this.completeEvictions();
            if (this.groupCount.decrementAndGet() == 0) {
               this.upstream.cancel();
            }
         }
      }

      private void completeEvictions() {
         if (this.evictedGroups != null) {
            int count = 0;

            FlowableGroupBy.GroupedUnicast<K, V> evictedGroup;
            while ((evictedGroup = this.evictedGroups.poll()) != null) {
               if (evictedGroup.state.tryComplete()) {
                  count++;
               }
            }

            if (count != 0) {
               this.groupCount.addAndGet(-count);
            }
         }
      }

      public void cancel(K key) {
         Object mapKey = key != null ? key : NULL_KEY;
         if (this.groups.remove(mapKey) != null && this.groupCount.decrementAndGet() == 0) {
            this.upstream.cancel();
         }
      }

      void requestGroup(long n) {
         AtomicLong groupConsumed = this.groupConsumed;
         int limit = this.limit;

         long currentConsumed;
         long newConsumed;
         do {
            currentConsumed = groupConsumed.get();
            newConsumed = BackpressureHelper.addCap(currentConsumed, n);
         } while (!groupConsumed.compareAndSet(currentConsumed, newConsumed));

         for (; newConsumed >= limit; newConsumed = groupConsumed.get()) {
            long newConsumedAfterLimit = newConsumed - limit;
            if (groupConsumed.compareAndSet(newConsumed, newConsumedAfterLimit)) {
               this.upstream.request(limit);
            }
         }
      }
   }

   static final class GroupedUnicast<K, T> extends GroupedFlowable<K, T> {
      final FlowableGroupBy.State<T, K> state;

      public static <T, K> FlowableGroupBy.GroupedUnicast<K, T> createWith(
         K key, int bufferSize, FlowableGroupBy.GroupBySubscriber<?, K, T> parent, boolean delayError
      ) {
         FlowableGroupBy.State<T, K> state = new FlowableGroupBy.State<>(bufferSize, parent, key, delayError);
         return new FlowableGroupBy.GroupedUnicast<>(key, state);
      }

      protected GroupedUnicast(K key, FlowableGroupBy.State<T, K> state) {
         super(key);
         this.state = state;
      }

      @Override
      protected void subscribeActual(Subscriber<? super T> s) {
         this.state.subscribe(s);
      }

      public void onNext(T t) {
         this.state.onNext(t);
      }

      public void onError(Throwable e) {
         this.state.onError(e);
      }

      public void onComplete() {
         this.state.onComplete();
      }
   }

   static final class State<T, K> extends BasicIntQueueSubscription<T> implements Publisher<T> {
      private static final long serialVersionUID = -3852313036005250360L;
      final K key;
      final SpscLinkedArrayQueue<T> queue;
      final FlowableGroupBy.GroupBySubscriber<?, K, T> parent;
      final boolean delayError;
      final AtomicLong requested = new AtomicLong();
      volatile boolean done;
      Throwable error;
      final AtomicBoolean cancelled = new AtomicBoolean();
      final AtomicReference<Subscriber<? super T>> actual = new AtomicReference<>();
      boolean outputFused;
      int produced;
      final AtomicInteger once = new AtomicInteger();
      static final int FRESH = 0;
      static final int HAS_SUBSCRIBER = 1;
      static final int ABANDONED = 2;
      static final int ABANDONED_HAS_SUBSCRIBER = 3;
      final AtomicBoolean evictOnce = new AtomicBoolean();

      State(int bufferSize, FlowableGroupBy.GroupBySubscriber<?, K, T> parent, K key, boolean delayError) {
         this.queue = new SpscLinkedArrayQueue<>(bufferSize);
         this.parent = parent;
         this.key = key;
         this.delayError = delayError;
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            BackpressureHelper.add(this.requested, n);
            this.drain();
         }
      }

      public void cancel() {
         if (this.cancelled.compareAndSet(false, true)) {
            this.cancelParent();
            this.drain();
         }
      }

      public void subscribe(Subscriber<? super T> subscriber) {
         int s;
         int u;
         do {
            s = this.once.get();
            if ((s & 1) != 0) {
               EmptySubscription.error(new IllegalStateException("Only one Subscriber allowed!"), subscriber);
               return;
            }

            u = s | 1;
         } while (!this.once.compareAndSet(s, u));

         subscriber.onSubscribe(this);
         this.actual.lazySet(subscriber);
         if (this.cancelled.get()) {
            this.actual.lazySet(null);
         } else {
            this.drain();
         }
      }

      public void onNext(T t) {
         this.queue.offer(t);
         this.drain();
      }

      public void onError(Throwable e) {
         this.error = e;
         this.done = true;
         this.drain();
      }

      public void onComplete() {
         this.done = true;
         this.drain();
      }

      boolean tryComplete() {
         boolean canEvict = this.evictOnce.compareAndSet(false, true);
         this.done = true;
         this.drain();
         return canEvict;
      }

      void cancelParent() {
         if ((this.once.get() & 2) == 0 && this.evictOnce.compareAndSet(false, true)) {
            this.parent.cancel(this.key);
         }
      }

      boolean tryAbandon() {
         return this.once.get() == 0 && this.once.compareAndSet(0, 2);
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

      void drainFused() {
         int missed = 1;
         SpscLinkedArrayQueue<T> q = this.queue;
         Subscriber<? super T> a = this.actual.get();

         while (true) {
            if (a != null) {
               if (this.cancelled.get()) {
                  return;
               }

               boolean d = this.done;
               if (d && !this.delayError) {
                  Throwable ex = this.error;
                  if (ex != null) {
                     q.clear();
                     a.onError(ex);
                     return;
                  }
               }

               a.onNext(null);
               if (d) {
                  Throwable ex = this.error;
                  if (ex != null) {
                     a.onError(ex);
                  } else {
                     a.onComplete();
                  }

                  return;
               }
            }

            missed = this.addAndGet(-missed);
            if (missed == 0) {
               return;
            }

            if (a == null) {
               a = this.actual.get();
            }
         }
      }

      void drainNormal() {
         int missed = 1;
         SpscLinkedArrayQueue<T> q = this.queue;
         boolean delayError = this.delayError;
         Subscriber<? super T> a = this.actual.get();
         AtomicBoolean cancelled = this.cancelled;

         while (true) {
            label57:
            while (true) {
               if (cancelled.get()) {
                  this.cleanupQueue(0L, false);
                  break;
               }

               if (a == null) {
                  break;
               }

               long r = this.requested.get();

               long e;
               for (e = 0L; e != r; e++) {
                  boolean d = this.done;
                  T v = q.poll();
                  boolean empty = v == null;
                  if (this.checkTerminated(d, empty, a, delayError, e, !empty)) {
                     continue label57;
                  }

                  if (empty) {
                     break;
                  }

                  a.onNext(v);
               }

               if (e != r || !this.checkTerminated(this.done, q.isEmpty(), a, delayError, e, false)) {
                  if (e != 0L) {
                     BackpressureHelper.produced(this.requested, e);
                     this.requestParent(e);
                  }
                  break;
               }
            }

            missed = this.addAndGet(-missed);
            if (missed == 0) {
               return;
            }

            if (a == null) {
               a = this.actual.get();
            }
         }
      }

      void requestParent(long e) {
         if ((this.once.get() & 2) == 0) {
            this.parent.requestGroup(e);
         }
      }

      void cleanupQueue(long emitted, boolean polled) {
         while (this.queue.poll() != null) {
            emitted++;
         }

         this.replenishParent(emitted, polled);
      }

      void replenishParent(long emitted, boolean polled) {
         if (polled) {
            emitted++;
         }

         if (emitted != 0L) {
            this.requestParent(emitted);
         }
      }

      boolean checkTerminated(boolean d, boolean empty, Subscriber<? super T> a, boolean delayError, long emitted, boolean polled) {
         if (this.cancelled.get()) {
            this.cleanupQueue(emitted, polled);
            return true;
         }

         if (d) {
            if (delayError) {
               if (empty) {
                  this.cancelled.lazySet(true);
                  Throwable e = this.error;
                  if (e != null) {
                     a.onError(e);
                  } else {
                     a.onComplete();
                     this.replenishParent(emitted, polled);
                  }

                  return true;
               }
            } else {
               Throwable e = this.error;
               if (e != null) {
                  this.queue.clear();
                  this.cancelled.lazySet(true);
                  a.onError(e);
                  return true;
               }

               if (empty) {
                  this.cancelled.lazySet(true);
                  a.onComplete();
                  this.replenishParent(emitted, polled);
                  return true;
               }
            }
         }

         return false;
      }

      @Override
      public int requestFusion(int mode) {
         return 0;
      }

      void tryReplenish() {
         int p = this.produced;
         if (p != 0) {
            this.produced = 0;
            this.requestParent(p);
         }
      }

      @Nullable
      @Override
      public T poll() {
         T v = this.queue.poll();
         if (v != null) {
            this.produced++;
            return v;
         } else {
            this.tryReplenish();
            return null;
         }
      }

      @Override
      public boolean isEmpty() {
         if (this.queue.isEmpty()) {
            this.tryReplenish();
            return true;
         } else {
            this.tryReplenish();
            return false;
         }
      }

      @Override
      public void clear() {
         SpscLinkedArrayQueue<T> q = this.queue;

         while (q.poll() != null) {
            this.produced++;
         }

         this.tryReplenish();
      }
   }
}
