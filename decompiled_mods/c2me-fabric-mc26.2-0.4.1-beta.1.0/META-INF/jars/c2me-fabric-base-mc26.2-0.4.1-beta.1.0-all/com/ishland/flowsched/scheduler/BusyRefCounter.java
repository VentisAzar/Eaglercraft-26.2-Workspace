package com.ishland.flowsched.scheduler;

import com.ishland.flowsched.util.Assertions;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import it.unimi.dsi.fastutil.objects.ReferenceList;

public class BusyRefCounter {
   private final ReferenceList<Runnable> onComplete = new ReferenceArrayList();
   private Runnable onCompleteOnce = null;
   private volatile int counter = 0;

   public synchronized boolean isBusy() {
      return this.counter != 0;
   }

   public void addListener(Runnable runnable) {
      boolean runNow = false;
      synchronized (this) {
         if (!this.isBusy()) {
            runNow = true;
         } else {
            this.onComplete.add(runnable);
         }
      }

      if (runNow) {
         runnable.run();
      }
   }

   public void addListenerOnce(Runnable runnable) {
      boolean runNow = false;
      synchronized (this) {
         if (!this.isBusy()) {
            runNow = true;
         } else {
            this.onCompleteOnce = runnable;
         }
      }

      if (runNow) {
         runnable.run();
      }
   }

   public synchronized void incrementRefCount() {
      this.counter++;
   }

   public void decrementRefCount() {
      Runnable[] onCompleteArray = null;
      Runnable onCompleteOnce = null;
      synchronized (this) {
         Assertions.assertTrue(this.counter > 0);
         if (--this.counter == 0) {
            onCompleteArray = (Runnable[])this.onComplete.toArray(Runnable[]::new);
            this.onComplete.clear();
         }

         onCompleteOnce = this.onCompleteOnce;
         this.onCompleteOnce = null;
      }

      if (onCompleteArray != null) {
         for (Runnable runnable : onCompleteArray) {
            try {
               runnable.run();
            } catch (Throwable t) {
               t.printStackTrace();
            }
         }
      }

      if (onCompleteOnce != null) {
         try {
            onCompleteOnce.run();
         } catch (Throwable t) {
            t.printStackTrace();
         }
      }
   }
}
