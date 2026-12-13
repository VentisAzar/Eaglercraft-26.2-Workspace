package com.ibm.asyncutil.locks;

import java.util.Optional;
import java.util.concurrent.CompletionStage;

public interface AsyncNamedReadWriteLock<T> {
   CompletionStage<AsyncReadWriteLock.ReadLockToken> acquireReadLock(T var1);

   CompletionStage<AsyncReadWriteLock.WriteLockToken> acquireWriteLock(T var1);

   Optional<AsyncReadWriteLock.ReadLockToken> tryReadLock(T var1);

   Optional<AsyncReadWriteLock.WriteLockToken> tryWriteLock(T var1);

   static <T> AsyncNamedReadWriteLock<T> create() {
      return new FairAsyncNamedReadWriteLock<>();
   }

   static <T> AsyncNamedReadWriteLock<T> createFair() {
      return new FairAsyncNamedReadWriteLock<>();
   }
}
