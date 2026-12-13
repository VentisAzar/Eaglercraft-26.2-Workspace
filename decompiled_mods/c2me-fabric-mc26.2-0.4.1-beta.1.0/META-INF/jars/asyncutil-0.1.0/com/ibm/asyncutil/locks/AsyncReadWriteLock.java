package com.ibm.asyncutil.locks;

import java.util.Optional;
import java.util.concurrent.CompletionStage;

public interface AsyncReadWriteLock {
   CompletionStage<AsyncReadWriteLock.ReadLockToken> acquireReadLock();

   Optional<AsyncReadWriteLock.ReadLockToken> tryReadLock();

   CompletionStage<AsyncReadWriteLock.WriteLockToken> acquireWriteLock();

   Optional<AsyncReadWriteLock.WriteLockToken> tryWriteLock();

   static AsyncReadWriteLock create() {
      return new FairAsyncReadWriteLock();
   }

   static AsyncReadWriteLock createFair() {
      return new FairAsyncReadWriteLock();
   }

   interface ReadLockToken extends AsyncLock.LockToken {
      @Override
      void releaseLock();
   }

   interface WriteLockToken extends AsyncLock.LockToken {
      @Override
      void releaseLock();

      AsyncReadWriteLock.ReadLockToken downgradeLock();
   }
}
