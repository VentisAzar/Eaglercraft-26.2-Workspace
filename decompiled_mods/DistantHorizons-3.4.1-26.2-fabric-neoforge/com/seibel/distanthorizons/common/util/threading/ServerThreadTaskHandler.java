package com.seibel.distanthorizons.common.util.threading;

import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftSharedWrapper;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Supplier;

public class ServerThreadTaskHandler {
   public static final ServerThreadTaskHandler INSTANCE = new ServerThreadTaskHandler();
   private static final long TICK_TARGET_NANO = 50000000L;
   private static final long TICK_RESERVE_NANO = 25000000L;
   private static final long MAX_BUDGET_NANO = 35000000L;
   private static final long FALLBACK_BUDGET_NANO = 15000000L;
   private static final long TICK_START_NOT_SET = Long.MIN_VALUE;
   private final ConcurrentLinkedQueue<ServerThreadTaskHandler.QueuedTask<?>> deferrableTaskQueue = new ConcurrentLinkedQueue<>();
   private final ConcurrentLinkedQueue<ServerThreadTaskHandler.QueuedTask<?>> essentialTaskQueue = new ConcurrentLinkedQueue<>();
   private IMinecraftSharedWrapper mcSharedWrapper = null;
   private volatile boolean isShutdown;
   private volatile long tickStartNano = Long.MIN_VALUE;

   private ServerThreadTaskHandler() {
   }

   public <T> CompletableFuture<T> queueTask(Supplier<T> task) {
      return this.addTask(this.deferrableTaskQueue, task);
   }

   public <T> CompletableFuture<T> queueEssentialTask(Supplier<T> task) {
      return this.addTask(this.essentialTaskQueue, task);
   }

   private <T> CompletableFuture<T> addTask(ConcurrentLinkedQueue<ServerThreadTaskHandler.QueuedTask<?>> taskQueue, Supplier<T> task) {
      CompletableFuture<T> future = new CompletableFuture<>();
      if (this.isShutdown) {
         cancelFuture(future);
         return future;
      }

      ServerThreadTaskHandler.QueuedTask<T> queuedTask = new ServerThreadTaskHandler.QueuedTask<>(task, future);
      taskQueue.add(queuedTask);
      if (this.isShutdown && taskQueue.remove(queuedTask)) {
         cancelFuture(future);
      }

      return future;
   }

   public void onTickStart() {
      this.tickStartNano = System.nanoTime();
   }

   public void runTasks() {
      long deadlineNano = this.deadlineForTickNano(this.tickStartNano);
      this.tickStartNano = Long.MIN_VALUE;
      if (runQueueUntilDeadline(this.essentialTaskQueue, deadlineNano)) {
         if (!this.deferrableTaskQueue.isEmpty()) {
            if (!this.deferrableTasksCanRun()) {
               ServerThreadTaskHandler.QueuedTask<?> queuedTask = this.deferrableTaskQueue.poll();
               if (queuedTask != null) {
                  queuedTask.run();
               }
            } else {
               runQueueUntilDeadline(this.deferrableTaskQueue, deadlineNano);
            }
         }
      }
   }

   private long deadlineForTickNano(long currentTickStartNano) {
      long nowNano = System.nanoTime();
      if (currentTickStartNano == Long.MIN_VALUE) {
         return nowNano + 15000000L;
      }

      long tickDeadlineNano = currentTickStartNano + 50000000L - 25000000L;
      long maxBudgetDeadlineNano = nowNano + 35000000L;
      return Math.min(tickDeadlineNano, maxBudgetDeadlineNano);
   }

   private boolean deferrableTasksCanRun() {
      return !Config.Common.WorldGenerator.limitIfServerUnhealthy.get() ? true : this.mcSharedWrapper == null || this.mcSharedWrapper.isServerThreadHealthy();
   }

   private static boolean runQueueUntilDeadline(ConcurrentLinkedQueue<ServerThreadTaskHandler.QueuedTask<?>> taskQueue, long deadlineNano) {
      ServerThreadTaskHandler.QueuedTask<?> queuedTask;
      while ((queuedTask = taskQueue.poll()) != null) {
         queuedTask.run();
         if (System.nanoTime() >= deadlineNano) {
            return false;
         }
      }

      return true;
   }

   public void cancelPendingTasks() {
      this.isShutdown = true;
      cancelQueuedTasks(this.essentialTaskQueue);
      cancelQueuedTasks(this.deferrableTaskQueue);
   }

   public void reset() {
      this.isShutdown = false;
      this.tickStartNano = Long.MIN_VALUE;
      if (this.mcSharedWrapper == null) {
         this.mcSharedWrapper = SingletonInjector.INSTANCE.get(IMinecraftSharedWrapper.class);
      }
   }

   private static void cancelQueuedTasks(ConcurrentLinkedQueue<ServerThreadTaskHandler.QueuedTask<?>> taskQueue) {
      ServerThreadTaskHandler.QueuedTask<?> queuedTask;
      while ((queuedTask = taskQueue.poll()) != null) {
         cancelFuture(queuedTask.future);
      }
   }

   private static void cancelFuture(CompletableFuture<?> future) {
      future.completeExceptionally(new CancellationException("The Minecraft server stopped before the queued task could run."));
   }

   private static class QueuedTask<T> {
      private final Supplier<T> task;
      private final CompletableFuture<T> future;

      private QueuedTask(Supplier<T> task, CompletableFuture<T> future) {
         this.task = task;
         this.future = future;
      }

      private void run() {
         try {
            this.future.complete(this.task.get());
         } catch (Throwable throwable) {
            this.future.completeExceptionally(throwable);
         }
      }
   }
}
