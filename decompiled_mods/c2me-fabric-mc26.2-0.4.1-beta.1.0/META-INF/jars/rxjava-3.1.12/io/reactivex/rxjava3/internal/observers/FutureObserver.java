package io.reactivex.rxjava3.internal.observers;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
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

public final class FutureObserver<T> extends CountDownLatch implements Observer<T>, Future<T>, Disposable {
   T value;
   Throwable error;
   final AtomicReference<Disposable> upstream = new AtomicReference<>();

   public FutureObserver() {
      super(1);
   }

   @Override
   public boolean cancel(boolean mayInterruptIfRunning) {
      while (true) {
         Disposable a = this.upstream.get();
         if (a != this && a != DisposableHelper.DISPOSED) {
            if (!this.upstream.compareAndSet(a, DisposableHelper.DISPOSED)) {
               continue;
            }

            if (a != null) {
               a.dispose();
            }

            this.countDown();
            return true;
         }

         return false;
      }
   }

   @Override
   public boolean isCancelled() {
      return DisposableHelper.isDisposed(this.upstream.get());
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
   public void onSubscribe(Disposable d) {
      DisposableHelper.setOnce(this.upstream, d);
   }

   @Override
   public void onNext(T t) {
      if (this.value != null) {
         this.upstream.get().dispose();
         this.onError(new IndexOutOfBoundsException("More than one element received"));
      } else {
         this.value = t;
      }
   }

   @Override
   public void onError(Throwable t) {
      if (this.error == null) {
         Disposable a = this.upstream.get();
         if (a != this && a != DisposableHelper.DISPOSED && this.upstream.compareAndSet(a, this)) {
            this.error = t;
            this.countDown();
            return;
         }
      }

      RxJavaPlugins.onError(t);
   }

   @Override
   public void onComplete() {
      if (this.value == null) {
         this.onError(new NoSuchElementException("The source is empty"));
      } else {
         Disposable a = this.upstream.get();
         if (a != this && a != DisposableHelper.DISPOSED) {
            if (this.upstream.compareAndSet(a, this)) {
               this.countDown();
            }
         }
      }
   }

   @Override
   public void dispose() {
   }

   @Override
   public boolean isDisposed() {
      return this.isDone();
   }
}
