package io.reactivex.rxjava3.internal.schedulers;

import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.Callable;

public final class ScheduledDirectTask extends AbstractDirectTask implements Callable<Void> {
   private static final long serialVersionUID = 1811839108042568751L;

   public ScheduledDirectTask(Runnable runnable, boolean interruptOnCancel) {
      super(runnable, interruptOnCancel);
   }

   public Void call() {
      this.runner = Thread.currentThread();

      try {
         try {
            this.runnable.run();
         } finally {
            this.lazySet(FINISHED);
            this.runner = null;
         }

         return null;
      } catch (Throwable ex) {
         RxJavaPlugins.onError(ex);
         throw ex;
      }
   }
}
