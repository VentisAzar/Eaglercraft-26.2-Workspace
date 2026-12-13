package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.CompletableSource;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableConcatWithCompletable<T> extends AbstractFlowableWithUpstream<T, T> {
   final CompletableSource other;

   public FlowableConcatWithCompletable(Flowable<T> source, CompletableSource other) {
      super(source);
      this.other = other;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      this.source.subscribe(new FlowableConcatWithCompletable.ConcatWithSubscriber<>(s, this.other));
   }

   static final class ConcatWithSubscriber<T> extends AtomicReference<Disposable> implements FlowableSubscriber<T>, CompletableObserver, Subscription {
      private static final long serialVersionUID = -7346385463600070225L;
      final Subscriber<? super T> downstream;
      Subscription upstream;
      CompletableSource other;
      boolean inCompletable;

      ConcatWithSubscriber(Subscriber<? super T> actual, CompletableSource other) {
         this.downstream = actual;
         this.other = other;
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onSubscribe(Disposable d) {
         DisposableHelper.setOnce(this, d);
      }

      public void onNext(T t) {
         this.downstream.onNext(t);
      }

      @Override
      public void onError(Throwable t) {
         this.downstream.onError(t);
      }

      @Override
      public void onComplete() {
         if (this.inCompletable) {
            this.downstream.onComplete();
         } else {
            this.inCompletable = true;
            this.upstream = SubscriptionHelper.CANCELLED;
            CompletableSource cs = this.other;
            this.other = null;
            cs.subscribe(this);
         }
      }

      public void request(long n) {
         this.upstream.request(n);
      }

      public void cancel() {
         this.upstream.cancel();
         DisposableHelper.dispose(this);
      }
   }
}
