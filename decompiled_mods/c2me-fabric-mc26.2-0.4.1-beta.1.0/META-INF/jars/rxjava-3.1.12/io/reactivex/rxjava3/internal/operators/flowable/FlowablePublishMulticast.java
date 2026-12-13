package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.exceptions.MissingBackpressureException;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.subscriptions.EmptySubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.internal.util.QueueDrainHelper;
import io.reactivex.rxjava3.operators.QueueSubscription;
import io.reactivex.rxjava3.operators.SimpleQueue;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowablePublishMulticast<T, R> extends AbstractFlowableWithUpstream<T, R> {
   final Function<? super Flowable<T>, ? extends Publisher<? extends R>> selector;
   final int prefetch;
   final boolean delayError;

   public FlowablePublishMulticast(
      Flowable<T> source, Function<? super Flowable<T>, ? extends Publisher<? extends R>> selector, int prefetch, boolean delayError
   ) {
      super(source);
      this.selector = selector;
      this.prefetch = prefetch;
      this.delayError = delayError;
   }

   @Override
   protected void subscribeActual(Subscriber<? super R> s) {
      FlowablePublishMulticast.MulticastProcessor<T> mp = new FlowablePublishMulticast.MulticastProcessor<>(this.prefetch, this.delayError);

      Publisher<? extends R> other;
      try {
         other = Objects.requireNonNull((Publisher<? extends R>)this.selector.apply(mp), "selector returned a null Publisher");
      } catch (Throwable ex) {
         Exceptions.throwIfFatal(ex);
         EmptySubscription.error(ex, s);
         return;
      }

      FlowablePublishMulticast.OutputCanceller<R> out = new FlowablePublishMulticast.OutputCanceller<>(s, mp);
      other.subscribe(out);
      this.source.subscribe(mp);
   }

   static final class MulticastProcessor<T> extends Flowable<T> implements FlowableSubscriber<T> {
      static final FlowablePublishMulticast.MulticastSubscription[] EMPTY = new FlowablePublishMulticast.MulticastSubscription[0];
      static final FlowablePublishMulticast.MulticastSubscription[] TERMINATED = new FlowablePublishMulticast.MulticastSubscription[0];
      final AtomicInteger wip;
      final AtomicReference<FlowablePublishMulticast.MulticastSubscription<T>[]> subscribers;
      final int prefetch;
      final int limit;
      final boolean delayError;
      final AtomicReference<Subscription> upstream;
      volatile SimpleQueue<T> queue;
      int sourceMode;
      volatile boolean done;
      Throwable error;
      int consumed;

      MulticastProcessor(int prefetch, boolean delayError) {
         this.prefetch = prefetch;
         this.limit = prefetch - (prefetch >> 2);
         this.delayError = delayError;
         this.wip = new AtomicInteger();
         this.upstream = new AtomicReference<>();
         this.subscribers = new AtomicReference<>(EMPTY);
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.setOnce(this.upstream, s)) {
            if (s instanceof QueueSubscription) {
               QueueSubscription<T> qs = (QueueSubscription<T>)s;
               int m = qs.requestFusion(3);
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
                  QueueDrainHelper.request(s, this.prefetch);
                  return;
               }
            }

            this.queue = QueueDrainHelper.createQueue(this.prefetch);
            QueueDrainHelper.request(s, this.prefetch);
         }
      }

      void dispose() {
         if (!this.done) {
            SubscriptionHelper.cancel(this.upstream);
            if (this.wip.getAndIncrement() == 0) {
               SimpleQueue<T> q = this.queue;
               if (q != null) {
                  q.clear();
               }
            }
         }
      }

      boolean isDisposed() {
         return this.upstream.get() == SubscriptionHelper.CANCELLED;
      }

      public void onNext(T t) {
         if (!this.done) {
            if (this.sourceMode == 0 && !this.queue.offer(t)) {
               this.upstream.get().cancel();
               this.onError(MissingBackpressureException.createDefault());
            } else {
               this.drain();
            }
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
         if (!this.done) {
            this.done = true;
            this.drain();
         }
      }

      boolean add(FlowablePublishMulticast.MulticastSubscription<T> s) {
         FlowablePublishMulticast.MulticastSubscription<T>[] current;
         FlowablePublishMulticast.MulticastSubscription<T>[] next;
         do {
            current = this.subscribers.get();
            if (current == TERMINATED) {
               return false;
            }

            int n = current.length;
            next = new FlowablePublishMulticast.MulticastSubscription[n + 1];
            System.arraycopy(current, 0, next, 0, n);
            next[n] = s;
         } while (!this.subscribers.compareAndSet(current, next));

         return true;
      }

      void remove(FlowablePublishMulticast.MulticastSubscription<T> s) {
         FlowablePublishMulticast.MulticastSubscription<T>[] current;
         FlowablePublishMulticast.MulticastSubscription<T>[] next;
         do {
            current = this.subscribers.get();
            int n = current.length;
            if (n == 0) {
               return;
            }

            int j = -1;

            for (int i = 0; i < n; i++) {
               if (current[i] == s) {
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
               next = new FlowablePublishMulticast.MulticastSubscription[n - 1];
               System.arraycopy(current, 0, next, 0, j);
               System.arraycopy(current, j + 1, next, j, n - j - 1);
            }
         } while (!this.subscribers.compareAndSet(current, next));
      }

      @Override
      protected void subscribeActual(Subscriber<? super T> s) {
         FlowablePublishMulticast.MulticastSubscription<T> ms = new FlowablePublishMulticast.MulticastSubscription<>(s, this);
         s.onSubscribe(ms);
         if (this.add(ms)) {
            if (ms.isCancelled()) {
               this.remove(ms);
               return;
            }

            this.drain();
         } else {
            Throwable ex = this.error;
            if (ex != null) {
               s.onError(ex);
            } else {
               s.onComplete();
            }
         }
      }

      void drain() {
         if (this.wip.getAndIncrement() == 0) {
            int missed = 1;
            SimpleQueue<T> q = this.queue;
            int upstreamConsumed = this.consumed;
            int localLimit = this.limit;
            boolean canRequest = this.sourceMode != 1;
            AtomicReference<FlowablePublishMulticast.MulticastSubscription<T>[]> subs = this.subscribers;
            FlowablePublishMulticast.MulticastSubscription<T>[] array = subs.get();

            label152:
            while (true) {
               int n = array.length;
               if (q != null && n != 0) {
                  long r = Long.MAX_VALUE;

                  for (FlowablePublishMulticast.MulticastSubscription<T> ms : array) {
                     long u = ms.get() - ms.emitted;
                     if (u != Long.MIN_VALUE) {
                        if (r > u) {
                           r = u;
                        }
                     } else {
                        n--;
                     }
                  }

                  if (n == 0) {
                     r = 0L;
                  }

                  while (r != 0L) {
                     if (this.isDisposed()) {
                        q.clear();
                        return;
                     }

                     boolean d = this.done;
                     if (d && !this.delayError) {
                        Throwable ex = this.error;
                        if (ex != null) {
                           this.errorAll(ex);
                           return;
                        }
                     }

                     T v;
                     try {
                        v = q.poll();
                     } catch (Throwable ex) {
                        Exceptions.throwIfFatal(ex);
                        SubscriptionHelper.cancel(this.upstream);
                        this.errorAll(ex);
                        return;
                     }

                     boolean empty = v == null;
                     if (d && empty) {
                        Throwable ex = this.error;
                        if (ex != null) {
                           this.errorAll(ex);
                        } else {
                           this.completeAll();
                        }

                        return;
                     }

                     if (empty) {
                        break;
                     }

                     boolean subscribersChange = false;

                     for (FlowablePublishMulticast.MulticastSubscription<T> ms : array) {
                        long msr = ms.get();
                        if (msr != Long.MIN_VALUE) {
                           if (msr != Long.MAX_VALUE) {
                              ms.emitted++;
                           }

                           ms.downstream.onNext(v);
                        } else {
                           subscribersChange = true;
                        }
                     }

                     r--;
                     if (canRequest) {
                        if (++upstreamConsumed == localLimit) {
                           upstreamConsumed = 0;
                           this.upstream.get().request(localLimit);
                        }
                     }

                     FlowablePublishMulticast.MulticastSubscription<T>[] freshArray = subs.get();
                     if (subscribersChange || freshArray != array) {
                        array = freshArray;
                        continue label152;
                     }
                  }

                  if (r == 0L) {
                     if (this.isDisposed()) {
                        q.clear();
                        return;
                     }

                     boolean d = this.done;
                     if (d && !this.delayError) {
                        Throwable ex = this.error;
                        if (ex != null) {
                           this.errorAll(ex);
                           return;
                        }
                     }

                     if (d && q.isEmpty()) {
                        Throwable ex = this.error;
                        if (ex != null) {
                           this.errorAll(ex);
                        } else {
                           this.completeAll();
                        }

                        return;
                     }
                  }
               }

               this.consumed = upstreamConsumed;
               missed = this.wip.addAndGet(-missed);
               if (missed == 0) {
                  return;
               }

               if (q == null) {
                  q = this.queue;
               }

               array = subs.get();
            }
         }
      }

      void errorAll(Throwable ex) {
         for (FlowablePublishMulticast.MulticastSubscription<T> ms : this.subscribers.getAndSet(TERMINATED)) {
            if (ms.get() != Long.MIN_VALUE) {
               ms.downstream.onError(ex);
            }
         }
      }

      void completeAll() {
         for (FlowablePublishMulticast.MulticastSubscription<T> ms : this.subscribers.getAndSet(TERMINATED)) {
            if (ms.get() != Long.MIN_VALUE) {
               ms.downstream.onComplete();
            }
         }
      }
   }

   static final class MulticastSubscription<T> extends AtomicLong implements Subscription {
      private static final long serialVersionUID = 8664815189257569791L;
      final Subscriber<? super T> downstream;
      final FlowablePublishMulticast.MulticastProcessor<T> parent;
      long emitted;

      MulticastSubscription(Subscriber<? super T> actual, FlowablePublishMulticast.MulticastProcessor<T> parent) {
         this.downstream = actual;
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

   static final class OutputCanceller<R> implements FlowableSubscriber<R>, Subscription {
      final Subscriber<? super R> downstream;
      final FlowablePublishMulticast.MulticastProcessor<?> processor;
      Subscription upstream;

      OutputCanceller(Subscriber<? super R> actual, FlowablePublishMulticast.MulticastProcessor<?> processor) {
         this.downstream = actual;
         this.processor = processor;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
         }
      }

      public void onNext(R t) {
         this.downstream.onNext(t);
      }

      public void onError(Throwable t) {
         this.downstream.onError(t);
         this.processor.dispose();
      }

      public void onComplete() {
         this.downstream.onComplete();
         this.processor.dispose();
      }

      public void request(long n) {
         this.upstream.request(n);
      }

      public void cancel() {
         this.upstream.cancel();
         this.processor.dispose();
      }
   }
}
