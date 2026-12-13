package io.reactivex.rxjava3.internal.fuseable;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.operators.QueueDisposable;
import io.reactivex.rxjava3.operators.QueueSubscription;

public abstract class AbstractEmptyQueueFuseable<T> implements QueueSubscription<T>, QueueDisposable<T> {
   @Override
   public final int requestFusion(int mode) {
      return mode & 2;
   }

   @Override
   public final boolean offer(@NonNull T value) {
      throw new UnsupportedOperationException("Should not be called!");
   }

   @Override
   public final boolean offer(@NonNull T v1, @NonNull T v2) {
      throw new UnsupportedOperationException("Should not be called!");
   }

   @Override
   public final T poll() throws Throwable {
      return null;
   }

   @Override
   public final boolean isEmpty() {
      return true;
   }

   @Override
   public final void clear() {
   }

   public final void request(long n) {
   }

   public void cancel() {
   }

   @Override
   public void dispose() {
   }

   @Override
   public boolean isDisposed() {
      return false;
   }
}
