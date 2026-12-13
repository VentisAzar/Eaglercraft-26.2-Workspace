package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.exceptions.QueueOverflowException;
import io.reactivex.rxjava3.flowables.ConnectableFlowable;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.internal.fuseable.HasUpstreamPublisher;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.operators.QueueSubscription;
import io.reactivex.rxjava3.operators.SimpleQueue;
import io.reactivex.rxjava3.operators.SpscArrayQueue;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowablePublish<T> extends ConnectableFlowable<T> implements HasUpstreamPublisher<T> {
   final Publisher<T> source;
   final int bufferSize;
   final AtomicReference<FlowablePublish.PublishConnection<T>> current;

   public FlowablePublish(Publisher<T> source, int bufferSize) {
      this.source = source;
      this.bufferSize = bufferSize;
      this.current = new AtomicReference<>();
   }

   @Override
   public Publisher<T> source() {
      return this.source;
   }

   @Override
   public void connect(Consumer<? super Disposable> connection) {
      boolean doConnect = false;

      FlowablePublish.PublishConnection<T> conn;
      while (true) {
         conn = this.current.get();
         if (conn != null && !conn.isDisposed()) {
            break;
         }

         FlowablePublish.PublishConnection<T> fresh = new FlowablePublish.PublishConnection<>(this.current, this.bufferSize);
         if (this.current.compareAndSet(conn, fresh)) {
            conn = fresh;
            break;
         }
      }

      doConnect = !conn.connect.get() && conn.connect.compareAndSet(false, true);

      try {
         connection.accept(conn);
      } catch (Throwable ex) {
         Exceptions.throwIfFatal(ex);
         throw ExceptionHelper.wrapOrThrow(ex);
      }

      if (doConnect) {
         this.source.subscribe(conn);
      }
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      while (true) {
         FlowablePublish.PublishConnection<T> conn = this.current.get();
         if (conn == null) {
            FlowablePublish.PublishConnection<T> fresh = new FlowablePublish.PublishConnection<>(this.current, this.bufferSize);
            if (!this.current.compareAndSet(conn, fresh)) {
               continue;
            }

            conn = fresh;
         }

         FlowablePublish.InnerSubscription<T> inner = new FlowablePublish.InnerSubscription<>(s, conn);
         s.onSubscribe(inner);
         if (conn.add(inner)) {
            if (inner.isCancelled()) {
               conn.remove(inner);
            } else {
               conn.drain();
            }

            return;
         }

         Throwable ex = conn.error;
         if (ex != null) {
            inner.downstream.onError(ex);
         } else {
            inner.downstream.onComplete();
         }

         return;
      }
   }

   @Override
   public void reset() {
      FlowablePublish.PublishConnection<T> conn = this.current.get();
      if (conn != null && conn.isDisposed()) {
         this.current.compareAndSet(conn, null);
      }
   }

   static final class InnerSubscription<T> extends AtomicLong implements Subscription {
      private static final long serialVersionUID = 2845000326761540265L;
      final Subscriber<? super T> downstream;
      final FlowablePublish.PublishConnection<T> parent;
      long emitted;

      InnerSubscription(Subscriber<? super T> downstream, FlowablePublish.PublishConnection<T> parent) {
         this.downstream = downstream;
         this.parent = parent;
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            BackpressureHelper.addCancel(this, n);
            this.parent.drain();
         }
      }

      public void cancel() {
         if (this.getAndSet(Long.MIN_VALUE) != Long.MIN_VALUE) {
            this.parent.remove(this);
            this.parent.drain();
         }
      }

      public boolean isCancelled() {
         return this.get() == Long.MIN_VALUE;
      }
   }

   static final class PublishConnection<T> extends AtomicInteger implements FlowableSubscriber<T>, Disposable {
      private static final long serialVersionUID = -1672047311619175801L;
      final AtomicReference<FlowablePublish.PublishConnection<T>> current;
      final AtomicReference<Subscription> upstream;
      final AtomicBoolean connect;
      final AtomicReference<FlowablePublish.InnerSubscription<T>[]> subscribers;
      final int bufferSize;
      volatile SimpleQueue<T> queue;
      int sourceMode;
      volatile boolean done;
      Throwable error;
      int consumed;
      static final FlowablePublish.InnerSubscription[] EMPTY = new FlowablePublish.InnerSubscription[0];
      static final FlowablePublish.InnerSubscription[] TERMINATED = new FlowablePublish.InnerSubscription[0];

      PublishConnection(AtomicReference<FlowablePublish.PublishConnection<T>> current, int bufferSize) {
         this.current = current;
         this.upstream = new AtomicReference<>();
         this.connect = new AtomicBoolean();
         this.bufferSize = bufferSize;
         this.subscribers = new AtomicReference<>(EMPTY);
      }

      @Override
      public void dispose() {
         this.subscribers.getAndSet(TERMINATED);
         this.current.compareAndSet(this, null);
         SubscriptionHelper.cancel(this.upstream);
      }

      @Override
      public boolean isDisposed() {
         return this.subscribers.get() == TERMINATED;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.setOnce(this.upstream, s)) {
            if (s instanceof QueueSubscription) {
               QueueSubscription<T> qs = (QueueSubscription<T>)s;
               int m = qs.requestFusion(7);
               if (m == 1) {
                  this.sourceMode = m;
                  this.queue = qs;
                  this.done = true;
                  this.drain();
                  return;
               }

               if (m == 2) {
                  this.sourceMode = m;
                  this.queue = qs;
                  s.request(this.bufferSize);
                  return;
               }
            }

            this.queue = new SpscArrayQueue<>(this.bufferSize);
            s.request(this.bufferSize);
         }
      }

      public void onNext(T t) {
         if (this.sourceMode == 0 && !this.queue.offer(t)) {
            this.onError(new QueueOverflowException());
         } else {
            this.drain();
         }
      }

      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.error = t;
            this.done = true;
            this.drain();
         }
      }

      public void onComplete() {
         this.done = true;
         this.drain();
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            int missed = 1;
            SimpleQueue<T> queue = this.queue;
            int consumed = this.consumed;
            int limit = this.bufferSize - (this.bufferSize >> 2);
            boolean async = this.sourceMode != 1;

            while (true) {
               label96:
               while (queue != null) {
                  long minDemand = Long.MAX_VALUE;
                  boolean hasDemand = false;
                  FlowablePublish.InnerSubscription<T>[] consumers = this.subscribers.get();

                  for (FlowablePublish.InnerSubscription<T> inner : consumers) {
                     long request = inner.get();
                     if (request != Long.MIN_VALUE) {
                        hasDemand = true;
                        minDemand = Math.min(request - inner.emitted, minDemand);
                     }
                  }

                  if (!hasDemand) {
                     minDemand = 0L;
                  }

                  while (minDemand != 0L) {
                     boolean d = this.done;

                     T v;
                     try {
                        v = queue.poll();
                     } catch (Throwable ex) {
                        Exceptions.throwIfFatal(ex);
                        this.upstream.get().cancel();
                        queue.clear();
                        this.done = true;
                        this.signalError(ex);
                        return;
                     }

                     boolean empty = v == null;
                     if (this.checkTerminated(d, empty)) {
                        return;
                     }

                     if (empty) {
                        break;
                     }

                     for (FlowablePublish.InnerSubscription<T> inner : consumers) {
                        if (!inner.isCancelled()) {
                           inner.downstream.onNext(v);
                           inner.emitted++;
                        }
                     }

                     if (async) {
                        if (++consumed == limit) {
                           consumed = 0;
                           this.upstream.get().request(limit);
                        }
                     }

                     minDemand--;
                     if (consumers != this.subscribers.get()) {
                        continue label96;
                     }
                  }

                  if (this.checkTerminated(this.done, queue.isEmpty())) {
                     return;
                  }
                  break;
               }

               this.consumed = consumed;
               missed = this.addAndGet(-missed);
               if (missed == 0) {
                  return;
               }

               if (queue == null) {
                  queue = this.queue;
               }
            }
         }
      }

      boolean checkTerminated(boolean isDone, boolean isEmpty) {
         if (isDone && isEmpty) {
            Throwable ex = this.error;
            if (ex != null) {
               this.signalError(ex);
            } else {
               for (FlowablePublish.InnerSubscription<T> inner : this.subscribers.getAndSet(TERMINATED)) {
                  if (!inner.isCancelled()) {
                     inner.downstream.onComplete();
                  }
               }
            }

            return true;
         } else {
            return false;
         }
      }

      void signalError(Throwable ex) {
         for (FlowablePublish.InnerSubscription<T> inner : this.subscribers.getAndSet(TERMINATED)) {
            if (!inner.isCancelled()) {
               inner.downstream.onError(ex);
            }
         }
      }

      boolean add(FlowablePublish.InnerSubscription<T> inner) {
         FlowablePublish.InnerSubscription<T>[] c;
         FlowablePublish.InnerSubscription<T>[] u;
         do {
            c = this.subscribers.get();
            if (c == TERMINATED) {
               return false;
            }

            int len = c.length;
            u = new FlowablePublish.InnerSubscription[len + 1];
            System.arraycopy(c, 0, u, 0, len);
            u[len] = inner;
         } while (!this.subscribers.compareAndSet(c, u));

         return true;
      }

      void remove(FlowablePublish.InnerSubscription<T> inner) {
         while (true) {
            FlowablePublish.InnerSubscription<T>[] c = this.subscribers.get();
            int len = c.length;
            if (len != 0) {
               int j = -1;

               for (int i = 0; i < len; i++) {
                  if (c[i] == inner) {
                     j = i;
                     break;
                  }
               }

               if (j < 0) {
                  return;
               }

               FlowablePublish.InnerSubscription<T>[] u;
               if (len == 1) {
                  u = EMPTY;
               } else {
                  u = new FlowablePublish.InnerSubscription[len - 1];
                  System.arraycopy(c, 0, u, 0, j);
                  System.arraycopy(c, j + 1, u, j, len - j - 1);
               }

               if (!this.subscribers.compareAndSet(c, u)) {
                  continue;
               }
            }

            return;
         }
      }
   }
}
