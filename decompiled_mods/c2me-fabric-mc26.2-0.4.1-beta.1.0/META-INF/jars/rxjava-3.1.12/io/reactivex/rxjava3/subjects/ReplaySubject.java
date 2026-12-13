package io.reactivex.rxjava3.subjects;

import io.reactivex.rxjava3.annotations.CheckReturnValue;
import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.functions.ObjectHelper;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.internal.util.NotificationLite;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class ReplaySubject<T> extends Subject<T> {
   final ReplaySubject.ReplayBuffer<T> buffer;
   final AtomicReference<ReplaySubject.ReplayDisposable<T>[]> observers;
   static final ReplaySubject.ReplayDisposable[] EMPTY = new ReplaySubject.ReplayDisposable[0];
   static final ReplaySubject.ReplayDisposable[] TERMINATED = new ReplaySubject.ReplayDisposable[0];
   boolean done;
   private static final Object[] EMPTY_ARRAY = new Object[0];

   @CheckReturnValue
   @NonNull
   public static <T> ReplaySubject<T> create() {
      return new ReplaySubject<>(new ReplaySubject.UnboundedReplayBuffer<>(16));
   }

   @CheckReturnValue
   @NonNull
   public static <T> ReplaySubject<T> create(int capacityHint) {
      ObjectHelper.verifyPositive(capacityHint, "capacityHint");
      return new ReplaySubject<>(new ReplaySubject.UnboundedReplayBuffer<>(capacityHint));
   }

   @CheckReturnValue
   @NonNull
   public static <T> ReplaySubject<T> createWithSize(int maxSize) {
      ObjectHelper.verifyPositive(maxSize, "maxSize");
      return new ReplaySubject<>(new ReplaySubject.SizeBoundReplayBuffer<>(maxSize));
   }

   static <T> ReplaySubject<T> createUnbounded() {
      return new ReplaySubject<>(new ReplaySubject.SizeBoundReplayBuffer<>(Integer.MAX_VALUE));
   }

   @CheckReturnValue
   @NonNull
   public static <T> ReplaySubject<T> createWithTime(long maxAge, @NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      ObjectHelper.verifyPositive(maxAge, "maxAge");
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      return new ReplaySubject<>(new ReplaySubject.SizeAndTimeBoundReplayBuffer<>(Integer.MAX_VALUE, maxAge, unit, scheduler));
   }

   @CheckReturnValue
   @NonNull
   public static <T> ReplaySubject<T> createWithTimeAndSize(long maxAge, @NonNull TimeUnit unit, @NonNull Scheduler scheduler, int maxSize) {
      ObjectHelper.verifyPositive(maxSize, "maxSize");
      ObjectHelper.verifyPositive(maxAge, "maxAge");
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      return new ReplaySubject<>(new ReplaySubject.SizeAndTimeBoundReplayBuffer<>(maxSize, maxAge, unit, scheduler));
   }

   ReplaySubject(ReplaySubject.ReplayBuffer<T> buffer) {
      this.buffer = buffer;
      this.observers = new AtomicReference<>(EMPTY);
   }

   @Override
   protected void subscribeActual(Observer<? super T> observer) {
      ReplaySubject.ReplayDisposable<T> rs = new ReplaySubject.ReplayDisposable<>(observer, this);
      observer.onSubscribe(rs);
      if (this.add(rs) && rs.cancelled) {
         this.remove(rs);
      } else {
         this.buffer.replay(rs);
      }
   }

   @Override
   public void onSubscribe(Disposable d) {
      if (this.done) {
         d.dispose();
      }
   }

   @Override
   public void onNext(T t) {
      ExceptionHelper.nullCheck(t, "onNext called with a null value.");
      if (!this.done) {
         ReplaySubject.ReplayBuffer<T> b = this.buffer;
         b.add(t);

         for (ReplaySubject.ReplayDisposable<T> rs : this.observers.get()) {
            b.replay(rs);
         }
      }
   }

   @Override
   public void onError(Throwable t) {
      ExceptionHelper.nullCheck(t, "onError called with a null Throwable.");
      if (this.done) {
         RxJavaPlugins.onError(t);
      } else {
         this.done = true;
         Object o = NotificationLite.error(t);
         ReplaySubject.ReplayBuffer<T> b = this.buffer;
         b.addFinal(o);

         for (ReplaySubject.ReplayDisposable<T> rs : this.terminate(o)) {
            b.replay(rs);
         }
      }
   }

   @Override
   public void onComplete() {
      if (!this.done) {
         this.done = true;
         Object o = NotificationLite.complete();
         ReplaySubject.ReplayBuffer<T> b = this.buffer;
         b.addFinal(o);

         for (ReplaySubject.ReplayDisposable<T> rs : this.terminate(o)) {
            b.replay(rs);
         }
      }
   }

   @CheckReturnValue
   @Override
   public boolean hasObservers() {
      return ((ReplaySubject.ReplayDisposable[])this.observers.get()).length != 0;
   }

   @CheckReturnValue
   int observerCount() {
      return ((ReplaySubject.ReplayDisposable[])this.observers.get()).length;
   }

   @CheckReturnValue
   @Nullable
   @Override
   public Throwable getThrowable() {
      Object o = this.buffer.get();
      return NotificationLite.isError(o) ? NotificationLite.getError(o) : null;
   }

   @CheckReturnValue
   @Nullable
   public T getValue() {
      return this.buffer.getValue();
   }

   public void cleanupBuffer() {
      this.buffer.trimHead();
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
      Object o = this.buffer.get();
      return NotificationLite.isComplete(o);
   }

   @CheckReturnValue
   @Override
   public boolean hasThrowable() {
      Object o = this.buffer.get();
      return NotificationLite.isError(o);
   }

   @CheckReturnValue
   public boolean hasValue() {
      return this.buffer.size() != 0;
   }

   @CheckReturnValue
   int size() {
      return this.buffer.size();
   }

   boolean add(ReplaySubject.ReplayDisposable<T> rs) {
      ReplaySubject.ReplayDisposable<T>[] a;
      ReplaySubject.ReplayDisposable<T>[] b;
      do {
         a = this.observers.get();
         if (a == TERMINATED) {
            return false;
         }

         int len = a.length;
         b = new ReplaySubject.ReplayDisposable[len + 1];
         System.arraycopy(a, 0, b, 0, len);
         b[len] = rs;
      } while (!this.observers.compareAndSet(a, b));

      return true;
   }

   void remove(ReplaySubject.ReplayDisposable<T> rs) {
      while (true) {
         ReplaySubject.ReplayDisposable<T>[] a = this.observers.get();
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

            ReplaySubject.ReplayDisposable<T>[] b;
            if (len == 1) {
               b = EMPTY;
            } else {
               b = new ReplaySubject.ReplayDisposable[len - 1];
               System.arraycopy(a, 0, b, 0, j);
               System.arraycopy(a, j + 1, b, j, len - j - 1);
            }

            if (!this.observers.compareAndSet(a, b)) {
               continue;
            }

            return;
         }

         return;
      }
   }

   ReplaySubject.ReplayDisposable<T>[] terminate(Object terminalValue) {
      this.buffer.compareAndSet(null, terminalValue);
      return this.observers.getAndSet(TERMINATED);
   }

   static final class Node<T> extends AtomicReference<ReplaySubject.Node<T>> {
      private static final long serialVersionUID = 6404226426336033100L;
      final T value;

      Node(T value) {
         this.value = value;
      }
   }

   interface ReplayBuffer<T> {
      void add(T value);

      void addFinal(Object notificationLite);

      void replay(ReplaySubject.ReplayDisposable<T> rs);

      int size();

      @Nullable
      T getValue();

      T[] getValues(T[] array);

      Object get();

      boolean compareAndSet(Object expected, Object next);

      void trimHead();
   }

   static final class ReplayDisposable<T> extends AtomicInteger implements Disposable {
      private static final long serialVersionUID = 466549804534799122L;
      final Observer<? super T> downstream;
      final ReplaySubject<T> state;
      Object index;
      volatile boolean cancelled;

      ReplayDisposable(Observer<? super T> actual, ReplaySubject<T> state) {
         this.downstream = actual;
         this.state = state;
      }

      @Override
      public void dispose() {
         if (!this.cancelled) {
            this.cancelled = true;
            this.state.remove(this);
         }
      }

      @Override
      public boolean isDisposed() {
         return this.cancelled;
      }
   }

   static final class SizeAndTimeBoundReplayBuffer<T> extends AtomicReference<Object> implements ReplaySubject.ReplayBuffer<T> {
      private static final long serialVersionUID = -8056260896137901749L;
      final int maxSize;
      final long maxAge;
      final TimeUnit unit;
      final Scheduler scheduler;
      int size;
      volatile ReplaySubject.TimedNode<Object> head;
      ReplaySubject.TimedNode<Object> tail;

      SizeAndTimeBoundReplayBuffer(int maxSize, long maxAge, TimeUnit unit, Scheduler scheduler) {
         this.maxSize = maxSize;
         this.maxAge = maxAge;
         this.unit = unit;
         this.scheduler = scheduler;
         ReplaySubject.TimedNode<Object> h = new ReplaySubject.TimedNode<>(null, 0L);
         this.tail = h;
         this.head = h;
      }

      void trim() {
         if (this.size > this.maxSize) {
            this.size--;
            ReplaySubject.TimedNode<Object> h = this.head;
            this.head = h.get();
         }

         long limit = this.scheduler.now(this.unit) - this.maxAge;
         ReplaySubject.TimedNode<Object> h = this.head;

         while (true) {
            if (this.size <= 1) {
               this.head = h;
               break;
            }

            ReplaySubject.TimedNode<Object> next = h.get();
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
         ReplaySubject.TimedNode<Object> h = this.head;

         while (true) {
            ReplaySubject.TimedNode<Object> next = h.get();
            if (next.get() == null) {
               if (h.value != null) {
                  ReplaySubject.TimedNode<Object> lasth = new ReplaySubject.TimedNode<>(null, 0L);
                  lasth.lazySet(h.get());
                  this.head = lasth;
               } else {
                  this.head = h;
               }
               break;
            }

            if (next.time > limit) {
               if (h.value != null) {
                  ReplaySubject.TimedNode<Object> lasth = new ReplaySubject.TimedNode<>(null, 0L);
                  lasth.lazySet(h.get());
                  this.head = lasth;
               } else {
                  this.head = h;
               }
               break;
            }

            h = next;
         }
      }

      @Override
      public void add(T value) {
         ReplaySubject.TimedNode<Object> n = new ReplaySubject.TimedNode<>(value, this.scheduler.now(this.unit));
         ReplaySubject.TimedNode<Object> t = this.tail;
         this.tail = n;
         this.size++;
         t.set(n);
         this.trim();
      }

      @Override
      public void addFinal(Object notificationLite) {
         ReplaySubject.TimedNode<Object> n = new ReplaySubject.TimedNode<>(notificationLite, Long.MAX_VALUE);
         ReplaySubject.TimedNode<Object> t = this.tail;
         this.tail = n;
         this.size++;
         t.lazySet(n);
         this.trimFinal();
      }

      @Override
      public void trimHead() {
         ReplaySubject.TimedNode<Object> h = this.head;
         if (h.value != null) {
            ReplaySubject.TimedNode<Object> n = new ReplaySubject.TimedNode<>(null, 0L);
            n.lazySet(h.get());
            this.head = n;
         }
      }

      @Nullable
      @Override
      public T getValue() {
         ReplaySubject.TimedNode<Object> prev = null;
         ReplaySubject.TimedNode<Object> h = this.head;

         while (true) {
            ReplaySubject.TimedNode<Object> next = h.get();
            if (next == null) {
               long limit = this.scheduler.now(this.unit) - this.maxAge;
               if (h.time < limit) {
                  return null;
               } else {
                  Object v = h.value;
                  if (v == null) {
                     return null;
                  } else {
                     return (T)(!NotificationLite.isComplete(v) && !NotificationLite.isError(v) ? v : prev.value);
                  }
               }
            }

            prev = h;
            h = next;
         }
      }

      ReplaySubject.TimedNode<Object> getHead() {
         ReplaySubject.TimedNode<Object> index = this.head;
         long limit = this.scheduler.now(this.unit) - this.maxAge;

         for (ReplaySubject.TimedNode<Object> next = index.get(); next != null; next = index.get()) {
            long ts = next.time;
            if (ts > limit) {
               break;
            }

            index = next;
         }

         return index;
      }

      @Override
      public T[] getValues(T[] array) {
         ReplaySubject.TimedNode<Object> h = this.getHead();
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
               ReplaySubject.TimedNode<Object> next = h.get();
               array[i] = (T)next.value;
               i++;
               h = next;
            }

            if (array.length > s) {
               array[s] = null;
            }
         }

         return array;
      }

      @Override
      public void replay(ReplaySubject.ReplayDisposable<T> rs) {
         if (rs.getAndIncrement() == 0) {
            int missed = 1;
            Observer<? super T> a = rs.downstream;
            ReplaySubject.TimedNode<Object> index = (ReplaySubject.TimedNode<Object>)rs.index;
            if (index == null) {
               index = this.getHead();
            }

            while (!rs.cancelled) {
               ReplaySubject.TimedNode<Object> n = index.get();
               if (n == null) {
                  rs.index = index;
                  missed = rs.addAndGet(-missed);
                  if (missed == 0) {
                     return;
                  }
               } else {
                  Object o = n.value;
                  if (NotificationLite.isComplete(o)) {
                     a.onComplete();
                     rs.index = null;
                     rs.cancelled = true;
                     return;
                  }

                  if (NotificationLite.isError(o)) {
                     a.onError(NotificationLite.getError(o));
                     rs.index = null;
                     rs.cancelled = true;
                     return;
                  }

                  a.onNext((T)o);
                  index = n;
               }
            }

            rs.index = null;
         }
      }

      @Override
      public int size() {
         return this.size(this.getHead());
      }

      int size(ReplaySubject.TimedNode<Object> h) {
         int s = 0;

         while (s != Integer.MAX_VALUE) {
            ReplaySubject.TimedNode<Object> next = h.get();
            if (next == null) {
               Object o = h.value;
               if (NotificationLite.isComplete(o) || NotificationLite.isError(o)) {
                  s--;
               }
               break;
            }

            s++;
            h = next;
         }

         return s;
      }
   }

   static final class SizeBoundReplayBuffer<T> extends AtomicReference<Object> implements ReplaySubject.ReplayBuffer<T> {
      private static final long serialVersionUID = 1107649250281456395L;
      final int maxSize;
      int size;
      volatile ReplaySubject.Node<Object> head;
      ReplaySubject.Node<Object> tail;

      SizeBoundReplayBuffer(int maxSize) {
         this.maxSize = maxSize;
         ReplaySubject.Node<Object> h = new ReplaySubject.Node<>(null);
         this.tail = h;
         this.head = h;
      }

      void trim() {
         if (this.size > this.maxSize) {
            this.size--;
            ReplaySubject.Node<Object> h = this.head;
            this.head = h.get();
         }
      }

      @Override
      public void add(T value) {
         ReplaySubject.Node<Object> n = new ReplaySubject.Node<>(value);
         ReplaySubject.Node<Object> t = this.tail;
         this.tail = n;
         this.size++;
         t.set(n);
         this.trim();
      }

      @Override
      public void addFinal(Object notificationLite) {
         ReplaySubject.Node<Object> n = new ReplaySubject.Node<>(notificationLite);
         ReplaySubject.Node<Object> t = this.tail;
         this.tail = n;
         this.size++;
         t.lazySet(n);
         this.trimHead();
      }

      @Override
      public void trimHead() {
         ReplaySubject.Node<Object> h = this.head;
         if (h.value != null) {
            ReplaySubject.Node<Object> n = new ReplaySubject.Node<>(null);
            n.lazySet(h.get());
            this.head = n;
         }
      }

      @Nullable
      @Override
      public T getValue() {
         ReplaySubject.Node<Object> prev = null;
         ReplaySubject.Node<Object> h = this.head;

         while (true) {
            ReplaySubject.Node<Object> next = h.get();
            if (next == null) {
               Object v = h.value;
               if (v == null) {
                  return null;
               } else {
                  return (T)(!NotificationLite.isComplete(v) && !NotificationLite.isError(v) ? v : prev.value);
               }
            }

            prev = h;
            h = next;
         }
      }

      @Override
      public T[] getValues(T[] array) {
         ReplaySubject.Node<Object> h = this.head;
         int s = this.size();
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
               ReplaySubject.Node<Object> next = h.get();
               array[i] = (T)next.value;
               i++;
               h = next;
            }

            if (array.length > s) {
               array[s] = null;
            }
         }

         return array;
      }

      @Override
      public void replay(ReplaySubject.ReplayDisposable<T> rs) {
         if (rs.getAndIncrement() == 0) {
            int missed = 1;
            Observer<? super T> a = rs.downstream;
            ReplaySubject.Node<Object> index = (ReplaySubject.Node<Object>)rs.index;
            if (index == null) {
               index = this.head;
            }

            while (!rs.cancelled) {
               ReplaySubject.Node<Object> n = index.get();
               if (n == null) {
                  if (index.get() == null) {
                     rs.index = index;
                     missed = rs.addAndGet(-missed);
                     if (missed == 0) {
                        return;
                     }
                  }
               } else {
                  Object o = n.value;
                  if (NotificationLite.isComplete(o)) {
                     a.onComplete();
                     rs.index = null;
                     rs.cancelled = true;
                     return;
                  }

                  if (NotificationLite.isError(o)) {
                     a.onError(NotificationLite.getError(o));
                     rs.index = null;
                     rs.cancelled = true;
                     return;
                  }

                  a.onNext((T)o);
                  index = n;
               }
            }

            rs.index = null;
         }
      }

      @Override
      public int size() {
         int s = 0;
         ReplaySubject.Node<Object> h = this.head;

         while (s != Integer.MAX_VALUE) {
            ReplaySubject.Node<Object> next = h.get();
            if (next == null) {
               Object o = h.value;
               if (NotificationLite.isComplete(o) || NotificationLite.isError(o)) {
                  s--;
               }
               break;
            }

            s++;
            h = next;
         }

         return s;
      }
   }

   static final class TimedNode<T> extends AtomicReference<ReplaySubject.TimedNode<T>> {
      private static final long serialVersionUID = 6404226426336033100L;
      final T value;
      final long time;

      TimedNode(T value, long time) {
         this.value = value;
         this.time = time;
      }
   }

   static final class UnboundedReplayBuffer<T> extends AtomicReference<Object> implements ReplaySubject.ReplayBuffer<T> {
      private static final long serialVersionUID = -733876083048047795L;
      final List<Object> buffer;
      volatile int size;

      UnboundedReplayBuffer(int capacityHint) {
         this.buffer = new ArrayList<>(capacityHint);
      }

      @Override
      public void add(T value) {
         this.buffer.add(value);
         this.size++;
      }

      @Override
      public void addFinal(Object notificationLite) {
         this.buffer.add(notificationLite);
         this.trimHead();
         this.size++;
      }

      @Override
      public void trimHead() {
      }

      @Nullable
      @Override
      public T getValue() {
         int s = this.size;
         if (s != 0) {
            List<Object> b = this.buffer;
            Object o = b.get(s - 1);
            if (!NotificationLite.isComplete(o) && !NotificationLite.isError(o)) {
               return (T)o;
            } else {
               return (T)(s == 1 ? null : b.get(s - 2));
            }
         } else {
            return null;
         }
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
            List<Object> b = this.buffer;
            Object o = b.get(s - 1);
            if (NotificationLite.isComplete(o) || NotificationLite.isError(o)) {
               if (--s == 0) {
                  if (array.length != 0) {
                     array[0] = null;
                  }

                  return array;
               }
            }

            if (array.length < s) {
               array = (T[])((Object[])Array.newInstance(array.getClass().getComponentType(), s));
            }

            for (int i = 0; i < s; i++) {
               array[i] = (T)b.get(i);
            }

            if (array.length > s) {
               array[s] = null;
            }

            return array;
         }
      }

      @Override
      public void replay(ReplaySubject.ReplayDisposable<T> rs) {
         if (rs.getAndIncrement() == 0) {
            int missed = 1;
            List<Object> b = this.buffer;
            Observer<? super T> a = rs.downstream;
            Integer indexObject = (Integer)rs.index;
            int index;
            if (indexObject != null) {
               index = indexObject;
            } else {
               index = 0;
               rs.index = 0;
            }

            while (!rs.cancelled) {
               for (int s = this.size; s != index; index++) {
                  if (rs.cancelled) {
                     rs.index = null;
                     return;
                  }

                  Object o = b.get(index);
                  if (NotificationLite.isComplete(o)) {
                     a.onComplete();
                     rs.index = null;
                     rs.cancelled = true;
                     return;
                  }

                  if (NotificationLite.isError(o)) {
                     a.onError(NotificationLite.getError(o));
                     rs.index = null;
                     rs.cancelled = true;
                     return;
                  }

                  a.onNext((T)o);
               }

               if (index == this.size) {
                  rs.index = index;
                  missed = rs.addAndGet(-missed);
                  if (missed == 0) {
                     return;
                  }
               }
            }

            rs.index = null;
         }
      }

      @Override
      public int size() {
         int s = this.size;
         if (s != 0) {
            Object o = this.buffer.get(s - 1);
            return !NotificationLite.isComplete(o) && !NotificationLite.isError(o) ? s : s - 1;
         } else {
            return 0;
         }
      }
   }
}
