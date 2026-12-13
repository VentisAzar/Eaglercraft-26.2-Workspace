package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.BiFunction;
import io.reactivex.rxjava3.internal.subscriptions.EmptySubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Iterator;
import java.util.Objects;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableZipIterable<T, U, V> extends AbstractFlowableWithUpstream<T, V> {
   final Iterable<U> other;
   final BiFunction<? super T, ? super U, ? extends V> zipper;

   public FlowableZipIterable(Flowable<T> source, Iterable<U> other, BiFunction<? super T, ? super U, ? extends V> zipper) {
      super(source);
      this.other = other;
      this.zipper = zipper;
   }

   @Override
   public void subscribeActual(Subscriber<? super V> t) {
      Iterator<U> it;
      try {
         it = Objects.requireNonNull(this.other.iterator(), "The iterator returned by other is null");
      } catch (Throwable e) {
         Exceptions.throwIfFatal(e);
         EmptySubscription.error(e, t);
         return;
      }

      boolean b;
      try {
         b = it.hasNext();
      } catch (Throwable e) {
         Exceptions.throwIfFatal(e);
         EmptySubscription.error(e, t);
         return;
      }

      if (!b) {
         EmptySubscription.complete(t);
      } else {
         this.source.subscribe(new FlowableZipIterable.ZipIterableSubscriber<>(t, it, this.zipper));
      }
   }

   static final class ZipIterableSubscriber<T, U, V> implements FlowableSubscriber<T>, Subscription {
      final Subscriber<? super V> downstream;
      final Iterator<U> iterator;
      final BiFunction<? super T, ? super U, ? extends V> zipper;
      Subscription upstream;
      boolean done;

      ZipIterableSubscriber(Subscriber<? super V> actual, Iterator<U> iterator, BiFunction<? super T, ? super U, ? extends V> zipper) {
         this.downstream = actual;
         this.iterator = iterator;
         this.zipper = zipper;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
         }
      }

      public void onNext(T t) {
         if (!this.done) {
            U u;
            try {
               u = Objects.requireNonNull(this.iterator.next(), "The iterator returned a null value");
            } catch (Throwable e) {
               this.fail(e);
               return;
            }

            V v;
            try {
               v = Objects.requireNonNull((V)this.zipper.apply(t, u), "The zipper function returned a null value");
            } catch (Throwable e) {
               this.fail(e);
               return;
            }

            this.downstream.onNext(v);

            boolean b;
            try {
               b = this.iterator.hasNext();
            } catch (Throwable e) {
               this.fail(e);
               return;
            }

            if (!b) {
               this.done = true;
               this.upstream.cancel();
               this.downstream.onComplete();
            }
         }
      }

      void fail(Throwable e) {
         Exceptions.throwIfFatal(e);
         this.done = true;
         this.upstream.cancel();
         this.downstream.onError(e);
      }

      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.done = true;
            this.downstream.onError(t);
         }
      }

      public void onComplete() {
         if (!this.done) {
            this.done = true;
            this.downstream.onComplete();
         }
      }

      public void request(long n) {
         this.upstream.request(n);
      }

      public void cancel() {
         this.upstream.cancel();
      }
   }
}
