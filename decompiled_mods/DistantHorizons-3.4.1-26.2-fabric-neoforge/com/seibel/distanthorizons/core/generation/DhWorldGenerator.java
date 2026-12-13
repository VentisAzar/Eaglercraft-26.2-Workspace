package com.seibel.distanthorizons.core.generation;

import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiDistantGeneratorMode;
import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiGeneratorPlan;
import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiWorldGenerationStep;
import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiWorldGeneratorReturnType;
import com.seibel.distanthorizons.api.interfaces.override.worldGenerator.IDhApiWorldGenerator;
import com.seibel.distanthorizons.api.objects.data.IDhApiFullDataSource;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.dataObjects.fullData.sources.FullDataSourceV2;
import com.seibel.distanthorizons.core.dataObjects.transformers.LodDataBuilder;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.level.IDhServerLevel;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.pos.DhChunkPos;
import com.seibel.distanthorizons.core.wrapperInterfaces.IWrapperFactory;
import com.seibel.distanthorizons.core.wrapperInterfaces.chunk.IChunkWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IServerLevelWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.worldGeneration.IChunkGenerator;
import com.seibel.distanthorizons.core.wrapperInterfaces.worldGeneration.IRoughGenerator;
import com.seibel.distanthorizons.coreapi.ModInfo;
import com.seibel.distanthorizons.coreapi.util.BitShiftUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.function.Consumer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class DhWorldGenerator implements IDhApiWorldGenerator {
   private static final IWrapperFactory WRAPPER_FACTORY = SingletonInjector.INSTANCE.get(IWrapperFactory.class);
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   public final IServerLevelWrapper serverLevelWrapper;
   public final IDhServerLevel serverLevel;
   public final IChunkGenerator chunkGenerator;
   @Nullable
   public final IRoughGenerator roughGenerator;

   public DhWorldGenerator(IDhServerLevel serverLevel) {
      this.serverLevel = serverLevel;
      this.serverLevelWrapper = serverLevel.getServerLevelWrapper();
      this.chunkGenerator = WRAPPER_FACTORY.createChunkGenerator(serverLevel);
      this.roughGenerator = WRAPPER_FACTORY.createRoughGenerator(serverLevel, this.chunkGenerator);
   }

   @Override
   public int getPriority() {
      return -1;
   }

   @Override
   public byte getSmallestDataDetailLevel() {
      return 0;
   }

   @Override
   public byte getLargestDataDetailLevel() {
      return (byte)(Config.Common.WorldGenerator.generatorPlan.get().surfaceGenEnabled ? 12 : 0);
   }

   @Override
   public EDhApiWorldGeneratorReturnType getReturnType() {
      return EDhApiWorldGeneratorReturnType.API_DATA_SOURCES;
   }

   @Override
   public boolean runApiValidation() {
      return ModInfo.IS_DEV_BUILD;
   }

   @Override
   public void preGeneratorTaskStart() {
      this.chunkGenerator.updateAllFutures();
   }

   @Override
   public CompletableFuture<Void> generateLod(
      int chunkPosMinX,
      int chunkPosMinZ,
      int posX,
      int posZ,
      byte detailLevel,
      IDhApiFullDataSource pooledFullDataSource,
      EDhApiDistantGeneratorMode generatorMode,
      ExecutorService worldGeneratorThreadPool,
      Consumer<IDhApiFullDataSource> resultConsumer
   ) {
      int widthInBlocks = BitShiftUtil.powerOfTwo(detailLevel + 6);
      int widthInChunks = widthInBlocks / 16;
      if (chunkGenAllowedForDetailLevel(detailLevel)) {
         return this.generateChunksAsync(
            chunkPosMinX, chunkPosMinZ, widthInChunks, pooledFullDataSource, generatorMode, worldGeneratorThreadPool, resultConsumer
         );
      } else if (this.roughGenerator == null) {
         throw new NullPointerException("No rough generator provided, this Minecraft version probably doesn't support rough surface generation.");
      } else {
         return CompletableFuture.runAsync(
            () -> this.roughGenerator.generateSurface(chunkPosMinX, chunkPosMinZ, posX, posZ, detailLevel, pooledFullDataSource, generatorMode, resultConsumer),
            worldGeneratorThreadPool
         );
      }
   }

   private static boolean chunkGenAllowedForDetailLevel(byte detailLevel) {
      EDhApiGeneratorPlan genPlan = Config.Common.WorldGenerator.generatorPlan.get();
      EDhApiDistantGeneratorMode chunkGenMode = Config.Common.WorldGenerator.chunkGeneratorMode.get();
      if (!genPlan.chunkGenEnabled) {
         return false;
      } else {
         return detailLevel > 0 ? false : !genPlan.surfaceGenEnabled || chunkGenMode != EDhApiDistantGeneratorMode.PRE_EXISTING_ONLY;
      }
   }

   @NotNull
   private CompletableFuture<Void> generateChunksAsync(
      int chunkPosMinX,
      int chunkPosMinZ,
      int widthInChunks,
      IDhApiFullDataSource pooledApiDataSource,
      EDhApiDistantGeneratorMode generatorMode,
      ExecutorService worldGeneratorThreadPool,
      Consumer<IDhApiFullDataSource> resultConsumer
   ) {
      FullDataSourceV2 pooledFullDataSource = (FullDataSourceV2)pooledApiDataSource;
      EDhApiWorldGenerationStep targetStep;
      switch (generatorMode) {
         case PRE_EXISTING_ONLY:
            targetStep = EDhApiWorldGenerationStep.EMPTY;
            break;
         case SURFACE:
            targetStep = EDhApiWorldGenerationStep.SURFACE;
            break;
         case FEATURES:
            targetStep = EDhApiWorldGenerationStep.FEATURES;
            break;
         case INTERNAL_SERVER:
            targetStep = EDhApiWorldGenerationStep.LIGHT;
            break;
         default:
            throw new IllegalArgumentException("no target step defined for generator mode: [" + generatorMode + "].");
      }

      ArrayList<IChunkWrapper> chunkList = new ArrayList<>(widthInChunks * widthInChunks);
      CompletableFuture<Void> genFuture = this.chunkGenerator
         .queueGenEvent(chunkPosMinX, chunkPosMinZ, widthInChunks, generatorMode, targetStep, worldGeneratorThreadPool, chunkWrapper -> {
            if (chunkWrapper != null) {
               chunkList.add(chunkWrapper);
            }
         });
      return genFuture.handle((voidObj, throwable) -> {
         for (int i = 0; i < chunkList.size(); i++) {
            IChunkWrapper chunkWrapper = chunkList.get(i);
            FullDataSourceV2 dataSource = LodDataBuilder.createFromChunk(this.serverLevelWrapper, chunkWrapper);

            try {
               if (dataSource != null) {
                  pooledFullDataSource.updateFromDataSource(dataSource);
               }
            } catch (Throwable t$) {
               if (dataSource != null) {
                  try {
                     dataSource.close();
                  } catch (Throwable x2) {
                     t$.addSuppressed(x2);
                  }
               }

               throw t$;
            }

            if (dataSource != null) {
               dataSource.close();
            }
         }

         pooledFullDataSource.recordLastSeen();
         resultConsumer.accept(pooledFullDataSource);
         boolean checkChunkHash = !Config.Common.LodBuilding.disableUnchangedChunkCheck.get();
         if (checkChunkHash) {
            HashMap<DhChunkPos, Integer> chunkHashByPos = new HashMap<>(chunkList.size());

            for (int i = 0; i < chunkList.size(); i++) {
               IChunkWrapper chunkWrapper = chunkList.get(i);
               chunkHashByPos.put(chunkWrapper.getChunkPos(), chunkWrapper.getBlockBiomeHashCode());
            }

            this.serverLevel.saveChunkHashes(chunkHashByPos);
         }

         return null;
      });
   }

   @Override
   public void close() {
      this.chunkGenerator.close();
      if (this.roughGenerator != null) {
         this.roughGenerator.close();
      }
   }
}
