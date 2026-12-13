package io.reactivex.rxjava3.internal.operators.parallel;

import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.exceptions.QueueOverflowException;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.operators.QueueSubscription;
import io.reactivex.rxjava3.operators.SimpleQueue;
import io.reactivex.rxjava3.operators.SpscArrayQueue;
import io.reactivex.rxjava3.parallel.ParallelFlowable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLongArray;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class ParallelFromPublisher<T> extends ParallelFlowable<T> {
   final Publisher<? extends T> source;
   final int parallelism;
   final int prefetch;

   public ParallelFromPublisher(Publisher<? extends T> source, int parallelism, int prefetch) {
      this.source = source;
      this.parallelism = parallelism;
      this.prefetch = prefetch;
   }

   @Override
   public int parallelism() {
      return this.parallelism;
   }

   @Override
   public void subscribe(Subscriber<? super T>[] subscribers) {
      subscribers = RxJavaPlugins.onSubscribe(this, subscribers);
      if (this.validate(subscribers)) {
         this.source.subscribe(new ParallelFromPublisher.ParallelDispatcher(subscribers, this.prefetch));
      }
   }

   static final class ParallelDispatcher<T> extends AtomicInteger implements FlowableSubscriber<T> {
      private static final long serialVersionUID = -4470634016609963609L;
      final Subscriber<? super T>[] subscribers;
      final AtomicLongArray requests;
      final long[] emissions;
      final int prefetch;
      final int limit;
      Subscription upstream;
      SimpleQueue<T> queue;
      Throwable error;
      volatile boolean done;
      int index;
      volatile boolean cancelled;
      final AtomicInteger subscriberCount = new AtomicInteger();
      int produced;
      int sourceMode;

      ParallelDispatcher(Subscriber<? super T>[] subscribers, int prefetch) {
         this.subscribers = subscribers;
         this.prefetch = prefetch;
         this.limit = prefetch - (prefetch >> 2);
         int m = subscribers.length;
         this.requests = new AtomicLongArray(m + m + 1);
         this.requests.lazySet(m + m, m);
         this.emissions = new long[m];
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            if (s instanceof QueueSubscription) {
               QueueSubscription<T> qs = (QueueSubscription<T>)s;
               int m = qs.requestFusion(7);
               if (m == 1) {
                  this.sourceMode = m;
                  this.queue = qs;
                  this.done = true;
                  this.setupSubscribers();
                  this.drain();
                  return;
               }

               if (m == 2) {
                  this.sourceMode = m;
                  this.queue = qs;
                  this.setupSubscribers();
                  s.request(this.prefetch);
                  return;
               }
            }

            this.queue = new SpscArrayQueue<>(this.prefetch);
            this.setupSubscribers();
            s.request(this.prefetch);
         }
      }

      void setupSubscribers() {
         Subscriber<? super T>[] subs = this.subscribers;
         int m = subs.length;

         for (int i = 0; i < m; i++) {
            this.subscriberCount.lazySet(i + 1);
            subs[i].onSubscribe(new ParallelFromPublisher.ParallelDispatcher.RailSubscription(i, m));
         }
      }

      public void onNext(T t) {
         if (this.sourceMode == 0 && !this.queue.offer(t)) {
            this.upstream.cancel();
            this.onError(new QueueOverflowException());
         } else {
            this.drain();
         }
      }

      public void onError(Throwable t) {
         this.error = t;
         this.done = true;
         this.drain();
      }

      public void onComplete() {
         this.done = true;
         this.drain();
      }

      void cancel(int m) {
         if (this.requests.decrementAndGet(m) == 0L) {
            this.cancelled = true;
            this.upstream.cancel();
            if (this.getAndIncrement() == 0) {
               this.queue.clear();
            }
         }
      }

      void drainAsync() {
         int missed = 1;
         SimpleQueue<T> q = this.queue;
         Subscriber<? super T>[] a = this.subscribers;
         AtomicLongArray r = this.requests;
         long[] e = this.emissions;
         int n = e.length;
         int idx = this.index;
         int consumed = this.produced;

         while (true) {
            int notReady = 0;

            do {
               if (this.cancelled) {
                  q.clear();
                  return;
               }

               boolean d = this.done;
               if (d) {
                  Throwable ex = this.error;
                  if (ex != null) {
                     q.clear();

                     for (Subscriber<? super T> s : a) {
                        s.onError(ex);
                     }

                     return;
                  }
               }

               boolean empty = q.isEmpty();
               if (d && empty) {
                  for (Subscriber<? super T> s : a) {
                     s.onComplete();
                  }

                  return;
               }

               if (empty) {
                  break;
               }

               long requestAtIndex = r.get(idx);
               long emissionAtIndex = e[idx];
               if (requestAtIndex != emissionAtIndex && r.get(n + idx) == 0L) {
                  T v;
                  try {
                     v = q.poll();
                  } catch (Throwable var22) {
                     Throwable ex = var22;
                     Exceptions.throwIfFatal(var22);
                     this.upstream.cancel();

                     for (Subscriber<? super T> s : a) {
                        s.onError(ex);
                     }

                     return;
                  }

                  if (v == null) {
                     break;
                  }

                  a[idx].onNext(v);
                  e[idx] = emissionAtIndex + 1L;
                  int c = ++consumed;
                  if (c == this.limit) {
                     consumed = 0;
                     this.upstream.request(c);
                  }

                  notReady = 0;
               } else {
                  notReady++;
               }

               if (++idx == n) {
                  idx = 0;
               }
            } while (notReady != n);

            int w = this.get();
            if (w == missed) {
               this.index = idx;
               this.produced = consumed;
               missed = this.addAndGet(-missed);
               if (missed == 0) {
                  return;
               }
            } else {
               missed = w;
            }
         }
      }

      void drainSync() {
         int missed = 1;
         SimpleQueue<T> q = this.queue;
         Subscriber<? super T>[] a = this.subscribers;
         AtomicLongArray r = this.requests;
         long[] e = this.emissions;
         int n = e.length;
         int idx = this.index;

         label82:
         while (true) {
            int notReady = 0;

            while (!this.cancelled) {
               boolean empty = q.isEmpty();
               if (empty) {
                  for (Subscriber<? super T> s : a) {
                     s.onComplete();
                  }

                  return;
               }

               long requestAtIndex = r.get(idx);
               long emissionAtIndex = e[idx];
               if (requestAtIndex != emissionAtIndex && r.get(n + idx) == 0L) {
                  T v;
                  try {
                     v = q.poll();
                  } catch (Throwable var20) {
                     Throwable ex = var20;
                     Exceptions.throwIfFatal(var20);
                     this.upstream.cancel();

                     for (Subscriber<? super T> s : a) {
                        s.onError(ex);
                     }

                     return;
                  }

                  if (v == null) {
                     for (Subscriber<? super T> s : a) {
                        s.onComplete();
                     }

                     return;
                  }

                  a[idx].onNext(v);
                  e[idx] = emissionAtIndex + 1L;
                  notReady = 0;
               } else {
                  notReady++;
               }

               if (++idx == n) {
                  idx = 0;
               }

               if (notReady == n) {
                  empty = (boolean)this.get();
                  if (empty == missed) {
                     this.index = idx;
                     missed = this.addAndGet(-missed);
                     if (missed == 0) {
                        return;
                     }
                  } else {
                     missed = empty;
                  }
                  continue label82;
               }
            }

            q.clear();
            return;
         }
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            if (this.sourceMode == 1) {
               this.drainSync();
            } else {
               this.drainAsync();
            }
         }
      }

      final class RailSubscription implements Subscription {
         final int j;
         final int m;

         RailSubscription(int j, int m) {
            this.j = j;
            this.m = m;
         }

         public void request(long n) {
            if (SubscriptionHelper.validate(n)) {
               AtomicLongArray ra = ParallelDispatcher.this.requests;

               long r;
               long u;
               do {
                  r = ra.get(this.j);
                  if (r == Long.MAX_VALUE) {
                     return;
                  }

                  u = BackpressureHelper.addCap(r, n);
               } while (!ra.compareAndSet(this.j, r, u));

               if (ParallelDispatcher.this.subscriberCount.get() == this.m) {
                  ParallelDispatcher.this.drain();
               }
            }
         }

         public void cancel() {
            if (ParallelDispatcher.this.requests.compareAndSet(this.m + this.j, 0L, 1L)) {
               ParallelDispatcher.this.cancel(this.m + this.m);
            }
         }
      }
   }
}
