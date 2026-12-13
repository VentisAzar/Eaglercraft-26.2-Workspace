package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.subscribers.SinglePostCompleteSubscriber;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Subscriber;

public final class FlowableConcatWithMaybe<T> extends AbstractFlowableWithUpstream<T, T> {
   final MaybeSource<? extends T> other;

   public FlowableConcatWithMaybe(Flowable<T> source, MaybeSource<? extends T> other) {
      super(source);
      this.other = other;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      this.source.subscribe(new FlowableConcatWithMaybe.ConcatWithSubscriber<>(s, this.other));
   }

   static final class ConcatWithSubscriber<T> extends SinglePostCompleteSubscriber<T, T> implements MaybeObserver<T> {
      private static final long serialVersionUID = -7346385463600070225L;
      final AtomicReference<Disposable> otherDisposable;
      MaybeSource<? extends T> other;
      boolean inMaybe;

      ConcatWithSubscriber(Subscriber<? super T> actual, MaybeSource<? extends T> other) {
         super(actual);
         this.other = other;
         this.otherDisposable = new AtomicReference<>();
      }

      @Override
      public void onSubscribe(Disposable d) {
         DisposableHelper.setOnce(this.otherDisposable, d);
      }

      public void onNext(T t) {
         this.produced++;
         this.downstream.onNext(t);
      }

      @Override
      public void onError(Throwable t) {
         this.downstream.onError(t);
      }

      @Override
      public void onSuccess(T t) {
         this.complete(t);
      }

      @Override
      public void onComplete() {
         if (this.inMaybe) {
            this.downstream.onComplete();
         } else {
            this.inMaybe = true;
            this.upstream = SubscriptionHelper.CANCELLED;
            MaybeSource<? extends T> ms = this.other;
            this.other = null;
            ms.subscribe(this);
         }
      }

      @Override
      public void cancel() {
         super.cancel();
         DisposableHelper.dispose(this.otherDisposable);
      }
   }
}
