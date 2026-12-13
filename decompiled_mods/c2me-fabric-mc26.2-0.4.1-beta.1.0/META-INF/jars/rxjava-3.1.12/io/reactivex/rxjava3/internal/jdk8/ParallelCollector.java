package io.reactivex.rxjava3.internal.jdk8;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.internal.subscriptions.DeferredScalarSubscription;
import io.reactivex.rxjava3.internal.subscriptions.EmptySubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.parallel.ParallelFlowable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.stream.Collector;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class ParallelCollector<T, A, R> extends Flowable<R> {
   final ParallelFlowable<? extends T> source;
   final Collector<T, A, R> collector;

   public ParallelCollector(ParallelFlowable<? extends T> source, Collector<T, A, R> collector) {
      this.source = source;
      this.collector = collector;
   }

   @Override
   protected void subscribeActual(Subscriber<? super R> s) {
      ParallelCollector.ParallelCollectorSubscriber<T, A, R> parent;
      try {
         parent = new ParallelCollector.ParallelCollectorSubscriber<>(s, this.source.parallelism(), this.collector);
      } catch (Throwable ex) {
         Exceptions.throwIfFatal(ex);
         EmptySubscription.error(ex, s);
         return;
      }

      s.onSubscribe(parent);
      this.source.subscribe(parent.subscribers);
   }

   static final class ParallelCollectorInnerSubscriber<T, A, R> extends AtomicReference<Subscription> implements FlowableSubscriber<T> {
      private static final long serialVersionUID = -7954444275102466525L;
      final ParallelCollector.ParallelCollectorSubscriber<T, A, R> parent;
      final BiConsumer<A, T> accumulator;
      final BinaryOperator<A> combiner;
      A container;
      boolean done;

      ParallelCollectorInnerSubscriber(
         ParallelCollector.ParallelCollectorSubscriber<T, A, R> parent, A container, BiConsumer<A, T> accumulator, BinaryOperator<A> combiner
      ) {
         this.parent = parent;
         this.accumulator = accumulator;
         this.combiner = combiner;
         this.container = container;
      }

      @Override
      public void onSubscribe(Subscription s) {
         SubscriptionHelper.setOnce(this, s, Long.MAX_VALUE);
      }

      public void onNext(T t) {
         if (!this.done) {
            try {
               this.accumulator.accept(this.container, t);
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               this.get().cancel();
               this.onError(ex);
            }
         }
      }

      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.container = null;
            this.done = true;
            this.parent.innerError(t);
         }
      }

      public void onComplete() {
         if (!this.done) {
            A v = this.container;
            this.container = null;
            this.done = true;
            this.parent.innerComplete(v, this.combiner);
         }
      }

      void cancel() {
         SubscriptionHelper.cancel(this);
      }
   }

   static final class ParallelCollectorSubscriber<T, A, R> extends DeferredScalarSubscription<R> {
      private static final long serialVersionUID = -5370107872170712765L;
      final ParallelCollector.ParallelCollectorInnerSubscriber<T, A, R>[] subscribers;
      final AtomicReference<ParallelCollector.SlotPair<A>> current = new AtomicReference<>();
      final AtomicInteger remaining = new AtomicInteger();
      final AtomicThrowable error = new AtomicThrowable();
      final Function<A, R> finisher;

      ParallelCollectorSubscriber(Subscriber<? super R> subscriber, int n, Collector<T, A, R> collector) {
         super(subscriber);
         this.finisher = collector.finisher();
         ParallelCollector.ParallelCollectorInnerSubscriber<T, A, R>[] a = new ParallelCollector.ParallelCollectorInnerSubscriber[n];

         for (int i = 0; i < n; i++) {
            a[i] = new ParallelCollector.ParallelCollectorInnerSubscriber<>(this, collector.supplier().get(), collector.accumulator(), collector.combiner());
         }

         this.subscribers = a;
         this.remaining.lazySet(n);
      }

      ParallelCollector.SlotPair<A> addValue(A value) {
         while (true) {
            ParallelCollector.SlotPair<A> curr = this.current.get();
            if (curr == null) {
               curr = new ParallelCollector.SlotPair<>();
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
         for (ParallelCollector.ParallelCollectorInnerSubscriber<T, A, R> inner : this.subscribers) {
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

      void innerComplete(A value, BinaryOperator<A> combiner) {
         while (true) {
            ParallelCollector.SlotPair<A> sp = this.addValue(value);
            if (sp == null) {
               if (this.remaining.decrementAndGet() == 0) {
                  sp = this.current.get();
                  this.current.lazySet(null);

                  R result;
                  try {
                     result = Objects.requireNonNull(this.finisher.apply(sp.first), "The finisher returned a null value");
                  } catch (Throwable ex) {
                     Exceptions.throwIfFatal(ex);
                     this.innerError(ex);
                     return;
                  }

                  this.complete(result);
               }

               return;
            }

            try {
               value = combiner.apply(sp.first, sp.second);
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               this.innerError(ex);
               return;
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
