package com.ishland.c2me.base.common.util;

import com.google.common.base.Preconditions;
import com.ibm.asyncutil.locks.AsyncLock;
import com.ibm.asyncutil.locks.AsyncNamedLock;
import com.ibm.asyncutil.locks.AsyncLock.LockToken;
import java.util.Optional;
import java.util.concurrent.CompletionStage;

public record AsyncNamedLockDelegateAsyncLock<T>(AsyncNamedLock<T> delegate, T name) implements AsyncLock {
   public AsyncNamedLockDelegateAsyncLock {
      Preconditions.checkNotNull(this.delegate());
   }

   public CompletionStage<LockToken> acquireLock() {
      return this.delegate.acquireLock(this.name);
   }

   public Optional<LockToken> tryLock() {
      return this.delegate.tryLock(this.name);
   }
}
