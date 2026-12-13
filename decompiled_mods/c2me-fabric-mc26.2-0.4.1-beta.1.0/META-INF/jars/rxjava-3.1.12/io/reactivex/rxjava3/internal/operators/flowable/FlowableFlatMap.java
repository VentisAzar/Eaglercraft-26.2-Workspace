package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.exceptions.QueueOverflowException;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.operators.QueueSubscription;
import io.reactivex.rxjava3.operators.SimplePlainQueue;
import io.reactivex.rxjava3.operators.SimpleQueue;
import io.reactivex.rxjava3.operators.SpscArrayQueue;
import io.reactivex.rxjava3.operators.SpscLinkedArrayQueue;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableFlatMap<T, U> extends AbstractFlowableWithUpstream<T, U> {
   final Function<? super T, ? extends Publisher<? extends U>> mapper;
   final boolean delayErrors;
   final int maxConcurrency;
   final int bufferSize;

   public FlowableFlatMap(
      Flowable<T> source, Function<? super T, ? extends Publisher<? extends U>> mapper, boolean delayErrors, int maxConcurrency, int bufferSize
   ) {
      super(source);
      this.mapper = mapper;
      this.delayErrors = delayErrors;
      this.maxConcurrency = maxConcurrency;
      this.bufferSize = bufferSize;
   }

   @Override
   protected void subscribeActual(Subscriber<? super U> s) {
      if (!FlowableScalarXMap.tryScalarXMapSubscribe(this.source, s, this.mapper)) {
         this.source.subscribe(subscribe(s, this.mapper, this.delayErrors, this.maxConcurrency, this.bufferSize));
      }
   }

   public static <T, U> FlowableSubscriber<T> subscribe(
      Subscriber<? super U> s, Function<? super T, ? extends Publisher<? extends U>> mapper, boolean delayErrors, int maxConcurrency, int bufferSize
   ) {
      return new FlowableFlatMap.MergeSubscriber<>(s, mapper, delayErrors, maxConcurrency, bufferSize);
   }

   static final class InnerSubscriber<T, U> extends AtomicReference<Subscription> implements FlowableSubscriber<U>, Disposable {
      private static final long serialVersionUID = -4606175640614850599L;
      final long id;
      final FlowableFlatMap.MergeSubscriber<T, U> parent;
      final int limit;
      final int bufferSize;
      volatile boolean done;
      volatile SimpleQueue<U> queue;
      long produced;
      int fusionMode;

      InnerSubscriber(FlowableFlatMap.MergeSubscriber<T, U> parent, int bufferSize, long id) {
         this.id = id;
         this.parent = parent;
         this.bufferSize = bufferSize;
         this.limit = bufferSize >> 2;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.setOnce(this, s)) {
            if (s instanceof QueueSubscription) {
               QueueSubscription<U> qs = (QueueSubscription<U>)s;
               int m = qs.requestFusion(7);
               if (m == 1) {
                  this.fusionMode = m;
                  this.queue = qs;
                  this.done = true;
                  this.parent.drain();
                  return;
               }

               if (m == 2) {
                  this.fusionMode = m;
                  this.queue = qs;
               }
            }

            s.request(this.bufferSize);
         }
      }

      public void onNext(U t) {
         if (this.fusionMode != 2) {
            this.parent.tryEmit(t, this);
         } else {
            this.parent.drain();
         }
      }

      public void onError(Throwable t) {
         this.lazySet(SubscriptionHelper.CANCELLED);
         this.parent.innerError(this, t);
      }

      public void onComplete() {
         this.done = true;
         this.parent.drain();
      }

      void requestMore(long n) {
         if (this.fusionMode != 1) {
            long p = this.produced + n;
            if (p >= this.limit) {
               this.produced = 0L;
               this.get().request(p);
            } else {
               this.produced = p;
            }
         }
      }

      @Override
      public void dispose() {
         SubscriptionHelper.cancel(this);
      }

      @Override
      public boolean isDisposed() {
         return this.get() == SubscriptionHelper.CANCELLED;
      }
   }

   static final class MergeSubscriber<T, U> extends AtomicInteger implements FlowableSubscriber<T>, Subscription {
      private static final long serialVersionUID = -2117620485640801370L;
      final Subscriber<? super U> downstream;
      final Function<? super T, ? extends Publisher<? extends U>> mapper;
      final boolean delayErrors;
      final int maxConcurrency;
      final int bufferSize;
      volatile SimplePlainQueue<U> queue;
      volatile boolean done;
      final AtomicThrowable errors = new AtomicThrowable();
      volatile boolean cancelled;
      final AtomicReference<FlowableFlatMap.InnerSubscriber<?, ?>[]> subscribers = new AtomicReference<>();
      static final FlowableFlatMap.InnerSubscriber<?, ?>[] EMPTY = new FlowableFlatMap.InnerSubscriber[0];
      static final FlowableFlatMap.InnerSubscriber<?, ?>[] CANCELLED = new FlowableFlatMap.InnerSubscriber[0];
      final AtomicLong requested = new AtomicLong();
      Subscription upstream;
      long uniqueId;
      long lastId;
      int lastIndex;
      int scalarEmitted;
      final int scalarLimit;

      MergeSubscriber(
         Subscriber<? super U> actual, Function<? super T, ? extends Publisher<? extends U>> mapper, boolean delayErrors, int maxConcurrency, int bufferSize
      ) {
         this.downstream = actual;
         this.mapper = mapper;
         this.delayErrors = delayErrors;
         this.maxConcurrency = maxConcurrency;
         this.bufferSize = bufferSize;
         this.scalarLimit = Math.max(1, maxConcurrency >> 1);
         this.subscribers.lazySet(EMPTY);
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
            if (!this.cancelled) {
               if (this.maxConcurrency == Integer.MAX_VALUE) {
                  s.request(Long.MAX_VALUE);
               } else {
                  s.request(this.maxConcurrency);
               }
            }
         }
      }

      public void onNext(T t) {
         if (!this.done) {
            Publisher<? extends U> p;
            try {
               p = Objects.requireNonNull((Publisher<? extends U>)this.mapper.apply(t), "The mapper returned a null Publisher");
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.upstream.cancel();
               this.onError(e);
               return;
            }

            if (p instanceof Supplier) {
               U u;
               try {
                  u = (U)((Supplier)p).get();
               } catch (Throwable ex) {
                  Exceptions.throwIfFatal(ex);
                  this.errors.tryAddThrowableOrReport(ex);
                  this.drain();
                  return;
               }

               if (u != null) {
                  this.tryEmitScalar(u);
               } else if (this.maxConcurrency != Integer.MAX_VALUE && !this.cancelled && ++this.scalarEmitted == this.scalarLimit) {
                  this.scalarEmitted = 0;
                  this.upstream.request(this.scalarLimit);
               }
            } else {
               FlowableFlatMap.InnerSubscriber<T, U> inner = new FlowableFlatMap.InnerSubscriber<>(this, this.bufferSize, this.uniqueId++);
               if (this.addInner(inner)) {
                  p.subscribe(inner);
               }
            }
         }
      }

      boolean addInner(FlowableFlatMap.InnerSubscriber<T, U> inner) {
         FlowableFlatMap.InnerSubscriber<?, ?>[] a;
         FlowableFlatMap.InnerSubscriber<?, ?>[] b;
         do {
            a = this.subscribers.get();
            if (a == CANCELLED) {
               inner.dispose();
               return false;
            }

            int n = a.length;
            b = new FlowableFlatMap.InnerSubscriber[n + 1];
            System.arraycopy(a, 0, b, 0, n);
            b[n] = inner;
         } while (!this.subscribers.compareAndSet(a, b));

         return true;
      }

      void removeInner(FlowableFlatMap.InnerSubscriber<T, U> inner) {
         FlowableFlatMap.InnerSubscriber<?, ?>[] a;
         FlowableFlatMap.InnerSubscriber<?, ?>[] b;
         do {
            a = this.subscribers.get();
            int n = a.length;
            if (n == 0) {
               return;
            }

            int j = -1;

            for (int i = 0; i < n; i++) {
               if (a[i] == inner) {
                  j = i;
                  break;
               }
            }

            if (j < 0) {
               return;
            }

            if (n == 1) {
               b = EMPTY;
            } else {
               b = new FlowableFlatMap.InnerSubscriber[n - 1];
               System.arraycopy(a, 0, b, 0, j);
               System.arraycopy(a, j + 1, b, j, n - j - 1);
            }
         } while (!this.subscribers.compareAndSet(a, b));
      }

      SimpleQueue<U> getMainQueue() {
         SimplePlainQueue<U> q = this.queue;
         if (q == null) {
            if (this.maxConcurrency == Integer.MAX_VALUE) {
               q = new SpscLinkedArrayQueue(this.bufferSize);
            } else {
               q = new SpscArrayQueue<>(this.maxConcurrency);
            }

            this.queue = q;
         }

         return q;
      }

      void tryEmitScalar(U value) {
         if (this.get() == 0 && this.compareAndSet(0, 1)) {
            long r = this.requested.get();
            SimpleQueue<U> q = this.queue;
            if (r != 0L && (q == null || q.isEmpty())) {
               this.downstream.onNext(value);
               if (r != Long.MAX_VALUE) {
                  this.requested.decrementAndGet();
               }

               if (this.maxConcurrency != Integer.MAX_VALUE && !this.cancelled && ++this.scalarEmitted == this.scalarLimit) {
                  this.scalarEmitted = 0;
                  this.upstream.request(this.scalarLimit);
               }
            } else {
               if (q == null) {
                  q = this.getMainQueue();
               }

               if (!q.offer(value)) {
                  this.onError(new QueueOverflowException());
               }
            }

            if (this.decrementAndGet() == 0) {
               return;
            }
         } else {
            SimpleQueue<U> q = this.getMainQueue();
            if (!q.offer(value)) {
               this.onError(new QueueOverflowException());
               return;
            }

            if (this.getAndIncrement() != 0) {
               return;
            }
         }

         this.drainLoop();
      }

      void tryEmit(U value, FlowableFlatMap.InnerSubscriber<T, U> inner) {
         if (this.get() == 0 && this.compareAndSet(0, 1)) {
            long r = this.requested.get();
            SimpleQueue<U> q = inner.queue;
            if (r != 0L && (q == null || q.isEmpty())) {
               this.downstream.onNext(value);
               if (r != Long.MAX_VALUE) {
                  this.requested.decrementAndGet();
               }

               inner.requestMore(1L);
            } else {
               if (q == null) {
                  q = new SpscArrayQueue<>(this.bufferSize);
                  inner.queue = q;
               }

               if (!q.offer(value)) {
                  this.onError(new QueueOverflowException());
               }
            }

            if (this.decrementAndGet() == 0) {
               return;
            }
         } else {
            SimpleQueue<U> q = inner.queue;
            if (q == null) {
               q = new SpscArrayQueue<>(this.bufferSize);
               inner.queue = q;
            }

            if (!q.offer(value)) {
               this.onError(new QueueOverflowException());
               return;
            }

            if (this.getAndIncrement() != 0) {
               return;
            }
         }

         this.drainLoop();
      }

      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            if (this.errors.tryAddThrowableOrReport(t)) {
               this.done = true;
               if (!this.delayErrors) {
                  for (FlowableFlatMap.InnerSubscriber<?, ?> a : this.subscribers.getAndSet(CANCELLED)) {
                     a.dispose();
                  }
               }

               this.drain();
            }
         }
      }

      public void onComplete() {
         if (!this.done) {
            this.done = true;
            this.drain();
         }
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            BackpressureHelper.add(this.requested, n);
            this.drain();
         }
      }

      public void cancel() {
         if (!this.cancelled) {
            this.cancelled = true;
            this.upstream.cancel();
            this.disposeAll();
            if (this.getAndIncrement() == 0) {
               SimpleQueue<U> q = this.queue;
               if (q != null) {
                  q.clear();
               }
            }
         }
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            this.drainLoop();
         }
      }

      void drainLoop() {
         Subscriber<? super U> child = this.downstream;
         int missed = 1;

         while (!this.checkTerminate()) {
            SimplePlainQueue<U> svq = this.queue;
            long r = this.requested.get();
            boolean unbounded = r == Long.MAX_VALUE;
            long replenishMain = 0L;
            if (svq != null) {
               long scalarEmission = 0L;
               U o = null;

               while (r != 0L) {
                  o = svq.poll();
                  if (this.checkTerminate()) {
                     return;
                  }

                  if (o == null) {
                     break;
                  }

                  child.onNext(o);
                  replenishMain++;
                  scalarEmission++;
                  r--;
               }

               if (scalarEmission != 0L) {
                  if (unbounded) {
                     r = Long.MAX_VALUE;
                  } else {
                     r = this.requested.addAndGet(-scalarEmission);
                  }
               }
            }

            boolean d = this.done;
            svq = this.queue;
            FlowableFlatMap.InnerSubscriber<?, ?>[] inner = this.subscribers.get();
            int n = inner.length;
            if (d && (svq == null || svq.isEmpty()) && n == 0) {
               this.errors.tryTerminateConsumer(this.downstream);
               return;
            }

            boolean innerCompleted = false;
            if (n != 0) {
               long startId = this.lastId;
               int index = this.lastIndex;
               if (n <= index || inner[index].id != startId) {
                  if (n <= index) {
                     index = 0;
                  }

                  int j = index;

                  for (int i = 0; i < n && inner[j].id != startId; i++) {
                     if (++j == n) {
                        j = 0;
                     }
                  }

                  index = j;
                  this.lastIndex = j;
                  this.lastId = inner[j].id;
               }

               int j = index;
               int i = 0;

               while (true) {
                  label158: {
                     if (i < n) {
                        if (this.checkTerminate()) {
                           return;
                        }

                        FlowableFlatMap.InnerSubscriber<T, U> is = (FlowableFlatMap.InnerSubscriber<T, U>)inner[j];
                        U o = null;

                        do {
                           SimpleQueue<U> q = is.queue;
                           if (q == null) {
                              break;
                           }

                           long produced;
                           for (produced = 0L; r != 0L; produced++) {
                              if (this.checkTerminate()) {
                                 return;
                              }

                              try {
                                 o = q.poll();
                              } catch (Throwable ex) {
                                 Exceptions.throwIfFatal(ex);
                                 is.dispose();
                                 this.errors.tryAddThrowableOrReport(ex);
                                 if (!this.delayErrors) {
                                    this.upstream.cancel();
                                 }

                                 if (this.checkTerminate()) {
                                    return;
                                 }

                                 this.removeInner(is);
                                 innerCompleted = true;
                                 i++;
                                 break label158;
                              }

                              if (o == null) {
                                 break;
                              }

                              child.onNext(o);
                              r--;
                           }

                           if (produced != 0L) {
                              if (!unbounded) {
                                 r = this.requested.addAndGet(-produced);
                              } else {
                                 r = Long.MAX_VALUE;
                              }

                              is.requestMore(produced);
                           }
                        } while (r != 0L && o != null);

                        boolean innerDone = is.done;
                        SimpleQueue<U> innerQueue = is.queue;
                        if (innerDone && (innerQueue == null || innerQueue.isEmpty())) {
                           this.removeInner(is);
                           if (this.checkTerminate()) {
                              return;
                           }

                           replenishMain++;
                           innerCompleted = true;
                        }

                        if (r != 0L) {
                           if (++j == n) {
                              j = 0;
                           }
                           break label158;
                        }
                     }

                     this.lastIndex = j;
                     this.lastId = inner[j].id;
                     break;
                  }

                  i++;
               }
            }

            if (replenishMain != 0L && !this.cancelled) {
               this.upstream.request(replenishMain);
            }

            if (!innerCompleted) {
               missed = this.addAndGet(-missed);
               if (missed == 0) {
                  return;
               }
            }
         }
      }

      boolean checkTerminate() {
         if (this.cancelled) {
            this.clearScalarQueue();
            return true;
         } else if (!this.delayErrors && this.errors.get() != null) {
            this.clearScalarQueue();
            this.errors.tryTerminateConsumer(this.downstream);
            return true;
         } else {
            return false;
         }
      }

      void clearScalarQueue() {
         SimpleQueue<U> q = this.queue;
         if (q != null) {
            q.clear();
         }
      }

      void disposeAll() {
         FlowableFlatMap.InnerSubscriber<?, ?>[] a = this.subscribers.getAndSet(CANCELLED);
         if (a != CANCELLED) {
            for (FlowableFlatMap.InnerSubscriber<?, ?> inner : a) {
               inner.dispose();
            }

            this.errors.tryTerminateAndReport();
         }
      }

      void innerError(FlowableFlatMap.InnerSubscriber<T, U> inner, Throwable t) {
         if (this.errors.tryAddThrowableOrReport(t)) {
            inner.done = true;
            if (!this.delayErrors) {
               this.upstream.cancel();

               for (FlowableFlatMap.InnerSubscriber<?, ?> a : this.subscribers.getAndSet(CANCELLED)) {
                  a.dispose();
               }
            }

            this.drain();
         }
      }
   }
}
