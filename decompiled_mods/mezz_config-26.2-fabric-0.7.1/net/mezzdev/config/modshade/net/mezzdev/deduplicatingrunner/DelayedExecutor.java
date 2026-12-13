package net.mezzdev.config.modshade.net.mezzdev.deduplicatingrunner;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class DelayedExecutor implements DelayedTaskScheduler, AutoCloseable {
   private static final Logger LOGGER = Logger.getLogger(DelayedExecutor.class.getName());
   private static final String DEFAULT_THREAD_NAME_PREFIX = "DeduplicatingRunner Delayed Executor";
   private final ScheduledExecutorService service;
   private final Duration shutdownTimeout;
   private final Set<DelayedExecutor.ScheduledTask> scheduledTasks = ConcurrentHashMap.newKeySet();
   private final AtomicBoolean shutdown = new AtomicBoolean(false);

   public DelayedExecutor(Duration shutdownTimeout) {
      this(shutdownTimeout, "DeduplicatingRunner Delayed Executor");
   }

   public DelayedExecutor(Duration shutdownTimeout, String threadNamePrefix) {
      this(shutdownTimeout, createDefaultService(threadNamePrefix));
   }

   public DelayedExecutor(Duration shutdownTimeout, ScheduledExecutorService service) {
      this.shutdownTimeout = Objects.requireNonNull(shutdownTimeout, "shutdownTimeout");
      this.service = Objects.requireNonNull(service, "service");
   }

   static ScheduledThreadPoolExecutor createDefaultService(String threadNamePrefix) {
      Objects.requireNonNull(threadNamePrefix, "threadNamePrefix");
      ScheduledThreadPoolExecutor service = new ScheduledThreadPoolExecutor(1, createThreadFactory(threadNamePrefix));
      service.setRemoveOnCancelPolicy(true);
      service.setExecuteExistingDelayedTasksAfterShutdownPolicy(false);
      return service;
   }

   private static ThreadFactory createThreadFactory(final String threadNamePrefix) {
      final AtomicInteger threadNumber = new AtomicInteger(1);
      return new ThreadFactory() {
         @Override
         public Thread newThread(Runnable command) {
            Thread thread = new Thread(command, threadNamePrefix + " " + threadNumber.getAndIncrement());
            thread.setDaemon(true);
            return thread;
         }
      };
   }

   @Override
   public Future<?> schedule(Runnable command, Duration delay) {
      Objects.requireNonNull(command, "command");
      Objects.requireNonNull(delay, "delay");
      if (this.isShutdown()) {
         return runImmediately(command);
      }

      DelayedExecutor.ScheduledTask scheduledTask = new DelayedExecutor.ScheduledTask(command);
      this.scheduledTasks.add(scheduledTask);

      try {
         Future<?> future = this.service.schedule(scheduledTask, toDelayNanos(delay), TimeUnit.NANOSECONDS);
         scheduledTask.setFuture(future);
         DelayedExecutor.TrackedFuture trackedFuture = new DelayedExecutor.TrackedFuture(scheduledTask);
         if (this.isShutdown()) {
            this.flushScheduledTask(scheduledTask);
         }

         return trackedFuture;
      } catch (RejectedExecutionException e) {
         this.scheduledTasks.remove(scheduledTask);
         if (this.isShutdown()) {
            return runImmediately(command);
         } else {
            throw e;
         }
      } catch (RuntimeException e) {
         this.scheduledTasks.remove(scheduledTask);
         throw e;
      }
   }

   public void shutdown() {
      if (this.shutdown.compareAndSet(false, true)) {
         this.runScheduledTasksImmediately();
         this.service.shutdown();

         try {
            if (!this.service.awaitTermination(this.shutdownTimeout.toMillis(), TimeUnit.MILLISECONDS)) {
               this.forceShutdown("Timed out waiting for delayed tasks to finish.");
            }
         } catch (InterruptedException ignored) {
            this.forceShutdown("Interrupted while waiting for delayed tasks to finish.");
            Thread.currentThread().interrupt();
         }
      }
   }

   @Override
   public void close() {
      this.shutdown();
   }

   private boolean isShutdown() {
      return this.shutdown.get() || this.service.isShutdown();
   }

   private void runScheduledTasksImmediately() {
      for (DelayedExecutor.ScheduledTask scheduledTask : new ArrayList<>(this.scheduledTasks)) {
         this.flushScheduledTask(scheduledTask);
      }
   }

   private void flushScheduledTask(DelayedExecutor.ScheduledTask scheduledTask) {
      if (this.scheduledTasks.remove(scheduledTask)) {
         if (scheduledTask.claimForShutdown()) {
            this.runScheduledTaskDuringShutdown(scheduledTask);
         }
      }
   }

   private void runScheduledTaskDuringShutdown(DelayedExecutor.ScheduledTask scheduledTask) {
      try {
         scheduledTask.command().run();
         scheduledTask.completion().complete(null);
      } catch (Throwable e) {
         scheduledTask.completion().completeExceptionally(e);
         LOGGER.log(Level.SEVERE, "Failed to execute delayed task during shutdown.", e);
      }
   }

   private void forceShutdown(String message) {
      List<Runnable> droppedTasks = this.service.shutdownNow();
      if (droppedTasks.isEmpty()) {
         LOGGER.log(Level.SEVERE, message + " Forcing shutdown.");
      } else {
         LOGGER.log(Level.SEVERE, message + " Forcing shutdown. " + droppedTasks.size() + " delayed tasks never started.");
      }
   }

   private static Future<?> runImmediately(Runnable command) {
      CompletableFuture<Void> future = new CompletableFuture<>();

      try {
         command.run();
         future.complete(null);
      } catch (RuntimeException | LinkageError e) {
         future.completeExceptionally(e);
      }

      return future;
   }

   private static long toDelayNanos(Duration delay) {
      if (!delay.isNegative() && !delay.isZero()) {
         try {
            return delay.toNanos();
         } catch (ArithmeticException e) {
            return Long.MAX_VALUE;
         }
      } else {
         return 0L;
      }
   }

   private final class ScheduledTask implements Runnable {
      private final Runnable command;
      private final CompletableFuture<Void> completion = new CompletableFuture<>();
      private final AtomicBoolean claimed = new AtomicBoolean(false);
      private volatile Future<?> future;

      private ScheduledTask(Runnable command) {
         this.command = command;
      }

      @Override
      public void run() {
         if (this.claimed.compareAndSet(false, true)) {
            try {
               this.command.run();
               this.completion.complete(null);
            } catch (RuntimeException | Error e) {
               this.completion.completeExceptionally(e);
               throw e;
            } finally {
               DelayedExecutor.this.scheduledTasks.remove(this);
            }
         }
      }

      public Runnable command() {
         return this.command;
      }

      public CompletableFuture<Void> completion() {
         return this.completion;
      }

      public void setFuture(Future<?> future) {
         this.future = future;
         if (this.claimed.get() && !future.isDone()) {
            future.cancel(false);
         }
      }

      public boolean cancel(boolean mayInterruptIfRunning) {
         if (!this.claimed.compareAndSet(false, true)) {
            return false;
         }

         DelayedExecutor.this.scheduledTasks.remove(this);
         Future<?> currentFuture = Objects.requireNonNull(this.future, "future");
         currentFuture.cancel(mayInterruptIfRunning);
         this.completion.cancel(false);
         return true;
      }

      public boolean claimForShutdown() {
         if (!this.claimed.compareAndSet(false, true)) {
            return false;
         }

         Future<?> currentFuture = this.future;
         if (currentFuture != null) {
            if (currentFuture.isCancelled()) {
               this.completion.cancel(false);
               return false;
            }

            currentFuture.cancel(false);
         }

         return true;
      }
   }

   private final class TrackedFuture implements Future<Void> {
      private final CompletableFuture<Void> delegate;
      private final DelayedExecutor.ScheduledTask scheduledTask;

      private TrackedFuture(DelayedExecutor.ScheduledTask scheduledTask) {
         this.delegate = scheduledTask.completion();
         this.scheduledTask = scheduledTask;
      }

      @Override
      public boolean cancel(boolean mayInterruptIfRunning) {
         return this.scheduledTask.cancel(mayInterruptIfRunning);
      }

      @Override
      public boolean isCancelled() {
         return this.delegate.isCancelled();
      }

      @Override
      public boolean isDone() {
         return this.delegate.isDone();
      }

      public Void get() throws InterruptedException, ExecutionException {
         return this.delegate.get();
      }

      public Void get(long timeout, TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException {
         return this.delegate.get(timeout, unit);
      }
   }
}
