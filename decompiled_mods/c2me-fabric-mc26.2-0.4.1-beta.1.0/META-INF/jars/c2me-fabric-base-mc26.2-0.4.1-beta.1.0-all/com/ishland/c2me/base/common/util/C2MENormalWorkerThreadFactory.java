package com.ishland.c2me.base.common.util;

import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicLong;
import org.jetbrains.annotations.NotNull;

public class C2MENormalWorkerThreadFactory implements ThreadFactory {
   private final AtomicLong serial = new AtomicLong(0L);
   private final String groupName;
   private final String namePattern;
   private final int priority;
   private final ThreadGroup threadGroup;

   public C2MENormalWorkerThreadFactory(String groupName, String namePattern, int priority) {
      this.groupName = groupName;
      this.namePattern = namePattern;
      this.priority = priority;
      this.threadGroup = new ThreadGroup(this.groupName);
   }

   public ThreadGroup getThreadGroup() {
      return this.threadGroup;
   }

   @Override
   public Thread newThread(@NotNull Runnable r) {
      Thread thread = new Thread(this.threadGroup, r, String.format(this.namePattern, this.serial.incrementAndGet()));
      thread.setDaemon(true);
      thread.setPriority(this.priority);
      return thread;
   }
}
