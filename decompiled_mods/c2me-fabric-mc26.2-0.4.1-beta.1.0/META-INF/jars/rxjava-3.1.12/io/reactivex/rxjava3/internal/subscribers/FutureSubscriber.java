package io.reactivex.rxjava3.internal.subscribers;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.BlockingHelper;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.NoSuchElementException;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Subscription;

public final class FutureSubscriber<T> extends CountDownLatch implements FlowableSubscriber<T>, Future<T>, Subscription {
   T value;
   Throwable error;
   final AtomicReference<Subscription> upstream = new AtomicReference<>();

   public FutureSubscriber() {
      super(1);
   }

   @Override
   public boolean cancel(boolean mayInterruptIfRunning) {
      while (true) {
         Subscription a = this.upstream.get();
         if (a != this && a != SubscriptionHelper.CANCELLED) {
            if (!this.upstream.compareAndSet(a, SubscriptionHelper.CANCELLED)) {
               continue;
            }

            if (a != null) {
               a.cancel();
            }

            this.countDown();
            return true;
         }

         return false;
      }
   }

   @Override
   public boolean isCancelled() {
      return this.upstream.get() == SubscriptionHelper.CANCELLED;
   }

   @Override
   public boolean isDone() {
      return this.getCount() == 0L;
   }

   @Override
   public T get() throws InterruptedException, ExecutionException {
      if (this.getCount() != 0L) {
         BlockingHelper.verifyNonBlocking();
         this.await();
      }

      if (this.isCancelled()) {
         throw new CancellationException();
      } else {
         Throwable ex = this.error;
         if (ex != null) {
            throw new ExecutionException(ex);
         } else {
            return this.value;
         }
      }
   }

   @Override
   public T get(long timeout, @NonNull TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException {
      if (this.getCount() != 0L) {
         BlockingHelper.verifyNonBlocking();
         if (!this.await(timeout, unit)) {
            throw new TimeoutException(ExceptionHelper.timeoutMessage(timeout, unit));
         }
      }

      if (this.isCancelled()) {
         throw new CancellationException();
      } else {
         Throwable ex = this.error;
         if (ex != null) {
            throw new ExecutionException(ex);
         } else {
            return this.value;
         }
      }
   }

   @Override
   public void onSubscribe(Subscription s) {
      SubscriptionHelper.setOnce(this.upstream, s, Long.MAX_VALUE);
   }

   public void onNext(T t) {
      if (this.value != null) {
         this.upstream.get().cancel();
         this.onError(new IndexOutOfBoundsException("More than one element received"));
      } else {
         this.value = t;
      }
   }

   public void onError(Throwable t) {
      if (this.error == null) {
         Subscription a = this.upstream.get();
         if (a != this && a != SubscriptionHelper.CANCELLED && this.upstream.compareAndSet(a, this)) {
            this.error = t;
            this.countDown();
            return;
         }
      }

      RxJavaPlugins.onError(t);
   }

   public void onComplete() {
      if (this.value == null) {
         this.onError(new NoSuchElementException("The source is empty"));
      } else {
         Subscription a = this.upstream.get();
         if (a != this && a != SubscriptionHelper.CANCELLED) {
            if (this.upstream.compareAndSet(a, this)) {
               this.countDown();
            }
         }
      }
   }

   public void cancel() {
   }

   public void request(long n) {
   }
}
