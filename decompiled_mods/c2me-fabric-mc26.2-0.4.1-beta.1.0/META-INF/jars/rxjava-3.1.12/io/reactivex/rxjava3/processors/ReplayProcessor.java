package io.reactivex.rxjava3.processors;

import io.reactivex.rxjava3.annotations.CheckReturnValue;
import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.internal.functions.ObjectHelper;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class ReplayProcessor<T> extends FlowableProcessor<T> {
   private static final Object[] EMPTY_ARRAY = new Object[0];
   final ReplayProcessor.ReplayBuffer<T> buffer;
   boolean done;
   final AtomicReference<ReplayProcessor.ReplaySubscription<T>[]> subscribers;
   static final ReplayProcessor.ReplaySubscription[] EMPTY = new ReplayProcessor.ReplaySubscription[0];
   static final ReplayProcessor.ReplaySubscription[] TERMINATED = new ReplayProcessor.ReplaySubscription[0];

   @CheckReturnValue
   @NonNull
   public static <T> ReplayProcessor<T> create() {
      return new ReplayProcessor<>(new ReplayProcessor.UnboundedReplayBuffer<>(16));
   }

   @CheckReturnValue
   @NonNull
   public static <T> ReplayProcessor<T> create(int capacityHint) {
      ObjectHelper.verifyPositive(capacityHint, "capacityHint");
      return new ReplayProcessor<>(new ReplayProcessor.UnboundedReplayBuffer<>(capacityHint));
   }

   @CheckReturnValue
   @NonNull
   public static <T> ReplayProcessor<T> createWithSize(int maxSize) {
      ObjectHelper.verifyPositive(maxSize, "maxSize");
      return new ReplayProcessor<>(new ReplayProcessor.SizeBoundReplayBuffer<>(maxSize));
   }

   @CheckReturnValue
   static <T> ReplayProcessor<T> createUnbounded() {
      return new ReplayProcessor<>(new ReplayProcessor.SizeBoundReplayBuffer<>(Integer.MAX_VALUE));
   }

   @CheckReturnValue
   @NonNull
   public static <T> ReplayProcessor<T> createWithTime(long maxAge, @NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      ObjectHelper.verifyPositive(maxAge, "maxAge");
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      return new ReplayProcessor<>(new ReplayProcessor.SizeAndTimeBoundReplayBuffer<>(Integer.MAX_VALUE, maxAge, unit, scheduler));
   }

   @CheckReturnValue
   @NonNull
   public static <T> ReplayProcessor<T> createWithTimeAndSize(long maxAge, @NonNull TimeUnit unit, @NonNull Scheduler scheduler, int maxSize) {
      ObjectHelper.verifyPositive(maxSize, "maxSize");
      ObjectHelper.verifyPositive(maxAge, "maxAge");
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      return new ReplayProcessor<>(new ReplayProcessor.SizeAndTimeBoundReplayBuffer<>(maxSize, maxAge, unit, scheduler));
   }

   ReplayProcessor(ReplayProcessor.ReplayBuffer<T> buffer) {
      this.buffer = buffer;
      this.subscribers = new AtomicReference<>(EMPTY);
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      ReplayProcessor.ReplaySubscription<T> rs = new ReplayProcessor.ReplaySubscription<>(s, this);
      s.onSubscribe(rs);
      if (this.add(rs) && rs.cancelled) {
         this.remove(rs);
      } else {
         this.buffer.replay(rs);
      }
   }

   @Override
   public void onSubscribe(Subscription s) {
      if (this.done) {
         s.cancel();
      } else {
         s.request(Long.MAX_VALUE);
      }
   }

   public void onNext(T t) {
      ExceptionHelper.nullCheck(t, "onNext called with a null value.");
      if (!this.done) {
         ReplayProcessor.ReplayBuffer<T> b = this.buffer;
         b.next(t);

         for (ReplayProcessor.ReplaySubscription<T> rs : this.subscribers.get()) {
            b.replay(rs);
         }
      }
   }

   public void onError(Throwable t) {
      ExceptionHelper.nullCheck(t, "onError called with a null Throwable.");
      if (this.done) {
         RxJavaPlugins.onError(t);
      } else {
         this.done = true;
         ReplayProcessor.ReplayBuffer<T> b = this.buffer;
         b.error(t);

         for (ReplayProcessor.ReplaySubscription<T> rs : this.subscribers.getAndSet(TERMINATED)) {
            b.replay(rs);
         }
      }
   }

   public void onComplete() {
      if (!this.done) {
         this.done = true;
         ReplayProcessor.ReplayBuffer<T> b = this.buffer;
         b.complete();

         for (ReplayProcessor.ReplaySubscription<T> rs : this.subscribers.getAndSet(TERMINATED)) {
            b.replay(rs);
         }
      }
   }

   @CheckReturnValue
   @Override
   public boolean hasSubscribers() {
      return ((ReplayProcessor.ReplaySubscription[])this.subscribers.get()).length != 0;
   }

   @CheckReturnValue
   int subscriberCount() {
      return ((ReplayProcessor.ReplaySubscription[])this.subscribers.get()).length;
   }

   @CheckReturnValue
   @Nullable
   @Override
   public Throwable getThrowable() {
      ReplayProcessor.ReplayBuffer<T> b = this.buffer;
      return b.isDone() ? b.getError() : null;
   }

   public void cleanupBuffer() {
      this.buffer.trimHead();
   }

   @CheckReturnValue
   public T getValue() {
      return this.buffer.getValue();
   }

   @CheckReturnValue
   public Object[] getValues() {
      T[] a = (T[])EMPTY_ARRAY;
      T[] b = this.getValues(a);
      return b == EMPTY_ARRAY ? new Object[0] : b;
   }

   @CheckReturnValue
   public T[] getValues(T[] array) {
      return this.buffer.getValues(array);
   }

   @CheckReturnValue
   @Override
   public boolean hasComplete() {
      ReplayProcessor.ReplayBuffer<T> b = this.buffer;
      return b.isDone() && b.getError() == null;
   }

   @CheckReturnValue
   @Override
   public boolean hasThrowable() {
      ReplayProcessor.ReplayBuffer<T> b = this.buffer;
      return b.isDone() && b.getError() != null;
   }

   @CheckReturnValue
   public boolean hasValue() {
      return this.buffer.size() != 0;
   }

   @CheckReturnValue
   int size() {
      return this.buffer.size();
   }

   boolean add(ReplayProcessor.ReplaySubscription<T> rs) {
      ReplayProcessor.ReplaySubscription<T>[] a;
      ReplayProcessor.ReplaySubscription<T>[] b;
      do {
         a = this.subscribers.get();
         if (a == TERMINATED) {
            return false;
         }

         int len = a.length;
         b = new ReplayProcessor.ReplaySubscription[len + 1];
         System.arraycopy(a, 0, b, 0, len);
         b[len] = rs;
      } while (!this.subscribers.compareAndSet(a, b));

      return true;
   }

   void remove(ReplayProcessor.ReplaySubscription<T> rs) {
      while (true) {
         ReplayProcessor.ReplaySubscription<T>[] a = this.subscribers.get();
         if (a != TERMINATED && a != EMPTY) {
            int len = a.length;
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

            ReplayProcessor.ReplaySubscription<T>[] b;
            if (len == 1) {
               b = EMPTY;
            } else {
               b = new ReplayProcessor.ReplaySubscription[len - 1];
               System.arraycopy(a, 0, b, 0, j);
               System.arraycopy(a, j + 1, b, j, len - j - 1);
            }

            if (!this.subscribers.compareAndSet(a, b)) {
               continue;
            }

            return;
         }

         return;
      }
   }

   static final class Node<T> extends AtomicReference<ReplayProcessor.Node<T>> {
      private static final long serialVersionUID = 6404226426336033100L;
      final T value;

      Node(T value) {
         this.value = value;
      }
   }

   interface ReplayBuffer<T> {
      void next(T value);

      void error(Throwable ex);

      void complete();

      void replay(ReplayProcessor.ReplaySubscription<T> rs);

      int size();

      @Nullable
      T getValue();

      T[] getValues(T[] array);

      boolean isDone();

      Throwable getError();

      void trimHead();
   }

   static final class ReplaySubscription<T> extends AtomicInteger implements Subscription {
      private static final long serialVersionUID = 466549804534799122L;
      final Subscriber<? super T> downstream;
      final ReplayProcessor<T> state;
      Object index;
      final AtomicLong requested;
      volatile boolean cancelled;
      long emitted;

      ReplaySubscription(Subscriber<? super T> actual, ReplayProcessor<T> state) {
         this.downstream = actual;
         this.state = state;
         this.requested = new AtomicLong();
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            BackpressureHelper.add(this.requested, n);
            this.state.buffer.replay(this);
         }
      }

      public void cancel() {
         if (!this.cancelled) {
            this.cancelled = true;
            this.state.remove(this);
         }
      }
   }

   static final class SizeAndTimeBoundReplayBuffer<T> implements ReplayProcessor.ReplayBuffer<T> {
      final int maxSize;
      final long maxAge;
      final TimeUnit unit;
      final Scheduler scheduler;
      int size;
      volatile ReplayProcessor.TimedNode<T> head;
      ReplayProcessor.TimedNode<T> tail;
      Throwable error;
      volatile boolean done;

      SizeAndTimeBoundReplayBuffer(int maxSize, long maxAge, TimeUnit unit, Scheduler scheduler) {
         this.maxSize = maxSize;
         this.maxAge = maxAge;
         this.unit = unit;
         this.scheduler = scheduler;
         ReplayProcessor.TimedNode<T> h = new ReplayProcessor.TimedNode<>(null, 0L);
         this.tail = h;
         this.head = h;
      }

      void trim() {
         if (this.size > this.maxSize) {
            this.size--;
            ReplayProcessor.TimedNode<T> h = this.head;
            this.head = h.get();
         }

         long limit = this.scheduler.now(this.unit) - this.maxAge;
         ReplayProcessor.TimedNode<T> h = this.head;

         while (true) {
            if (this.size <= 1) {
               this.head = h;
               break;
            }

            ReplayProcessor.TimedNode<T> next = h.get();
            if (next.time > limit) {
               this.head = h;
               break;
            }

            h = next;
            this.size--;
         }
      }

      void trimFinal() {
         long limit = this.scheduler.now(this.unit) - this.maxAge;
         ReplayProcessor.TimedNode<T> h = this.head;

         while (true) {
            ReplayProcessor.TimedNode<T> next = h.get();
            if (next == null) {
               if (h.value != null) {
                  this.head = new ReplayProcessor.TimedNode<>(null, 0L);
               } else {
                  this.head = h;
               }
               break;
            }

            if (next.time > limit) {
               if (h.value != null) {
                  ReplayProcessor.TimedNode<T> n = new ReplayProcessor.TimedNode<>(null, 0L);
                  n.lazySet(h.get());
                  this.head = n;
               } else {
                  this.head = h;
               }
               break;
            }

            h = next;
         }
      }

      @Override
      public void trimHead() {
         if (this.head.value != null) {
            ReplayProcessor.TimedNode<T> n = new ReplayProcessor.TimedNode<>(null, 0L);
            n.lazySet(this.head.get());
            this.head = n;
         }
      }

      @Override
      public void next(T value) {
         ReplayProcessor.TimedNode<T> n = new ReplayProcessor.TimedNode<>(value, this.scheduler.now(this.unit));
         ReplayProcessor.TimedNode<T> t = this.tail;
         this.tail = n;
         this.size++;
         t.set(n);
         this.trim();
      }

      @Override
      public void error(Throwable ex) {
         this.trimFinal();
         this.error = ex;
         this.done = true;
      }

      @Override
      public void complete() {
         this.trimFinal();
         this.done = true;
      }

      @Nullable
      @Override
      public T getValue() {
         ReplayProcessor.TimedNode<T> h = this.head;

         while (true) {
            ReplayProcessor.TimedNode<T> next = h.get();
            if (next == null) {
               long limit = this.scheduler.now(this.unit) - this.maxAge;
               return h.time < limit ? null : h.value;
            }

            h = next;
         }
      }

      @Override
      public T[] getValues(T[] array) {
         ReplayProcessor.TimedNode<T> h = this.getHead();
         int s = this.size(h);
         if (s == 0) {
            if (array.length != 0) {
               array[0] = null;
            }
         } else {
            if (array.length < s) {
               array = (T[])((Object[])Array.newInstance(array.getClass().getComponentType(), s));
            }

            int i = 0;

            while (i != s) {
               ReplayProcessor.TimedNode<T> next = h.get();
               array[i] = next.value;
               i++;
               h = next;
            }

            if (array.length > s) {
               array[s] = null;
            }
         }

         return array;
      }

      ReplayProcessor.TimedNode<T> getHead() {
         ReplayProcessor.TimedNode<T> index = this.head;
         long limit = this.scheduler.now(this.unit) - this.maxAge;

         for (ReplayProcessor.TimedNode<T> next = index.get(); next != null; next = index.get()) {
            long ts = next.time;
            if (ts > limit) {
               break;
            }

            index = next;
         }

         return index;
      }

      @Override
      public void replay(ReplayProcessor.ReplaySubscription<T> rs) {
         if (rs.getAndIncrement() == 0) {
            int missed = 1;
            Subscriber<? super T> a = rs.downstream;
            ReplayProcessor.TimedNode<T> index = (ReplayProcessor.TimedNode<T>)rs.index;
            if (index == null) {
               index = this.getHead();
            }

            long e = rs.emitted;

            do {
               long r = rs.requested.get();

               while (e != r) {
                  if (rs.cancelled) {
                     rs.index = null;
                     return;
                  }

                  boolean d = this.done;
                  ReplayProcessor.TimedNode<T> next = index.get();
                  boolean empty = next == null;
                  if (d && empty) {
                     rs.index = null;
                     rs.cancelled = true;
                     Throwable ex = this.error;
                     if (ex == null) {
                        a.onComplete();
                     } else {
                        a.onError(ex);
                     }

                     return;
                  }

                  if (empty) {
                     break;
                  }

                  a.onNext(next.value);
                  e++;
                  index = next;
               }

               if (e == r) {
                  if (rs.cancelled) {
                     rs.index = null;
                     return;
                  }

                  boolean d = this.done;
                  if (d && index.get() == null) {
                     rs.index = null;
                     rs.cancelled = true;
                     Throwable ex = this.error;
                     if (ex == null) {
                        a.onComplete();
                     } else {
                        a.onError(ex);
                     }

                     return;
                  }
               }

               rs.index = index;
               rs.emitted = e;
               missed = rs.addAndGet(-missed);
            } while (missed != 0);
         }
      }

      @Override
      public int size() {
         return this.size(this.getHead());
      }

      int size(ReplayProcessor.TimedNode<T> h) {
         int s = 0;

         while (s != Integer.MAX_VALUE) {
            ReplayProcessor.TimedNode<T> next = h.get();
            if (next == null) {
               break;
            }

            s++;
            h = next;
         }

         return s;
      }

      @Override
      public Throwable getError() {
         return this.error;
      }

      @Override
      public boolean isDone() {
         return this.done;
      }
   }

   static final class SizeBoundReplayBuffer<T> implements ReplayProcessor.ReplayBuffer<T> {
      final int maxSize;
      int size;
      volatile ReplayProcessor.Node<T> head;
      ReplayProcessor.Node<T> tail;
      Throwable error;
      volatile boolean done;

      SizeBoundReplayBuffer(int maxSize) {
         this.maxSize = maxSize;
         ReplayProcessor.Node<T> h = new ReplayProcessor.Node<>(null);
         this.tail = h;
         this.head = h;
      }

      void trim() {
         if (this.size > this.maxSize) {
            this.size--;
            ReplayProcessor.Node<T> h = this.head;
            this.head = h.get();
         }
      }

      @Override
      public void next(T value) {
         ReplayProcessor.Node<T> n = new ReplayProcessor.Node<>(value);
         ReplayProcessor.Node<T> t = this.tail;
         this.tail = n;
         this.size++;
         t.set(n);
         this.trim();
      }

      @Override
      public void error(Throwable ex) {
         this.error = ex;
         this.trimHead();
         this.done = true;
      }

      @Override
      public void complete() {
         this.trimHead();
         this.done = true;
      }

      @Override
      public void trimHead() {
         if (this.head.value != null) {
            ReplayProcessor.Node<T> n = new ReplayProcessor.Node<>(null);
            n.lazySet(this.head.get());
            this.head = n;
         }
      }

      @Override
      public boolean isDone() {
         return this.done;
      }

      @Override
      public Throwable getError() {
         return this.error;
      }

      @Override
      public T getValue() {
         ReplayProcessor.Node<T> h = this.head;

         while (true) {
            ReplayProcessor.Node<T> n = h.get();
            if (n == null) {
               return h.value;
            }

            h = n;
         }
      }

      @Override
      public T[] getValues(T[] array) {
         int s = 0;
         ReplayProcessor.Node<T> h = this.head;
         ReplayProcessor.Node<T> h0 = h;

         while (true) {
            ReplayProcessor.Node<T> next = h0.get();
            if (next == null) {
               if (array.length < s) {
                  array = (T[])((Object[])Array.newInstance(array.getClass().getComponentType(), s));
               }

               for (int j = 0; j < s; j++) {
                  h = h.get();
                  array[j] = h.value;
               }

               if (array.length > s) {
                  array[s] = null;
               }

               return array;
            }

            s++;
            h0 = next;
         }
      }

      @Override
      public void replay(ReplayProcessor.ReplaySubscription<T> rs) {
         if (rs.getAndIncrement() == 0) {
            int missed = 1;
            Subscriber<? super T> a = rs.downstream;
            ReplayProcessor.Node<T> index = (ReplayProcessor.Node<T>)rs.index;
            if (index == null) {
               index = this.head;
            }

            long e = rs.emitted;

            do {
               long r = rs.requested.get();

               while (e != r) {
                  if (rs.cancelled) {
                     rs.index = null;
                     return;
                  }

                  boolean d = this.done;
                  ReplayProcessor.Node<T> next = index.get();
                  boolean empty = next == null;
                  if (d && empty) {
                     rs.index = null;
                     rs.cancelled = true;
                     Throwable ex = this.error;
                     if (ex == null) {
                        a.onComplete();
                     } else {
                        a.onError(ex);
                     }

                     return;
                  }

                  if (empty) {
                     break;
                  }

                  a.onNext(next.value);
                  e++;
                  index = next;
               }

               if (e == r) {
                  if (rs.cancelled) {
                     rs.index = null;
                     return;
                  }

                  boolean d = this.done;
                  if (d && index.get() == null) {
                     rs.index = null;
                     rs.cancelled = true;
                     Throwable ex = this.error;
                     if (ex == null) {
                        a.onComplete();
                     } else {
                        a.onError(ex);
                     }

                     return;
                  }
               }

               rs.index = index;
               rs.emitted = e;
               missed = rs.addAndGet(-missed);
            } while (missed != 0);
         }
      }

      @Override
      public int size() {
         int s = 0;
         ReplayProcessor.Node<T> h = this.head;

         while (s != Integer.MAX_VALUE) {
            ReplayProcessor.Node<T> next = h.get();
            if (next == null) {
               break;
            }

            s++;
            h = next;
         }

         return s;
      }
   }

   static final class TimedNode<T> extends AtomicReference<ReplayProcessor.TimedNode<T>> {
      private static final long serialVersionUID = 6404226426336033100L;
      final T value;
      final long time;

      TimedNode(T value, long time) {
         this.value = value;
         this.time = time;
      }
   }

   static final class UnboundedReplayBuffer<T> implements ReplayProcessor.ReplayBuffer<T> {
      final List<T> buffer;
      Throwable error;
      volatile boolean done;
      volatile int size;

      UnboundedReplayBuffer(int capacityHint) {
         this.buffer = new ArrayList<>(capacityHint);
      }

      @Override
      public void next(T value) {
         this.buffer.add(value);
         this.size++;
      }

      @Override
      public void error(Throwable ex) {
         this.error = ex;
         this.done = true;
      }

      @Override
      public void complete() {
         this.done = true;
      }

      @Override
      public void trimHead() {
      }

      @Nullable
      @Override
      public T getValue() {
         int s = this.size;
         return s == 0 ? null : this.buffer.get(s - 1);
      }

      @Override
      public T[] getValues(T[] array) {
         int s = this.size;
         if (s == 0) {
            if (array.length != 0) {
               array[0] = null;
            }

            return array;
         } else {
            List<T> b = this.buffer;
            if (array.length < s) {
               array = (T[])((Object[])Array.newInstance(array.getClass().getComponentType(), s));
            }

            for (int i = 0; i < s; i++) {
               array[i] = b.get(i);
            }

            if (array.length > s) {
               array[s] = null;
            }

            return array;
         }
      }

      @Override
      public void replay(ReplayProcessor.ReplaySubscription<T> rs) {
         if (rs.getAndIncrement() == 0) {
            int missed = 1;
            List<T> b = this.buffer;
            Subscriber<? super T> a = rs.downstream;
            Integer indexObject = (Integer)rs.index;
            int index;
            if (indexObject != null) {
               index = indexObject;
            } else {
               index = 0;
               rs.index = 0;
            }

            long e = rs.emitted;

            do {
               long r;
               for (r = rs.requested.get(); e != r; e++) {
                  if (rs.cancelled) {
                     rs.index = null;
                     return;
                  }

                  boolean d = this.done;
                  int s = this.size;
                  if (d && index == s) {
                     rs.index = null;
                     rs.cancelled = true;
                     Throwable ex = this.error;
                     if (ex == null) {
                        a.onComplete();
                     } else {
                        a.onError(ex);
                     }

                     return;
                  }

                  if (index == s) {
                     break;
                  }

                  a.onNext(b.get(index));
                  index++;
               }

               if (e == r) {
                  if (rs.cancelled) {
                     rs.index = null;
                     return;
                  }

                  boolean d = this.done;
                  int s = this.size;
                  if (d && index == s) {
                     rs.index = null;
                     rs.cancelled = true;
                     Throwable ex = this.error;
                     if (ex == null) {
                        a.onComplete();
                     } else {
                        a.onError(ex);
                     }

                     return;
                  }
               }

               rs.index = index;
               rs.emitted = e;
               missed = rs.addAndGet(-missed);
            } while (missed != 0);
         }
      }

      @Override
      public int size() {
         return this.size;
      }

      @Override
      public boolean isDone() {
         return this.done;
      }

      @Override
      public Throwable getError() {
         return this.error;
      }
   }
}
