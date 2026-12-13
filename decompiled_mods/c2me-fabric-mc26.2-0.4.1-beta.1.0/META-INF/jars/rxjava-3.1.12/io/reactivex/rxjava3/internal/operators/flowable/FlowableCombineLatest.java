package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.subscriptions.BasicIntQueueSubscription;
import io.reactivex.rxjava3.internal.subscriptions.EmptySubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.operators.SpscLinkedArrayQueue;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableCombineLatest<T, R> extends Flowable<R> {
   @Nullable
   final Publisher<? extends T>[] array;
   @Nullable
   final Iterable<? extends Publisher<? extends T>> iterable;
   final Function<? super Object[], ? extends R> combiner;
   final int bufferSize;
   final boolean delayErrors;

   public FlowableCombineLatest(
      @NonNull Publisher<? extends T>[] array, @NonNull Function<? super Object[], ? extends R> combiner, int bufferSize, boolean delayErrors
   ) {
      this.array = array;
      this.iterable = null;
      this.combiner = combiner;
      this.bufferSize = bufferSize;
      this.delayErrors = delayErrors;
   }

   public FlowableCombineLatest(
      @NonNull Iterable<? extends Publisher<? extends T>> iterable,
      @NonNull Function<? super Object[], ? extends R> combiner,
      int bufferSize,
      boolean delayErrors
   ) {
      this.array = null;
      this.iterable = iterable;
      this.combiner = combiner;
      this.bufferSize = bufferSize;
      this.delayErrors = delayErrors;
   }

   @Override
   public void subscribeActual(Subscriber<? super R> s) {
      Publisher<? extends T>[] sources = this.array;
      int count;
      if (sources == null) {
         count = 0;
         sources = new Publisher[8];

         try {
            for (Publisher<? extends T> p : this.iterable) {
               if (count == sources.length) {
                  Publisher<? extends T>[] b = new Publisher[count + (count >> 2)];
                  System.arraycopy(sources, 0, b, 0, count);
                  sources = b;
               }

               sources[count++] = Objects.requireNonNull(p, "The Iterator returned a null Publisher");
            }
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            EmptySubscription.error(ex, s);
            return;
         }
      } else {
         count = sources.length;
      }

      if (count == 0) {
         EmptySubscription.complete(s);
      } else if (count == 1) {
         sources[0].subscribe(new FlowableMap.MapSubscriber<>(s, new FlowableCombineLatest.SingletonArrayFunc()));
      } else {
         FlowableCombineLatest.CombineLatestCoordinator<T, R> coordinator = new FlowableCombineLatest.CombineLatestCoordinator<>(
            s, this.combiner, count, this.bufferSize, this.delayErrors
         );
         s.onSubscribe(coordinator);
         coordinator.subscribe(sources, count);
      }
   }

   static final class CombineLatestCoordinator<T, R> extends BasicIntQueueSubscription<R> {
      private static final long serialVersionUID = -5082275438355852221L;
      final Subscriber<? super R> downstream;
      final Function<? super Object[], ? extends R> combiner;
      final FlowableCombineLatest.CombineLatestInnerSubscriber<T>[] subscribers;
      final SpscLinkedArrayQueue<Object> queue;
      final Object[] latest;
      final boolean delayErrors;
      boolean outputFused;
      int nonEmptySources;
      int completedSources;
      volatile boolean cancelled;
      final AtomicLong requested;
      volatile boolean done;
      final AtomicThrowable error;

      CombineLatestCoordinator(Subscriber<? super R> actual, Function<? super Object[], ? extends R> combiner, int n, int bufferSize, boolean delayErrors) {
         this.downstream = actual;
         this.combiner = combiner;
         FlowableCombineLatest.CombineLatestInnerSubscriber<T>[] a = new FlowableCombineLatest.CombineLatestInnerSubscriber[n];

         for (int i = 0; i < n; i++) {
            a[i] = new FlowableCombineLatest.CombineLatestInnerSubscriber<>(this, i, bufferSize);
         }

         this.subscribers = a;
         this.latest = new Object[n];
         this.queue = new SpscLinkedArrayQueue<>(bufferSize);
         this.requested = new AtomicLong();
         this.error = new AtomicThrowable();
         this.delayErrors = delayErrors;
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            BackpressureHelper.add(this.requested, n);
            this.drain();
         }
      }

      public void cancel() {
         this.cancelled = true;
         this.cancelAll();
         this.drain();
      }

      void subscribe(Publisher<? extends T>[] sources, int n) {
         FlowableCombineLatest.CombineLatestInnerSubscriber<T>[] a = this.subscribers;

         for (int i = 0; i < n; i++) {
            if (this.done || this.cancelled) {
               return;
            }

            sources[i].subscribe(a[i]);
         }
      }

      void innerValue(int index, T value) {
         boolean replenishInsteadOfDrain;
         synchronized (this) {
            Object[] os = this.latest;
            int localNonEmptySources = this.nonEmptySources;
            if (os[index] == null) {
               this.nonEmptySources = ++localNonEmptySources;
            }

            os[index] = value;
            if (os.length == localNonEmptySources) {
               this.queue.offer(this.subscribers[index], os.clone());
               replenishInsteadOfDrain = false;
            } else {
               replenishInsteadOfDrain = true;
            }
         }

         if (replenishInsteadOfDrain) {
            this.subscribers[index].requestOne();
         } else {
            this.drain();
         }
      }

      void innerComplete(int index) {
         synchronized (this) {
            Object[] os = this.latest;
            if (os[index] != null) {
               int localCompletedSources = this.completedSources + 1;
               if (localCompletedSources != os.length) {
                  this.completedSources = localCompletedSources;
                  return;
               }

               this.done = true;
            } else {
               this.done = true;
            }
         }

         this.drain();
      }

      void innerError(int index, Throwable e) {
         if (ExceptionHelper.addThrowable(this.error, e)) {
            if (!this.delayErrors) {
               this.cancelAll();
               this.done = true;
               this.drain();
            } else {
               this.innerComplete(index);
            }
         } else {
            RxJavaPlugins.onError(e);
         }
      }

      void drainOutput() {
         Subscriber<? super R> a = this.downstream;
         SpscLinkedArrayQueue<Object> q = this.queue;
         int missed = 1;

         while (!this.cancelled) {
            Throwable ex = this.error.get();
            if (ex != null) {
               q.clear();
               a.onError(ex);
               return;
            }

            boolean d = this.done;
            boolean empty = q.isEmpty();
            if (!empty) {
               a.onNext(null);
            }

            if (d && empty) {
               a.onComplete();
               return;
            }

            missed = this.addAndGet(-missed);
            if (missed == 0) {
               return;
            }
         }

         q.clear();
      }

      void drainAsync() {
         Subscriber<? super R> a = this.downstream;
         SpscLinkedArrayQueue<Object> q = this.queue;
         int missed = 1;

         do {
            long r = this.requested.get();

            long e;
            for (e = 0L; e != r; e++) {
               boolean d = this.done;
               Object v = q.poll();
               boolean empty = v == null;
               if (this.checkTerminated(d, empty, a, q)) {
                  return;
               }

               if (empty) {
                  break;
               }

               T[] va = (T[])((Object[])q.poll());

               R w;
               try {
                  w = Objects.requireNonNull((R)this.combiner.apply(va), "The combiner returned a null value");
               } catch (Throwable ex) {
                  Exceptions.throwIfFatal(ex);
                  this.cancelAll();
                  ExceptionHelper.addThrowable(this.error, ex);
                  Throwable exx = ExceptionHelper.terminate(this.error);
                  a.onError(exx);
                  return;
               }

               a.onNext(w);
               ((FlowableCombineLatest.CombineLatestInnerSubscriber)v).requestOne();
            }

            if (e == r && this.checkTerminated(this.done, q.isEmpty(), a, q)) {
               return;
            }

            if (e != 0L && r != Long.MAX_VALUE) {
               this.requested.addAndGet(-e);
            }

            missed = this.addAndGet(-missed);
         } while (missed != 0);
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            if (this.outputFused) {
               this.drainOutput();
            } else {
               this.drainAsync();
            }
         }
      }

      boolean checkTerminated(boolean d, boolean empty, Subscriber<?> a, SpscLinkedArrayQueue<?> q) {
         if (this.cancelled) {
            this.cancelAll();
            q.clear();
            this.error.tryTerminateAndReport();
            return true;
         }

         if (d) {
            if (this.delayErrors) {
               if (empty) {
                  this.cancelAll();
                  this.error.tryTerminateConsumer(a);
                  return true;
               }
            } else {
               Throwable e = ExceptionHelper.terminate(this.error);
               if (e != null && e != ExceptionHelper.TERMINATED) {
                  this.cancelAll();
                  q.clear();
                  a.onError(e);
                  return true;
               }

               if (empty) {
                  this.cancelAll();
                  a.onComplete();
                  return true;
               }
            }
         }

         return false;
      }

      void cancelAll() {
         for (FlowableCombineLatest.CombineLatestInnerSubscriber<T> inner : this.subscribers) {
            inner.cancel();
         }
      }

      @Override
      public int requestFusion(int requestedMode) {
         if ((requestedMode & 4) != 0) {
            return 0;
         }

         int m = requestedMode & 2;
         this.outputFused = m != 0;
         return m;
      }

      @Nullable
      @Override
      public R poll() throws Throwable {
         Object e = this.queue.poll();
         if (e == null) {
            return null;
         }

         T[] a = (T[])((Object[])this.queue.poll());
         R r = Objects.requireNonNull((R)this.combiner.apply(a), "The combiner returned a null value");
         ((FlowableCombineLatest.CombineLatestInnerSubscriber)e).requestOne();
         return r;
      }

      @Override
      public void clear() {
         this.queue.clear();
      }

      @Override
      public boolean isEmpty() {
         return this.queue.isEmpty();
      }
   }

   static final class CombineLatestInnerSubscriber<T> extends AtomicReference<Subscription> implements FlowableSubscriber<T> {
      private static final long serialVersionUID = -8730235182291002949L;
      final FlowableCombineLatest.CombineLatestCoordinator<T, ?> parent;
      final int index;
      final int prefetch;
      final int limit;
      int produced;

      CombineLatestInnerSubscriber(FlowableCombineLatest.CombineLatestCoordinator<T, ?> parent, int index, int prefetch) {
         this.parent = parent;
         this.index = index;
         this.prefetch = prefetch;
         this.limit = prefetch - (prefetch >> 2);
      }

      @Override
      public void onSubscribe(Subscription s) {
         SubscriptionHelper.setOnce(this, s, this.prefetch);
      }

      public void onNext(T t) {
         this.parent.innerValue(this.index, t);
      }

      public void onError(Throwable t) {
         this.parent.innerError(this.index, t);
      }

      public void onComplete() {
         this.parent.innerComplete(this.index);
      }

      public void cancel() {
         SubscriptionHelper.cancel(this);
      }

      public void requestOne() {
         int p = this.produced + 1;
         if (p == this.limit) {
            this.produced = 0;
            this.get().request(p);
         } else {
            this.produced = p;
         }
      }
   }

   final class SingletonArrayFunc implements Function<T, R> {
      @Override
      public R apply(T t) throws Throwable {
         return (R)FlowableCombineLatest.this.combiner.apply(new Object[]{t});
      }
   }
}
