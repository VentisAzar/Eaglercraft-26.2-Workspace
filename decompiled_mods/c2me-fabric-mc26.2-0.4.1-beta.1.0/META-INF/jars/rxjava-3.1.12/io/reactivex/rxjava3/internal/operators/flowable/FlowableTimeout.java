package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.SequentialDisposable;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionArbiter;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableTimeout<T, U, V> extends AbstractFlowableWithUpstream<T, T> {
   final Publisher<U> firstTimeoutIndicator;
   final Function<? super T, ? extends Publisher<V>> itemTimeoutIndicator;
   final Publisher<? extends T> other;

   public FlowableTimeout(
      Flowable<T> source, Publisher<U> firstTimeoutIndicator, Function<? super T, ? extends Publisher<V>> itemTimeoutIndicator, Publisher<? extends T> other
   ) {
      super(source);
      this.firstTimeoutIndicator = firstTimeoutIndicator;
      this.itemTimeoutIndicator = itemTimeoutIndicator;
      this.other = other;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      if (this.other == null) {
         FlowableTimeout.TimeoutSubscriber<T> parent = new FlowableTimeout.TimeoutSubscriber<>(s, this.itemTimeoutIndicator);
         s.onSubscribe(parent);
         parent.startFirstTimeout(this.firstTimeoutIndicator);
         this.source.subscribe(parent);
      } else {
         FlowableTimeout.TimeoutFallbackSubscriber<T> parent = new FlowableTimeout.TimeoutFallbackSubscriber<>(s, this.itemTimeoutIndicator, this.other);
         s.onSubscribe(parent);
         parent.startFirstTimeout(this.firstTimeoutIndicator);
         this.source.subscribe(parent);
      }
   }

   static final class TimeoutConsumer extends AtomicReference<Subscription> implements FlowableSubscriber<Object>, Disposable {
      private static final long serialVersionUID = 8708641127342403073L;
      final FlowableTimeout.TimeoutSelectorSupport parent;
      final long idx;

      TimeoutConsumer(long idx, FlowableTimeout.TimeoutSelectorSupport parent) {
         this.idx = idx;
         this.parent = parent;
      }

      @Override
      public void onSubscribe(Subscription s) {
         SubscriptionHelper.setOnce(this, s, Long.MAX_VALUE);
      }

      public void onNext(Object t) {
         Subscription upstream = (Subscription)this.get();
         if (upstream != SubscriptionHelper.CANCELLED) {
            upstream.cancel();
            this.lazySet(SubscriptionHelper.CANCELLED);
            this.parent.onTimeout(this.idx);
         }
      }

      public void onError(Throwable t) {
         if (this.get() != SubscriptionHelper.CANCELLED) {
            this.lazySet(SubscriptionHelper.CANCELLED);
            this.parent.onTimeoutError(this.idx, t);
         } else {
            RxJavaPlugins.onError(t);
         }
      }

      public void onComplete() {
         if (this.get() != SubscriptionHelper.CANCELLED) {
            this.lazySet(SubscriptionHelper.CANCELLED);
            this.parent.onTimeout(this.idx);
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

   static final class TimeoutFallbackSubscriber<T> extends SubscriptionArbiter implements FlowableSubscriber<T>, FlowableTimeout.TimeoutSelectorSupport {
      private static final long serialVersionUID = 3764492702657003550L;
      final Subscriber<? super T> downstream;
      final Function<? super T, ? extends Publisher<?>> itemTimeoutIndicator;
      final SequentialDisposable task;
      final AtomicReference<Subscription> upstream;
      final AtomicLong index;
      Publisher<? extends T> fallback;
      long consumed;

      TimeoutFallbackSubscriber(Subscriber<? super T> actual, Function<? super T, ? extends Publisher<?>> itemTimeoutIndicator, Publisher<? extends T> fallback) {
         super(true);
         this.downstream = actual;
         this.itemTimeoutIndicator = itemTimeoutIndicator;
         this.task = new SequentialDisposable();
         this.upstream = new AtomicReference<>();
         this.fallback = fallback;
         this.index = new AtomicLong();
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.setOnce(this.upstream, s)) {
            this.setSubscription(s);
         }
      }

      public void onNext(T t) {
         long idx = this.index.get();
         if (idx != Long.MAX_VALUE && this.index.compareAndSet(idx, idx + 1L)) {
            Disposable d = this.task.get();
            if (d != null) {
               d.dispose();
            }

            this.consumed++;
            this.downstream.onNext(t);

            Publisher<?> itemTimeoutPublisher;
            try {
               itemTimeoutPublisher = Objects.requireNonNull(
                  (Publisher<?>)this.itemTimeoutIndicator.apply(t), "The itemTimeoutIndicator returned a null Publisher."
               );
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               this.upstream.get().cancel();
               this.index.getAndSet(Long.MAX_VALUE);
               this.downstream.onError(ex);
               return;
            }

            FlowableTimeout.TimeoutConsumer consumer = new FlowableTimeout.TimeoutConsumer(idx + 1L, this);
            if (this.task.replace(consumer)) {
               itemTimeoutPublisher.subscribe(consumer);
            }
         }
      }

      void startFirstTimeout(Publisher<?> firstTimeoutIndicator) {
         if (firstTimeoutIndicator != null) {
            FlowableTimeout.TimeoutConsumer consumer = new FlowableTimeout.TimeoutConsumer(0L, this);
            if (this.task.replace(consumer)) {
               firstTimeoutIndicator.subscribe(consumer);
            }
         }
      }

      public void onError(Throwable t) {
         if (this.index.getAndSet(Long.MAX_VALUE) != Long.MAX_VALUE) {
            this.task.dispose();
            this.downstream.onError(t);
            this.task.dispose();
         } else {
            RxJavaPlugins.onError(t);
         }
      }

      public void onComplete() {
         if (this.index.getAndSet(Long.MAX_VALUE) != Long.MAX_VALUE) {
            this.task.dispose();
            this.downstream.onComplete();
            this.task.dispose();
         }
      }

      @Override
      public void onTimeout(long idx) {
         if (this.index.compareAndSet(idx, Long.MAX_VALUE)) {
            SubscriptionHelper.cancel(this.upstream);
            Publisher<? extends T> f = this.fallback;
            this.fallback = null;
            long c = this.consumed;
            if (c != 0L) {
               this.produced(c);
            }

            f.subscribe(new FlowableTimeoutTimed.FallbackSubscriber(this.downstream, this));
         }
      }

      @Override
      public void onTimeoutError(long idx, Throwable ex) {
         if (this.index.compareAndSet(idx, Long.MAX_VALUE)) {
            SubscriptionHelper.cancel(this.upstream);
            this.downstream.onError(ex);
         } else {
            RxJavaPlugins.onError(ex);
         }
      }

      @Override
      public void cancel() {
         super.cancel();
         this.task.dispose();
      }
   }

   interface TimeoutSelectorSupport extends FlowableTimeoutTimed.TimeoutSupport {
      void onTimeoutError(long idx, Throwable ex);
   }

   static final class TimeoutSubscriber<T> extends AtomicLong implements FlowableSubscriber<T>, Subscription, FlowableTimeout.TimeoutSelectorSupport {
      private static final long serialVersionUID = 3764492702657003550L;
      final Subscriber<? super T> downstream;
      final Function<? super T, ? extends Publisher<?>> itemTimeoutIndicator;
      final SequentialDisposable task;
      final AtomicReference<Subscription> upstream;
      final AtomicLong requested;

      TimeoutSubscriber(Subscriber<? super T> actual, Function<? super T, ? extends Publisher<?>> itemTimeoutIndicator) {
         this.downstream = actual;
         this.itemTimeoutIndicator = itemTimeoutIndicator;
         this.task = new SequentialDisposable();
         this.upstream = new AtomicReference<>();
         this.requested = new AtomicLong();
      }

      @Override
      public void onSubscribe(Subscription s) {
         SubscriptionHelper.deferredSetOnce(this.upstream, this.requested, s);
      }

      public void onNext(T t) {
         long idx = this.get();
         if (idx != Long.MAX_VALUE && this.compareAndSet(idx, idx + 1L)) {
            Disposable d = this.task.get();
            if (d != null) {
               d.dispose();
            }

            this.downstream.onNext(t);

            Publisher<?> itemTimeoutPublisher;
            try {
               itemTimeoutPublisher = Objects.requireNonNull(
                  (Publisher<?>)this.itemTimeoutIndicator.apply(t), "The itemTimeoutIndicator returned a null Publisher."
               );
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               this.upstream.get().cancel();
               this.getAndSet(Long.MAX_VALUE);
               this.downstream.onError(ex);
               return;
            }

            FlowableTimeout.TimeoutConsumer consumer = new FlowableTimeout.TimeoutConsumer(idx + 1L, this);
            if (this.task.replace(consumer)) {
               itemTimeoutPublisher.subscribe(consumer);
            }
         }
      }

      void startFirstTimeout(Publisher<?> firstTimeoutIndicator) {
         if (firstTimeoutIndicator != null) {
            FlowableTimeout.TimeoutConsumer consumer = new FlowableTimeout.TimeoutConsumer(0L, this);
            if (this.task.replace(consumer)) {
               firstTimeoutIndicator.subscribe(consumer);
            }
         }
      }

      public void onError(Throwable t) {
         if (this.getAndSet(Long.MAX_VALUE) != Long.MAX_VALUE) {
            this.task.dispose();
            this.downstream.onError(t);
         } else {
            RxJavaPlugins.onError(t);
         }
      }

      public void onComplete() {
         if (this.getAndSet(Long.MAX_VALUE) != Long.MAX_VALUE) {
            this.task.dispose();
            this.downstream.onComplete();
         }
      }

      @Override
      public void onTimeout(long idx) {
         if (this.compareAndSet(idx, Long.MAX_VALUE)) {
            SubscriptionHelper.cancel(this.upstream);
            this.downstream.onError(new TimeoutException());
         }
      }

      @Override
      public void onTimeoutError(long idx, Throwable ex) {
         if (this.compareAndSet(idx, Long.MAX_VALUE)) {
            SubscriptionHelper.cancel(this.upstream);
            this.downstream.onError(ex);
         } else {
            RxJavaPlugins.onError(ex);
         }
      }

      public void request(long n) {
         SubscriptionHelper.deferredRequest(this.upstream, this.requested, n);
      }

      public void cancel() {
         SubscriptionHelper.cancel(this.upstream);
         this.task.dispose();
      }
   }
}
