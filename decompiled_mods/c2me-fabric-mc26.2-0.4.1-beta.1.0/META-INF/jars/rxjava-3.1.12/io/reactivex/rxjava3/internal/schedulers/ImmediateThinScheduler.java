package io.reactivex.rxjava3.internal.schedulers;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import java.util.concurrent.TimeUnit;

public final class ImmediateThinScheduler extends Scheduler {
   public static final Scheduler INSTANCE = new ImmediateThinScheduler();
   static final Scheduler.Worker WORKER = new ImmediateThinScheduler.ImmediateThinWorker();
   static final Disposable DISPOSED = Disposable.empty();

   private ImmediateThinScheduler() {
   }

   @NonNull
   @Override
   public Disposable scheduleDirect(@NonNull Runnable run) {
      run.run();
      return DISPOSED;
   }

   @NonNull
   @Override
   public Disposable scheduleDirect(@NonNull Runnable run, long delay, TimeUnit unit) {
      throw new UnsupportedOperationException("This scheduler doesn't support delayed execution");
   }

   @NonNull
   @Override
   public Disposable schedulePeriodicallyDirect(@NonNull Runnable run, long initialDelay, long period, TimeUnit unit) {
      throw new UnsupportedOperationException("This scheduler doesn't support periodic execution");
   }

   @NonNull
   @Override
   public Scheduler.Worker createWorker() {
      return WORKER;
   }

   static {
      DISPOSED.dispose();
   }

   static final class ImmediateThinWorker extends Scheduler.Worker {
      @Override
      public void dispose() {
      }

      @Override
      public boolean isDisposed() {
         return false;
      }

      @NonNull
      @Override
      public Disposable schedule(@NonNull Runnable run) {
         run.run();
         return ImmediateThinScheduler.DISPOSED;
      }

      @NonNull
      @Override
      public Disposable schedule(@NonNull Runnable run, long delay, @NonNull TimeUnit unit) {
         throw new UnsupportedOperationException("This scheduler doesn't support delayed execution");
      }

      @NonNull
      @Override
      public Disposable schedulePeriodically(@NonNull Runnable run, long initialDelay, long period, TimeUnit unit) {
         throw new UnsupportedOperationException("This scheduler doesn't support periodic execution");
      }
   }
}
