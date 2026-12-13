package io.reactivex.rxjava3.internal.schedulers;

import io.reactivex.rxjava3.plugins.RxJavaPlugins;

public final class ScheduledDirectPeriodicTask extends AbstractDirectTask implements Runnable {
   private static final long serialVersionUID = 1811839108042568751L;

   public ScheduledDirectPeriodicTask(Runnable runnable, boolean interruptOnCancel) {
      super(runnable, interruptOnCancel);
   }

   @Override
   public void run() {
      this.runner = Thread.currentThread();

      try {
         this.runnable.run();
         this.runner = null;
      } catch (Throwable ex) {
         this.dispose();
         this.runner = null;
         RxJavaPlugins.onError(ex);
         throw ex;
      }
   }
}
