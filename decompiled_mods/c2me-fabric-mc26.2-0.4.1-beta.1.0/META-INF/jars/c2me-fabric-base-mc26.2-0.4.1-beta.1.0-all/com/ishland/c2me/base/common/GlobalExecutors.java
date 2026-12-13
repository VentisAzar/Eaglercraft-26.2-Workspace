package com.ishland.c2me.base.common;

import com.ishland.c2me.base.ModuleEntryPoint;
import com.ishland.c2me.base.common.scheduler.SingleThreadExecutor;
import com.ishland.flowsched.executor.ExecutorManager;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;

public class GlobalExecutors {
   public static final int GLOBAL_EXECUTOR_PARALLELISM = (int)ModuleEntryPoint.globalExecutorParallelism;
   private static final AtomicInteger prioritizedSchedulerCounter = new AtomicInteger(0);
   public static final ExecutorManager prioritizedScheduler = new ExecutorManager(GLOBAL_EXECUTOR_PARALLELISM, threadx -> {
      threadx.setDaemon(true);
      threadx.setPriority(Math.max(1, Math.min(10, (int)ModuleEntryPoint.threadPoolPriority)));
      threadx.setName("c2me-worker-%d".formatted(prioritizedSchedulerCounter.getAndIncrement()));
   });
   public static final Executor asyncScheduler;

   static {
      SingleThreadExecutor thread = new SingleThreadExecutor();
      thread.setDaemon(true);
      thread.setName("c2me-sched");
      thread.start();
      asyncScheduler = thread;
   }
}
