package com.ishland.flowsched.executor;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

public abstract class Task {
   public static final int P_REMOVED = -2;
   public static final int P_UNINITIALIZED = -1;
   int priority = -1;
   int pendingPriority = -1;
   static final VarHandle VH_PRIORITY;
   public static final Task TOMBSTONE;

   public abstract void run(Runnable var1);

   public abstract void propagateException(Throwable var1);

   public abstract LockToken[] lockTokens();

   void reset() {
      this.priority = -1;
   }

   boolean pollAtPriority(int priority) {
      do {
         int curPriority = (int)VH_PRIORITY.getAcquire((Task)this);
         if (priority != curPriority) {
            return false;
         }
      } while (priority != (int)VH_PRIORITY.compareAndExchangeAcquire((Task)this, (int)priority, (int)-2));

      return true;
   }

   boolean changePriority(int newPriority) {
      while (true) {
         int curPriority = (int)VH_PRIORITY.getAcquire((Task)this);
         if (curPriority >= -1 && curPriority != newPriority) {
            if (curPriority != (int)VH_PRIORITY.compareAndExchangeRelease((Task)this, (int)curPriority, (int)newPriority)) {
               continue;
            }

            return true;
         }

         return false;
      }
   }

   static {
      try {
         VH_PRIORITY = MethodHandles.lookup().findVarHandle(Task.class, "priority", int.class);
      } catch (NoSuchFieldException | IllegalAccessException e) {
         throw new RuntimeException(e);
      }

      TOMBSTONE = new Task() {
         @Override
         public void run(Runnable releaseLocks) {
            throw new UnsupportedOperationException();
         }

         @Override
         public void propagateException(Throwable t) {
            throw new UnsupportedOperationException();
         }

         @Override
         public LockToken[] lockTokens() {
            throw new UnsupportedOperationException();
         }

         @Override
         void reset() {
            throw new UnsupportedOperationException();
         }

         @Override
         boolean pollAtPriority(int priority) {
            throw new UnsupportedOperationException();
         }

         @Override
         boolean changePriority(int newPriority) {
            throw new UnsupportedOperationException();
         }
      };
   }
}
