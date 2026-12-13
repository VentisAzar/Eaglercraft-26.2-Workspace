package com.ishland.flowsched.executor;

import java.lang.invoke.VarHandle;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicIntegerArray;

public class BucketTaskPriorityQueue {
   private final AtomicIntegerArray taskCount;
   private final ConcurrentLinkedQueue<Task>[] priorities;

   public BucketTaskPriorityQueue(int priorityCount) {
      this.taskCount = new AtomicIntegerArray(priorityCount);
      this.priorities = new ConcurrentLinkedQueue[priorityCount];

      for (int i = 0; i < priorityCount; i++) {
         this.priorities[i] = new ConcurrentLinkedQueue<>();
      }

      VarHandle.fullFence();
   }

   private void enqueue0(Task element, int priority) {
      this.priorities[priority].add(element);
      this.taskCount.incrementAndGet(priority);
   }

   public Task dequeue() {
      for (int i = 0; i < this.priorities.length; i++) {
         if (this.taskCount.get(i) != 0) {
            ConcurrentLinkedQueue<Task> queue = this.priorities[i];
            Task element = queue.poll();
            if (element != null) {
               if (!element.pollAtPriority(i)) {
                  element = Task.TOMBSTONE;
               }

               this.taskCount.decrementAndGet(i);
               return element;
            }
         }
      }

      return null;
   }

   public boolean requeue(Task task, int priority) {
      if (priority >= 0 && priority < this.priorities.length) {
         task.pendingPriority = priority;
         if (task.changePriority(priority)) {
            this.enqueue0(task, priority);
            return true;
         } else {
            return false;
         }
      } else {
         throw new IllegalArgumentException("Priority out of range");
      }
   }

   public int size() {
      int estimate = 0;

      for (int i = 0; i < this.priorities.length; i++) {
         estimate += this.taskCount.get(i);
      }

      return estimate;
   }
}
