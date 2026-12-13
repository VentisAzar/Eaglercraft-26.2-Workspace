package com.seibel.distanthorizons.common.wrappers.worldGeneration;

import com.seibel.distanthorizons.api.DhApi;
import com.seibel.distanthorizons.common.wrappers.McObjectConverter;
import com.seibel.distanthorizons.common.wrappers.chunk.ChunkWrapper;
import com.seibel.distanthorizons.common.wrappers.modAccessor.IHodgePodgeCommonAccessor;
import com.seibel.distanthorizons.common.wrappers.worldGeneration.params.GlobalWorldGenParams;
import com.seibel.distanthorizons.core.api.internal.ClientApi;
import com.seibel.distanthorizons.core.api.internal.chunkUpdating.ChunkUpdateQueueManager;
import com.seibel.distanthorizons.core.api.internal.chunkUpdating.WorldChunkUpdateManager;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.dependencyInjection.ModAccessorInjector;
import com.seibel.distanthorizons.core.generation.DhLightingEngine;
import com.seibel.distanthorizons.core.level.IDhServerLevel;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.pos.DhChunkPos;
import com.seibel.distanthorizons.core.util.ExceptionUtil;
import com.seibel.distanthorizons.core.util.TimerUtil;
import com.seibel.distanthorizons.core.wrapperInterfaces.chunk.IChunkWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.modAccessor.IC2meAccessor;
import com.seibel.distanthorizons.coreapi.ModInfo;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Function;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.jetbrains.annotations.Nullable;

public class DhInternalServerGenerator {
   public static final DhLogger LOGGER = new DhLoggerBuilder()
      .name("LOD World Gen - Internal Server")
      .fileLevelConfig(Config.Common.Logging.logWorldGenEventToFile)
      .build();
   public static final DhLogger CHUNK_LOAD_LOGGER = new DhLoggerBuilder()
      .name("LOD Chunk Loading")
      .fileLevelConfig(Config.Common.Logging.logWorldGenChunkLoadEventToFile)
      .build();
   private static final IC2meAccessor C2ME_ACCESSOR = ModAccessorInjector.INSTANCE.get(IC2meAccessor.class);
   private static final IHodgePodgeCommonAccessor HODGE_PODGE_ACCESSOR = ModAccessorInjector.INSTANCE.get(IHodgePodgeCommonAccessor.class);
   private static final int MS_TO_IGNORE_CHUNK_AFTER_COMPLETION = 5000;
   private static final TicketType DH_SERVER_GEN_TICKET = new TicketType(0L, 2);
   private static boolean c2meMissingWarningLogged = false;
   private final GlobalWorldGenParams params;
   private final IDhServerLevel dhServerLevel;
   @Nullable
   private final ChunkUpdateQueueManager updateManager;
   private final Timer chunkSaveIgnoreTimer = TimerUtil.CreateTimer("ChunkSaveIgnoreTimer");

   public DhInternalServerGenerator(GlobalWorldGenParams params, IDhServerLevel dhServerLevel) {
      this.params = params;
      this.dhServerLevel = dhServerLevel;
      this.updateManager = WorldChunkUpdateManager.INSTANCE.getByLevelWrapper(this.dhServerLevel.getServerLevelWrapper());
   }

   public void close() {
   }

   public void generateChunksViaInternalServer(ChunkGenEvent genEvent) {
      this.runValidation();
      ArrayList<CompletableFuture<ChunkWrapper>> getChunkFutureList = new ArrayList<>();

      try {
         Iterator<ChunkPos> chunkPosIterator = ChunkPosGenStream.getIterator(
            genEvent.minChunkPos.getX(), genEvent.minChunkPos.getZ(), genEvent.widthInChunks, 0
         );

         while (chunkPosIterator.hasNext()) {
            ChunkPos chunkPos = chunkPosIterator.next();
            CompletableFuture<ChunkWrapper> requestChunkFuture = this.requestChunkFromServerAsync(chunkPos)
               .whenCompleteAsync(
                  (chunk, throwable) -> {
                     Throwable actualThrowable = throwable;

                     while (actualThrowable instanceof CompletionException) {
                        actualThrowable = actualThrowable.getCause();
                     }

                     if (actualThrowable != null) {
                        String throwableMessage = actualThrowable.getMessage() != null
                           ? actualThrowable.getMessage()
                           : actualThrowable.getClass().getSimpleName();
                        boolean isShutdownException = ExceptionUtil.isShutdownException(actualThrowable) || throwableMessage.contains("Unloaded chunk");
                        if (!isShutdownException) {
                           CHUNK_LOAD_LOGGER.warn(
                              "DistantHorizons: Couldn't load chunk [" + chunkPos + "] from server, error: [" + throwableMessage + "].", actualThrowable
                           );
                        }
                     }
                  }
               );
            getChunkFutureList.add(requestChunkFuture);
         }

         ArrayList<IChunkWrapper> chunkWrappers = new ArrayList<>();

         for (int i = 0; i < getChunkFutureList.size(); i++) {
            CompletableFuture<ChunkWrapper> getChunkFuture = getChunkFutureList.get(i);
            ChunkWrapper chunkWrapper = getChunkFuture.join();
            if (chunkWrapper != null) {
               chunkWrapper.createDhHeightMaps();
               chunkWrappers.add(chunkWrapper);
            }
         }

         int maxSkyLight = this.dhServerLevel.getServerLevelWrapper().hasSkyLight() ? 15 : 0;

         for (int i = 0; i < chunkWrappers.size(); i++) {
            ChunkWrapper chunkWrapper = (ChunkWrapper)chunkWrappers.get(i);
            if (!chunkWrapper.isDhBlockLightingCorrect()) {
               DhLightingEngine.INSTANCE.bakeChunkBlockLighting(chunkWrapper, chunkWrappers, maxSkyLight);
            }

            this.dhServerLevel.updateBeaconBeamsForChunk(chunkWrapper, chunkWrappers);
            genEvent.resultConsumer.accept(chunkWrapper);
         }
      } finally {
         ArrayList<CompletableFuture<Void>> releaseFutures = new ArrayList<>();
         Iterator<ChunkPos> chunkPosIterator = ChunkPosGenStream.getIterator(
            genEvent.minChunkPos.getX(), genEvent.minChunkPos.getZ(), genEvent.widthInChunks, 0
         );

         while (chunkPosIterator.hasNext()) {
            ChunkPos chunkPos = chunkPosIterator.next();
            releaseFutures.add(this.releaseChunkFromServerAsync(this.params.mcServerLevel, chunkPos));
         }

         for (int i = 0; i < releaseFutures.size(); i++) {
            CompletableFuture<Void> releaseFuture = releaseFutures.get(i);
            this.joinServerCleanupFuture(releaseFuture);
         }
      }
   }

   private void joinServerCleanupFuture(CompletableFuture<Void> future) {
      try {
         future.join();
      } catch (RuntimeException e) {
         if (!ExceptionUtil.isShutdownException(e)) {
            throw e;
         }
      }
   }

   private void runValidation() {
      if (!DhApi.isDhThread() && ModInfo.IS_DEV_BUILD) {
         throw new IllegalStateException(
            "Internal server generation should be called from one of DH's world gen thread. Current thread: [" + Thread.currentThread().getName() + "]"
         );
      }

      if (C2ME_ACCESSOR == null && !c2meMissingWarningLogged) {
         c2meMissingWarningLogged = true;
         String c2meWarning = "C2ME missing, \nlow CPU usage and slow world gen speeds expected. \nDH is set to use MC's internal server for world gen \nthis mode is less efficient unless a mod like C2ME is present.";
         if (Config.Common.Logging.Warning.showSlowWorldGenSettingWarnings.get()) {
            String message = "§6Distant Horizons: slow world gen.§r\n" + c2meWarning;
            ClientApi.INSTANCE.queueSlowChatMessage(message);
         }

         LOGGER.warn(c2meWarning);
      }
   }

   private void scheduleRemovePosToIgnore(final DhChunkPos chunkPos) {
      this.chunkSaveIgnoreTimer.schedule(new TimerTask() {
         @Override
         public void run() {
            if (DhInternalServerGenerator.this.updateManager != null) {
               DhInternalServerGenerator.this.updateManager.removePosToIgnore(chunkPos);
            }
         }
      }, 5000L);
   }

   private CompletableFuture<ChunkWrapper> requestChunkFromServerAsync(ChunkPos chunkPos) {
      return CompletableFuture.<CompletableFuture<ChunkAccess>>supplyAsync(
            () -> {
               ServerLevel level = this.params.mcServerLevel;
               if (this.updateManager != null) {
                  this.updateManager.addPosToIgnore(McObjectConverter.convert(chunkPos));
               }

               level.getChunkSource().addTicketWithRadius(DH_SERVER_GEN_TICKET, chunkPos, 0);
               level.getChunkSource().distanceManager.runAllUpdates(level.getChunkSource().chunkMap);
               ChunkHolder chunkHolder = level.getChunkSource().chunkMap.getUpdatingChunkIfPresent(chunkPos.pack());
               if (chunkHolder == null) {
                  throw new IllegalStateException("No chunk chunkHolder for pos [" + chunkPos + "] after ticket has been added.");
               } else {
                  return chunkHolder.scheduleChunkGenerationTask(ChunkStatus.FULL, level.getChunkSource().chunkMap)
                     .thenApply(result -> (ChunkAccess)result.orElseThrow(() -> new RuntimeException(result.getError())));
               }
            },
            this.params.mcServerLevel.getChunkSource().chunkMap.mainThreadExecutor
         )
         .thenCompose(Function.identity())
         .thenApply(chunk -> chunk != null ? new ChunkWrapper(chunk, this.dhServerLevel.getLevelWrapper()) : null);
   }

   private CompletableFuture<Void> releaseChunkFromServerAsync(ServerLevel level, ChunkPos chunkPos) {
      CompletableFuture<Void> removeTicketFuture = new CompletableFuture<>();
      level.getChunkSource().chunkMap.mainThreadExecutor.execute(() -> {
         try {
            level.getChunkSource().removeTicketWithRadius(DH_SERVER_GEN_TICKET, chunkPos, 0);
            level.getChunkSource().chunkMap.tick(() -> false);
            level.entityManager.tick();
            this.chunkSaveIgnoreTimer.schedule(new TimerTask() {
               @Override
               public void run() {
                  if (DhInternalServerGenerator.this.updateManager != null) {
                     DhInternalServerGenerator.this.updateManager.removePosToIgnore(McObjectConverter.convert(chunkPos));
                  }
               }
            }, 5000L);
         } catch (Exception e) {
            LOGGER.warn("Failed to release chunk [" + chunkPos + "] back to internal server. Error: [" + e.getMessage() + "]", e);
         } finally {
            removeTicketFuture.complete(null);
         }
      });
      return removeTicketFuture;
   }
}
