package io.reactivex.rxjava3.internal.observers;

import io.reactivex.rxjava3.operators.QueueDisposable;

public abstract class BasicQueueDisposable<T> implements QueueDisposable<T> {
   @Override
   public final boolean offer(T e) {
      throw new UnsupportedOperationException("Should not be called");
   }

   @Override
   public final boolean offer(T v1, T v2) {
      throw new UnsupportedOperationException("Should not be called");
   }
}
