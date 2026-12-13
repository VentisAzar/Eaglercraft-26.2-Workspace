package com.ibm.asyncutil.locks;

import java.util.concurrent.CompletionStage;

public interface AsyncSemaphore {
   CompletionStage<Void> acquire(long var1);

   void release(long var1);

   boolean tryAcquire(long var1);

   long drainPermits();

   long getAvailablePermits();

   int getQueueLength();

   default CompletionStage<Void> acquire() {
      return this.acquire(1L);
   }

   default void release() {
      this.release(1L);
   }

   default boolean tryAcquire() {
      return this.tryAcquire(1L);
   }
}
