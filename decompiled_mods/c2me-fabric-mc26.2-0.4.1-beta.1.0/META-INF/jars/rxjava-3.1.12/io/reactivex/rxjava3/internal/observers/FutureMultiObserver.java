package io.reactivex.rxjava3.internal.observers;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.util.BlockingHelper;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;

public final class FutureMultiObserver<T> extends CountDownLatch implements MaybeObserver<T>, SingleObserver<T>, CompletableObserver, Future<T>, Disposable {
   T value;
   Throwable error;
   final AtomicReference<Disposable> upstream = new AtomicReference<>();

   public FutureMultiObserver() {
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
   public void onSuccess(T t) {
      Disposable a = this.upstream.get();
      if (a != DisposableHelper.DISPOSED) {
         this.value = t;
         this.upstream.compareAndSet(a, this);
         this.countDown();
      }
   }

   @Override
   public void onError(Throwable t) {
      Disposable a;
      do {
         a = this.upstream.get();
         if (a == DisposableHelper.DISPOSED) {
            RxJavaPlugins.onError(t);
            return;
         }

         this.error = t;
      } while (!this.upstream.compareAndSet(a, this));

      this.countDown();
   }

   @Override
   public void onComplete() {
      Disposable a = this.upstream.get();
      if (a != DisposableHelper.DISPOSED) {
         this.upstream.compareAndSet(a, this);
         this.countDown();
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
