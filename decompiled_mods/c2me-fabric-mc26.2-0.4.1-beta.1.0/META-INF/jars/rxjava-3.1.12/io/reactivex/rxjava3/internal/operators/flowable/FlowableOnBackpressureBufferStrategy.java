package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.BackpressureOverflowStrategy;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.exceptions.MissingBackpressureException;
import io.reactivex.rxjava3.functions.Action;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableOnBackpressureBufferStrategy<T> extends AbstractFlowableWithUpstream<T, T> {
   final long bufferSize;
   final Action onOverflow;
   final BackpressureOverflowStrategy strategy;
   final Consumer<? super T> onDropped;

   public FlowableOnBackpressureBufferStrategy(
      Flowable<T> source, long bufferSize, Action onOverflow, BackpressureOverflowStrategy strategy, Consumer<? super T> onDropped
   ) {
      super(source);
      this.bufferSize = bufferSize;
      this.onOverflow = onOverflow;
      this.strategy = strategy;
      this.onDropped = onDropped;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      this.source
         .subscribe(
            new FlowableOnBackpressureBufferStrategy.OnBackpressureBufferStrategySubscriber<>(
               s, this.onOverflow, this.strategy, this.bufferSize, this.onDropped
            )
         );
   }

   static final class OnBackpressureBufferStrategySubscriber<T> extends AtomicInteger implements FlowableSubscriber<T>, Subscription {
      private static final long serialVersionUID = 3240706908776709697L;
      final Subscriber<? super T> downstream;
      final Action onOverflow;
      final Consumer<? super T> onDropped;
      final BackpressureOverflowStrategy strategy;
      final long bufferSize;
      final AtomicLong requested;
      final Deque<T> deque;
      Subscription upstream;
      volatile boolean cancelled;
      volatile boolean done;
      Throwable error;

      OnBackpressureBufferStrategySubscriber(
         Subscriber<? super T> actual, Action onOverflow, BackpressureOverflowStrategy strategy, long bufferSize, Consumer<? super T> onDropped
      ) {
         this.downstream = actual;
         this.onOverflow = onOverflow;
         this.strategy = strategy;
         this.bufferSize = bufferSize;
         this.requested = new AtomicLong();
         this.deque = new ArrayDeque<>();
         this.onDropped = onDropped;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
            s.request(Long.MAX_VALUE);
         }
      }

      public void onNext(T t) {
         if (!this.done) {
            boolean callOnOverflow = false;
            boolean callError = false;
            boolean callDrain = false;
            Deque<T> dq = this.deque;
            T toDrop = null;
            synchronized (dq) {
               if (dq.size() == this.bufferSize) {
                  switch (this.strategy) {
                     case DROP_LATEST:
                        toDrop = dq.pollLast();
                        dq.offer(t);
                        callOnOverflow = true;
                        break;
                     case DROP_OLDEST:
                        toDrop = dq.poll();
                        dq.offer(t);
                        callOnOverflow = true;
                        break;
                     default:
                        toDrop = t;
                        callError = true;
                  }
               } else {
                  dq.offer(t);
                  callDrain = true;
               }
            }

            if (callOnOverflow && this.onOverflow != null) {
               try {
                  this.onOverflow.run();
               } catch (Throwable ex) {
                  Exceptions.throwIfFatal(ex);
                  this.upstream.cancel();
                  this.onError(ex);
               }
            }

            if (this.onDropped != null && toDrop != null) {
               try {
                  this.onDropped.accept(toDrop);
               } catch (Throwable ex) {
                  Exceptions.throwIfFatal(ex);
                  this.upstream.cancel();
                  this.onError(ex);
               }
            }

            if (callError) {
               this.upstream.cancel();
               this.onError(MissingBackpressureException.createDefault());
            }

            if (callDrain) {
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
         this.done = true;
         this.drain();
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            BackpressureHelper.add(this.requested, n);
            this.drain();
         }
      }

      public void cancel() {
         this.cancelled = true;
         this.upstream.cancel();
         if (this.getAndIncrement() == 0) {
            this.clear(this.deque);
         }
      }

      void clear(Deque<T> dq) {
         synchronized (dq) {
            dq.clear();
         }
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            int missed = 1;
            Deque<T> dq = this.deque;
            Subscriber<? super T> a = this.downstream;

            while (true) {
               long r = this.requested.get();
               long e = 0L;

               while (true) {
                  if (e != r) {
                     if (this.cancelled) {
                        this.clear(dq);
                        return;
                     }

                     boolean d = this.done;
                     T v;
                     synchronized (dq) {
                        v = dq.poll();
                     }

                     boolean empty = v == null;
                     if (d) {
                        Throwable ex = this.error;
                        if (ex != null) {
                           this.clear(dq);
                           a.onError(ex);
                           return;
                        }

                        if (empty) {
                           a.onComplete();
                           return;
                        }
                     }

                     if (!empty) {
                        a.onNext(v);
                        e++;
                        continue;
                     }
                  }

                  if (e == r) {
                     if (this.cancelled) {
                        this.clear(dq);
                        return;
                     }

                     boolean d = this.done;
                     boolean empty;
                     synchronized (dq) {
                        empty = dq.isEmpty();
                     }

                     if (d) {
                        Throwable ex = this.error;
                        if (ex != null) {
                           this.clear(dq);
                           a.onError(ex);
                           return;
                        }

                        if (empty) {
                           a.onComplete();
                           return;
                        }
                     }
                  }

                  if (e != 0L) {
                     BackpressureHelper.produced(this.requested, e);
                  }

                  missed = this.addAndGet(-missed);
                  if (missed == 0) {
                     return;
                  }
                  break;
               }
            }
         }
      }
   }
}
