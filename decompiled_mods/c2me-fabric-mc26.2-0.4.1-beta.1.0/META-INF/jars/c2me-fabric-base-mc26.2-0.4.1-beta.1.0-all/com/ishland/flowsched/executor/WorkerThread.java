package com.ishland.flowsched.executor;

import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WorkerThread extends Thread {
   private static final Logger LOGGER = LoggerFactory.getLogger("FlowSched Executor Worker Thread");
   private final ExecutorManager executorManager;
   private volatile boolean shutdown = false;

   public WorkerThread(ExecutorManager executorManager) {
      this.executorManager = executorManager;
   }

   @Override
   public void run() {
      while (true) {
         this.executorManager.waitObj.acquireUninterruptibly();
         if (this.shutdown) {
            return;
         }

         while (!this.shutdown && !this.pollTasks()) {
            Thread.onSpinWait();
         }
      }
   }

   private boolean pollTasks() {
      Task task = this.executorManager.doDequeue();
      if (task == null) {
         return false;
      }

      if (task == Task.TOMBSTONE) {
         return true;
      }

      if (!this.executorManager.tryLock(task)) {
         return true;
      }

      try {
         AtomicBoolean released = new AtomicBoolean(false);

         try {
            task.run(() -> {
               if (released.compareAndSet(false, true)) {
                  this.executorManager.releaseLocks(task);
               }
            });
         } catch (Throwable var7) {
            Throwable t = var7;

            try {
               if (released.compareAndSet(false, true)) {
                  this.executorManager.releaseLocks(task);
               }
            } catch (Throwable t1) {
               var7.addSuppressed(t1);
               LOGGER.error("Exception thrown while releasing locks", var7);
            }

            try {
               task.propagateException(t);
            } catch (Throwable t1) {
               var7.addSuppressed(t1);
               LOGGER.error("Exception thrown while propagating exception", var7);
            }
         }

         return true;
      } catch (Throwable t) {
         LOGGER.error("Exception thrown while executing task", t);
         return true;
      }
   }

   public void shutdown() {
      this.shutdown = true;
   }
}
