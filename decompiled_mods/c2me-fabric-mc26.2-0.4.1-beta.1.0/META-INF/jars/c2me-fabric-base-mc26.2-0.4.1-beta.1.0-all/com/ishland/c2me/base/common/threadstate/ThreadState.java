package com.ishland.c2me.base.common.threadstate;

import java.io.Closeable;
import java.util.ArrayDeque;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class ThreadState {
   private final ArrayDeque<RunningWork> runningWorks = new ArrayDeque<>();
   private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

   public void push(RunningWork runningWork) {
      this.lock.writeLock().lock();

      try {
         this.runningWorks.push(runningWork);
      } finally {
         this.lock.writeLock().unlock();
      }
   }

   public void pop(RunningWork runningWork) {
      this.lock.writeLock().lock();

      try {
         RunningWork popped = this.runningWorks.peek();
         if (popped != runningWork) {
            IllegalArgumentException exception = new IllegalArgumentException("Corrupt ThreadState");
            exception.printStackTrace();
            throw exception;
         }

         this.runningWorks.pop();
      } finally {
         this.lock.writeLock().unlock();
      }
   }

   public ThreadState.WorkClosable begin(RunningWork runningWork) {
      this.lock.writeLock().lock();

      try {
         this.runningWorks.push(runningWork);
         return new ThreadState.WorkClosable(this, runningWork);
      } finally {
         this.lock.writeLock().unlock();
      }
   }

   public RunningWork[] toArray() {
      this.lock.readLock().lock();

      try {
         return this.runningWorks.toArray(RunningWork[]::new);
      } finally {
         this.lock.readLock().unlock();
      }
   }

   public record WorkClosable(ThreadState state, RunningWork work) implements Closeable {
      @Override
      public void close() {
         this.state.pop(this.work);
      }
   }
}
