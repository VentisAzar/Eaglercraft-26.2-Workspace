package com.ibm.asyncutil.locks;

import java.util.concurrent.atomic.AtomicInteger;

abstract class AbstractSimpleEpoch extends AtomicInteger implements AsyncEpoch.EpochToken {
   static final int TERMINATED = Integer.MIN_VALUE;
   static final int ENTRANT_MASK = Integer.MAX_VALUE;
   static final int MAX_COUNT = Integer.MAX_VALUE;

   abstract void onCleared();

   void onExit(int state) {
   }

   boolean isSpecialTerminateState(int state) {
      return false;
   }

   boolean isSpecialEnterState(int state) {
      return false;
   }

   final AbstractSimpleEpoch.Status internalEnter() {
      int state;
      do {
         state = this.get();
         if (this.isSpecialEnterState(state)) {
            return AbstractSimpleEpoch.Status.SPECIAL;
         }

         if ((state & -2147483648) != 0) {
            return AbstractSimpleEpoch.Status.TERMINATED;
         }

         if (state == Integer.MAX_VALUE) {
            throw new IllegalStateException("maximum epoch entrants exceeded");
         }
      } while (!this.compareAndSet(state, state + 1));

      return AbstractSimpleEpoch.Status.NORMAL;
   }

   final AbstractSimpleEpoch.Status internalTerminate() {
      int state;
      int newState;
      do {
         state = this.get();
         if (this.isSpecialTerminateState(state)) {
            return AbstractSimpleEpoch.Status.SPECIAL;
         }

         if ((state & -2147483648) != 0) {
            return AbstractSimpleEpoch.Status.TERMINATED;
         }
      } while (!this.compareAndSet(state, newState = state | -2147483648));

      if (newState == Integer.MIN_VALUE) {
         this.onCleared();
      }

      return AbstractSimpleEpoch.Status.NORMAL;
   }

   public final boolean isTerminated() {
      return (this.get() & -2147483648) != 0;
   }

   final boolean isCleared() {
      return this.get() == Integer.MIN_VALUE;
   }

   @Override
   public final void close() {
      int state;
      int newState;
      do {
         state = this.get();
         if ((state & 2147483647) == 0) {
            throw new IllegalStateException("excessively closed epoch");
         }
      } while (!this.compareAndSet(state, newState = state - 1));

      this.onExit(newState);
      if (newState == Integer.MIN_VALUE) {
         this.onCleared();
      }
   }

   @Override
   public String toString() {
      int state = this.get();
      return "Epoch [isTerminated=" + ((state & -2147483648) != 0) + ", entrants=" + (state & 2147483647) + "]";
   }

   enum Status {
      NORMAL,
      TERMINATED,
      SPECIAL;
   }
}
