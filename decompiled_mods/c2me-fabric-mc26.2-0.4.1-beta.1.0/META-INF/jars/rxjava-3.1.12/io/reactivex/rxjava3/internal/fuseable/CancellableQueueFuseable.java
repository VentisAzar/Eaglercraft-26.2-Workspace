package io.reactivex.rxjava3.internal.fuseable;

public final class CancellableQueueFuseable<T> extends AbstractEmptyQueueFuseable<T> {
   volatile boolean disposed;

   @Override
   public void cancel() {
      this.disposed = true;
   }

   @Override
   public void dispose() {
      this.disposed = true;
   }

   @Override
   public boolean isDisposed() {
      return this.disposed;
   }
}
