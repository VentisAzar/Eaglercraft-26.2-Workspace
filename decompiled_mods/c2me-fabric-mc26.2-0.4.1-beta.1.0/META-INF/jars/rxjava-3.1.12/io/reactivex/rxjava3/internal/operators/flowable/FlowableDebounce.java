package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.exceptions.MissingBackpressureException;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.subscribers.DisposableSubscriber;
import io.reactivex.rxjava3.subscribers.SerializedSubscriber;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableDebounce<T, U> extends AbstractFlowableWithUpstream<T, T> {
   final Function<? super T, ? extends Publisher<U>> debounceSelector;

   public FlowableDebounce(Flowable<T> source, Function<? super T, ? extends Publisher<U>> debounceSelector) {
      super(source);
      this.debounceSelector = debounceSelector;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      this.source.subscribe(new FlowableDebounce.DebounceSubscriber<>(new SerializedSubscriber<>(s), this.debounceSelector));
   }

   static final class DebounceSubscriber<T, U> extends AtomicLong implements FlowableSubscriber<T>, Subscription {
      private static final long serialVersionUID = 6725975399620862591L;
      final Subscriber<? super T> downstream;
      final Function<? super T, ? extends Publisher<U>> debounceSelector;
      Subscription upstream;
      final AtomicReference<Disposable> debouncer = new AtomicReference<>();
      volatile long index;
      boolean done;

      DebounceSubscriber(Subscriber<? super T> actual, Function<? super T, ? extends Publisher<U>> debounceSelector) {
         this.downstream = actual;
         this.debounceSelector = debounceSelector;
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
            long idx = this.index + 1L;
            this.index = idx;
            Disposable d = this.debouncer.get();
            if (d != null) {
               d.dispose();
            }

            Publisher<U> p;
            try {
               p = Objects.requireNonNull((Publisher<U>)this.debounceSelector.apply(t), "The publisher supplied is null");
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.cancel();
               this.downstream.onError(e);
               return;
            }

            FlowableDebounce.DebounceSubscriber.DebounceInnerSubscriber<T, U> dis = new FlowableDebounce.DebounceSubscriber.DebounceInnerSubscriber<>(
               this, idx, t
            );
            if (this.debouncer.compareAndSet(d, dis)) {
               p.subscribe(dis);
            }
         }
      }

      public void onError(Throwable t) {
         DisposableHelper.dispose(this.debouncer);
         this.downstream.onError(t);
      }

      public void onComplete() {
         if (!this.done) {
            this.done = true;
            Disposable d = this.debouncer.get();
            if (!DisposableHelper.isDisposed(d)) {
               FlowableDebounce.DebounceSubscriber.DebounceInnerSubscriber<T, U> dis = (FlowableDebounce.DebounceSubscriber.DebounceInnerSubscriber<T, U>)d;
               if (dis != null) {
                  dis.emit();
               }

               DisposableHelper.dispose(this.debouncer);
               this.downstream.onComplete();
            }
         }
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            BackpressureHelper.add(this, n);
         }
      }

      public void cancel() {
         this.upstream.cancel();
         DisposableHelper.dispose(this.debouncer);
      }

      void emit(long idx, T value) {
         if (idx == this.index) {
            long r = this.get();
            if (r != 0L) {
               this.downstream.onNext(value);
               BackpressureHelper.produced(this, 1L);
            } else {
               this.cancel();
               this.downstream.onError(MissingBackpressureException.createDefault());
            }
         }
      }

      static final class DebounceInnerSubscriber<T, U> extends DisposableSubscriber<U> {
         final FlowableDebounce.DebounceSubscriber<T, U> parent;
         final long index;
         final T value;
         boolean done;
         final AtomicBoolean once = new AtomicBoolean();

         DebounceInnerSubscriber(FlowableDebounce.DebounceSubscriber<T, U> parent, long index, T value) {
            this.parent = parent;
            this.index = index;
            this.value = value;
         }

         public void onNext(U t) {
            if (!this.done) {
               this.done = true;
               this.cancel();
               this.emit();
            }
         }

         void emit() {
            if (this.once.compareAndSet(false, true)) {
               this.parent.emit(this.index, this.value);
            }
         }

         public void onError(Throwable t) {
            if (this.done) {
               RxJavaPlugins.onError(t);
            } else {
               this.done = true;
               this.parent.onError(t);
            }
         }

         public void onComplete() {
            if (!this.done) {
               this.done = true;
               this.emit();
            }
         }
      }
   }
}
