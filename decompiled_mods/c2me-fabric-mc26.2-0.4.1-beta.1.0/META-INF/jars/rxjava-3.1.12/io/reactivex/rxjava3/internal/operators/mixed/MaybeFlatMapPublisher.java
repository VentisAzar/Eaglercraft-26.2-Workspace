package io.reactivex.rxjava3.internal.operators.mixed;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class MaybeFlatMapPublisher<T, R> extends Flowable<R> {
   final MaybeSource<T> source;
   final Function<? super T, ? extends Publisher<? extends R>> mapper;

   public MaybeFlatMapPublisher(MaybeSource<T> source, Function<? super T, ? extends Publisher<? extends R>> mapper) {
      this.source = source;
      this.mapper = mapper;
   }

   @Override
   protected void subscribeActual(Subscriber<? super R> s) {
      this.source.subscribe(new MaybeFlatMapPublisher.FlatMapPublisherSubscriber<>(s, this.mapper));
   }

   static final class FlatMapPublisherSubscriber<T, R> extends AtomicReference<Subscription> implements FlowableSubscriber<R>, MaybeObserver<T>, Subscription {
      private static final long serialVersionUID = -8948264376121066672L;
      final Subscriber<? super R> downstream;
      final Function<? super T, ? extends Publisher<? extends R>> mapper;
      Disposable upstream;
      final AtomicLong requested;

      FlatMapPublisherSubscriber(Subscriber<? super R> downstream, Function<? super T, ? extends Publisher<? extends R>> mapper) {
         this.downstream = downstream;
         this.mapper = mapper;
         this.requested = new AtomicLong();
      }

      public void onNext(R t) {
         this.downstream.onNext(t);
      }

      @Override
      public void onError(Throwable t) {
         this.downstream.onError(t);
      }

      @Override
      public void onComplete() {
         this.downstream.onComplete();
      }

      public void request(long n) {
         SubscriptionHelper.deferredRequest(this, this.requested, n);
      }

      public void cancel() {
         this.upstream.dispose();
         SubscriptionHelper.cancel(this);
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onSuccess(T t) {
         Publisher<? extends R> p;
         try {
            p = Objects.requireNonNull((Publisher<? extends R>)this.mapper.apply(t), "The mapper returned a null Publisher");
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.downstream.onError(ex);
            return;
         }

         if (this.get() != SubscriptionHelper.CANCELLED) {
            p.subscribe(this);
         }
      }

      @Override
      public void onSubscribe(Subscription s) {
         SubscriptionHelper.deferredSetOnce(this, this.requested, s);
      }
   }
}
