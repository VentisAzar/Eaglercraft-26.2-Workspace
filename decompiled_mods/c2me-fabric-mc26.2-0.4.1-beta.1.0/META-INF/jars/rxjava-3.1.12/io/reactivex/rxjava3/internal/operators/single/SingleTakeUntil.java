package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.CancellationException;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscription;

public final class SingleTakeUntil<T, U> extends Single<T> {
   final SingleSource<T> source;
   final Publisher<U> other;

   public SingleTakeUntil(SingleSource<T> source, Publisher<U> other) {
      this.source = source;
      this.other = other;
   }

   @Override
   protected void subscribeActual(SingleObserver<? super T> observer) {
      SingleTakeUntil.TakeUntilMainObserver<T> parent = new SingleTakeUntil.TakeUntilMainObserver<>(observer);
      observer.onSubscribe(parent);
      this.other.subscribe(parent.other);
      this.source.subscribe(parent);
   }

   static final class TakeUntilMainObserver<T> extends AtomicReference<Disposable> implements SingleObserver<T>, Disposable {
      private static final long serialVersionUID = -622603812305745221L;
      final SingleObserver<? super T> downstream;
      final SingleTakeUntil.TakeUntilOtherSubscriber other;

      TakeUntilMainObserver(SingleObserver<? super T> downstream) {
         this.downstream = downstream;
         this.other = new SingleTakeUntil.TakeUntilOtherSubscriber(this);
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this);
         this.other.dispose();
      }

      @Override
      public boolean isDisposed() {
         return DisposableHelper.isDisposed(this.get());
      }

      @Override
      public void onSubscribe(Disposable d) {
         DisposableHelper.setOnce(this, d);
      }

      @Override
      public void onSuccess(T value) {
         this.other.dispose();
         Disposable a = this.getAndSet(DisposableHelper.DISPOSED);
         if (a != DisposableHelper.DISPOSED) {
            this.downstream.onSuccess(value);
         }
      }

      @Override
      public void onError(Throwable e) {
         this.other.dispose();
         Disposable a = this.get();
         if (a != DisposableHelper.DISPOSED) {
            a = this.getAndSet(DisposableHelper.DISPOSED);
            if (a != DisposableHelper.DISPOSED) {
               this.downstream.onError(e);
               return;
            }
         }

         RxJavaPlugins.onError(e);
      }

      void otherError(Throwable e) {
         Disposable a = this.get();
         if (a != DisposableHelper.DISPOSED) {
            a = this.getAndSet(DisposableHelper.DISPOSED);
            if (a != DisposableHelper.DISPOSED) {
               if (a != null) {
                  a.dispose();
               }

               this.downstream.onError(e);
               return;
            }
         }

         RxJavaPlugins.onError(e);
      }
   }

   static final class TakeUntilOtherSubscriber extends AtomicReference<Subscription> implements FlowableSubscriber<Object> {
      private static final long serialVersionUID = 5170026210238877381L;
      final SingleTakeUntil.TakeUntilMainObserver<?> parent;

      TakeUntilOtherSubscriber(SingleTakeUntil.TakeUntilMainObserver<?> parent) {
         this.parent = parent;
      }

      @Override
      public void onSubscribe(Subscription s) {
         SubscriptionHelper.setOnce(this, s, Long.MAX_VALUE);
      }

      public void onNext(Object t) {
         if (SubscriptionHelper.cancel(this)) {
            this.parent.otherError(new CancellationException());
         }
      }

      public void onError(Throwable t) {
         this.parent.otherError(t);
      }

      public void onComplete() {
         if (this.get() != SubscriptionHelper.CANCELLED) {
            this.lazySet(SubscriptionHelper.CANCELLED);
            this.parent.otherError(new CancellationException());
         }
      }

      public void dispose() {
         SubscriptionHelper.cancel(this);
      }
   }
}
