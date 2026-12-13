package com.seibel.distanthorizons.core.wrapperInterfaces.modAccessor;

import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiGeneratorPlan;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.util.ThreadUtil;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

public abstract class AbstractChunkyAccessor implements IChunkyAccessor {
   protected static final DhLogger LOGGER = new DhLoggerBuilder().build();
   protected static final DhLogger RATE_LIMITED_LOGGER = new DhLoggerBuilder().maxCountPerSecond(1).build();
   private static final ThreadPoolExecutor TIMEOUT_THREAD = ThreadUtil.makeSingleDaemonThreadPool("Chunky Timeout Handler");
   private static final long TIME_BETWEEN_RUNNING_CHECKS_MS = 1000L;
   private static final long CHUNKY_MIN_INACTIVE_TIME_MS = 2000L;
   private final AtomicBoolean timeoutThreadRunningRef = new AtomicBoolean(false);
   private final AtomicLong lastChunkyRunMsRef = new AtomicLong(0L);
   private Object boundChunkyApiObj = null;
   private boolean chunkyApiEventBound = false;
   private boolean chunkyApiMissing = false;

   protected abstract void bindOnGenerationProgressEvent() throws IllegalStateException, NoSuchMethodError;

   protected abstract Object getOrThrowChunkyApiObject() throws IllegalStateException, NoSuchMethodError;

   @Override
   public void tryRunFirstTimeSetup() {
      if (!this.chunkyApiMissing) {
         Object currentChunkyApiObj = this.tryGetChunkyApiObject();
         if (this.boundChunkyApiObj == null || this.boundChunkyApiObj != currentChunkyApiObj || !this.chunkyApiEventBound) {
            try {
               this.bindOnGenerationProgressEvent();
               this.boundChunkyApiObj = currentChunkyApiObj;
               this.chunkyApiEventBound = true;
            } catch (Exception e) {
               this.boundChunkyApiObj = null;
               this.chunkyApiEventBound = false;
            }
         }
      }
   }

   private Object tryGetChunkyApiObject() {
      try {
         return this.getOrThrowChunkyApiObject();
      } catch (Exception e) {
         return null;
      } catch (Error e) {
         LOGGER.error("Unable to get Chunky API, error: [" + e.getMessage() + "]. Updating chunky may resolve the problem.", e);
         Config.Common.WorldGenerator.generatorPlan.setApiValue(EDhApiGeneratorPlan.DISABLED, "Distant Horizons / Chunky");
         this.chunkyApiMissing = true;
         return null;
      }
   }

   protected void onGenEvent() {
      this.lastChunkyRunMsRef.set(System.currentTimeMillis());
      if (Config.Common.WorldGenerator.generatorPlan.getApiValue() == null) {
         LOGGER.info("Chunky running. Disabling DH world gen...");
         Config.Common.WorldGenerator.generatorPlan.setApiValue(EDhApiGeneratorPlan.DISABLED, "Distant Horizons / Chunky");
      }

      if (!this.timeoutThreadRunningRef.getAndSet(true)) {
         TIMEOUT_THREAD.execute(() -> {
            try {
               long timeSinceLastRunMs = 0L;

               while (timeSinceLastRunMs < 2000L) {
                  try {
                     Thread.sleep(1000L);
                  } catch (InterruptedException var9) {
                  }

                  long lastRunMs = this.lastChunkyRunMsRef.get();
                  timeSinceLastRunMs = System.currentTimeMillis() - lastRunMs;
               }

               LOGGER.info("Chunky no longer running. Re-enabling DH world gen...");
               Config.Common.WorldGenerator.generatorPlan.setApiValue(null, null);
            } finally {
               this.timeoutThreadRunningRef.set(false);
            }
         });
      }
   }
}
