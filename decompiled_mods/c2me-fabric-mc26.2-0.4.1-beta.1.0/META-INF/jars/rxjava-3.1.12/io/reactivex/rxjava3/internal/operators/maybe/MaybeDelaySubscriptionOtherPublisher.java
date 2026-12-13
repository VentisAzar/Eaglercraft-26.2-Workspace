package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscription;

public final class MaybeDelaySubscriptionOtherPublisher<T, U> extends AbstractMaybeWithUpstream<T, T> {
   final Publisher<U> other;

   public MaybeDelaySubscriptionOtherPublisher(MaybeSource<T> source, Publisher<U> other) {
      super(source);
      this.other = other;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      this.other.subscribe(new MaybeDelaySubscriptionOtherPublisher.OtherSubscriber<>(observer, this.source));
   }

   static final class DelayMaybeObserver<T> extends AtomicReference<Disposable> implements MaybeObserver<T> {
      private static final long serialVersionUID = 706635022205076709L;
      final MaybeObserver<? super T> downstream;

      DelayMaybeObserver(MaybeObserver<? super T> downstream) {
         this.downstream = downstream;
      }

      @Override
      public void onSubscribe(Disposable d) {
         DisposableHelper.setOnce(this, d);
      }

      @Override
      public void onSuccess(T value) {
         this.downstream.onSuccess(value);
      }

      @Override
      public void onError(Throwable e) {
         this.downstream.onError(e);
      }

      @Override
      public void onComplete() {
         this.downstream.onComplete();
      }
   }

   static final class OtherSubscriber<T> implements FlowableSubscriber<Object>, Disposable {
      final MaybeDelaySubscriptionOtherPublisher.DelayMaybeObserver<T> main;
      MaybeSource<T> source;
      Subscription upstream;

      OtherSubscriber(MaybeObserver<? super T> actual, MaybeSource<T> source) {
         this.main = new MaybeDelaySubscriptionOtherPublisher.DelayMaybeObserver<>(actual);
         this.source = source;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.main.downstream.onSubscribe(this);
            s.request(Long.MAX_VALUE);
         }
      }

      public void onNext(Object t) {
         if (this.upstream != SubscriptionHelper.CANCELLED) {
            this.upstream.cancel();
            this.upstream = SubscriptionHelper.CANCELLED;
            this.subscribeNext();
         }
      }

      public void onError(Throwable t) {
         if (this.upstream != SubscriptionHelper.CANCELLED) {
            this.upstream = SubscriptionHelper.CANCELLED;
            this.main.downstream.onError(t);
         } else {
            RxJavaPlugins.onError(t);
         }
      }

      public void onComplete() {
         if (this.upstream != SubscriptionHelper.CANCELLED) {
            this.upstream = SubscriptionHelper.CANCELLED;
            this.subscribeNext();
         }
      }

      void subscribeNext() {
         MaybeSource<T> src = this.source;
         this.source = null;
         src.subscribe(this.main);
      }

      @Override
      public boolean isDisposed() {
         return DisposableHelper.isDisposed(this.main.get());
      }

      @Override
      public void dispose() {
         this.upstream.cancel();
         this.upstream = SubscriptionHelper.CANCELLED;
         DisposableHelper.dispose(this.main);
      }
   }
}
