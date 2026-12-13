package com.seibel.distanthorizons.core.api.internal.chunkUpdating;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.seibel.distanthorizons.core.api.internal.ClientApi;
import com.seibel.distanthorizons.core.api.internal.SharedApi;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.generation.DhLightingEngine;
import com.seibel.distanthorizons.core.level.IDhLevel;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.logging.f3.F3Screen;
import com.seibel.distanthorizons.core.pos.DhChunkPos;
import com.seibel.distanthorizons.core.pos.blockPos.DhBlockPosMutable;
import com.seibel.distanthorizons.core.util.ThreadUtil;
import com.seibel.distanthorizons.core.util.threading.ThreadPoolUtil;
import com.seibel.distanthorizons.core.world.EWorldEnvironment;
import com.seibel.distanthorizons.core.wrapperInterfaces.chunk.IChunkWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftClientWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftSharedWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.ILevelWrapper;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.AbstractExecutorService;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import org.jetbrains.annotations.Nullable;

public class ChunkUpdateQueueManager implements AutoCloseable {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final IMinecraftClientWrapper MC_CLIENT = SingletonInjector.INSTANCE.get(IMinecraftClientWrapper.class);
   private static final IMinecraftSharedWrapper MC_SHARED = SingletonInjector.INSTANCE.get(IMinecraftSharedWrapper.class);
   public static final int MAX_UPDATING_CHUNK_COUNT_PER_THREAD_AND_PLAYER = 1000;
   public static final int MIN_MS_BETWEEN_OVERLOADED_LOG_MESSAGE = 30000;
   public static final long UPDATE_DEBOUNCE_NANOS = TimeUnit.MILLISECONDS.toNanos(250L);
   private static long lastOverloadedLogMessageMsTime = 0L;
   private final Set<DhChunkPos> ignoredChunkPosSet = Collections.newSetFromMap(new ConcurrentHashMap<>());
   private final Set<DhChunkPos> queuedChunkPosSet = Collections.newSetFromMap(new ConcurrentHashMap<>());
   private final ExecutorService queueingThread;
   private final Object queueThreadNotifier = new Object();
   public final ChunkPosQueue updateQueue;
   public final ChunkPosQueue preUpdateQueue;
   private final DhBlockPosMutable playerBlockPos = new DhBlockPosMutable(0, 0, 0);
   public final Cache<DhChunkPos, IChunkWrapper> queuedChunkWrapperByChunkPos = CacheBuilder.newBuilder().expireAfterAccess(10L, TimeUnit.SECONDS).build();
   public int maxSize = 500;
   public long lastMsTimeShownActiveInF3Screen = System.currentTimeMillis();

   public ChunkUpdateQueueManager(String levelId) {
      this.updateQueue = new ChunkPosQueue();
      this.preUpdateQueue = new ChunkPosQueue();
      this.queueingThread = ThreadUtil.makeSingleThreadPool("Chunk Update Queue [" + levelId + "]");
      this.queueingThread.execute(this::runQueueingLoop);
   }

   public boolean contains(DhChunkPos pos) {
      return this.updateQueue.contains(pos)
         || this.ignoredChunkPosSet.contains(pos)
         || this.queuedChunkPosSet.contains(pos)
         || this.preUpdateQueue.contains(pos);
   }

   public void clear() {
      this.updateQueue.clear();
      this.preUpdateQueue.clear();
      this.ignoredChunkPosSet.clear();
   }

   public int getQueuedCount() {
      return this.updateQueue.getQueuedCount() + this.preUpdateQueue.getQueuedCount();
   }

   public boolean updateQueuesEmpty() {
      return this.updateQueue.isEmpty() && this.preUpdateQueue.isEmpty();
   }

   public void addItemToPreUpdateQueue(DhChunkPos pos, ChunkUpdateData updateData) {
      this.addItemToQueue(pos, updateData, this.preUpdateQueue);
   }

   public void addItemToUpdateQueue(DhChunkPos pos, ChunkUpdateData updateData) {
      this.addItemToQueue(pos, updateData, this.updateQueue);
   }

   private void addItemToQueue(DhChunkPos pos, ChunkUpdateData updateData, ChunkPosQueue queue) {
      int remainingSlots = this.maxSize - this.getQueuedCount();
      if (remainingSlots <= 0) {
         ChunkUpdateData removedData = queue.popFurthest();
         if (removedData != null) {
            this.queuedChunkWrapperByChunkPos.invalidate(removedData.chunkWrapper.getChunkPos());
         }
      }

      queue.addItem(pos, updateData);
      this.queuedChunkWrapperByChunkPos.put(pos, updateData.chunkWrapper);
      remainingSlots = this.maxSize - this.getQueuedCount();
      if (remainingSlots <= 0) {
         this.sendOverloadMessage();
      }

      synchronized (this.queueThreadNotifier) {
         this.queueThreadNotifier.notifyAll();
      }
   }

   private void sendOverloadMessage() {
      long msBetweenLastLog = System.currentTimeMillis() - lastOverloadedLogMessageMsTime;
      if (msBetweenLastLog >= 30000L) {
         lastOverloadedLogMessageMsTime = System.currentTimeMillis();
         String message = "§6Distant Horizons overloaded, too many chunks queued for LOD processing. §r\nThis may result in holes in your LODs. \nFix: move through the world slower, decrease your vanilla render distance, slow down your world pre-generator (IE Chunky), or increase the Distant Horizons' CPU thread counts. \nMax queue count ["
            + this.maxSize
            + "] (["
            + 1000
            + "] per thread+players).";
         boolean showWarningInChat = Config.Common.Logging.Warning.showUpdateQueueOverloadedChatWarning.get();
         if (showWarningInChat) {
            ClientApi.INSTANCE.queueSlowChatMessage(message);
         }

         EWorldEnvironment environment = SharedApi.getEnvironment();
         if (showWarningInChat || environment == EWorldEnvironment.SERVER_ONLY) {
            LOGGER.warn(message);
         }
      }
   }

   @Nullable
   public IChunkWrapper tryGetChunk(DhChunkPos pos) {
      IChunkWrapper existingWrapper = (IChunkWrapper)this.queuedChunkWrapperByChunkPos.getIfPresent(pos);
      return existingWrapper == null ? null : existingWrapper.copy();
   }

   public void addPosToIgnore(DhChunkPos chunkPos) {
      this.ignoredChunkPosSet.add(chunkPos);
   }

   public void removePosToIgnore(DhChunkPos chunkPos) {
      this.ignoredChunkPosSet.remove(chunkPos);
   }

   private void runQueueingLoop() {
      while (!Thread.interrupted()) {
         try {
            this.processQueue();
            if (this.updateQueue.isEmpty() && this.preUpdateQueue.isEmpty()) {
               this.queuedChunkWrapperByChunkPos.cleanUp();
               synchronized (this.queueThreadNotifier) {
                  this.queueThreadNotifier.wait();
               }
            }
         } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
         } catch (Exception e) {
            LOGGER.error("Unexpected error in chunk update queueing thread, error: [" + e.getMessage() + "].", e);
         }
      }
   }

   public void processQueue() {
      int maxUpdateSizeMultiplier;
      if (MC_CLIENT != null && MC_CLIENT.playerExists()) {
         MC_CLIENT.getPlayerBlockPosMutable(this.playerBlockPos);
         this.setCenter(this.playerBlockPos);
         maxUpdateSizeMultiplier = MC_CLIENT.clientConnectedToDedicatedServer() ? 1 : MC_SHARED.getPlayerCount();
      } else {
         maxUpdateSizeMultiplier = 1 + MC_SHARED.getPlayerCount();
      }

      this.maxSize = 1000 * Config.Common.MultiThreading.numberOfThreads.get() * maxUpdateSizeMultiplier;
      this.processQueuedChunkPreUpdate();
      this.tryDispatchReadyChunkUpdate();
   }

   private void processQueuedChunkPreUpdate() {
      ChunkUpdateData preUpdateData = this.preUpdateQueue.popClosest();
      if (preUpdateData != null) {
         IDhLevel dhLevel = preUpdateData.dhLevel;
         IChunkWrapper chunkWrapper = preUpdateData.chunkWrapper;
         chunkWrapper.createDhHeightMaps();

         try {
            boolean checkChunkHash = !Config.Common.LodBuilding.disableUnchangedChunkCheck.get();
            if (checkChunkHash) {
               int oldChunkHash = dhLevel.getChunkHash(chunkWrapper.getChunkPos());
               int newChunkHash = chunkWrapper.getBlockBiomeHashCode();
               boolean hasNewChunkHash = oldChunkHash != newChunkHash;
               if (!hasNewChunkHash) {
                  return;
               }
            }

            this.addItemToUpdateQueue(chunkWrapper.getChunkPos(), preUpdateData);
         } catch (Exception e) {
            LOGGER.error("Unexpected error when pre-updating chunk at pos: [" + chunkWrapper.getChunkPos() + "]", e);
         }
      }
   }

   private void tryDispatchReadyChunkUpdate() {
      ChunkUpdateData peekedUpdateData = this.updateQueue.peekClosest();
      if (peekedUpdateData != null) {
         long updateWaitNanoTime = System.nanoTime() - peekedUpdateData.firstQueuedNanoTime;
         if (updateWaitNanoTime >= UPDATE_DEBOUNCE_NANOS) {
            AbstractExecutorService executor = ThreadPoolUtil.getChunkToLodBuilderExecutor();
            if (executor != null) {
               ChunkUpdateData updateData = this.updateQueue.popClosest();

               try {
                  this.queuedChunkPosSet.add(updateData.chunkWrapper.getChunkPos());
                  executor.execute(() -> {
                     try {
                        this.processChunkUpdate(updateData);
                     } finally {
                        this.queuedChunkPosSet.remove(updateData.chunkWrapper.getChunkPos());
                     }
                  });
               } catch (RejectedExecutionException ignore) {
                  this.queuedChunkPosSet.remove(updateData.chunkWrapper.getChunkPos());
                  this.updateQueue.addItem(updateData.chunkWrapper.getChunkPos(), updateData);
               }
            }
         }
      }
   }

   private void processChunkUpdate(ChunkUpdateData updateData) {
      IChunkWrapper chunkWrapper = updateData.chunkWrapper;
      IDhLevel dhLevel = updateData.dhLevel;
      ILevelWrapper levelWrapper = dhLevel.getLevelWrapper();
      ArrayList<IChunkWrapper> nearbyChunkList = this.tryGetNeighborChunkListForChunk(chunkWrapper);

      try {
         DhLightingEngine.INSTANCE.bakeChunkBlockLighting(chunkWrapper, nearbyChunkList, levelWrapper.hasSkyLight() ? 15 : 0);
         dhLevel.updateBeaconBeamsForChunk(chunkWrapper, nearbyChunkList);
         int newChunkHash = chunkWrapper.getBlockBiomeHashCode();
         dhLevel.updateChunkAsync(chunkWrapper, newChunkHash);
      } catch (Exception e) {
         LOGGER.error("Unexpected error when updating chunk at pos: [" + chunkWrapper.getChunkPos() + "]", e);
      }
   }

   private ArrayList<IChunkWrapper> tryGetNeighborChunkListForChunk(IChunkWrapper chunkWrapper) {
      ArrayList<IChunkWrapper> neighborChunkList = new ArrayList<>(9);

      for (int xOffset = -1; xOffset <= 1; xOffset++) {
         for (int zOffset = -1; zOffset <= 1; zOffset++) {
            if (xOffset == 0 && zOffset == 0) {
               neighborChunkList.add(chunkWrapper);
            } else {
               DhChunkPos neighborPos = new DhChunkPos(chunkWrapper.getChunkPos().getX() + xOffset, chunkWrapper.getChunkPos().getZ() + zOffset);
               IChunkWrapper neighborChunk = this.tryGetChunk(neighborPos);
               if (neighborChunk != null) {
                  neighborChunkList.add(neighborChunk);
               }
            }
         }
      }

      return neighborChunkList;
   }

   public void setCenter(DhBlockPosMutable newCenter) {
      this.updateQueue.setCenterChunkPos(newCenter);
      this.preUpdateQueue.setCenterChunkPos(newCenter);
   }

   public String getDebugMenuString() {
      String y = "§e";
      String o = "§6";
      String cf = "§r";
      String preUpdatingCountStr = F3Screen.NUMBER_FORMAT.format(this.preUpdateQueue.getQueuedCount());
      String updatingCountStr = F3Screen.NUMBER_FORMAT.format(this.updateQueue.getQueuedCount());
      String queuedCountStr = F3Screen.NUMBER_FORMAT.format(this.getQueuedCount());
      String maxUpdateCountStr = F3Screen.NUMBER_FORMAT.format(this.maxSize);
      return "Queued chunk updates: ("
         + y
         + preUpdatingCountStr
         + cf
         + " + "
         + o
         + updatingCountStr
         + cf
         + ") ["
         + queuedCountStr
         + "/"
         + maxUpdateCountStr
         + "]";
   }

   @Override
   public void close() {
      this.queueingThread.shutdownNow();
   }
}
