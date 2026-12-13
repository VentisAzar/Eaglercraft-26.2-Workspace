package com.ibm.asyncutil.locks;

import java.util.Optional;
import java.util.concurrent.CompletionStage;

public interface AsyncLock {
   CompletionStage<AsyncLock.LockToken> acquireLock();

   Optional<AsyncLock.LockToken> tryLock();

   static AsyncLock create() {
      return new FairAsyncLock();
   }

   static AsyncLock createFair() {
      return new FairAsyncLock();
   }

   interface LockToken extends AutoCloseable {
      void releaseLock();

      @Override
      default void close() {
         this.releaseLock();
      }
   }
}
