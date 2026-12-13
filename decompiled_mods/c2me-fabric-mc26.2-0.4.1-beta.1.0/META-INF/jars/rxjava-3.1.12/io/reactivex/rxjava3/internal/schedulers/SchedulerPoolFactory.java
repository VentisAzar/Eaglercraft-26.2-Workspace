package io.reactivex.rxjava3.internal.schedulers;

import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadFactory;

public final class SchedulerPoolFactory {
   static final String PURGE_ENABLED_KEY = "rx3.purge-enabled";
   public static final boolean PURGE_ENABLED;

   private SchedulerPoolFactory() {
      throw new IllegalStateException("No instances!");
   }

   static boolean getBooleanProperty(boolean enabled, String key, boolean defaultNotFound, boolean defaultNotEnabled, Function<String, String> propertyAccessor) {
      if (enabled) {
         try {
            String value = propertyAccessor.apply(key);
            return value == null ? defaultNotFound : "true".equals(value);
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            return defaultNotFound;
         }
      } else {
         return defaultNotEnabled;
      }
   }

   public static ScheduledExecutorService create(ThreadFactory factory) {
      ScheduledThreadPoolExecutor exec = new ScheduledThreadPoolExecutor(1, factory);
      exec.setRemoveOnCancelPolicy(PURGE_ENABLED);
      return exec;
   }

   static {
      SchedulerPoolFactory.SystemPropertyAccessor propertyAccessor = new SchedulerPoolFactory.SystemPropertyAccessor();
      PURGE_ENABLED = getBooleanProperty(true, "rx3.purge-enabled", true, true, propertyAccessor);
   }

   static final class SystemPropertyAccessor implements Function<String, String> {
      public String apply(String t) {
         return System.getProperty(t);
      }
   }
}
