package io.reactivex.rxjava3.internal.operators.parallel;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.BiFunction;
import io.reactivex.rxjava3.internal.subscriptions.DeferredScalarSubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.parallel.ParallelFlowable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class ParallelReduceFull<T> extends Flowable<T> {
   final ParallelFlowable<? extends T> source;
   final BiFunction<T, T, T> reducer;

   public ParallelReduceFull(ParallelFlowable<? extends T> source, BiFunction<T, T, T> reducer) {
      this.source = source;
      this.reducer = reducer;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      ParallelReduceFull.ParallelReduceFullMainSubscriber<T> parent = new ParallelReduceFull.ParallelReduceFullMainSubscriber<>(
         s, this.source.parallelism(), this.reducer
      );
      s.onSubscribe(parent);
      this.source.subscribe(parent.subscribers);
   }

   static final class ParallelReduceFullInnerSubscriber<T> extends AtomicReference<Subscription> implements FlowableSubscriber<T> {
      private static final long serialVersionUID = -7954444275102466525L;
      final ParallelReduceFull.ParallelReduceFullMainSubscriber<T> parent;
      final BiFunction<T, T, T> reducer;
      T value;
      boolean done;

      ParallelReduceFullInnerSubscriber(ParallelReduceFull.ParallelReduceFullMainSubscriber<T> parent, BiFunction<T, T, T> reducer) {
         this.parent = parent;
         this.reducer = reducer;
      }

      @Override
      public void onSubscribe(Subscription s) {
         SubscriptionHelper.setOnce(this, s, Long.MAX_VALUE);
      }

      public void onNext(T t) {
         if (!this.done) {
            T v = this.value;
            if (v == null) {
               this.value = t;
            } else {
               try {
                  v = Objects.requireNonNull(this.reducer.apply(v, t), "The reducer returned a null value");
               } catch (Throwable ex) {
                  Exceptions.throwIfFatal(ex);
                  this.get().cancel();
                  this.onError(ex);
                  return;
               }

               this.value = v;
            }
         }
      }

      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.done = true;
            this.parent.innerError(t);
         }
      }

      public void onComplete() {
         if (!this.done) {
            this.done = true;
            this.parent.innerComplete(this.value);
         }
      }

      void cancel() {
         SubscriptionHelper.cancel(this);
      }
   }

   static final class ParallelReduceFullMainSubscriber<T> extends DeferredScalarSubscription<T> {
      private static final long serialVersionUID = -5370107872170712765L;
      final ParallelReduceFull.ParallelReduceFullInnerSubscriber<T>[] subscribers;
      final BiFunction<T, T, T> reducer;
      final AtomicReference<ParallelReduceFull.SlotPair<T>> current = new AtomicReference<>();
      final AtomicInteger remaining = new AtomicInteger();
      final AtomicThrowable error = new AtomicThrowable();

      ParallelReduceFullMainSubscriber(Subscriber<? super T> subscriber, int n, BiFunction<T, T, T> reducer) {
         super(subscriber);
         ParallelReduceFull.ParallelReduceFullInnerSubscriber<T>[] a = new ParallelReduceFull.ParallelReduceFullInnerSubscriber[n];

         for (int i = 0; i < n; i++) {
            a[i] = new ParallelReduceFull.ParallelReduceFullInnerSubscriber<>(this, reducer);
         }

         this.subscribers = a;
         this.reducer = reducer;
         this.remaining.lazySet(n);
      }

      ParallelReduceFull.SlotPair<T> addValue(T value) {
         while (true) {
            ParallelReduceFull.SlotPair<T> curr = this.current.get();
            if (curr == null) {
               curr = new ParallelReduceFull.SlotPair<>();
               if (!this.current.compareAndSet(null, curr)) {
                  continue;
               }
            }

            int c = curr.tryAcquireSlot();
            if (c >= 0) {
               if (c == 0) {
                  curr.first = value;
               } else {
                  curr.second = value;
               }

               if (curr.releaseSlot()) {
                  this.current.compareAndSet(curr, null);
                  return curr;
               }

               return null;
            }

            this.current.compareAndSet(curr, null);
         }
      }

      @Override
      public void cancel() {
         for (ParallelReduceFull.ParallelReduceFullInnerSubscriber<T> inner : this.subscribers) {
            inner.cancel();
         }
      }

      void innerError(Throwable ex) {
         if (this.error.compareAndSet(null, ex)) {
            this.cancel();
            this.downstream.onError(ex);
         } else if (ex != this.error.get()) {
            RxJavaPlugins.onError(ex);
         }
      }

      void innerComplete(T value) {
         if (value != null) {
            while (true) {
               ParallelReduceFull.SlotPair<T> sp = this.addValue(value);
               if (sp == null) {
                  break;
               }

               try {
                  value = Objects.requireNonNull(this.reducer.apply(sp.first, sp.second), "The reducer returned a null value");
               } catch (Throwable ex) {
                  Exceptions.throwIfFatal(ex);
                  this.innerError(ex);
                  return;
               }
            }
         }

         if (this.remaining.decrementAndGet() == 0) {
            ParallelReduceFull.SlotPair<T> sp = this.current.get();
            this.current.lazySet(null);
            if (sp != null) {
               this.complete(sp.first);
            } else {
               this.downstream.onComplete();
            }
         }
      }
   }

   static final class SlotPair<T> extends AtomicInteger {
      private static final long serialVersionUID = 473971317683868662L;
      T first;
      T second;
      final AtomicInteger releaseIndex = new AtomicInteger();

      int tryAcquireSlot() {
         int acquired;
         do {
            acquired = this.get();
            if (acquired >= 2) {
               return -1;
            }
         } while (!this.compareAndSet(acquired, acquired + 1));

         return acquired;
      }

      boolean releaseSlot() {
         return this.releaseIndex.incrementAndGet() == 2;
      }
   }
}
