package com.seibel.distanthorizons.core.util.threading;

import com.seibel.distanthorizons.core.api.internal.ClientApi;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.util.ThreadUtil;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftSharedWrapper;
import java.util.concurrent.ThreadPoolExecutor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ThreadPoolUtil {
   private static final IMinecraftSharedWrapper MC_SHARED = SingletonInjector.INSTANCE.get(IMinecraftSharedWrapper.class);
   private static PriorityTaskPicker taskPicker;
   private static PriorityTaskPicker.Executor fileHandlerThreadPool;
   private static PriorityTaskPicker.Executor renderSectionLoadThreadPool;
   private static PriorityTaskPicker.Executor updatePropagatorThreadPool;
   private static PriorityTaskPicker.Executor worldGenThreadPool;
   public static final String CLEANUP_THREAD_NAME = "Cleanup";
   private static final ThreadPoolExecutor cleanupThreadPool = ThreadUtil.makeSingleDaemonThreadPool("Cleanup");
   public static final String BEACON_CULLING_THREAD_NAME = "Beacon Culling";
   private static ThreadPoolExecutor beaconCullingThreadPool;
   private static PriorityTaskPicker.Executor networkCompressionThreadPool;
   private static ThreadPoolExecutor networkClientHandlerThreadPool;
   public static final String FULL_DATA_MIGRATION_THREAD_NAME = "Full Data Migration";
   private static ThreadPoolExecutor fullDataMigrationThreadPool;
   private static PriorityTaskPicker.Executor chunkToLodBuilderThreadPool;

   @Nullable
   public static PriorityTaskPicker.Executor getFileHandlerExecutor() {
      return fileHandlerThreadPool;
   }

   @Nullable
   public static PriorityTaskPicker.Executor getRenderLoadingExecutor() {
      return renderSectionLoadThreadPool;
   }

   @Nullable
   public static PriorityTaskPicker.Executor getUpdatePropagatorExecutor() {
      return updatePropagatorThreadPool;
   }

   @Nullable
   public static PriorityTaskPicker.Executor getWorldGenExecutor() {
      return worldGenThreadPool;
   }

   @NotNull
   public static ThreadPoolExecutor getCleanupExecutor() {
      return cleanupThreadPool;
   }

   @Nullable
   public static ThreadPoolExecutor getBeaconCullingExecutor() {
      return beaconCullingThreadPool;
   }

   @Nullable
   public static PriorityTaskPicker.Executor getNetworkCompressionExecutor() {
      return networkCompressionThreadPool;
   }

   @Nullable
   public static ThreadPoolExecutor networkClientHandlerExecutor() {
      return networkClientHandlerThreadPool;
   }

   @Nullable
   public static ThreadPoolExecutor getFullDataMigrationExecutor() {
      return fullDataMigrationThreadPool;
   }

   @Nullable
   public static PriorityTaskPicker.Executor getChunkToLodBuilderExecutor() {
      return chunkToLodBuilderThreadPool;
   }

   public static void setupThreadPools() {
      if (taskPicker != null) {
         taskPicker.shutdownNow();
      }

      taskPicker = new PriorityTaskPicker();
      networkCompressionThreadPool = taskPicker.createExecutor("Network Compression");
      networkClientHandlerThreadPool = ThreadUtil.makeSingleThreadPool("Network Client Handler");
      fileHandlerThreadPool = taskPicker.createExecutor("IO");
      renderSectionLoadThreadPool = taskPicker.createExecutor("Render Loader", 6);
      chunkToLodBuilderThreadPool = taskPicker.createExecutor("LOD Builder");
      updatePropagatorThreadPool = taskPicker.createExecutor("Update Propagator", 5, ThreadPoolUtil::updatePropagatorThreadsCanRun);
      worldGenThreadPool = taskPicker.createExecutor("World Gen", 5, ThreadPoolUtil::worldGenThreadsCanRun);
      if (beaconCullingThreadPool != null) {
         beaconCullingThreadPool.shutdown();
      }

      beaconCullingThreadPool = ThreadUtil.makeSingleThreadPool("Beacon Culling");
      if (fullDataMigrationThreadPool != null) {
         fullDataMigrationThreadPool.shutdown();
      }

      fullDataMigrationThreadPool = ThreadUtil.makeSingleThreadPool("Full Data Migration");
   }

   public static void shutdownThreadPools() {
      networkClientHandlerThreadPool.shutdownNow();
      taskPicker.shutdownNow();
      beaconCullingThreadPool.shutdown();
      fullDataMigrationThreadPool.shutdown();
   }

   public static boolean worldGenThreadsCanRun() {
      if (cameraMovingFast()) {
         return false;
      } else {
         return chunkBuilderOverloaded() ? false : !Config.Common.WorldGenerator.limitIfServerUnhealthy.get() || MC_SHARED.isServerThreadHealthy();
      }
   }

   public static boolean updatePropagatorThreadsCanRun() {
      if (cameraMovingFast()) {
         return false;
      }

      if (chunkBuilderOverloaded()) {
         return false;
      }

      PriorityTaskPicker.Executor lodBuilderExecutor = getChunkToLodBuilderExecutor();
      if (lodBuilderExecutor != null && !lodBuilderExecutor.isTerminated()) {
         int maxQueueSize = lodBuilderExecutor.getPoolSize() * 200;
         if (lodBuilderExecutor.getQueueSize() > maxQueueSize) {
            return false;
         }
      }

      return true;
   }

   private static boolean cameraMovingFast() {
      if (!Config.Common.WorldGenerator.pauseIfMovingQuickly.get()) {
         return false;
      }

      double cameraSpeed = ClientApi.INSTANCE.getAvgCameraSpeed();
      double maxAllowedSpeed = 20.0;
      return cameraSpeed > maxAllowedSpeed;
   }

   private static boolean chunkBuilderOverloaded() {
      PriorityTaskPicker.Executor ex = getChunkToLodBuilderExecutor();
      return ex != null && ex.getQueueSize() > 1000;
   }
}
