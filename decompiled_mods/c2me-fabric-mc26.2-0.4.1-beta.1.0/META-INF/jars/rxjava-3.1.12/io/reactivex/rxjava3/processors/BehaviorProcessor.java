package io.reactivex.rxjava3.processors;

import io.reactivex.rxjava3.annotations.CheckReturnValue;
import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.exceptions.MissingBackpressureException;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.AppendOnlyLinkedArrayList;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.internal.util.NotificationLite;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class BehaviorProcessor<T> extends FlowableProcessor<T> {
   final AtomicReference<BehaviorProcessor.BehaviorSubscription<T>[]> subscribers;
   static final Object[] EMPTY_ARRAY = new Object[0];
   static final BehaviorProcessor.BehaviorSubscription[] EMPTY = new BehaviorProcessor.BehaviorSubscription[0];
   static final BehaviorProcessor.BehaviorSubscription[] TERMINATED = new BehaviorProcessor.BehaviorSubscription[0];
   final ReadWriteLock lock;
   final Lock readLock;
   final Lock writeLock;
   final AtomicReference<Object> value = new AtomicReference<>();
   final AtomicReference<Throwable> terminalEvent;
   long index;

   @CheckReturnValue
   @NonNull
   public static <T> BehaviorProcessor<T> create() {
      return new BehaviorProcessor<>();
   }

   @CheckReturnValue
   @NonNull
   public static <T> BehaviorProcessor<T> createDefault(T defaultValue) {
      Objects.requireNonNull(defaultValue, "defaultValue is null");
      return new BehaviorProcessor<>(defaultValue);
   }

   BehaviorProcessor() {
      this.lock = new ReentrantReadWriteLock();
      this.readLock = this.lock.readLock();
      this.writeLock = this.lock.writeLock();
      this.subscribers = new AtomicReference<>(EMPTY);
      this.terminalEvent = new AtomicReference<>();
   }

   BehaviorProcessor(T defaultValue) {
      this();
      this.value.lazySet(defaultValue);
   }

   @Override
   protected void subscribeActual(@NonNull Subscriber<? super T> s) {
      BehaviorProcessor.BehaviorSubscription<T> bs = new BehaviorProcessor.BehaviorSubscription<>(s, this);
      s.onSubscribe(bs);
      if (this.add(bs)) {
         if (bs.cancelled) {
            this.remove(bs);
         } else {
            bs.emitFirst();
         }
      } else {
         Throwable ex = this.terminalEvent.get();
         if (ex == ExceptionHelper.TERMINATED) {
            s.onComplete();
         } else {
            s.onError(ex);
         }
      }
   }

   @Override
   public void onSubscribe(@NonNull Subscription s) {
      if (this.terminalEvent.get() != null) {
         s.cancel();
      } else {
         s.request(Long.MAX_VALUE);
      }
   }

   public void onNext(@NonNull T t) {
      ExceptionHelper.nullCheck(t, "onNext called with a null value.");
      if (this.terminalEvent.get() == null) {
         Object o = NotificationLite.next(t);
         this.setCurrent(o);

         for (BehaviorProcessor.BehaviorSubscription<T> bs : this.subscribers.get()) {
            bs.emitNext(o, this.index);
         }
      }
   }

   public void onError(@NonNull Throwable t) {
      ExceptionHelper.nullCheck(t, "onError called with a null Throwable.");
      if (!this.terminalEvent.compareAndSet(null, t)) {
         RxJavaPlugins.onError(t);
      } else {
         Object o = NotificationLite.error(t);

         for (BehaviorProcessor.BehaviorSubscription<T> bs : this.terminate(o)) {
            bs.emitNext(o, this.index);
         }
      }
   }

   public void onComplete() {
      if (this.terminalEvent.compareAndSet(null, ExceptionHelper.TERMINATED)) {
         Object o = NotificationLite.complete();

         for (BehaviorProcessor.BehaviorSubscription<T> bs : this.terminate(o)) {
            bs.emitNext(o, this.index);
         }
      }
   }

   @CheckReturnValue
   public boolean offer(@NonNull T t) {
      ExceptionHelper.nullCheck(t, "offer called with a null value.");
      BehaviorProcessor.BehaviorSubscription<T>[] array = this.subscribers.get();

      for (BehaviorProcessor.BehaviorSubscription<T> s : array) {
         if (s.isFull()) {
            return false;
         }
      }

      Object o = NotificationLite.next(t);
      this.setCurrent(o);

      for (BehaviorProcessor.BehaviorSubscription<T> bs : array) {
         bs.emitNext(o, this.index);
      }

      return true;
   }

   @CheckReturnValue
   @Override
   public boolean hasSubscribers() {
      return ((BehaviorProcessor.BehaviorSubscription[])this.subscribers.get()).length != 0;
   }

   @CheckReturnValue
   int subscriberCount() {
      return ((BehaviorProcessor.BehaviorSubscription[])this.subscribers.get()).length;
   }

   @CheckReturnValue
   @Nullable
   @Override
   public Throwable getThrowable() {
      Object o = this.value.get();
      return NotificationLite.isError(o) ? NotificationLite.getError(o) : null;
   }

   @CheckReturnValue
   @Nullable
   public T getValue() {
      Object o = this.value.get();
      return !NotificationLite.isComplete(o) && !NotificationLite.isError(o) ? NotificationLite.getValue(o) : null;
   }

   @CheckReturnValue
   @Override
   public boolean hasComplete() {
      Object o = this.value.get();
      return NotificationLite.isComplete(o);
   }

   @CheckReturnValue
   @Override
   public boolean hasThrowable() {
      Object o = this.value.get();
      return NotificationLite.isError(o);
   }

   @CheckReturnValue
   public boolean hasValue() {
      Object o = this.value.get();
      return o != null && !NotificationLite.isComplete(o) && !NotificationLite.isError(o);
   }

   boolean add(BehaviorProcessor.BehaviorSubscription<T> rs) {
      BehaviorProcessor.BehaviorSubscription<T>[] a;
      BehaviorProcessor.BehaviorSubscription<T>[] b;
      do {
         a = this.subscribers.get();
         if (a == TERMINATED) {
            return false;
         }

         int len = a.length;
         b = new BehaviorProcessor.BehaviorSubscription[len + 1];
         System.arraycopy(a, 0, b, 0, len);
         b[len] = rs;
      } while (!this.subscribers.compareAndSet(a, b));

      return true;
   }

   void remove(BehaviorProcessor.BehaviorSubscription<T> rs) {
      BehaviorProcessor.BehaviorSubscription<T>[] a;
      BehaviorProcessor.BehaviorSubscription<T>[] b;
      do {
         a = this.subscribers.get();
         int len = a.length;
         if (len == 0) {
            return;
         }

         int j = -1;

         for (int i = 0; i < len; i++) {
            if (a[i] == rs) {
               j = i;
               break;
            }
         }

         if (j < 0) {
            return;
         }

         if (len == 1) {
            b = EMPTY;
         } else {
            b = new BehaviorProcessor.BehaviorSubscription[len - 1];
            System.arraycopy(a, 0, b, 0, j);
            System.arraycopy(a, j + 1, b, j, len - j - 1);
         }
      } while (!this.subscribers.compareAndSet(a, b));
   }

   BehaviorProcessor.BehaviorSubscription<T>[] terminate(Object terminalValue) {
      this.setCurrent(terminalValue);
      return this.subscribers.getAndSet(TERMINATED);
   }

   void setCurrent(Object o) {
      Lock wl = this.writeLock;
      wl.lock();
      this.index++;
      this.value.lazySet(o);
      wl.unlock();
   }

   static final class BehaviorSubscription<T> extends AtomicLong implements Subscription, AppendOnlyLinkedArrayList.NonThrowingPredicate<Object> {
      private static final long serialVersionUID = 3293175281126227086L;
      final Subscriber<? super T> downstream;
      final BehaviorProcessor<T> state;
      boolean next;
      boolean emitting;
      AppendOnlyLinkedArrayList<Object> queue;
      boolean fastPath;
      volatile boolean cancelled;
      long index;

      BehaviorSubscription(Subscriber<? super T> actual, BehaviorProcessor<T> state) {
         this.downstream = actual;
         this.state = state;
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            BackpressureHelper.add(this, n);
         }
      }

      public void cancel() {
         if (!this.cancelled) {
            this.cancelled = true;
            this.state.remove(this);
         }
      }

      void emitFirst() {
         if (!this.cancelled) {
            Object o;
            synchronized (this) {
               if (this.cancelled) {
                  return;
               }

               if (this.next) {
                  return;
               }

               BehaviorProcessor<T> s = this.state;
               Lock readLock = s.readLock;
               readLock.lock();
               this.index = s.index;
               o = s.value.get();
               readLock.unlock();
               this.emitting = o != null;
               this.next = true;
            }

            if (o != null) {
               if (this.test(o)) {
                  return;
               }

               this.emitLoop();
            }
         }
      }

      void emitNext(Object value, long stateIndex) {
         if (!this.cancelled) {
            if (!this.fastPath) {
               synchronized (this) {
                  if (this.cancelled) {
                     return;
                  }

                  if (this.index == stateIndex) {
                     return;
                  }

                  if (this.emitting) {
                     AppendOnlyLinkedArrayList<Object> q = this.queue;
                     if (q == null) {
                        q = new AppendOnlyLinkedArrayList<>(4);
                        this.queue = q;
                     }

                     q.add(value);
                     return;
                  }

                  this.next = true;
               }

               this.fastPath = true;
            }

            this.test(value);
         }
      }

      @Override
      public boolean test(Object o) {
         if (this.cancelled) {
            return true;
         }

         if (NotificationLite.isComplete(o)) {
            this.downstream.onComplete();
            return true;
         }

         if (NotificationLite.isError(o)) {
            this.downstream.onError(NotificationLite.getError(o));
            return true;
         }

         long r = this.get();
         if (r != 0L) {
            this.downstream.onNext(NotificationLite.getValue(o));
            if (r != Long.MAX_VALUE) {
               this.decrementAndGet();
            }

            return false;
         } else {
            this.cancel();
            this.downstream.onError(MissingBackpressureException.createDefault());
            return true;
         }
      }

      void emitLoop() {
         while (!this.cancelled) {
            AppendOnlyLinkedArrayList<Object> q;
            synchronized (this) {
               q = this.queue;
               if (q == null) {
                  this.emitting = false;
                  return;
               }

               this.queue = null;
            }

            q.forEachWhile(this);
         }
      }

      public boolean isFull() {
         return this.get() == 0L;
      }
   }
}
