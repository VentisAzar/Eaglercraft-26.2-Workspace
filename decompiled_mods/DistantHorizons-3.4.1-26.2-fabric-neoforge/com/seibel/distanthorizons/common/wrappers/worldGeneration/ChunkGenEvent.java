package com.seibel.distanthorizons.common.wrappers.worldGeneration;

import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiDistantGeneratorMode;
import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiWorldGenerationStep;
import com.seibel.distanthorizons.common.wrappers.worldGeneration.params.ThreadWorldGenParams;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.pos.DhChunkPos;
import com.seibel.distanthorizons.core.util.ExceptionUtil;
import com.seibel.distanthorizons.core.wrapperInterfaces.chunk.IChunkWrapper;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

public final class ChunkGenEvent {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final AtomicInteger DEBUG_ID_REF = new AtomicInteger(0);
   public final int id = DEBUG_ID_REF.getAndIncrement();
   public final ThreadWorldGenParams threadedParam;
   public final DhChunkPos minChunkPos;
   public final int widthInChunks;
   public final EDhApiWorldGenerationStep targetGenerationStep;
   public final EDhApiDistantGeneratorMode generatorMode;
   public final boolean loadChunksFromDisk;
   public final CompletableFuture<Void> future;
   public final Consumer<IChunkWrapper> resultConsumer;

   public ChunkGenEvent(
      DhChunkPos minChunkPos,
      int widthInChunks,
      DhChunkGenerator generationGroup,
      EDhApiDistantGeneratorMode generatorMode,
      EDhApiWorldGenerationStep targetGenerationStep,
      boolean loadChunksFromDisk,
      Consumer<IChunkWrapper> resultConsumer
   ) {
      this.minChunkPos = minChunkPos;
      this.widthInChunks = widthInChunks;
      this.targetGenerationStep = targetGenerationStep;
      this.generatorMode = generatorMode;
      this.loadChunksFromDisk = loadChunksFromDisk;
      this.threadedParam = ThreadWorldGenParams.getOrMake(generationGroup.globalParams);
      this.future = new CompletableFuture<>();
      this.resultConsumer = resultConsumer;
   }

   public static ChunkGenEvent start(
      DhChunkPos minPos,
      int widthInChunks,
      DhChunkGenerator genEnvironment,
      EDhApiDistantGeneratorMode generatorMode,
      EDhApiWorldGenerationStep target,
      Consumer<IChunkWrapper> resultConsumer,
      ExecutorService worldGeneratorThreadPool
   ) {
      ChunkGenEvent genEvent = new ChunkGenEvent(minPos, widthInChunks, genEnvironment, generatorMode, target, true, resultConsumer);

      try {
         worldGeneratorThreadPool.execute(() -> {
            try {
               if (genEvent.generatorMode == EDhApiDistantGeneratorMode.INTERNAL_SERVER) {
                  genEnvironment.internalServerGenerator.generateChunksViaInternalServer(genEvent);
                  genEvent.future.complete(null);
               } else {
                  try {
                     genEnvironment.generateChunks(genEvent);
                  } catch (Throwable throwable) {
                     handleWorldGenThrowable(genEvent, throwable);
                  } finally {
                     genEvent.future.complete(null);
                  }
               }
            } catch (Throwable initialThrowable) {
               handleWorldGenThrowable(genEvent, initialThrowable);
            }
         });
      } catch (RejectedExecutionException e) {
         genEvent.future.completeExceptionally(e);
      }

      return genEvent;
   }

   private static void handleWorldGenThrowable(ChunkGenEvent generationEvent, Throwable initialThrowable) {
      Throwable throwable = initialThrowable;

      while (throwable instanceof CompletionException) {
         throwable = throwable.getCause();
      }

      boolean isShutdownException = ExceptionUtil.isShutdownException(throwable);
      if (isShutdownException) {
         generationEvent.future.cancel(false);
      } else {
         generationEvent.future.completeExceptionally(throwable);
      }
   }

   @Override
   public String toString() {
      return this.id + ":" + this.widthInChunks + "@" + this.minChunkPos + "(" + this.targetGenerationStep + ")";
   }
}
