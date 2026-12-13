package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.subscriptions.DeferredScalarSubscription;
import org.reactivestreams.Subscriber;

public final class SingleToFlowable<T> extends Flowable<T> {
   final SingleSource<? extends T> source;

   public SingleToFlowable(SingleSource<? extends T> source) {
      this.source = source;
   }

   @Override
   public void subscribeActual(final Subscriber<? super T> s) {
      this.source.subscribe(new SingleToFlowable.SingleToFlowableObserver<>(s));
   }

   static final class SingleToFlowableObserver<T> extends DeferredScalarSubscription<T> implements SingleObserver<T> {
      private static final long serialVersionUID = 187782011903685568L;
      Disposable upstream;

      SingleToFlowableObserver(Subscriber<? super T> downstream) {
         super(downstream);
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onSuccess(T value) {
         this.complete(value);
      }

      @Override
      public void onError(Throwable e) {
         this.downstream.onError(e);
      }

      @Override
      public void cancel() {
         super.cancel();
         this.upstream.dispose();
      }
   }
}
