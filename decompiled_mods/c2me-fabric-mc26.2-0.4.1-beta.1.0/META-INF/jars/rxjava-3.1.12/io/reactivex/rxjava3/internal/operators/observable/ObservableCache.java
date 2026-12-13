package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class ObservableCache<T> extends AbstractObservableWithUpstream<T, T> implements Observer<T> {
   final AtomicBoolean once;
   final int capacityHint;
   final AtomicReference<ObservableCache.CacheDisposable<T>[]> observers;
   static final ObservableCache.CacheDisposable[] EMPTY = new ObservableCache.CacheDisposable[0];
   static final ObservableCache.CacheDisposable[] TERMINATED = new ObservableCache.CacheDisposable[0];
   volatile long size;
   final ObservableCache.Node<T> head;
   ObservableCache.Node<T> tail;
   int tailOffset;
   Throwable error;
   volatile boolean done;

   public ObservableCache(Observable<T> source, int capacityHint) {
      super(source);
      this.capacityHint = capacityHint;
      this.once = new AtomicBoolean();
      ObservableCache.Node<T> n = new ObservableCache.Node<>(capacityHint);
      this.head = n;
      this.tail = n;
      this.observers = new AtomicReference<>(EMPTY);
   }

   @Override
   protected void subscribeActual(Observer<? super T> t) {
      ObservableCache.CacheDisposable<T> consumer = new ObservableCache.CacheDisposable<>(t, this);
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

   boolean hasObservers() {
      return ((ObservableCache.CacheDisposable[])this.observers.get()).length != 0;
   }

   long cachedEventCount() {
      return this.size;
   }

   void add(ObservableCache.CacheDisposable<T> consumer) {
      ObservableCache.CacheDisposable<T>[] current;
      ObservableCache.CacheDisposable<T>[] next;
      do {
         current = this.observers.get();
         if (current == TERMINATED) {
            return;
         }

         int n = current.length;
         next = new ObservableCache.CacheDisposable[n + 1];
         System.arraycopy(current, 0, next, 0, n);
         next[n] = consumer;
      } while (!this.observers.compareAndSet(current, next));
   }

   void remove(ObservableCache.CacheDisposable<T> consumer) {
      ObservableCache.CacheDisposable<T>[] current;
      ObservableCache.CacheDisposable<T>[] next;
      do {
         current = this.observers.get();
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
            next = new ObservableCache.CacheDisposable[n - 1];
            System.arraycopy(current, 0, next, 0, j);
            System.arraycopy(current, j + 1, next, j, n - j - 1);
         }
      } while (!this.observers.compareAndSet(current, next));
   }

   void replay(ObservableCache.CacheDisposable<T> consumer) {
      if (consumer.getAndIncrement() == 0) {
         int missed = 1;
         long index = consumer.index;
         int offset = consumer.offset;
         ObservableCache.Node<T> node = consumer.node;
         Observer<? super T> downstream = consumer.downstream;
         int capacity = this.capacityHint;

         while (!consumer.disposed) {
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
               if (offset == capacity) {
                  node = node.next;
                  offset = 0;
               }

               downstream.onNext(node.values[offset]);
               offset++;
               index++;
            } else {
               consumer.index = index;
               consumer.offset = offset;
               consumer.node = node;
               missed = consumer.addAndGet(-missed);
               if (missed == 0) {
                  return;
               }
            }
         }

         consumer.node = null;
      }
   }

   @Override
   public void onSubscribe(Disposable d) {
   }

   @Override
   public void onNext(T t) {
      int tailOffset = this.tailOffset;
      if (tailOffset == this.capacityHint) {
         ObservableCache.Node<T> n = new ObservableCache.Node<>(tailOffset);
         n.values[0] = t;
         this.tailOffset = 1;
         this.tail.next = n;
         this.tail = n;
      } else {
         this.tail.values[tailOffset] = t;
         this.tailOffset = tailOffset + 1;
      }

      this.size++;

      for (ObservableCache.CacheDisposable<T> consumer : this.observers.get()) {
         this.replay(consumer);
      }
   }

   @Override
   public void onError(Throwable t) {
      this.error = t;
      this.done = true;

      for (ObservableCache.CacheDisposable<T> consumer : this.observers.getAndSet(TERMINATED)) {
         this.replay(consumer);
      }
   }

   @Override
   public void onComplete() {
      this.done = true;

      for (ObservableCache.CacheDisposable<T> consumer : this.observers.getAndSet(TERMINATED)) {
         this.replay(consumer);
      }
   }

   static final class CacheDisposable<T> extends AtomicInteger implements Disposable {
      private static final long serialVersionUID = 6770240836423125754L;
      final Observer<? super T> downstream;
      final ObservableCache<T> parent;
      ObservableCache.Node<T> node;
      int offset;
      long index;
      volatile boolean disposed;

      CacheDisposable(Observer<? super T> downstream, ObservableCache<T> parent) {
         this.downstream = downstream;
         this.parent = parent;
         this.node = parent.head;
      }

      @Override
      public void dispose() {
         if (!this.disposed) {
            this.disposed = true;
            this.parent.remove(this);
         }
      }

      @Override
      public boolean isDisposed() {
         return this.disposed;
      }
   }

   static final class Node<T> {
      final T[] values;
      volatile ObservableCache.Node<T> next;

      Node(int capacityHint) {
         this.values = (T[])(new Object[capacityHint]);
      }
   }
}
