package com.ibm.asyncutil.locks;

public class FairAsyncStampedLock extends FairAsyncReadWriteLock implements AsyncStampedLock {
   @Override
   public AsyncStampedLock.Stamp tryOptimisticRead() {
      FairAsyncReadWriteLock.Node h = this.head;
      return !h.isCleared() && h.readFuture.isDone() ? h : null;
   }
}
