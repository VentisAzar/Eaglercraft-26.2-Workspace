package net.mezzdev.config.modshade.net.mezzdev.deduplicatingrunner;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.Future;

public final class DeduplicatingRunner {
   private final DelayedTaskScheduler scheduler;
   private final Duration delay;
   private Future<?> future;

   public DeduplicatingRunner(Duration delay, DelayedTaskScheduler scheduler) {
      this.delay = Objects.requireNonNull(delay, "delay");
      this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
   }

   public synchronized Future<?> run(Runnable runnable) {
      Objects.requireNonNull(runnable, "runnable");
      Future<?> pendingFuture = this.future;
      if (pendingFuture != null) {
         pendingFuture.cancel(false);
      }

      DeduplicatingRunner.ScheduledRun scheduledRun = new DeduplicatingRunner.ScheduledRun(runnable);
      Future<?> scheduledFuture = this.scheduler.schedule(scheduledRun, this.delay);
      scheduledRun.setFuture(scheduledFuture);
      this.future = scheduledFuture;
      if (scheduledFuture.isDone()) {
         this.clearFutureIfActive(scheduledFuture);
      }

      return scheduledFuture;
   }

   private synchronized void clearFutureIfActive(Future<?> completedFuture) {
      if (this.future == completedFuture) {
         this.future = null;
      }
   }

   private final class ScheduledRun implements Runnable {
      private final Runnable runnable;
      private Future<?> scheduledFuture;

      private ScheduledRun(Runnable runnable) {
         this.runnable = runnable;
      }

      @Override
      public void run() {
         try {
            this.runnable.run();
         } finally {
            Future<?> completedFuture = this.scheduledFuture;
            if (completedFuture != null) {
               DeduplicatingRunner.this.clearFutureIfActive(completedFuture);
            }
         }
      }

      private void setFuture(Future<?> scheduledFuture) {
         this.scheduledFuture = scheduledFuture;
      }
   }
}
