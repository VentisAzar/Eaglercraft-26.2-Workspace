package com.ishland.flowsched.executor;

import com.ishland.flowsched.util.Assertions;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.Executor;
import java.util.concurrent.Semaphore;
import java.util.function.Consumer;

public class ExecutorManager {
   private final BucketTaskPriorityQueue globalWorkQueue;
   private final ConcurrentMap<LockToken, ExecutorManager.FreeableTaskList> lockListeners = new ConcurrentHashMap<>();
   private final WorkerThread[] workerThreads;
   public final Semaphore waitObj = new Semaphore(0);

   public ExecutorManager(int workerThreadCount) {
      this(workerThreadCount, thread -> {});
   }

   public ExecutorManager(int workerThreadCount, Consumer<Thread> threadInitializer) {
      this(workerThreadCount, threadInitializer, 64);
   }

   public ExecutorManager(int workerThreadCount, Consumer<Thread> threadInitializer, int priorityCount) {
      this.globalWorkQueue = new BucketTaskPriorityQueue(priorityCount);
      this.workerThreads = new WorkerThread[workerThreadCount];

      for (int i = 0; i < workerThreadCount; i++) {
         WorkerThread thread = new WorkerThread(this);
         threadInitializer.accept(thread);
         thread.start();
         this.workerThreads[i] = thread;
      }
   }

   boolean tryLock(Task task) {
      label45:
      while (true) {
         LockToken[] lockTokens = task.lockTokens();
         if (lockTokens.length == 0) {
            return true;
         }

         ExecutorManager.FreeableTaskList listenerSet = new ExecutorManager.FreeableTaskList();

         for (int i = 0; i < lockTokens.length; i++) {
            LockToken token = lockTokens[i];
            ExecutorManager.FreeableTaskList present = this.lockListeners.putIfAbsent(token, listenerSet);
            if (present != null) {
               for (int j = 0; j < i; j++) {
                  this.lockListeners.remove(lockTokens[j], listenerSet);
               }

               this.callListeners(listenerSet);
               synchronized (present) {
                  if (present.freed) {
                     continue label45;
                  }

                  present.add(task);
                  return false;
               }
            }
         }

         return true;
      }
   }

   void releaseLocks(Task task) {
      ExecutorManager.FreeableTaskList expectedListeners = null;

      for (LockToken token : task.lockTokens()) {
         ExecutorManager.FreeableTaskList listeners = this.lockListeners.remove(token);
         if (listeners == null) {
            throw new IllegalStateException("Lock token " + token + " is not locked");
         }

         if (expectedListeners == null) {
            expectedListeners = listeners;
         } else {
            Assertions.assertTrue(expectedListeners == listeners, "Inconsistent lock listeners");
         }
      }

      if (expectedListeners != null) {
         this.callListeners(expectedListeners);
      }
   }

   private void callListeners(ExecutorManager.FreeableTaskList listeners) {
      synchronized (listeners) {
         listeners.freed = true;
         if (!listeners.isEmpty()) {
            ObjectListIterator var3 = listeners.iterator();

            while (var3.hasNext()) {
               Task listener = (Task)var3.next();
               listener.reset();
               this.reschedule0(listener, listener.pendingPriority);
            }
         }
      }
   }

   Task doDequeue() {
      return this.globalWorkQueue.dequeue();
   }

   public void shutdown() {
      for (WorkerThread workerThread : this.workerThreads) {
         workerThread.shutdown();
      }

      this.waitObj.release(this.workerThreads.length * 128);
   }

   public void schedule(Task task, int priority) {
      this.reschedule0(task, priority);
   }

   private void reschedule0(Task task, int priority) {
      task.pendingPriority = priority;
      if (this.globalWorkQueue.requeue(task, priority)) {
         this.waitObj.release(1);
      }
   }

   public void schedule(Runnable runnable, int priority) {
      this.schedule(new SimpleTask(runnable), priority);
   }

   public Executor executor(int priority) {
      return runnable -> this.schedule(runnable, priority);
   }

   public void changePriority(Task task, int priority) {
      this.reschedule0(task, priority);
   }

   private static class FreeableTaskList extends ReferenceArrayList<Task> {
      private boolean freed = false;
   }
}
