package com.ibm.asyncutil.locks;

import java.util.Optional;
import java.util.concurrent.CompletionStage;

public interface AsyncNamedLock<T> {
   CompletionStage<AsyncLock.LockToken> acquireLock(T var1);

   Optional<AsyncLock.LockToken> tryLock(T var1);

   static <T> AsyncNamedLock<T> create() {
      return new FairAsyncNamedLock<>();
   }

   static <T> AsyncNamedLock<T> createFair() {
      return new FairAsyncNamedLock<>();
   }
}
