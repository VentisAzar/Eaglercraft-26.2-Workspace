package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.observables.GroupedObservable;
import io.reactivex.rxjava3.operators.SpscLinkedArrayQueue;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class ObservableGroupBy<T, K, V> extends AbstractObservableWithUpstream<T, GroupedObservable<K, V>> {
   final Function<? super T, ? extends K> keySelector;
   final Function<? super T, ? extends V> valueSelector;
   final int bufferSize;
   final boolean delayError;

   public ObservableGroupBy(
      ObservableSource<T> source,
      Function<? super T, ? extends K> keySelector,
      Function<? super T, ? extends V> valueSelector,
      int bufferSize,
      boolean delayError
   ) {
      super(source);
      this.keySelector = keySelector;
      this.valueSelector = valueSelector;
      this.bufferSize = bufferSize;
      this.delayError = delayError;
   }

   @Override
   public void subscribeActual(Observer<? super GroupedObservable<K, V>> t) {
      this.source.subscribe(new ObservableGroupBy.GroupByObserver<>(t, this.keySelector, this.valueSelector, this.bufferSize, this.delayError));
   }

   public static final class GroupByObserver<T, K, V> extends AtomicInteger implements Observer<T>, Disposable {
      private static final long serialVersionUID = -3688291656102519502L;
      final Observer<? super GroupedObservable<K, V>> downstream;
      final Function<? super T, ? extends K> keySelector;
      final Function<? super T, ? extends V> valueSelector;
      final int bufferSize;
      final boolean delayError;
      final Map<Object, ObservableGroupBy.GroupedUnicast<K, V>> groups;
      static final Object NULL_KEY = new Object();
      Disposable upstream;
      final AtomicBoolean cancelled = new AtomicBoolean();

      public GroupByObserver(
         Observer<? super GroupedObservable<K, V>> actual,
         Function<? super T, ? extends K> keySelector,
         Function<? super T, ? extends V> valueSelector,
         int bufferSize,
         boolean delayError
      ) {
         this.downstream = actual;
         this.keySelector = keySelector;
         this.valueSelector = valueSelector;
         this.bufferSize = bufferSize;
         this.delayError = delayError;
         this.groups = new ConcurrentHashMap<>();
         this.lazySet(1);
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onNext(T t) {
         K key;
         try {
            key = (K)this.keySelector.apply(t);
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            this.upstream.dispose();
            this.onError(e);
            return;
         }

         Object mapKey = key != null ? key : NULL_KEY;
         ObservableGroupBy.GroupedUnicast<K, V> group = this.groups.get(mapKey);
         boolean newGroup = false;
         if (group == null) {
            if (this.cancelled.get()) {
               return;
            }

            group = ObservableGroupBy.GroupedUnicast.createWith(key, this.bufferSize, this, this.delayError);
            this.groups.put(mapKey, group);
            this.getAndIncrement();
            newGroup = true;
         }

         V v;
         try {
            v = Objects.requireNonNull((V)this.valueSelector.apply(t), "The value supplied is null");
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            this.upstream.dispose();
            if (newGroup) {
               this.downstream.onNext(group);
            }

            this.onError(e);
            return;
         }

         group.onNext(v);
         if (newGroup) {
            this.downstream.onNext(group);
            if (group.state.tryAbandon()) {
               this.cancel(key);
               group.onComplete();
            }
         }
      }

      @Override
      public void onError(Throwable t) {
         List<ObservableGroupBy.GroupedUnicast<K, V>> list = new ArrayList<>(this.groups.values());
         this.groups.clear();

         for (ObservableGroupBy.GroupedUnicast<K, V> e : list) {
            e.onError(t);
         }

         this.downstream.onError(t);
      }

      @Override
      public void onComplete() {
         List<ObservableGroupBy.GroupedUnicast<K, V>> list = new ArrayList<>(this.groups.values());
         this.groups.clear();

         for (ObservableGroupBy.GroupedUnicast<K, V> e : list) {
            e.onComplete();
         }

         this.downstream.onComplete();
      }

      @Override
      public void dispose() {
         if (this.cancelled.compareAndSet(false, true) && this.decrementAndGet() == 0) {
            this.upstream.dispose();
         }
      }

      @Override
      public boolean isDisposed() {
         return this.cancelled.get();
      }

      public void cancel(K key) {
         Object mapKey = key != null ? key : NULL_KEY;
         this.groups.remove(mapKey);
         if (this.decrementAndGet() == 0) {
            this.upstream.dispose();
         }
      }
   }

   static final class GroupedUnicast<K, T> extends GroupedObservable<K, T> {
      final ObservableGroupBy.State<T, K> state;

      public static <T, K> ObservableGroupBy.GroupedUnicast<K, T> createWith(
         K key, int bufferSize, ObservableGroupBy.GroupByObserver<?, K, T> parent, boolean delayError
      ) {
         ObservableGroupBy.State<T, K> state = new ObservableGroupBy.State<>(bufferSize, parent, key, delayError);
         return new ObservableGroupBy.GroupedUnicast<>(key, state);
      }

      protected GroupedUnicast(K key, ObservableGroupBy.State<T, K> state) {
         super(key);
         this.state = state;
      }

      @Override
      protected void subscribeActual(Observer<? super T> observer) {
         this.state.subscribe(observer);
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

   static final class State<T, K> extends AtomicInteger implements Disposable, ObservableSource<T> {
      private static final long serialVersionUID = -3852313036005250360L;
      final K key;
      final SpscLinkedArrayQueue<T> queue;
      final ObservableGroupBy.GroupByObserver<?, K, T> parent;
      final boolean delayError;
      volatile boolean done;
      Throwable error;
      final AtomicBoolean cancelled = new AtomicBoolean();
      final AtomicReference<Observer<? super T>> actual = new AtomicReference<>();
      final AtomicInteger once = new AtomicInteger();
      static final int FRESH = 0;
      static final int HAS_SUBSCRIBER = 1;
      static final int ABANDONED = 2;
      static final int ABANDONED_HAS_SUBSCRIBER = 3;

      State(int bufferSize, ObservableGroupBy.GroupByObserver<?, K, T> parent, K key, boolean delayError) {
         this.queue = new SpscLinkedArrayQueue<>(bufferSize);
         this.parent = parent;
         this.key = key;
         this.delayError = delayError;
      }

      @Override
      public void dispose() {
         if (this.cancelled.compareAndSet(false, true) && this.getAndIncrement() == 0) {
            this.actual.lazySet(null);
            this.cancelParent();
         }
      }

      @Override
      public boolean isDisposed() {
         return this.cancelled.get();
      }

      @Override
      public void subscribe(Observer<? super T> observer) {
         int s;
         int u;
         do {
            s = this.once.get();
            if ((s & 1) != 0) {
               EmptyDisposable.error(new IllegalStateException("Only one Observer allowed!"), observer);
               return;
            }

            u = s | 1;
         } while (!this.once.compareAndSet(s, u));

         observer.onSubscribe(this);
         this.actual.lazySet(observer);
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

      void drain() {
         if (this.getAndIncrement() == 0) {
            int missed = 1;
            SpscLinkedArrayQueue<T> q = this.queue;
            boolean delayError = this.delayError;
            Observer<? super T> a = this.actual.get();

            while (true) {
               if (a != null) {
                  while (true) {
                     boolean d = this.done;
                     T v = q.poll();
                     boolean empty = v == null;
                     if (this.checkTerminated(d, empty, a, delayError)) {
                        return;
                     }

                     if (empty) {
                        break;
                     }

                     a.onNext(v);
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
      }

      void cancelParent() {
         if ((this.once.get() & 2) == 0) {
            this.parent.cancel(this.key);
         }
      }

      boolean tryAbandon() {
         return this.once.get() == 0 && this.once.compareAndSet(0, 2);
      }

      boolean checkTerminated(boolean d, boolean empty, Observer<? super T> a, boolean delayError) {
         if (this.cancelled.get()) {
            this.queue.clear();
            this.actual.lazySet(null);
            this.cancelParent();
            return true;
         }

         if (d) {
            if (delayError) {
               if (empty) {
                  Throwable e = this.error;
                  this.actual.lazySet(null);
                  if (e != null) {
                     a.onError(e);
                  } else {
                     a.onComplete();
                  }

                  return true;
               }
            } else {
               Throwable e = this.error;
               if (e != null) {
                  this.queue.clear();
                  this.actual.lazySet(null);
                  a.onError(e);
                  return true;
               }

               if (empty) {
                  this.actual.lazySet(null);
                  a.onComplete();
                  return true;
               }
            }
         }

         return false;
      }
   }
}
