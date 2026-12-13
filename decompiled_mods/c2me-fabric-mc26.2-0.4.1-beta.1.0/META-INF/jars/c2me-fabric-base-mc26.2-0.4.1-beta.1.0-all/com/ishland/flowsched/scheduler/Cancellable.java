package com.ishland.flowsched.scheduler;

import com.ishland.flowsched.util.Assertions;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

public class Cancellable {
   private Runnable onCancel;
   private static final VarHandle VH_CANCEL;
   private static final Runnable CANCELLED = () -> {};
   private static final Runnable COMPLETED = () -> {};

   public void setup(Runnable onCancel) {
      Object result = (Object)VH_CANCEL.getAndSet((Cancellable)this, (Runnable)onCancel);
      Assertions.assertTrue(result != COMPLETED, "Cancellation is already completed when setup");
   }

   public boolean complete() {
      while (true) {
         Runnable witness = (Runnable)VH_CANCEL.getAcquire((Cancellable)this);
         if (witness != CANCELLED && witness != COMPLETED) {
            if (!VH_CANCEL.weakCompareAndSetRelease((Cancellable)this, (Runnable)witness, (Runnable)COMPLETED)) {
               continue;
            }

            return true;
         }

         return false;
      }
   }

   public boolean cancel() {
      while (true) {
         Runnable witness = (Runnable)VH_CANCEL.get((Cancellable)this);
         if (witness != CANCELLED && witness != COMPLETED) {
            if (!VH_CANCEL.weakCompareAndSetRelease((Cancellable)this, (Runnable)witness, (Runnable)CANCELLED)) {
               continue;
            }

            if (witness != null) {
               VarHandle.acquireFence();
               witness.run();
            }

            return true;
         }

         return false;
      }
   }

   public boolean isCancelled() {
      return (Object)VH_CANCEL.getAcquire((Cancellable)this) == CANCELLED;
   }

   public boolean isCompleted() {
      return (Object)VH_CANCEL.getAcquire((Cancellable)this) == COMPLETED;
   }

   static {
      try {
         VH_CANCEL = MethodHandles.lookup().findVarHandle(Cancellable.class, "onCancel", Runnable.class);
      } catch (NoSuchFieldException | IllegalAccessException e) {
         throw new RuntimeException(e);
      }
   }
}
