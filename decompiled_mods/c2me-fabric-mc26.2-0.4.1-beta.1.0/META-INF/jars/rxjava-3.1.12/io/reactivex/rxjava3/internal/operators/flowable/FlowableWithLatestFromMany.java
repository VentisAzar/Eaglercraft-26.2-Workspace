package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.subscriptions.EmptySubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.internal.util.HalfSerializer;
import io.reactivex.rxjava3.operators.ConditionalSubscriber;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicReferenceArray;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableWithLatestFromMany<T, R> extends AbstractFlowableWithUpstream<T, R> {
   @Nullable
   final Publisher<?>[] otherArray;
   @Nullable
   final Iterable<? extends Publisher<?>> otherIterable;
   final Function<? super Object[], R> combiner;

   public FlowableWithLatestFromMany(@NonNull Flowable<T> source, @NonNull Publisher<?>[] otherArray, Function<? super Object[], R> combiner) {
      super(source);
      this.otherArray = otherArray;
      this.otherIterable = null;
      this.combiner = combiner;
   }

   public FlowableWithLatestFromMany(
      @NonNull Flowable<T> source, @NonNull Iterable<? extends Publisher<?>> otherIterable, @NonNull Function<? super Object[], R> combiner
   ) {
      super(source);
      this.otherArray = null;
      this.otherIterable = otherIterable;
      this.combiner = combiner;
   }

   @Override
   protected void subscribeActual(Subscriber<? super R> s) {
      Publisher<?>[] others = this.otherArray;
      int n = 0;
      if (others == null) {
         others = new Publisher[8];

         try {
            for (Publisher<?> p : this.otherIterable) {
               if (n == others.length) {
                  others = Arrays.copyOf(others, n + (n >> 1));
               }

               others[n++] = p;
            }
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            EmptySubscription.error(ex, s);
            return;
         }
      } else {
         n = others.length;
      }

      if (n == 0) {
         new FlowableMap<>(this.source, new FlowableWithLatestFromMany.SingletonArrayFunc()).subscribeActual(s);
      } else {
         FlowableWithLatestFromMany.WithLatestFromSubscriber<T, R> parent = new FlowableWithLatestFromMany.WithLatestFromSubscriber<>(s, this.combiner, n);
         s.onSubscribe(parent);
         parent.subscribe(others, n);
         this.source.subscribe(parent);
      }
   }

   final class SingletonArrayFunc implements Function<T, R> {
      @Override
      public R apply(T t) throws Throwable {
         return Objects.requireNonNull(FlowableWithLatestFromMany.this.combiner.apply(new Object[]{t}), "The combiner returned a null value");
      }
   }

   static final class WithLatestFromSubscriber<T, R> extends AtomicInteger implements ConditionalSubscriber<T>, Subscription {
      private static final long serialVersionUID = 1577321883966341961L;
      final Subscriber<? super R> downstream;
      final Function<? super Object[], R> combiner;
      final FlowableWithLatestFromMany.WithLatestInnerSubscriber[] subscribers;
      final AtomicReferenceArray<Object> values;
      final AtomicReference<Subscription> upstream;
      final AtomicLong requested;
      final AtomicThrowable error;
      volatile boolean done;

      WithLatestFromSubscriber(Subscriber<? super R> actual, Function<? super Object[], R> combiner, int n) {
         this.downstream = actual;
         this.combiner = combiner;
         FlowableWithLatestFromMany.WithLatestInnerSubscriber[] s = new FlowableWithLatestFromMany.WithLatestInnerSubscriber[n];

         for (int i = 0; i < n; i++) {
            s[i] = new FlowableWithLatestFromMany.WithLatestInnerSubscriber(this, i);
         }

         this.subscribers = s;
         this.values = new AtomicReferenceArray<>(n);
         this.upstream = new AtomicReference<>();
         this.requested = new AtomicLong();
         this.error = new AtomicThrowable();
      }

      void subscribe(Publisher<?>[] others, int n) {
         FlowableWithLatestFromMany.WithLatestInnerSubscriber[] subscribers = this.subscribers;
         AtomicReference<Subscription> upstream = this.upstream;

         for (int i = 0; i < n; i++) {
            if (upstream.get() == SubscriptionHelper.CANCELLED) {
               return;
            }

            others[i].subscribe(subscribers[i]);
         }
      }

      @Override
      public void onSubscribe(Subscription s) {
         SubscriptionHelper.deferredSetOnce(this.upstream, this.requested, s);
      }

      public void onNext(T t) {
         if (!this.tryOnNext(t) && !this.done) {
            this.upstream.get().request(1L);
         }
      }

      @Override
      public boolean tryOnNext(T t) {
         if (this.done) {
            return false;
         }

         AtomicReferenceArray<Object> ara = this.values;
         int n = ara.length();
         Object[] objects = new Object[n + 1];
         objects[0] = t;

         for (int i = 0; i < n; i++) {
            Object o = ara.get(i);
            if (o == null) {
               return false;
            }

            objects[i + 1] = o;
         }

         R v;
         try {
            v = Objects.requireNonNull(this.combiner.apply(objects), "The combiner returned a null value");
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.cancel();
            this.onError(ex);
            return false;
         }

         HalfSerializer.onNext(this.downstream, v, this, this.error);
         return true;
      }

      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.done = true;
            this.cancelAllBut(-1);
            HalfSerializer.onError(this.downstream, t, this, this.error);
         }
      }

      public void onComplete() {
         if (!this.done) {
            this.done = true;
            this.cancelAllBut(-1);
            HalfSerializer.onComplete(this.downstream, this, this.error);
         }
      }

      public void request(long n) {
         SubscriptionHelper.deferredRequest(this.upstream, this.requested, n);
      }

      public void cancel() {
         SubscriptionHelper.cancel(this.upstream);

         for (FlowableWithLatestFromMany.WithLatestInnerSubscriber s : this.subscribers) {
            s.dispose();
         }
      }

      void innerNext(int index, Object o) {
         this.values.set(index, o);
      }

      void innerError(int index, Throwable t) {
         this.done = true;
         SubscriptionHelper.cancel(this.upstream);
         this.cancelAllBut(index);
         HalfSerializer.onError(this.downstream, t, this, this.error);
      }

      void innerComplete(int index, boolean nonEmpty) {
         if (!nonEmpty) {
            this.done = true;
            SubscriptionHelper.cancel(this.upstream);
            this.cancelAllBut(index);
            HalfSerializer.onComplete(this.downstream, this, this.error);
         }
      }

      void cancelAllBut(int index) {
         FlowableWithLatestFromMany.WithLatestInnerSubscriber[] subscribers = this.subscribers;

         for (int i = 0; i < subscribers.length; i++) {
            if (i != index) {
               subscribers[i].dispose();
            }
         }
      }
   }

   static final class WithLatestInnerSubscriber extends AtomicReference<Subscription> implements FlowableSubscriber<Object> {
      private static final long serialVersionUID = 3256684027868224024L;
      final FlowableWithLatestFromMany.WithLatestFromSubscriber<?, ?> parent;
      final int index;
      boolean hasValue;

      WithLatestInnerSubscriber(FlowableWithLatestFromMany.WithLatestFromSubscriber<?, ?> parent, int index) {
         this.parent = parent;
         this.index = index;
      }

      @Override
      public void onSubscribe(Subscription s) {
         SubscriptionHelper.setOnce(this, s, Long.MAX_VALUE);
      }

      public void onNext(Object t) {
         if (!this.hasValue) {
            this.hasValue = true;
         }

         this.parent.innerNext(this.index, t);
      }

      public void onError(Throwable t) {
         this.parent.innerError(this.index, t);
      }

      public void onComplete() {
         this.parent.innerComplete(this.index, this.hasValue);
      }

      void dispose() {
         SubscriptionHelper.cancel(this);
      }
   }
}
