package io.reactivex.rxjava3.internal.schedulers;

import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.functions.Functions;
import io.reactivex.rxjava3.schedulers.SchedulerRunnableIntrospection;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;
import java.util.concurrent.atomic.AtomicReference;

abstract class AbstractDirectTask extends AtomicReference<Future<?>> implements Disposable, SchedulerRunnableIntrospection {
   private static final long serialVersionUID = 1811839108042568751L;
   protected final Runnable runnable;
   protected final boolean interruptOnCancel;
   protected Thread runner;
   protected static final FutureTask<Void> FINISHED = new FutureTask<>(Functions.EMPTY_RUNNABLE, null);
   protected static final FutureTask<Void> DISPOSED = new FutureTask<>(Functions.EMPTY_RUNNABLE, null);

   AbstractDirectTask(Runnable runnable, boolean interruptOnCancel) {
      this.runnable = runnable;
      this.interruptOnCancel = interruptOnCancel;
   }

   @Override
   public final void dispose() {
      Future<?> f = this.get();
      if (f != FINISHED && f != DISPOSED && this.compareAndSet(f, DISPOSED) && f != null) {
         this.cancelFuture(f);
      }
   }

   @Override
   public final boolean isDisposed() {
      Future<?> f = this.get();
      return f == FINISHED || f == DISPOSED;
   }

   public final void setFuture(Future<?> future) {
      while (true) {
         Future<?> f = this.get();
         if (f != FINISHED) {
            if (f == DISPOSED) {
               this.cancelFuture(future);
            } else if (!this.compareAndSet(f, future)) {
               continue;
            }
         }

         return;
      }
   }

   private void cancelFuture(Future<?> future) {
      if (this.runner == Thread.currentThread()) {
         future.cancel(false);
      } else {
         future.cancel(this.interruptOnCancel);
      }
   }

   @Override
   public Runnable getWrappedRunnable() {
      return this.runnable;
   }

   @Override
   public String toString() {
      Future<?> f = this.get();
      String status;
      if (f == FINISHED) {
         status = "Finished";
      } else if (f == DISPOSED) {
         status = "Disposed";
      } else {
         Thread r = this.runner;
         if (r != null) {
            status = "Running on " + this.runner;
         } else {
            status = "Waiting";
         }
      }

      return this.getClass().getSimpleName() + "[" + status + "]";
   }
}
