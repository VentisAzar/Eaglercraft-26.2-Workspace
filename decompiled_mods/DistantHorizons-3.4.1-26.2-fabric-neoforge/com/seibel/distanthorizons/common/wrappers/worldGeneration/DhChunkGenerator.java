package com.seibel.distanthorizons.common.wrappers.worldGeneration;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.seibel.distanthorizons.api.DhApi;
import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiDistantGeneratorMode;
import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiGeneratorPlan;
import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiWorldGenerationStep;
import com.seibel.distanthorizons.common.wrappers.McObjectConverter;
import com.seibel.distanthorizons.common.wrappers.chunk.ChunkWrapper;
import com.seibel.distanthorizons.common.wrappers.world.ServerLevelWrapper;
import com.seibel.distanthorizons.common.wrappers.worldGeneration.chunkFileHandling.ChunkFileReader;
import com.seibel.distanthorizons.common.wrappers.worldGeneration.mimicObject.DhLitWorldGenRegion;
import com.seibel.distanthorizons.common.wrappers.worldGeneration.mimicObject.DummyLightEngine;
import com.seibel.distanthorizons.common.wrappers.worldGeneration.mimicObject.LightGetterAdaptor;
import com.seibel.distanthorizons.common.wrappers.worldGeneration.mimicObject.WorldGenStructFeatManager;
import com.seibel.distanthorizons.common.wrappers.worldGeneration.params.GlobalWorldGenParams;
import com.seibel.distanthorizons.common.wrappers.worldGeneration.step.StepBiomes;
import com.seibel.distanthorizons.common.wrappers.worldGeneration.step.StepFeatures;
import com.seibel.distanthorizons.common.wrappers.worldGeneration.step.StepNoise;
import com.seibel.distanthorizons.common.wrappers.worldGeneration.step.StepStructureReference;
import com.seibel.distanthorizons.common.wrappers.worldGeneration.step.StepStructureStart;
import com.seibel.distanthorizons.common.wrappers.worldGeneration.step.StepSurface;
import com.seibel.distanthorizons.core.api.internal.chunkUpdating.ChunkUpdateQueueManager;
import com.seibel.distanthorizons.core.api.internal.chunkUpdating.WorldChunkUpdateManager;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.generation.DhLightingEngine;
import com.seibel.distanthorizons.core.level.IDhServerLevel;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.pos.DhChunkPos;
import com.seibel.distanthorizons.core.sql.dto.BeaconBeamDTO;
import com.seibel.distanthorizons.core.util.ExceptionUtil;
import com.seibel.distanthorizons.core.util.LodUtil;
import com.seibel.distanthorizons.core.util.TimerUtil;
import com.seibel.distanthorizons.core.util.gridList.ArrayGridList;
import com.seibel.distanthorizons.core.util.objects.UncheckedInterruptedException;
import com.seibel.distanthorizons.core.wrapperInterfaces.chunk.ChunkLightStorage;
import com.seibel.distanthorizons.core.wrapperInterfaces.chunk.IChunkWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.worldGeneration.IChunkGenerator;
import com.seibel.distanthorizons.coreapi.ModInfo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.DebugLevelSource;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class DhChunkGenerator implements IChunkGenerator {
   public static final DhLogger LOGGER = new DhLoggerBuilder().name("LOD World Gen").fileLevelConfig(Config.Common.Logging.logWorldGenEventToFile).build();
   public static final DhLogger RATE_LIMITED_LOGGER = new DhLoggerBuilder().name("LOD World Gen").maxCountPerSecond(1).build();
   @NotNull
   public static final ImmutableMap<EDhApiWorldGenerationStep, Integer> WORLD_GEN_CHUNK_BORDER_NEEDED_BY_GEN_STEP;
   public static final int MAX_WORLD_GEN_CHUNK_BORDER_NEEDED;
   public static final long EXCEPTION_TIMER_RESET_TIME = TimeUnit.NANOSECONDS.convert(1L, TimeUnit.SECONDS);
   public static final int EXCEPTION_COUNTER_TRIGGER = 20;
   private static final int MS_TO_IGNORE_CHUNK_AFTER_COMPLETION = 5000;
   private final IDhServerLevel dhServerLevel;
   @Nullable
   private final ChunkUpdateQueueManager updateManager;
   public final DhInternalServerGenerator internalServerGenerator;
   public final ChunkFileReader chunkFileReader;
   private final Timer chunkSaveIgnoreTimer = TimerUtil.CreateTimer("ChunkSaveIgnoreTimer");
   public final LinkedBlockingQueue<ChunkGenEvent> generationEventQueue = new LinkedBlockingQueue<>();
   public final GlobalWorldGenParams globalParams;
   public final StepStructureStart stepStructureStart = new StepStructureStart(this);
   public final StepStructureReference stepStructureReference = new StepStructureReference(this);
   public final StepBiomes stepBiomes = new StepBiomes(this);
   public final StepNoise stepNoise = new StepNoise(this);
   public final StepSurface stepSurface = new StepSurface(this);
   public final StepFeatures stepFeatures = new StepFeatures(this);
   public boolean unsafeThreadingRecorded = false;
   public boolean generatedChunkWithoutBiomeWarningLogged = false;
   public int unknownExceptionCount = 0;
   public long lastExceptionTriggerTime = 0L;

   public DhChunkGenerator(IDhServerLevel dhServerLevel) {
      this.dhServerLevel = dhServerLevel;
      this.updateManager = WorldChunkUpdateManager.INSTANCE.getByLevelWrapper(this.dhServerLevel.getServerLevelWrapper());
      this.globalParams = new GlobalWorldGenParams(dhServerLevel);
      this.internalServerGenerator = new DhInternalServerGenerator(this.globalParams, this.dhServerLevel);
      this.chunkFileReader = new ChunkFileReader(this.globalParams);
      ChunkGenerator generator = ((ServerLevelWrapper)dhServerLevel.getServerLevelWrapper()).getLevel().getChunkSource().getGenerator();
      boolean isMcGenerator = generator instanceof NoiseBasedChunkGenerator || generator instanceof DebugLevelSource || generator instanceof FlatLevelSource;
      if (!isMcGenerator) {
         if (generator.getClass().toString().equals("class com.terraforged.mod.chunk.TFChunkGenerator")) {
            LOGGER.info("TerraForge Chunk Generator detected: [" + generator.getClass() + "], Distant Generation will try its best to support it.");
            LOGGER.info("If it does crash, turn Distant Generation off or set it to to [" + EDhApiDistantGeneratorMode.PRE_EXISTING_ONLY + "].");
         } else {
            LOGGER.warn("Unknown Chunk Generator detected: [" + generator.getClass() + "], Distant Generation May Fail!");
            LOGGER.warn("If it does crash, disable Distant Generation or set the Generation Mode to [" + EDhApiDistantGeneratorMode.PRE_EXISTING_ONLY + "].");
         }
      }
   }

   public <T> T confirmFutureWasRunSynchronously(CompletableFuture<T> future) {
      if (!this.unsafeThreadingRecorded && !future.isDone()) {
         LOGGER.warn(
            "Unsafe MultiThreading in Distant Horizons Chunk Generator. \nThis can happen if world generation is run on one of Minecraft's thread pools instead of the thread DH provided. \nThis can likely be ignored, however if world generator crashes occur setting DH's world generation thread count to 1 may improve stability. ",
            new RuntimeException("Incorrect thread pool use")
         );
         this.unsafeThreadingRecorded = true;
      }

      return future.join();
   }

   @Override
   public void updateAllFutures() {
      if (this.unknownExceptionCount > 0 && System.nanoTime() - this.lastExceptionTriggerTime >= EXCEPTION_TIMER_RESET_TIME) {
         this.unknownExceptionCount = 0;
      }

      Iterator<ChunkGenEvent> iter = this.generationEventQueue.iterator();

      while (iter.hasNext()) {
         ChunkGenEvent event = iter.next();
         if (event.future.isDone()) {
            if (event.future.isCompletedExceptionally() && !event.future.isCancelled()) {
               try {
                  event.future.get();
                  LodUtil.assertNotReach("Exceptionally completed world gen Future should have thrown an exception.");
               } catch (Exception e) {
                  this.unknownExceptionCount++;
                  this.lastExceptionTriggerTime = System.nanoTime();
                  LOGGER.error("Batching World Generator event [" + event + "] threw an exception: " + e.getMessage(), e);
               }
            }

            iter.remove();
         }
      }

      if (this.unknownExceptionCount > 20) {
         LOGGER.error("Too many exceptions in Batching World Generator! Disabling the generator.");
         this.unknownExceptionCount = 0;
         Config.Common.WorldGenerator.generatorPlan.set(EDhApiGeneratorPlan.DISABLED);
      }
   }

   public void generateChunks(ChunkGenEvent genEvent) throws RejectedExecutionException {
      LodUtil.assertTrue(genEvent.widthInChunks % 2 == 0, "Generation events are expected to be an evan number of chunks wide.");
      if (!DhApi.isDhThread() && ModInfo.IS_DEV_BUILD) {
         throw new IllegalStateException(
            "Batch world generation should be called from one of DH's world gen thread. Current thread: [" + Thread.currentThread().getName() + "]"
         );
      }

      int borderSize = MAX_WORLD_GEN_CHUNK_BORDER_NEEDED;
      int refSize = genEvent.widthInChunks - 1 + borderSize * 2;
      int refPosX = genEvent.minChunkPos.getX() - borderSize;
      int refPosZ = genEvent.minChunkPos.getZ() - borderSize;
      LightGetterAdaptor lightGetterAdaptor = new LightGetterAdaptor(this.globalParams.mcServerLevel);
      DummyLightEngine dummyLightEngine = new DummyLightEngine(lightGetterAdaptor);
      Map<DhChunkPos, ChunkLightStorage> chunkSkyLightingByDhPos = Collections.synchronizedMap(new HashMap<>());
      Map<DhChunkPos, ChunkLightStorage> chunkBlockLightingByDhPos = Collections.synchronizedMap(new HashMap<>());
      Map<DhChunkPos, ChunkWrapper> chunkWrappersByDhPos = Collections.synchronizedMap(new HashMap<>());
      HashMap<DhChunkPos, CompletableFuture<ChunkWrapper>> readFutureByDhChunkPos = new HashMap<>();
      Iterator<ChunkPos> existingChunkPosIterator = ChunkPosGenStream.getIterator(
         genEvent.minChunkPos.getX(), genEvent.minChunkPos.getZ(), genEvent.widthInChunks, 0
      );

      while (existingChunkPosIterator.hasNext()) {
         ChunkPos chunkPos = existingChunkPosIterator.next();
         DhChunkPos dhChunkPos = McObjectConverter.convert(chunkPos);
         CompletableFuture<ChunkWrapper> getExistingChunkFuture = this.chunkFileReader
            .createEmptyOrPreExistingChunkWrapperAsync(
               dhChunkPos.getX(), dhChunkPos.getZ(), genEvent.loadChunksFromDisk, chunkSkyLightingByDhPos, chunkBlockLightingByDhPos, chunkWrappersByDhPos
            );
         readFutureByDhChunkPos.put(dhChunkPos, getExistingChunkFuture);
      }

      for (CompletableFuture<ChunkWrapper> readChunkFuture : readFutureByDhChunkPos.values()) {
         readChunkFuture.join();
      }

      Iterator<ChunkPos> emptyChunkPosIterator = ChunkPosGenStream.getIterator(
         genEvent.minChunkPos.getX(), genEvent.minChunkPos.getZ(), genEvent.widthInChunks, 8
      );

      while (emptyChunkPosIterator.hasNext()) {
         ChunkPos chunkPos = emptyChunkPosIterator.next();
         DhChunkPos dhChunkPos = McObjectConverter.convert(chunkPos);
         if (!readFutureByDhChunkPos.containsKey(dhChunkPos)) {
            ChunkWrapper chunkWrapper = this.chunkFileReader.CreateProtoChunkWrapper(this.globalParams.mcServerLevel, chunkPos);
            chunkWrappersByDhPos.put(dhChunkPos, chunkWrapper);
         }
      }

      try {
         for (int xOffset = 0; xOffset < 2; xOffset++) {
            int xOffsetFinal = xOffset;

            for (int zOffset = 0; zOffset < 2; zOffset++) {
               int zOffsetFinal = zOffset;
               int radius = refSize / 2;
               int centerX = refPosX + radius + xOffset;
               int centerZ = refPosZ + radius + zOffset;
               DhChunkGenerator.IEmptyChunkRetrievalFunc fallbackChunkGetterFunc = (chunkPosX, chunkPosZ) -> Objects.requireNonNull(
                  chunkWrappersByDhPos.get(new DhChunkPos(chunkPosX, chunkPosZ)).getChunk(),
                  () -> String.format("Requested chunk [%d, %d] unavailable during world generation", chunkPosX, chunkPosZ)
               );
               ArrayGridList<ChunkAccess> regionChunks = new ArrayGridList<>(
                  refSize, (relX, relZ) -> fallbackChunkGetterFunc.getChunk(relX + refPosX + xOffsetFinal, relZ + refPosZ + zOffsetFinal)
               );
               ChunkAccess centerChunk = regionChunks.stream()
                  .filter(chunk -> chunk.getPos().x() == centerX && chunk.getPos().z() == centerZ)
                  .findFirst()
                  .orElseGet(() -> regionChunks.getFirst());
               DhLitWorldGenRegion region = new DhLitWorldGenRegion(
                  centerX,
                  centerZ,
                  centerChunk,
                  this.globalParams.mcServerLevel,
                  dummyLightEngine,
                  regionChunks,
                  ChunkStatus.STRUCTURE_STARTS,
                  radius,
                  fallbackChunkGetterFunc
               );
               lightGetterAdaptor.setRegion(region);
               genEvent.threadedParam.makeStructFeatManager(region, this.globalParams);
               ArrayGridList<ChunkWrapper> chunkWrapperList = new ArrayGridList<>(regionChunks.gridSize);
               regionChunks.forEachPos((relX, relZ) -> {
                  DhChunkPos chunkPos = new DhChunkPos(relX + refPosX + xOffsetFinal, relZ + refPosZ + zOffsetFinal);
                  ChunkAccess chunk = regionChunks.get(relX, relZ);
                  if (chunkWrappersByDhPos.containsKey(chunkPos)) {
                     chunkWrapperList.set(relX, relZ, chunkWrappersByDhPos.get(chunkPos));
                  } else if (chunk != null) {
                     ChunkWrapper chunkWrapper = new ChunkWrapper(chunk, this.dhServerLevel.getLevelWrapper());
                     chunkWrapper.createDhHeightMaps();
                     chunkWrapperList.set(relX, relZ, chunkWrapper);
                     if (chunkBlockLightingByDhPos.containsKey(chunkWrapper.getChunkPos())) {
                        ChunkLightStorage blockLightStorage = chunkBlockLightingByDhPos.get(chunkWrapper.getChunkPos());
                        if (blockLightStorage != null && !blockLightStorage.isEmpty()) {
                           chunkWrapper.setBlockLightStorage(blockLightStorage);
                           chunkWrapper.setIsDhBlockLightCorrect(true);
                        }

                        ChunkLightStorage skyLightStorage = chunkSkyLightingByDhPos.get(chunkWrapper.getChunkPos());
                        if (skyLightStorage != null && !skyLightStorage.isEmpty()) {
                           chunkWrapper.setSkyLightStorage(skyLightStorage);
                           chunkWrapper.setIsDhSkyLightCorrect(true);
                        }
                     }

                     chunkWrappersByDhPos.put(chunkPos, chunkWrapper);
                  } else {
                     LodUtil.assertNotReach("Programmer Error: No chunk found in grid list, position offset is likely wrong.");
                  }
               });

               try {
                  WorldGenStructFeatManager.setThreadLocalOverride(genEvent.threadedParam.structFeatManager);
                  this.generateDirect(genEvent, chunkWrapperList, region);
               } catch (InterruptedException e) {
                  throw new CompletionException(e);
               } finally {
                  WorldGenStructFeatManager.clearThreadOverride();
               }
            }
         }

         Iterator<ChunkPos> iterator = ChunkPosGenStream.getIterator(genEvent.minChunkPos.getX(), genEvent.minChunkPos.getZ(), genEvent.widthInChunks, 0);

         while (iterator.hasNext()) {
            ChunkPos chunkPos = iterator.next();
            DhChunkPos dhChunkPos = McObjectConverter.convert(chunkPos);
            ChunkWrapper wrappedChunk = chunkWrappersByDhPos.get(dhChunkPos);
            if (wrappedChunk.getStatus().isOrAfter(ChunkStatus.BIOMES)) {
               genEvent.resultConsumer.accept(wrappedChunk);
            } else if (!this.generatedChunkWithoutBiomeWarningLogged) {
               this.generatedChunkWithoutBiomeWarningLogged = true;
               LOGGER.warn("Chunk [" + dhChunkPos + "] wasn't generated up to BIOMES, world gen may appear empty.");
            }
         }
      } catch (CompletionException | UncheckedInterruptedException e) {
         boolean isShutdownException = ExceptionUtil.isShutdownException(e);
         if (!isShutdownException) {
            LOGGER.error("Completion error during world gen for min chunk pos [" + genEvent.minChunkPos + "], error: [" + e.getMessage() + "].", e);
         }
      } catch (Exception e) {
         LOGGER.error("Unexpected error during world gen for min chunk pos [" + genEvent.minChunkPos + "], error: [" + e.getMessage() + "].", e);
      }
   }

   public void generateDirect(ChunkGenEvent genEvent, ArrayGridList<ChunkWrapper> chunkWrappersToGenerate, DhLitWorldGenRegion region) throws InterruptedException {
      if (!Thread.interrupted()) {
         try {
            chunkWrappersToGenerate.forEach(chunkWrapperx -> {
               if (chunkWrapperx.getChunk() instanceof ProtoChunk protoChunk) {
                  protoChunk.setLightEngine(region.getLightEngine());
               }

               if (this.updateManager != null) {
                  this.updateManager.addPosToIgnore(chunkWrapperx.getChunkPos());
               }
            });
            if (genEvent.generatorMode == EDhApiDistantGeneratorMode.PRE_EXISTING_ONLY) {
               this.stepBiomes.generateGroup(genEvent.threadedParam, region, GetCutoutFrom(chunkWrappersToGenerate, EDhApiWorldGenerationStep.BIOMES));
               return;
            }

            EDhApiWorldGenerationStep step = genEvent.targetGenerationStep;
            if (step == EDhApiWorldGenerationStep.EMPTY) {
               return;
            }

            throwIfThreadInterrupted();
            this.stepStructureStart
               .generateGroup(genEvent.threadedParam, region, GetCutoutFrom(chunkWrappersToGenerate, EDhApiWorldGenerationStep.STRUCTURE_START));
            if (step == EDhApiWorldGenerationStep.STRUCTURE_START) {
               return;
            }

            throwIfThreadInterrupted();
            this.stepStructureReference
               .generateGroup(genEvent.threadedParam, region, GetCutoutFrom(chunkWrappersToGenerate, EDhApiWorldGenerationStep.STRUCTURE_REFERENCE));
            if (step == EDhApiWorldGenerationStep.STRUCTURE_REFERENCE) {
               return;
            }

            throwIfThreadInterrupted();
            this.stepBiomes.generateGroup(genEvent.threadedParam, region, GetCutoutFrom(chunkWrappersToGenerate, EDhApiWorldGenerationStep.BIOMES));
            if (step == EDhApiWorldGenerationStep.BIOMES) {
               return;
            }

            throwIfThreadInterrupted();
            this.stepNoise.generateGroup(genEvent.threadedParam, region, GetCutoutFrom(chunkWrappersToGenerate, EDhApiWorldGenerationStep.NOISE));
            if (step == EDhApiWorldGenerationStep.NOISE) {
               return;
            }

            throwIfThreadInterrupted();
            this.stepSurface.generateGroup(genEvent.threadedParam, region, GetCutoutFrom(chunkWrappersToGenerate, EDhApiWorldGenerationStep.SURFACE));
            if (step != EDhApiWorldGenerationStep.SURFACE) {
               throwIfThreadInterrupted();

               for (ChunkWrapper chunkWrapper : chunkWrappersToGenerate) {
                  ChunkAccess chunk = chunkWrapper.getChunk();
                  Heightmap.primeHeightmaps(chunk, ChunkStatus.CARVERS.heightmapsAfter());
               }

               throwIfThreadInterrupted();
               this.stepFeatures.generateGroup(genEvent.threadedParam, region, GetCutoutFrom(chunkWrappersToGenerate, EDhApiWorldGenerationStep.FEATURES));
               return;
            }
         } finally {
            int maxSkyLight = this.dhServerLevel.getServerLevelWrapper().hasSkyLight() ? 15 : 0;
            ArrayList<IChunkWrapper> iChunkWrapperList = new ArrayList<>();

            for (int i = 0; i < chunkWrappersToGenerate.size(); i++) {
               ChunkWrapper chunkWrapper = chunkWrappersToGenerate.get(i);
               if (chunkWrapper.getStatus() != ChunkStatus.EMPTY) {
                  iChunkWrapperList.add(chunkWrapper);
               }
            }

            for (int i = 0; i < iChunkWrapperList.size(); i++) {
               ChunkWrapper centerChunkWrapper = (ChunkWrapper)iChunkWrapperList.get(i);
               if (centerChunkWrapper != null) {
                  throwIfThreadInterrupted();
                  centerChunkWrapper.createDhHeightMaps();
                  if (!centerChunkWrapper.isDhBlockLightingCorrect()) {
                     DhLightingEngine.INSTANCE.bakeChunkBlockLighting(centerChunkWrapper, iChunkWrapperList, maxSkyLight);
                  }

                  List<BeaconBeamDTO> activeBeamList = centerChunkWrapper.getAllActiveBeacons(iChunkWrapperList);
                  if (!activeBeamList.isEmpty()) {
                     this.dhServerLevel.updateBeaconBeamsForChunkPos(centerChunkWrapper.getChunkPos(), activeBeamList);
                  }
               }
            }

            int i = 0;

            while (true) {
               if (i >= iChunkWrapperList.size()) {
                  ;
               } else {
                  final ChunkWrapper chunkWrapper = (ChunkWrapper)iChunkWrapperList.get(i);
                  if (chunkWrapper != null) {
                     this.chunkSaveIgnoreTimer.schedule(new TimerTask() {
                        @Override
                        public void run() {
                           if (DhChunkGenerator.this.updateManager != null) {
                              DhChunkGenerator.this.updateManager.removePosToIgnore(chunkWrapper.getChunkPos());
                           }
                        }
                     }, 5000L);
                  }

                  i++;
               }
            }
         }
      }
   }

   private static <T> ArrayGridList<T> GetCutoutFrom(ArrayGridList<T> total, int border) {
      return new ArrayGridList<>(total, border, total.gridSize - border);
   }

   private static <T> ArrayGridList<T> GetCutoutFrom(ArrayGridList<T> total, EDhApiWorldGenerationStep step) {
      return GetCutoutFrom(total, (Integer)WORLD_GEN_CHUNK_BORDER_NEEDED_BY_GEN_STEP.get(step));
   }

   @Override
   public CompletableFuture<Void> queueGenEvent(
      int chunkPosMinX,
      int chunkPosMinZ,
      int chunkWidthCount,
      EDhApiDistantGeneratorMode generatorMode,
      EDhApiWorldGenerationStep targetStep,
      ExecutorService worldGeneratorThreadPool,
      Consumer<IChunkWrapper> resultConsumer
   ) {
      ChunkGenEvent genEvent = ChunkGenEvent.start(
         new DhChunkPos(chunkPosMinX, chunkPosMinZ), chunkWidthCount, this, generatorMode, targetStep, resultConsumer, worldGeneratorThreadPool
      );
      this.generationEventQueue.add(genEvent);
      return genEvent.future;
   }

   @Override
   public void close() {
      LOGGER.info("Closing [" + DhChunkGenerator.class.getSimpleName() + "]");
      Iterator<ChunkGenEvent> genEventIter = this.generationEventQueue.iterator();

      while (genEventIter.hasNext()) {
         ChunkGenEvent event = genEventIter.next();
         event.future.cancel(true);
         genEventIter.remove();
      }

      this.internalServerGenerator.close();
      this.chunkFileReader.close();
   }

   public static void throwIfThreadInterrupted() throws InterruptedException {
      if (Thread.interrupted()) {
         throw new InterruptedException("[" + DhChunkGenerator.class.getSimpleName() + "] task interrupted.");
      }
   }

   static {
      Builder<EDhApiWorldGenerationStep, Integer> builder = ImmutableMap.builder();
      builder.put(EDhApiWorldGenerationStep.EMPTY, 1);
      builder.put(EDhApiWorldGenerationStep.STRUCTURE_START, 0);
      builder.put(EDhApiWorldGenerationStep.STRUCTURE_REFERENCE, 0);
      builder.put(EDhApiWorldGenerationStep.BIOMES, 0);
      builder.put(EDhApiWorldGenerationStep.NOISE, 0);
      builder.put(EDhApiWorldGenerationStep.SURFACE, 0);
      builder.put(EDhApiWorldGenerationStep.CARVERS, 0);
      builder.put(EDhApiWorldGenerationStep.LIQUID_CARVERS, 0);
      builder.put(EDhApiWorldGenerationStep.FEATURES, 0);
      builder.put(EDhApiWorldGenerationStep.TERRAIN, 0);
      builder.put(EDhApiWorldGenerationStep.LIGHT, 0);
      WORLD_GEN_CHUNK_BORDER_NEEDED_BY_GEN_STEP = builder.build();

      for (EDhApiWorldGenerationStep step : EDhApiWorldGenerationStep.values()) {
         if (step.value >= 0 && step != EDhApiWorldGenerationStep.DOWN_SAMPLED && !WORLD_GEN_CHUNK_BORDER_NEEDED_BY_GEN_STEP.containsKey(step)) {
            throw new IllegalStateException("World gen step [" + step + "] doesn't have a chunk border defined.");
         }
      }

      MAX_WORLD_GEN_CHUNK_BORDER_NEEDED = 0;
   }

   @FunctionalInterface
   public interface IEmptyChunkRetrievalFunc {
      ChunkAccess getChunk(int var1, int var2);
   }
}
