package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.BiFunction;
import io.reactivex.rxjava3.internal.fuseable.FuseToFlowable;
import io.reactivex.rxjava3.internal.fuseable.HasUpstreamPublisher;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscription;

public final class FlowableReduceMaybe<T> extends Maybe<T> implements HasUpstreamPublisher<T>, FuseToFlowable<T> {
   final Flowable<T> source;
   final BiFunction<T, T, T> reducer;

   public FlowableReduceMaybe(Flowable<T> source, BiFunction<T, T, T> reducer) {
      this.source = source;
      this.reducer = reducer;
   }

   @Override
   public Publisher<T> source() {
      return this.source;
   }

   @Override
   public Flowable<T> fuseToFlowable() {
      return RxJavaPlugins.onAssembly(new FlowableReduce<>(this.source, this.reducer));
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      this.source.subscribe(new FlowableReduceMaybe.ReduceSubscriber<>(observer, this.reducer));
   }

   static final class ReduceSubscriber<T> implements FlowableSubscriber<T>, Disposable {
      final MaybeObserver<? super T> downstream;
      final BiFunction<T, T, T> reducer;
      T value;
      Subscription upstream;
      boolean done;

      ReduceSubscriber(MaybeObserver<? super T> actual, BiFunction<T, T, T> reducer) {
         this.downstream = actual;
         this.reducer = reducer;
      }

      @Override
      public void dispose() {
         this.upstream.cancel();
         this.done = true;
      }

      @Override
      public boolean isDisposed() {
         return this.done;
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
            T v = this.value;
            if (v == null) {
               this.value = t;
            } else {
               try {
                  this.value = Objects.requireNonNull(this.reducer.apply(v, t), "The reducer returned a null value");
               } catch (Throwable ex) {
                  Exceptions.throwIfFatal(ex);
                  this.upstream.cancel();
                  this.onError(ex);
               }
            }
         }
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
            T v = this.value;
            if (v != null) {
               this.downstream.onSuccess(v);
            } else {
               this.downstream.onComplete();
            }
         }
      }
   }
}
