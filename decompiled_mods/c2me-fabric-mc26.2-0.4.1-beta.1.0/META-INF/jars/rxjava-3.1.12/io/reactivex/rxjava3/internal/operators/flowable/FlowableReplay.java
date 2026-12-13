package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.flowables.ConnectableFlowable;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.fuseable.HasUpstreamPublisher;
import io.reactivex.rxjava3.internal.subscribers.SubscriberResourceWrapper;
import io.reactivex.rxjava3.internal.subscriptions.EmptySubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.internal.util.NotificationLite;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.schedulers.Timed;
import java.util.ArrayList;
import java.util.Collection;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableReplay<T> extends ConnectableFlowable<T> implements HasUpstreamPublisher<T> {
   final Flowable<T> source;
   final AtomicReference<FlowableReplay.ReplaySubscriber<T>> current;
   final Supplier<? extends FlowableReplay.ReplayBuffer<T>> bufferFactory;
   final Publisher<T> onSubscribe;
   static final Supplier DEFAULT_UNBOUNDED_FACTORY = new FlowableReplay.DefaultUnboundedFactory();

   public static <U, R> Flowable<R> multicastSelector(
      final Supplier<? extends ConnectableFlowable<U>> connectableFactory, final Function<? super Flowable<U>, ? extends Publisher<R>> selector
   ) {
      return new FlowableReplay.MulticastFlowable<>(connectableFactory, selector);
   }

   public static <T> ConnectableFlowable<T> createFrom(Flowable<? extends T> source) {
      return create((Flowable<T>)source, DEFAULT_UNBOUNDED_FACTORY);
   }

   public static <T> ConnectableFlowable<T> create(Flowable<T> source, final int bufferSize, boolean eagerTruncate) {
      return bufferSize == Integer.MAX_VALUE ? createFrom(source) : create(source, new FlowableReplay.ReplayBufferSupplier<>(bufferSize, eagerTruncate));
   }

   public static <T> ConnectableFlowable<T> create(Flowable<T> source, long maxAge, TimeUnit unit, Scheduler scheduler, boolean eagerTruncate) {
      return create(source, maxAge, unit, scheduler, Integer.MAX_VALUE, eagerTruncate);
   }

   public static <T> ConnectableFlowable<T> create(
      Flowable<T> source, final long maxAge, final TimeUnit unit, final Scheduler scheduler, final int bufferSize, boolean eagerTruncate
   ) {
      return create(source, new FlowableReplay.ScheduledReplayBufferSupplier<>(bufferSize, maxAge, unit, scheduler, eagerTruncate));
   }

   static <T> ConnectableFlowable<T> create(Flowable<T> source, final Supplier<? extends FlowableReplay.ReplayBuffer<T>> bufferFactory) {
      AtomicReference<FlowableReplay.ReplaySubscriber<T>> curr = new AtomicReference<>();
      Publisher<T> onSubscribe = new FlowableReplay.ReplayPublisher<>(curr, bufferFactory);
      return RxJavaPlugins.onAssembly(new FlowableReplay<>(onSubscribe, source, curr, bufferFactory));
   }

   private FlowableReplay(
      Publisher<T> onSubscribe,
      Flowable<T> source,
      final AtomicReference<FlowableReplay.ReplaySubscriber<T>> current,
      final Supplier<? extends FlowableReplay.ReplayBuffer<T>> bufferFactory
   ) {
      this.onSubscribe = onSubscribe;
      this.source = source;
      this.current = current;
      this.bufferFactory = bufferFactory;
   }

   @Override
   public Publisher<T> source() {
      return this.source;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      this.onSubscribe.subscribe(s);
   }

   @Override
   public void reset() {
      FlowableReplay.ReplaySubscriber<T> conn = this.current.get();
      if (conn != null && conn.isDisposed()) {
         this.current.compareAndSet(conn, null);
      }
   }

   @Override
   public void connect(Consumer<? super Disposable> connection) {
      FlowableReplay.ReplaySubscriber<T> ps;
      while (true) {
         ps = this.current.get();
         if (ps != null && !ps.isDisposed()) {
            break;
         }

         FlowableReplay.ReplayBuffer<T> buf;
         try {
            buf = (FlowableReplay.ReplayBuffer<T>)this.bufferFactory.get();
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            throw ExceptionHelper.wrapOrThrow(ex);
         }

         FlowableReplay.ReplaySubscriber<T> u = new FlowableReplay.ReplaySubscriber<>(buf, this.current);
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

   abstract static class BoundedReplayBuffer<T> extends AtomicReference<FlowableReplay.Node> implements FlowableReplay.ReplayBuffer<T> {
      private static final long serialVersionUID = 2346567790059478686L;
      final boolean eagerTruncate;
      FlowableReplay.Node tail;
      int size;
      long index;

      BoundedReplayBuffer(boolean eagerTruncate) {
         this.eagerTruncate = eagerTruncate;
         FlowableReplay.Node n = new FlowableReplay.Node(null, 0L);
         this.tail = n;
         this.set(n);
      }

      final void addLast(FlowableReplay.Node n) {
         this.tail.set(n);
         this.tail = n;
         this.size++;
      }

      final void removeFirst() {
         FlowableReplay.Node head = this.get();
         FlowableReplay.Node next = head.get();
         if (next == null) {
            throw new IllegalStateException("Empty list!");
         }

         this.size--;
         this.setFirst(next);
      }

      final void removeSome(int n) {
         FlowableReplay.Node head = this.get();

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

      final void setFirst(FlowableReplay.Node n) {
         if (this.eagerTruncate) {
            FlowableReplay.Node m = new FlowableReplay.Node(null, n.index);
            m.lazySet(n.get());
            n = m;
         }

         this.set(n);
      }

      @Override
      public final void next(T value) {
         Object o = this.enterTransform(NotificationLite.next(value), false);
         FlowableReplay.Node n = new FlowableReplay.Node(o, ++this.index);
         this.addLast(n);
         this.truncate();
      }

      @Override
      public final void error(Throwable e) {
         Object o = this.enterTransform(NotificationLite.error(e), true);
         FlowableReplay.Node n = new FlowableReplay.Node(o, ++this.index);
         this.addLast(n);
         this.truncateFinal();
      }

      @Override
      public final void complete() {
         Object o = this.enterTransform(NotificationLite.complete(), true);
         FlowableReplay.Node n = new FlowableReplay.Node(o, ++this.index);
         this.addLast(n);
         this.truncateFinal();
      }

      final void trimHead() {
         FlowableReplay.Node head = this.get();
         if (head.value != null) {
            FlowableReplay.Node n = new FlowableReplay.Node(null, 0L);
            n.lazySet(head.get());
            this.set(n);
         }
      }

      @Override
      public final void replay(FlowableReplay.InnerSubscription<T> output) {
         synchronized (output) {
            if (output.emitting) {
               output.missed = true;
               return;
            }

            output.emitting = true;
         }

         while (true) {
            long r = output.get();
            boolean unbounded = r == Long.MAX_VALUE;
            long e = 0L;
            FlowableReplay.Node node = output.index();
            if (node == null) {
               node = this.getHead();
               output.index = node;
               BackpressureHelper.add(output.totalRequested, node.index);
            }

            while (true) {
               if (r != 0L) {
                  if (output.isDisposed()) {
                     output.index = null;
                     return;
                  }

                  FlowableReplay.Node v = node.get();
                  if (v != null) {
                     Object o = this.leaveTransform(v.value);

                     try {
                        if (NotificationLite.accept(o, output.child)) {
                           output.index = null;
                           return;
                        }
                     } catch (Throwable err) {
                        Exceptions.throwIfFatal(err);
                        output.index = null;
                        output.dispose();
                        if (!NotificationLite.isError(o) && !NotificationLite.isComplete(o)) {
                           output.child.onError(err);
                        } else {
                           RxJavaPlugins.onError(err);
                        }

                        return;
                     }

                     e++;
                     r--;
                     node = v;
                     continue;
                  }
               }

               if (r == 0L && output.isDisposed()) {
                  output.index = null;
                  return;
               }

               if (e != 0L) {
                  output.index = node;
                  if (!unbounded) {
                     output.produced(e);
                  }
               }

               synchronized (output) {
                  if (!output.missed) {
                     output.emitting = false;
                     return;
                  }

                  output.missed = false;
                  break;
               }
            }
         }
      }

      Object enterTransform(Object value, boolean terminal) {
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
         FlowableReplay.Node n = this.getHead();

         while (true) {
            FlowableReplay.Node next = n.get();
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

      FlowableReplay.Node getHead() {
         return this.get();
      }
   }

   static final class DefaultUnboundedFactory implements Supplier<Object> {
      @Override
      public Object get() {
         return new FlowableReplay.UnboundedReplayBuffer(16);
      }
   }

   static final class InnerSubscription<T> extends AtomicLong implements Subscription, Disposable {
      private static final long serialVersionUID = -4453897557930727610L;
      final FlowableReplay.ReplaySubscriber<T> parent;
      final Subscriber<? super T> child;
      Object index;
      final AtomicLong totalRequested;
      boolean emitting;
      boolean missed;
      static final long CANCELLED = Long.MIN_VALUE;

      InnerSubscription(FlowableReplay.ReplaySubscriber<T> parent, Subscriber<? super T> child) {
         this.parent = parent;
         this.child = child;
         this.totalRequested = new AtomicLong();
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n) && BackpressureHelper.addCancel(this, n) != Long.MIN_VALUE) {
            BackpressureHelper.add(this.totalRequested, n);
            this.parent.manageRequests();
            this.parent.buffer.replay(this);
         }
      }

      public long produced(long n) {
         return BackpressureHelper.producedCancel(this, n);
      }

      @Override
      public boolean isDisposed() {
         return this.get() == Long.MIN_VALUE;
      }

      public void cancel() {
         this.dispose();
      }

      @Override
      public void dispose() {
         if (this.getAndSet(Long.MIN_VALUE) != Long.MIN_VALUE) {
            this.parent.remove(this);
            this.parent.manageRequests();
            this.index = null;
         }
      }

      <U> U index() {
         return (U)this.index;
      }
   }

   static final class MulticastFlowable<R, U> extends Flowable<R> {
      private final Supplier<? extends ConnectableFlowable<U>> connectableFactory;
      private final Function<? super Flowable<U>, ? extends Publisher<R>> selector;

      MulticastFlowable(Supplier<? extends ConnectableFlowable<U>> connectableFactory, Function<? super Flowable<U>, ? extends Publisher<R>> selector) {
         this.connectableFactory = connectableFactory;
         this.selector = selector;
      }

      @Override
      protected void subscribeActual(Subscriber<? super R> child) {
         ConnectableFlowable<U> cf;
         try {
            cf = ExceptionHelper.nullCheck((ConnectableFlowable<U>)this.connectableFactory.get(), "The connectableFactory returned a null ConnectableFlowable.");
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            EmptySubscription.error(e, child);
            return;
         }

         Publisher<R> observable;
         try {
            observable = ExceptionHelper.nullCheck((Publisher<R>)this.selector.apply(cf), "The selector returned a null Publisher.");
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            EmptySubscription.error(e, child);
            return;
         }

         SubscriberResourceWrapper<R> srw = new SubscriberResourceWrapper(child);
         observable.subscribe(srw);
         cf.connect(new FlowableReplay.MulticastFlowable.DisposableConsumer(srw));
      }

      final class DisposableConsumer implements Consumer<Disposable> {
         private final SubscriberResourceWrapper<R> srw;

         DisposableConsumer(SubscriberResourceWrapper<R> srw) {
            this.srw = srw;
         }

         public void accept(Disposable r) {
            this.srw.setResource(r);
         }
      }
   }

   static final class Node extends AtomicReference<FlowableReplay.Node> {
      private static final long serialVersionUID = 245354315435971818L;
      final Object value;
      final long index;

      Node(Object value, long index) {
         this.value = value;
         this.index = index;
      }
   }

   interface ReplayBuffer<T> {
      void next(T value);

      void error(Throwable e);

      void complete();

      void replay(FlowableReplay.InnerSubscription<T> output);
   }

   static final class ReplayBufferSupplier<T> implements Supplier<FlowableReplay.ReplayBuffer<T>> {
      final int bufferSize;
      final boolean eagerTruncate;

      ReplayBufferSupplier(int bufferSize, boolean eagerTruncate) {
         this.bufferSize = bufferSize;
         this.eagerTruncate = eagerTruncate;
      }

      public FlowableReplay.ReplayBuffer<T> get() {
         return new FlowableReplay.SizeBoundReplayBuffer<>(this.bufferSize, this.eagerTruncate);
      }
   }

   static final class ReplayPublisher<T> implements Publisher<T> {
      private final AtomicReference<FlowableReplay.ReplaySubscriber<T>> curr;
      private final Supplier<? extends FlowableReplay.ReplayBuffer<T>> bufferFactory;

      ReplayPublisher(AtomicReference<FlowableReplay.ReplaySubscriber<T>> curr, Supplier<? extends FlowableReplay.ReplayBuffer<T>> bufferFactory) {
         this.curr = curr;
         this.bufferFactory = bufferFactory;
      }

      public void subscribe(Subscriber<? super T> child) {
         while (true) {
            FlowableReplay.ReplaySubscriber<T> r = this.curr.get();
            if (r == null) {
               FlowableReplay.ReplayBuffer<T> buf;
               try {
                  buf = (FlowableReplay.ReplayBuffer<T>)this.bufferFactory.get();
               } catch (Throwable ex) {
                  Exceptions.throwIfFatal(ex);
                  EmptySubscription.error(ex, child);
                  return;
               }

               FlowableReplay.ReplaySubscriber<T> u = new FlowableReplay.ReplaySubscriber<>(buf, this.curr);
               if (!this.curr.compareAndSet(null, u)) {
                  continue;
               }

               r = u;
            }

            FlowableReplay.InnerSubscription<T> inner = new FlowableReplay.InnerSubscription<>(r, child);
            child.onSubscribe(inner);
            r.add(inner);
            if (inner.isDisposed()) {
               r.remove(inner);
               return;
            }

            r.manageRequests();
            r.buffer.replay(inner);
            return;
         }
      }
   }

   static final class ReplaySubscriber<T> extends AtomicReference<Subscription> implements FlowableSubscriber<T>, Disposable {
      private static final long serialVersionUID = 7224554242710036740L;
      final FlowableReplay.ReplayBuffer<T> buffer;
      boolean done;
      static final FlowableReplay.InnerSubscription[] EMPTY = new FlowableReplay.InnerSubscription[0];
      static final FlowableReplay.InnerSubscription[] TERMINATED = new FlowableReplay.InnerSubscription[0];
      final AtomicReference<FlowableReplay.InnerSubscription<T>[]> subscribers;
      final AtomicBoolean shouldConnect;
      final AtomicInteger management;
      long requestedFromUpstream;
      final AtomicReference<FlowableReplay.ReplaySubscriber<T>> current;

      ReplaySubscriber(FlowableReplay.ReplayBuffer<T> buffer, AtomicReference<FlowableReplay.ReplaySubscriber<T>> current) {
         this.buffer = buffer;
         this.current = current;
         this.management = new AtomicInteger();
         this.subscribers = new AtomicReference<>(EMPTY);
         this.shouldConnect = new AtomicBoolean();
      }

      @Override
      public boolean isDisposed() {
         return this.subscribers.get() == TERMINATED;
      }

      @Override
      public void dispose() {
         this.subscribers.set(TERMINATED);
         this.current.compareAndSet(this, null);
         SubscriptionHelper.cancel(this);
      }

      boolean add(FlowableReplay.InnerSubscription<T> producer) {
         FlowableReplay.InnerSubscription<T>[] c;
         FlowableReplay.InnerSubscription<T>[] u;
         do {
            c = this.subscribers.get();
            if (c == TERMINATED) {
               return false;
            }

            int len = c.length;
            u = new FlowableReplay.InnerSubscription[len + 1];
            System.arraycopy(c, 0, u, 0, len);
            u[len] = producer;
         } while (!this.subscribers.compareAndSet(c, u));

         return true;
      }

      void remove(FlowableReplay.InnerSubscription<T> p) {
         FlowableReplay.InnerSubscription<T>[] c;
         FlowableReplay.InnerSubscription<T>[] u;
         do {
            c = this.subscribers.get();
            int len = c.length;
            if (len == 0) {
               return;
            }

            int j = -1;

            for (int i = 0; i < len; i++) {
               if (c[i].equals(p)) {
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
               u = new FlowableReplay.InnerSubscription[len - 1];
               System.arraycopy(c, 0, u, 0, j);
               System.arraycopy(c, j + 1, u, j, len - j - 1);
            }
         } while (!this.subscribers.compareAndSet(c, u));
      }

      @Override
      public void onSubscribe(Subscription p) {
         if (SubscriptionHelper.setOnce(this, p)) {
            this.manageRequests();

            for (FlowableReplay.InnerSubscription<T> rp : this.subscribers.get()) {
               this.buffer.replay(rp);
            }
         }
      }

      public void onNext(T t) {
         if (!this.done) {
            this.buffer.next(t);

            for (FlowableReplay.InnerSubscription<T> rp : this.subscribers.get()) {
               this.buffer.replay(rp);
            }
         }
      }

      public void onError(Throwable e) {
         if (!this.done) {
            this.done = true;
            this.buffer.error(e);

            for (FlowableReplay.InnerSubscription<T> rp : this.subscribers.getAndSet(TERMINATED)) {
               this.buffer.replay(rp);
            }
         } else {
            RxJavaPlugins.onError(e);
         }
      }

      public void onComplete() {
         if (!this.done) {
            this.done = true;
            this.buffer.complete();

            for (FlowableReplay.InnerSubscription<T> rp : this.subscribers.getAndSet(TERMINATED)) {
               this.buffer.replay(rp);
            }
         }
      }

      void manageRequests() {
         AtomicInteger m = this.management;
         if (m.getAndIncrement() == 0) {
            int missed = 1;

            while (!this.isDisposed()) {
               Subscription p = this.get();
               if (p != null) {
                  long alreadyRequested = this.requestedFromUpstream;
                  long downstreamMaxRequest = alreadyRequested;

                  for (FlowableReplay.InnerSubscription<T> rp : this.subscribers.get()) {
                     downstreamMaxRequest = Math.max(downstreamMaxRequest, rp.totalRequested.get());
                  }

                  long diff = downstreamMaxRequest - alreadyRequested;
                  if (diff != 0L) {
                     this.requestedFromUpstream = downstreamMaxRequest;
                     p.request(diff);
                  }
               }

               missed = m.addAndGet(-missed);
               if (missed == 0) {
                  return;
               }
            }
         }
      }
   }

   static final class ScheduledReplayBufferSupplier<T> implements Supplier<FlowableReplay.ReplayBuffer<T>> {
      private final int bufferSize;
      private final long maxAge;
      private final TimeUnit unit;
      private final Scheduler scheduler;
      final boolean eagerTruncate;

      ScheduledReplayBufferSupplier(int bufferSize, long maxAge, TimeUnit unit, Scheduler scheduler, boolean eagerTruncate) {
         this.bufferSize = bufferSize;
         this.maxAge = maxAge;
         this.unit = unit;
         this.scheduler = scheduler;
         this.eagerTruncate = eagerTruncate;
      }

      public FlowableReplay.ReplayBuffer<T> get() {
         return new FlowableReplay.SizeAndTimeBoundReplayBuffer<>(this.bufferSize, this.maxAge, this.unit, this.scheduler, this.eagerTruncate);
      }
   }

   static final class SizeAndTimeBoundReplayBuffer<T> extends FlowableReplay.BoundedReplayBuffer<T> {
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
      Object enterTransform(Object value, boolean terminal) {
         return new Timed<>(value, terminal ? Long.MAX_VALUE : this.scheduler.now(this.unit), this.unit);
      }

      @Override
      Object leaveTransform(Object value) {
         return ((Timed)value).value();
      }

      @Override
      void truncate() {
         long timeLimit = this.scheduler.now(this.unit) - this.maxAge;
         FlowableReplay.Node prev = this.get();
         FlowableReplay.Node next = prev.get();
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
         FlowableReplay.Node prev = this.get();
         FlowableReplay.Node next = prev.get();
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
      FlowableReplay.Node getHead() {
         long timeLimit = this.scheduler.now(this.unit) - this.maxAge;
         FlowableReplay.Node prev = this.get();

         for (FlowableReplay.Node next = prev.get(); next != null; next = next.get()) {
            Timed<?> v = (Timed<?>)next.value;
            if (NotificationLite.isComplete(v.value()) || NotificationLite.isError(v.value()) || v.time() > timeLimit) {
               break;
            }

            prev = next;
         }

         return prev;
      }
   }

   static final class SizeBoundReplayBuffer<T> extends FlowableReplay.BoundedReplayBuffer<T> {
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

   static final class UnboundedReplayBuffer<T> extends ArrayList<Object> implements FlowableReplay.ReplayBuffer<T> {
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
      public void replay(FlowableReplay.InnerSubscription<T> output) {
         synchronized (output) {
            if (output.emitting) {
               output.missed = true;
               return;
            }

            output.emitting = true;
         }

         Subscriber<? super T> child = output.child;

         while (!output.isDisposed()) {
            int sourceIndex = this.size;
            Integer destinationIndexObject = output.index();
            int destinationIndex = destinationIndexObject != null ? destinationIndexObject : 0;
            long r = output.get();
            long r0 = r;

            long e;
            for (e = 0L; r != 0L && destinationIndex < sourceIndex; e++) {
               Object o = this.get(destinationIndex);

               try {
                  if (NotificationLite.accept(o, child)) {
                     return;
                  }
               } catch (Throwable err) {
                  Exceptions.throwIfFatal(err);
                  output.dispose();
                  if (!NotificationLite.isError(o) && !NotificationLite.isComplete(o)) {
                     child.onError(err);
                  } else {
                     RxJavaPlugins.onError(err);
                  }

                  return;
               }

               if (output.isDisposed()) {
                  return;
               }

               destinationIndex++;
               r--;
            }

            if (e != 0L) {
               output.index = destinationIndex;
               if (r0 != Long.MAX_VALUE) {
                  output.produced(e);
               }
            }

            synchronized (output) {
               if (!output.missed) {
                  output.emitting = false;
                  return;
               }

               output.missed = false;
            }
         }
      }
   }
}
