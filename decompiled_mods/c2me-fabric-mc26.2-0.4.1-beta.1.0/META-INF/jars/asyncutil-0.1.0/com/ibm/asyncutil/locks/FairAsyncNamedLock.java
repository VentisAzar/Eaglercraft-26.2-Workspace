package com.ibm.asyncutil.locks;

import java.util.Optional;
import java.util.concurrent.CompletionStage;

public class FairAsyncNamedLock<T> implements AsyncNamedLock<T> {
   private final FairAsyncNamedReadWriteLock<T> fanrwl = new FairAsyncNamedReadWriteLock<>();

   @Override
   public CompletionStage<AsyncLock.LockToken> acquireLock(T name) {
      return this.fanrwl.acquireWriteLock(name).thenApply(writeToken -> writeToken::releaseLock);
   }

   @Override
   public Optional<AsyncLock.LockToken> tryLock(T name) {
      return this.fanrwl.tryWriteLock(name).map(writeToken -> writeToken::releaseLock);
   }
}
