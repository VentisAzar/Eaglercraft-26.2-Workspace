package com.ibm.asyncutil.locks;

public interface AsyncStampedLock extends AsyncReadWriteLock {
   AsyncStampedLock.Stamp tryOptimisticRead();

   static AsyncStampedLock create() {
      return new FairAsyncStampedLock();
   }

   static AsyncStampedLock createFair() {
      return new FairAsyncStampedLock();
   }

   interface Stamp {
      boolean validate();
   }
}
