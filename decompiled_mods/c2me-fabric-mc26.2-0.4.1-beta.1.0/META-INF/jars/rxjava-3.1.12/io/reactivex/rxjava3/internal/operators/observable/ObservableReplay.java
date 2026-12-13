package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.internal.fuseable.HasUpstreamObservableSource;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.internal.util.NotificationLite;
import io.reactivex.rxjava3.observables.ConnectableObservable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.schedulers.Timed;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class ObservableReplay<T> extends ConnectableObservable<T> implements HasUpstreamObservableSource<T> {
   final ObservableSource<T> source;
   final AtomicReference<ObservableReplay.ReplayObserver<T>> current;
   final ObservableReplay.BufferSupplier<T> bufferFactory;
   final ObservableSource<T> onSubscribe;
   static final ObservableReplay.BufferSupplier DEFAULT_UNBOUNDED_FACTORY = new ObservableReplay.UnBoundedFactory();

   public static <U, R> Observable<R> multicastSelector(
      final Supplier<? extends ConnectableObservable<U>> connectableFactory, final Function<? super Observable<U>, ? extends ObservableSource<R>> selector
   ) {
      return RxJavaPlugins.onAssembly(new ObservableReplay.MulticastReplay<>(connectableFactory, selector));
   }

   public static <T> ConnectableObservable<T> createFrom(ObservableSource<? extends T> source) {
      return create((ObservableSource<T>)source, DEFAULT_UNBOUNDED_FACTORY);
   }

   public static <T> ConnectableObservable<T> create(ObservableSource<T> source, final int bufferSize, boolean eagerTruncate) {
      return bufferSize == Integer.MAX_VALUE ? createFrom(source) : create(source, new ObservableReplay.ReplayBufferSupplier<>(bufferSize, eagerTruncate));
   }

   public static <T> ConnectableObservable<T> create(ObservableSource<T> source, long maxAge, TimeUnit unit, Scheduler scheduler, boolean eagerTruncate) {
      return create(source, maxAge, unit, scheduler, Integer.MAX_VALUE, eagerTruncate);
   }

   public static <T> ConnectableObservable<T> create(
      ObservableSource<T> source, final long maxAge, final TimeUnit unit, final Scheduler scheduler, final int bufferSize, boolean eagerTruncate
   ) {
      return create(source, new ObservableReplay.ScheduledReplaySupplier<>(bufferSize, maxAge, unit, scheduler, eagerTruncate));
   }

   static <T> ConnectableObservable<T> create(ObservableSource<T> source, final ObservableReplay.BufferSupplier<T> bufferFactory) {
      AtomicReference<ObservableReplay.ReplayObserver<T>> curr = new AtomicReference<>();
      ObservableSource<T> onSubscribe = new ObservableReplay.ReplaySource<>(curr, bufferFactory);
      return RxJavaPlugins.onAssembly(new ObservableReplay<>(onSubscribe, source, curr, bufferFactory));
   }

   private ObservableReplay(
      ObservableSource<T> onSubscribe,
      ObservableSource<T> source,
      final AtomicReference<ObservableReplay.ReplayObserver<T>> current,
      final ObservableReplay.BufferSupplier<T> bufferFactory
   ) {
      this.onSubscribe = onSubscribe;
      this.source = source;
      this.current = current;
      this.bufferFactory = bufferFactory;
   }

   @Override
   public ObservableSource<T> source() {
      return this.source;
   }

   @Override
   public void reset() {
      ObservableReplay.ReplayObserver<T> conn = this.current.get();
      if (conn != null && conn.isDisposed()) {
         this.current.compareAndSet(conn, null);
      }
   }

   @Override
   protected void subscribeActual(Observer<? super T> observer) {
      this.onSubscribe.subscribe(observer);
   }

   @Override
   public void connect(Consumer<? super Disposable> connection) {
      ObservableReplay.ReplayObserver<T> ps;
      while (true) {
         ps = this.current.get();
         if (ps != null && !ps.isDisposed()) {
            break;
         }

         ObservableReplay.ReplayBuffer<T> buf = this.bufferFactory.call();
         ObservableReplay.ReplayObserver<T> u = new ObservableReplay.ReplayObserver<>(buf, this.current);
         if (this.current.compareAndSet(ps, u)) {
            ps = u;
            break;
         }
      }

      boolean doConnect = !ps.shouldConnect.get() && ps.shouldConnect.compareAndSet(false, true);

      try {
         connection.accept(ps);
      } catch (Throwable ex) {
         Exceptions.throwIfFatal(ex);
         if (doConnect) {
            ps.shouldConnect.compareAndSet(true, false);
         }

         Exceptions.throwIfFatal(ex);
         throw ExceptionHelper.wrapOrThrow(ex);
      }

      if (doConnect) {
         this.source.subscribe(ps);
      }
   }

   abstract static class BoundedReplayBuffer<T> extends AtomicReference<ObservableReplay.Node> implements ObservableReplay.ReplayBuffer<T> {
      private static final long serialVersionUID = 2346567790059478686L;
      ObservableReplay.Node tail;
      int size;
      final boolean eagerTruncate;

      BoundedReplayBuffer(boolean eagerTruncate) {
         this.eagerTruncate = eagerTruncate;
         ObservableReplay.Node n = new ObservableReplay.Node(null);
         this.tail = n;
         this.set(n);
      }

      final void addLast(ObservableReplay.Node n) {
         this.tail.set(n);
         this.tail = n;
         this.size++;
      }

      final void removeFirst() {
         ObservableReplay.Node head = this.get();
         ObservableReplay.Node next = head.get();
         this.size--;
         this.setFirst(next);
      }

      final void trimHead() {
         ObservableReplay.Node head = this.get();
         if (head.value != null) {
            ObservableReplay.Node n = new ObservableReplay.Node(null);
            n.lazySet(head.get());
            this.set(n);
         }
      }

      final void removeSome(int n) {
         ObservableReplay.Node head = this.get();

         while (n > 0) {
            head = head.get();
            n--;
            this.size--;
         }

         this.setFirst(head);
         head = this.get();
         if (head.get() == null) {
            this.tail = head;
         }
      }

      final void setFirst(ObservableReplay.Node n) {
         if (this.eagerTruncate) {
            ObservableReplay.Node m = new ObservableReplay.Node(null);
            m.lazySet(n.get());
            n = m;
         }

         this.set(n);
      }

      @Override
      public final void next(T value) {
         Object o = this.enterTransform(NotificationLite.next(value));
         ObservableReplay.Node n = new ObservableReplay.Node(o);
         this.addLast(n);
         this.truncate();
      }

      @Override
      public final void error(Throwable e) {
         Object o = this.enterTransform(NotificationLite.error(e));
         ObservableReplay.Node n = new ObservableReplay.Node(o);
         this.addLast(n);
         this.truncateFinal();
      }

      @Override
      public final void complete() {
         Object o = this.enterTransform(NotificationLite.complete());
         ObservableReplay.Node n = new ObservableReplay.Node(o);
         this.addLast(n);
         this.truncateFinal();
      }

      @Override
      public final void replay(ObservableReplay.InnerDisposable<T> output) {
         if (output.getAndIncrement() == 0) {
            int missed = 1;

            label33:
            while (true) {
               ObservableReplay.Node node = output.index();
               if (node == null) {
                  node = this.getHead();
                  output.index = node;
               }

               while (!output.isDisposed()) {
                  ObservableReplay.Node v = node.get();
                  if (v == null) {
                     output.index = node;
                     missed = output.addAndGet(-missed);
                     if (missed == 0) {
                        break label33;
                     }
                     continue label33;
                  }

                  Object o = this.leaveTransform(v.value);
                  if (NotificationLite.accept(o, output.child)) {
                     output.index = null;
                     return;
                  }

                  node = v;
               }

               output.index = null;
               return;
            }
         }
      }

      Object enterTransform(Object value) {
         return value;
      }

      Object leaveTransform(Object value) {
         return value;
      }

      abstract void truncate();

      void truncateFinal() {
         this.trimHead();
      }

      final void collect(Collection<? super T> output) {
         ObservableReplay.Node n = this.getHead();

         while (true) {
            ObservableReplay.Node next = n.get();
            if (next == null) {
               break;
            }

            Object o = next.value;
            Object v = this.leaveTransform(o);
            if (NotificationLite.isComplete(v) || NotificationLite.isError(v)) {
               break;
            }

            output.add(NotificationLite.getValue(v));
            n = next;
         }
      }

      boolean hasError() {
         return this.tail.value != null && NotificationLite.isError(this.leaveTransform(this.tail.value));
      }

      boolean hasCompleted() {
         return this.tail.value != null && NotificationLite.isComplete(this.leaveTransform(this.tail.value));
      }

      ObservableReplay.Node getHead() {
         return this.get();
      }
   }

   interface BufferSupplier<T> {
      ObservableReplay.ReplayBuffer<T> call();
   }

   static final class DisposeConsumer<R> implements Consumer<Disposable> {
      private final ObserverResourceWrapper<R> srw;

      DisposeConsumer(ObserverResourceWrapper<R> srw) {
         this.srw = srw;
      }

      public void accept(Disposable r) {
         this.srw.setResource(r);
      }
   }

   static final class InnerDisposable<T> extends AtomicInteger implements Disposable {
      private static final long serialVersionUID = 2728361546769921047L;
      final ObservableReplay.ReplayObserver<T> parent;
      final Observer<? super T> child;
      Object index;
      volatile boolean cancelled;

      InnerDisposable(ObservableReplay.ReplayObserver<T> parent, Observer<? super T> child) {
         this.parent = parent;
         this.child = child;
      }

      @Override
      public boolean isDisposed() {
         return this.cancelled;
      }

      @Override
      public void dispose() {
         if (!this.cancelled) {
            this.cancelled = true;
            this.parent.remove(this);
            this.index = null;
         }
      }

      <U> U index() {
         return (U)this.index;
      }
   }

   static final class MulticastReplay<R, U> extends Observable<R> {
      private final Supplier<? extends ConnectableObservable<U>> connectableFactory;
      private final Function<? super Observable<U>, ? extends ObservableSource<R>> selector;

      MulticastReplay(Supplier<? extends ConnectableObservable<U>> connectableFactory, Function<? super Observable<U>, ? extends ObservableSource<R>> selector) {
         this.connectableFactory = connectableFactory;
         this.selector = selector;
      }

      @Override
      protected void subscribeActual(Observer<? super R> child) {
         ConnectableObservable<U> co;
         ObservableSource<R> observable;
         try {
            co = Objects.requireNonNull((ConnectableObservable<U>)this.connectableFactory.get(), "The connectableFactory returned a null ConnectableObservable");
            observable = Objects.requireNonNull((ObservableSource<R>)this.selector.apply(co), "The selector returned a null ObservableSource");
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            EmptyDisposable.error(e, child);
            return;
         }

         ObserverResourceWrapper<R> srw = new ObserverResourceWrapper<>(child);
         observable.subscribe(srw);
         co.connect(new ObservableReplay.DisposeConsumer<>(srw));
      }
   }

   static final class Node extends AtomicReference<ObservableReplay.Node> {
      private static final long serialVersionUID = 245354315435971818L;
      final Object value;

      Node(Object value) {
         this.value = value;
      }
   }

   interface ReplayBuffer<T> {
      void next(T value);

      void error(Throwable e);

      void complete();

      void replay(ObservableReplay.InnerDisposable<T> output);
   }

   static final class ReplayBufferSupplier<T> implements ObservableReplay.BufferSupplier<T> {
      final int bufferSize;
      final boolean eagerTruncate;

      ReplayBufferSupplier(int bufferSize, boolean eagerTruncate) {
         this.bufferSize = bufferSize;
         this.eagerTruncate = eagerTruncate;
      }

      @Override
      public ObservableReplay.ReplayBuffer<T> call() {
         return new ObservableReplay.SizeBoundReplayBuffer<>(this.bufferSize, this.eagerTruncate);
      }
   }

   static final class ReplayObserver<T> extends AtomicReference<Disposable> implements Observer<T>, Disposable {
      private static final long serialVersionUID = -533785617179540163L;
      final ObservableReplay.ReplayBuffer<T> buffer;
      boolean done;
      static final ObservableReplay.InnerDisposable[] EMPTY = new ObservableReplay.InnerDisposable[0];
      static final ObservableReplay.InnerDisposable[] TERMINATED = new ObservableReplay.InnerDisposable[0];
      final AtomicReference<ObservableReplay.InnerDisposable[]> observers;
      final AtomicBoolean shouldConnect;
      final AtomicReference<ObservableReplay.ReplayObserver<T>> current;

      ReplayObserver(ObservableReplay.ReplayBuffer<T> buffer, AtomicReference<ObservableReplay.ReplayObserver<T>> current) {
         this.buffer = buffer;
         this.current = current;
         this.observers = new AtomicReference<>(EMPTY);
         this.shouldConnect = new AtomicBoolean();
      }

      @Override
      public boolean isDisposed() {
         return this.observers.get() == TERMINATED;
      }

      @Override
      public void dispose() {
         this.observers.set(TERMINATED);
         this.current.compareAndSet(this, null);
         DisposableHelper.dispose(this);
      }

      boolean add(ObservableReplay.InnerDisposable<T> producer) {
         ObservableReplay.InnerDisposable[] c;
         ObservableReplay.InnerDisposable[] u;
         do {
            c = this.observers.get();
            if (c == TERMINATED) {
               return false;
            }

            int len = c.length;
            u = new ObservableReplay.InnerDisposable[len + 1];
            System.arraycopy(c, 0, u, 0, len);
            u[len] = producer;
         } while (!this.observers.compareAndSet(c, u));

         return true;
      }

      void remove(ObservableReplay.InnerDisposable<T> producer) {
         ObservableReplay.InnerDisposable[] c;
         ObservableReplay.InnerDisposable[] u;
         do {
            c = this.observers.get();
            int len = c.length;
            if (len == 0) {
               return;
            }

            int j = -1;

            for (int i = 0; i < len; i++) {
               if (c[i].equals(producer)) {
                  j = i;
                  break;
               }
            }

            if (j < 0) {
               return;
            }

            if (len == 1) {
               u = EMPTY;
            } else {
               u = new ObservableReplay.InnerDisposable[len - 1];
               System.arraycopy(c, 0, u, 0, j);
               System.arraycopy(c, j + 1, u, j, len - j - 1);
            }
         } while (!this.observers.compareAndSet(c, u));
      }

      @Override
      public void onSubscribe(Disposable p) {
         if (DisposableHelper.setOnce(this, p)) {
            this.replay();
         }
      }

      @Override
      public void onNext(T t) {
         if (!this.done) {
            this.buffer.next(t);
            this.replay();
         }
      }

      @Override
      public void onError(Throwable e) {
         if (!this.done) {
            this.done = true;
            this.buffer.error(e);
            this.replayFinal();
         } else {
            RxJavaPlugins.onError(e);
         }
      }

      @Override
      public void onComplete() {
         if (!this.done) {
            this.done = true;
            this.buffer.complete();
            this.replayFinal();
         }
      }

      void replay() {
         ObservableReplay.InnerDisposable<T>[] a = this.observers.get();

         for (ObservableReplay.InnerDisposable<T> rp : a) {
            this.buffer.replay(rp);
         }
      }

      void replayFinal() {
         ObservableReplay.InnerDisposable<T>[] a = this.observers.getAndSet(TERMINATED);

         for (ObservableReplay.InnerDisposable<T> rp : a) {
            this.buffer.replay(rp);
         }
      }
   }

   static final class ReplaySource<T> implements ObservableSource<T> {
      private final AtomicReference<ObservableReplay.ReplayObserver<T>> curr;
      private final ObservableReplay.BufferSupplier<T> bufferFactory;

      ReplaySource(AtomicReference<ObservableReplay.ReplayObserver<T>> curr, ObservableReplay.BufferSupplier<T> bufferFactory) {
         this.curr = curr;
         this.bufferFactory = bufferFactory;
      }

      @Override
      public void subscribe(Observer<? super T> child) {
         while (true) {
            ObservableReplay.ReplayObserver<T> r = this.curr.get();
            if (r == null) {
               ObservableReplay.ReplayBuffer<T> buf = this.bufferFactory.call();
               ObservableReplay.ReplayObserver<T> u = new ObservableReplay.ReplayObserver<>(buf, this.curr);
               if (!this.curr.compareAndSet(null, u)) {
                  continue;
               }

               r = u;
            }

            ObservableReplay.InnerDisposable<T> inner = new ObservableReplay.InnerDisposable<>(r, child);
            child.onSubscribe(inner);
            r.add(inner);
            if (inner.isDisposed()) {
               r.remove(inner);
               return;
            }

            r.buffer.replay(inner);
            return;
         }
      }
   }

   static final class ScheduledReplaySupplier<T> implements ObservableReplay.BufferSupplier<T> {
      private final int bufferSize;
      private final long maxAge;
      private final TimeUnit unit;
      private final Scheduler scheduler;
      final boolean eagerTruncate;

      ScheduledReplaySupplier(int bufferSize, long maxAge, TimeUnit unit, Scheduler scheduler, boolean eagerTruncate) {
         this.bufferSize = bufferSize;
         this.maxAge = maxAge;
         this.unit = unit;
         this.scheduler = scheduler;
         this.eagerTruncate = eagerTruncate;
      }

      @Override
      public ObservableReplay.ReplayBuffer<T> call() {
         return new ObservableReplay.SizeAndTimeBoundReplayBuffer<>(this.bufferSize, this.maxAge, this.unit, this.scheduler, this.eagerTruncate);
      }
   }

   static final class SizeAndTimeBoundReplayBuffer<T> extends ObservableReplay.BoundedReplayBuffer<T> {
      private static final long serialVersionUID = 3457957419649567404L;
      final Scheduler scheduler;
      final long maxAge;
      final TimeUnit unit;
      final int limit;

      SizeAndTimeBoundReplayBuffer(int limit, long maxAge, TimeUnit unit, Scheduler scheduler, boolean eagerTruncate) {
         super(eagerTruncate);
         this.scheduler = scheduler;
         this.limit = limit;
         this.maxAge = maxAge;
         this.unit = unit;
      }

      @Override
      Object enterTransform(Object value) {
         return new Timed<>(value, this.scheduler.now(this.unit), this.unit);
      }

      @Override
      Object leaveTransform(Object value) {
         return ((Timed)value).value();
      }

      @Override
      void truncate() {
         long timeLimit = this.scheduler.now(this.unit) - this.maxAge;
         ObservableReplay.Node prev = this.get();
         ObservableReplay.Node next = prev.get();
         int e = 0;

         while (this.size > 1) {
            if (this.size > this.limit) {
               e++;
               this.size--;
               prev = next;
               next = next.get();
            } else {
               Timed<?> v = (Timed<?>)next.value;
               if (v.time() > timeLimit) {
                  break;
               }

               e++;
               this.size--;
               prev = next;
               next = next.get();
            }
         }

         if (e != 0) {
            this.setFirst(prev);
         }
      }

      @Override
      void truncateFinal() {
         long timeLimit = this.scheduler.now(this.unit) - this.maxAge;
         ObservableReplay.Node prev = this.get();
         ObservableReplay.Node next = prev.get();
         int e = 0;

         while (this.size > 1) {
            Timed<?> v = (Timed<?>)next.value;
            if (v.time() > timeLimit) {
               break;
            }

            e++;
            this.size--;
            prev = next;
            next = next.get();
         }

         if (e != 0) {
            this.setFirst(prev);
         }
      }

      @Override
      ObservableReplay.Node getHead() {
         long timeLimit = this.scheduler.now(this.unit) - this.maxAge;
         ObservableReplay.Node prev = this.get();

         for (ObservableReplay.Node next = prev.get(); next != null; next = next.get()) {
            Timed<?> v = (Timed<?>)next.value;
            if (NotificationLite.isComplete(v.value()) || NotificationLite.isError(v.value()) || v.time() > timeLimit) {
               break;
            }

            prev = next;
         }

         return prev;
      }
   }

   static final class SizeBoundReplayBuffer<T> extends ObservableReplay.BoundedReplayBuffer<T> {
      private static final long serialVersionUID = -5898283885385201806L;
      final int limit;

      SizeBoundReplayBuffer(int limit, boolean eagerTruncate) {
         super(eagerTruncate);
         this.limit = limit;
      }

      @Override
      void truncate() {
         if (this.size > this.limit) {
            this.removeFirst();
         }
      }
   }

   static final class UnBoundedFactory implements ObservableReplay.BufferSupplier<Object> {
      @Override
      public ObservableReplay.ReplayBuffer<Object> call() {
         return new ObservableReplay.UnboundedReplayBuffer<>(16);
      }
   }

   static final class UnboundedReplayBuffer<T> extends ArrayList<Object> implements ObservableReplay.ReplayBuffer<T> {
      private static final long serialVersionUID = 7063189396499112664L;
      volatile int size;

      UnboundedReplayBuffer(int capacityHint) {
         super(capacityHint);
      }

      @Override
      public void next(T value) {
         this.add(NotificationLite.next(value));
         this.size++;
      }

      @Override
      public void error(Throwable e) {
         this.add(NotificationLite.error(e));
         this.size++;
      }

      @Override
      public void complete() {
         this.add(NotificationLite.complete());
         this.size++;
      }

      @Override
      public void replay(ObservableReplay.InnerDisposable<T> output) {
         if (output.getAndIncrement() == 0) {
            Observer<? super T> child = output.child;
            int missed = 1;

            while (!output.isDisposed()) {
               int sourceIndex = this.size;
               Integer destinationIndexObject = output.index();

               int destinationIndex;
               for (destinationIndex = destinationIndexObject != null ? destinationIndexObject : 0; destinationIndex < sourceIndex; destinationIndex++) {
                  Object o = this.get(destinationIndex);
                  if (NotificationLite.accept(o, child)) {
                     return;
                  }

                  if (output.isDisposed()) {
                     return;
                  }
               }

               output.index = destinationIndex;
               missed = output.addAndGet(-missed);
               if (missed == 0) {
                  return;
               }
            }
         }
      }
   }
}
