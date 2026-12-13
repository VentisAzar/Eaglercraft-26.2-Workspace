package io.reactivex.rxjava3.internal.schedulers;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Scheduler;
import java.util.concurrent.ThreadFactory;

public final class NewThreadScheduler extends Scheduler {
   final ThreadFactory threadFactory;
   private static final String THREAD_NAME_PREFIX = "RxNewThreadScheduler";
   private static final RxThreadFactory THREAD_FACTORY;
   private static final String KEY_NEWTHREAD_PRIORITY = "rx3.newthread-priority";

   public NewThreadScheduler() {
      this(THREAD_FACTORY);
   }

   public NewThreadScheduler(ThreadFactory threadFactory) {
      this.threadFactory = threadFactory;
   }

   @NonNull
   @Override
   public Scheduler.Worker createWorker() {
      return new NewThreadWorker(this.threadFactory);
   }

   static {
      int priority = Math.max(1, Math.min(10, Integer.getInteger("rx3.newthread-priority", 5)));
      THREAD_FACTORY = new RxThreadFactory("RxNewThreadScheduler", priority);
   }
}
