package com.seibel.distanthorizons.core.generation.queues;

import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiDistantGeneratorMode;
import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiGeneratorPlan;
import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiWorldGeneratorReturnType;
import com.seibel.distanthorizons.api.interfaces.override.worldGenerator.IDhApiWorldGenerator;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiDebugWireframeRenderer;
import com.seibel.distanthorizons.api.objects.data.DhApiChunk;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.dataObjects.fullData.sources.FullDataSourceV2;
import com.seibel.distanthorizons.core.dataObjects.transformers.LodDataBuilder;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.generation.DhLightingEngine;
import com.seibel.distanthorizons.core.generation.tasks.DataSourceRetrievalResult;
import com.seibel.distanthorizons.core.generation.tasks.DataSourceRetrievalTask;
import com.seibel.distanthorizons.core.level.IDhServerLevel;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.pos.DhChunkPos;
import com.seibel.distanthorizons.core.pos.DhSectionPos;
import com.seibel.distanthorizons.core.pos.blockPos.DhBlockPos2D;
import com.seibel.distanthorizons.core.render.renderer.DebugWireframeHandler;
import com.seibel.distanthorizons.core.render.renderer.IDebugRenderable;
import com.seibel.distanthorizons.core.util.ExceptionUtil;
import com.seibel.distanthorizons.core.util.LodUtil;
import com.seibel.distanthorizons.core.util.ThreadUtil;
import com.seibel.distanthorizons.core.util.objects.DataCorruptedException;
import com.seibel.distanthorizons.core.util.objects.RollingAverage;
import com.seibel.distanthorizons.core.util.objects.UncheckedInterruptedException;
import com.seibel.distanthorizons.core.util.threading.PriorityTaskPicker;
import com.seibel.distanthorizons.core.util.threading.ThreadPoolUtil;
import com.seibel.distanthorizons.core.world.DhApiWorldProxy;
import com.seibel.distanthorizons.core.wrapperInterfaces.IWrapperFactory;
import com.seibel.distanthorizons.core.wrapperInterfaces.chunk.IChunkWrapper;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;

public class WorldGenerationQueue implements IFullDataSourceRetrievalQueue, IDebugRenderable {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final IWrapperFactory WRAPPER_FACTORY = SingletonInjector.INSTANCE.get(IWrapperFactory.class);
   private static final DebugWireframeHandler DEBUG_RENDERER = SingletonInjector.INSTANCE.get(DebugWireframeHandler.class);
   private final IDhApiWorldGenerator generator;
   private final IDhServerLevel level;
   private final ConcurrentHashMap<Long, DataSourceRetrievalTask> waitingTaskByPos = new ConcurrentHashMap<>();
   private final ConcurrentHashMap<Long, DataSourceRetrievalTask> inProgressGenTasksByLodPos = new ConcurrentHashMap<>();
   private boolean canRegenerate = false;
   private volatile CompletableFuture<Void> generatorClosingFuture = null;
   private final ExecutorService queueingThread = ThreadUtil.makeSingleThreadPool("World Gen Queue");
   private boolean generationQueueRunning = false;
   private DhBlockPos2D generationTargetPos = DhBlockPos2D.ZERO;
   private long estimatedRemainingChunkCount = 0L;
   private final RollingAverage rollingAverageChunkGenTimeInMs = new RollingAverage(Runtime.getRuntime().availableProcessors() * 500);

   @Override
   public RollingAverage getRollingAverageChunkGenTimeInMs() {
      return this.rollingAverageChunkGenTimeInMs;
   }

   public WorldGenerationQueue(IDhApiWorldGenerator generator, IDhServerLevel level) {
      LOGGER.info("Creating world gen queue");
      this.generator = generator;
      this.level = level;
      DEBUG_RENDERER.register(this, Config.Client.Advanced.Debugging.DebugWireframe.showWorldGenQueue);
      LOGGER.info("Created world gen queue");
   }

   @Override
   public CompletableFuture<DataSourceRetrievalResult> submitRetrievalTask(long pos, byte requiredDataDetail) {
      if (this.generatorClosingFuture != null) {
         CompletableFuture<DataSourceRetrievalResult> future = new CompletableFuture<>();
         future.completeExceptionally(new CancellationException());
         return future;
      }

      DataSourceRetrievalTask existingGenTask = this.waitingTaskByPos.get(pos);
      if (existingGenTask != null) {
         return existingGenTask.future;
      }

      if (requiredDataDetail < this.generator.getSmallestDataDetailLevel()) {
         throw new UnsupportedOperationException("Current generator does not meet requiredDataDetail level");
      }

      if (requiredDataDetail > this.generator.getLargestDataDetailLevel()) {
         requiredDataDetail = this.generator.getLargestDataDetailLevel();
      }

      LodUtil.assertTrue(DhSectionPos.getDetailLevel(pos) > requiredDataDetail + 4);
      byte finalRequiredDataDetail = requiredDataDetail;
      DataSourceRetrievalTask queuedTask = this.waitingTaskByPos
         .compute(
            pos,
            (newPos, existingTask) -> (DataSourceRetrievalTask)(existingTask != null ? existingTask : new DataSourceRetrievalTask(pos, finalRequiredDataDetail))
         );
      return queuedTask.future;
   }

   @Override
   public void removeRetrievalRequestIf(DhSectionPos.IPrimitiveLongConsumer removeIf) {
      this.waitingTaskByPos.forEachKey(100L, genPos -> {
         if (removeIf.accept(genPos)) {
            DataSourceRetrievalTask removedTask = this.waitingTaskByPos.remove(genPos);
            if (removedTask != null) {
               removedTask.future.cancel(true);
            }
         }
      });
   }

   @Override
   public boolean requestPosExistsWhere(DhSectionPos.IPrimitiveLongConsumer returnTrueIf) {
      AtomicBoolean taskFound = new AtomicBoolean(false);
      this.waitingTaskByPos.forEachKey(100L, genPos -> {
         if (returnTrueIf.accept(genPos)) {
            taskFound.set(true);
         }
      });
      return taskFound.get();
   }

   @Override
   public boolean getCanRegenerate() {
      return this.canRegenerate;
   }

   @Override
   public void setCanRegenerate(boolean canRegen) {
      this.canRegenerate = canRegen;
   }

   @Override
   public void startAndSetTargetPos(DhBlockPos2D targetPos) {
      this.generationTargetPos = targetPos;
      this.tryQueueNewWorldGenRequestsAsync();
   }

   private synchronized void tryQueueNewWorldGenRequestsAsync() {
      if (DhApiWorldProxy.INSTANCE.worldLoaded() && !DhApiWorldProxy.INSTANCE.tryGetReadOnly()) {
         if (!this.generationQueueRunning) {
            this.generationQueueRunning = true;
            this.queueingThread.execute(() -> {
               try {
                  this.generator.preGeneratorTaskStart();
                  boolean taskStarted = true;

                  while (!this.isGeneratorBusy() && taskStarted) {
                     taskStarted = this.tryStartNextWorldGenTask(this.generationTargetPos);
                  }
               } catch (Exception e) {
                  LOGGER.error("queueing exception: " + e.getMessage(), e);
               } finally {
                  this.generationQueueRunning = false;
               }
            });
         }
      }
   }

   private boolean isGeneratorBusy() {
      PriorityTaskPicker.Executor executor = ThreadPoolUtil.getWorldGenExecutor();
      if (executor == null) {
         return true;
      }

      int worldGenThreadCount = Math.max(Config.Common.MultiThreading.numberOfThreads.get(), 1);
      return this.inProgressGenTasksByLodPos.size() > worldGenThreadCount;
   }

   private boolean tryStartNextWorldGenTask(DhBlockPos2D targetPos) {
      if (this.waitingTaskByPos.isEmpty()) {
         return false;
      }

      WorldGenerationQueue.TaskDistancePair closestTaskPair = this.waitingTaskByPos.reduceEntries(1024L, entry -> {
         DataSourceRetrievalTask task = entry.getValue();
         int distance = DhSectionPos.getCenterBlockPos(task.pos).chebyshevDist(targetPos);
         distance /= DhSectionPos.getDetailLevel(task.pos);
         return new WorldGenerationQueue.TaskDistancePair(entry.getValue(), distance);
      }, (aTaskPair, bTaskPair) -> (WorldGenerationQueue.TaskDistancePair)(aTaskPair.dist < bTaskPair.dist ? aTaskPair : bTaskPair));
      if (closestTaskPair == null) {
         return false;
      }

      DataSourceRetrievalTask closestTask = closestTaskPair.task;
      this.waitingTaskByPos.remove(closestTask.pos, closestTask);
      if (this.canGenerateDetailLevel(DhSectionPos.getDetailLevel(closestTask.pos))) {
         DataSourceRetrievalTask existingTask = this.inProgressGenTasksByLodPos.get(closestTask.pos);
         if (existingTask == null) {
            this.startWorldGenTaskGroup(closestTask);
         } else {
            existingTask.future.thenApply(result -> {
               if (result.dataSource != null) {
                  result.dataSource.recordLastSeen();
               }

               closestTask.future.complete(result);
               return closestTask.future;
            });
            existingTask.future.exceptionally(throwable -> {
               closestTask.future.completeExceptionally(throwable);
               return null;
            });
         }
      } else {
         closestTask.future.complete(DataSourceRetrievalResult.CreateSplit());
      }

      return true;
   }

   private boolean canGenerateDetailLevel(byte taskDetailLevel) {
      byte requestedDetailLevel = (byte)(taskDetailLevel - 6);
      return this.generator.getSmallestDataDetailLevel() <= requestedDetailLevel && requestedDetailLevel <= this.generator.getLargestDataDetailLevel();
   }

   private void startWorldGenTaskGroup(DataSourceRetrievalTask worldGenTask) {
      long taskPos = worldGenTask.pos;
      long generationStartMsTime = System.currentTimeMillis();
      CompletableFuture<FullDataSourceV2> generationFuture = this.startGenerationEvent(worldGenTask);
      generationFuture.thenRun(() -> {
         long totalGenTimeInMs = System.currentTimeMillis() - generationStartMsTime;
         int chunkCount = worldGenTask.widthInChunks * worldGenTask.widthInChunks;
         double timePerChunk = (double)totalGenTimeInMs / chunkCount;
         this.rollingAverageChunkGenTimeInMs.add(timePerChunk);
      });
      generationFuture.handle((fullDataSource, exception) -> {
         try {
            boolean taskRemoved = this.inProgressGenTasksByLodPos.remove(taskPos, worldGenTask);
            if (exception != null) {
               if (!ExceptionUtil.isInterruptOrReject(exception)) {
                  LOGGER.error("Error generating data for pos: " + DhSectionPos.toString(taskPos), exception);
               }

               LodUtil.assertTrue(fullDataSource == null);
               worldGenTask.future.completeExceptionally(exception);
            } else {
               fullDataSource.recordLastSeen();
               LodUtil.assertTrue(taskRemoved, "Unable to find in progress generator task with position [" + DhSectionPos.toString(taskPos) + "]");
               worldGenTask.future.complete(DataSourceRetrievalResult.CreateSuccess(taskPos, fullDataSource));
            }
         } catch (Exception e) {
            LOGGER.error("Unexpected error completing world gen task at pos: [" + DhSectionPos.toString(taskPos) + "].", e);
            worldGenTask.future.completeExceptionally(e);
         } finally {
            this.tryQueueNewWorldGenRequestsAsync();
         }

         return null;
      });
   }

   private CompletableFuture<FullDataSourceV2> startGenerationEvent(DataSourceRetrievalTask task) {
      this.inProgressGenTasksByLodPos.put(task.pos, task);
      DhChunkPos chunkPosMin = new DhChunkPos(new DhBlockPos2D(DhSectionPos.getMinCornerBlockX(task.pos), DhSectionPos.getMinCornerBlockZ(task.pos)));
      EDhApiDistantGeneratorMode generatorMode = Config.Common.WorldGenerator.chunkGeneratorMode.get();
      EDhApiWorldGeneratorReturnType returnType = this.generator.getReturnType();
      switch (returnType) {
         case VANILLA_CHUNKS:
            return this.startVanillaChunkGenerationEvent(task, chunkPosMin, generatorMode);
         case API_CHUNKS:
            return this.startApiChunkGenerationEvent(task, chunkPosMin, generatorMode);
         case API_DATA_SOURCES:
            return this.startApiDataSourceGenerationEvent(task, chunkPosMin, generatorMode);
         default:
            Config.Common.WorldGenerator.generatorPlan.set(EDhApiGeneratorPlan.DISABLED);
            throw new LodUtil.AssertFailureException("Unknown return type: [" + returnType + "].");
      }
   }

   private CompletableFuture<FullDataSourceV2> startVanillaChunkGenerationEvent(
      DataSourceRetrievalTask task, DhChunkPos chunkPosMin, EDhApiDistantGeneratorMode generatorMode
   ) {
      CompletableFuture<FullDataSourceV2> returnFuture = new CompletableFuture<>();
      ArrayList<IChunkWrapper> generatedChunks = new ArrayList<>(task.widthInChunks * task.widthInChunks);
      CompletableFuture<Void> chunkGenFuture = this.generator
         .generateChunks(
            chunkPosMin.getX(),
            chunkPosMin.getZ(),
            task.widthInChunks,
            task.requestDetailLevel,
            generatorMode,
            ThreadPoolUtil.getWorldGenExecutor(),
            generatedObjectArray -> {
               try {
                  IChunkWrapper chunkWrapper = WRAPPER_FACTORY.createChunkWrapper(generatedObjectArray);
                  generatedChunks.add(chunkWrapper);
               } catch (ClassCastException e) {
                  LOGGER.error("World generator return type incorrect. Error: [" + e.getMessage() + "]. World generator disabled.", e);
                  Config.Common.WorldGenerator.generatorPlan.set(EDhApiGeneratorPlan.DISABLED);
               } catch (Exception e) {
                  LOGGER.error("Unexpected world generator error. Error: [" + e.getMessage() + "]. World generator disabled.", e);
                  Config.Common.WorldGenerator.generatorPlan.set(EDhApiGeneratorPlan.DISABLED);
               }
            }
         );
      chunkGenFuture.exceptionally(throwable -> {
         returnFuture.completeExceptionally(throwable);
         return null;
      });
      chunkGenFuture.thenRun(() -> {
         FullDataSourceV2 requestedDataSource = FullDataSourceV2.createEmpty(task.pos);

         try {
            for (int i = 0; i < generatedChunks.size(); i++) {
               IChunkWrapper chunkWrapper = generatedChunks.get(i);
               if (!chunkWrapper.isDhBlockLightingCorrect()) {
                  ArrayList<IChunkWrapper> nearbyChunkList = new ArrayList<>();
                  nearbyChunkList.add(chunkWrapper);
                  byte maxSkyLight = (byte)(this.level.getLevelWrapper().hasSkyLight() ? 15 : 0);
                  DhLightingEngine.INSTANCE.bakeChunkBlockLighting(chunkWrapper, nearbyChunkList, maxSkyLight);
               }

               FullDataSourceV2 generatedDataSource = LodDataBuilder.createFromChunk(this.level.getLevelWrapper(), chunkWrapper);

               try {
                  LodUtil.assertTrue(generatedDataSource != null);
                  requestedDataSource.updateFromDataSource(generatedDataSource);
               } catch (Throwable t$) {
                  if (generatedDataSource != null) {
                     try {
                        generatedDataSource.close();
                     } catch (Throwable x2) {
                        t$.addSuppressed(x2);
                     }
                  }

                  throw t$;
               }

               if (generatedDataSource != null) {
                  generatedDataSource.close();
               }
            }

            returnFuture.complete(requestedDataSource);
         } catch (Throwable e) {
            requestedDataSource.close();
            returnFuture.completeExceptionally(e);
         }
      });
      return returnFuture;
   }

   private CompletableFuture<FullDataSourceV2> startApiChunkGenerationEvent(
      DataSourceRetrievalTask task, DhChunkPos chunkPosMin, EDhApiDistantGeneratorMode generatorMode
   ) {
      CompletableFuture<FullDataSourceV2> returnFuture = new CompletableFuture<>();
      ArrayList<DhApiChunk> generatedChunks = new ArrayList<>(task.widthInChunks * task.widthInChunks);
      CompletableFuture<Void> chunkGenFuture = this.generator
         .generateApiChunks(
            chunkPosMin.getX(),
            chunkPosMin.getZ(),
            task.widthInChunks,
            task.requestDetailLevel,
            generatorMode,
            ThreadPoolUtil.getWorldGenExecutor(),
            apiChunk -> generatedChunks.add(apiChunk)
         );
      chunkGenFuture.exceptionally(throwable -> {
         returnFuture.completeExceptionally(throwable);
         return null;
      });
      chunkGenFuture.thenRun(() -> {
         FullDataSourceV2 requestedDataSource = FullDataSourceV2.createEmpty(task.pos);

         try {
            for (int i = 0; i < generatedChunks.size(); i++) {
               DhApiChunk apiChunk = generatedChunks.get(i);

               try {
                  FullDataSourceV2 generatedDataSource = LodDataBuilder.createFromApiChunkData(apiChunk, this.generator.runApiValidation());

                  try {
                     requestedDataSource.updateFromDataSource(generatedDataSource);
                  } catch (Throwable t$) {
                     if (generatedDataSource != null) {
                        try {
                           generatedDataSource.close();
                        } catch (Throwable x2) {
                           t$.addSuppressed(x2);
                        }
                     }

                     throw t$;
                  }

                  if (generatedDataSource != null) {
                     generatedDataSource.close();
                  }
               } catch (DataCorruptedException | IllegalArgumentException e) {
                  LOGGER.error("World generator returned a corrupt API chunk. Error: [" + e.getMessage() + "]. World generator disabled.", e);
                  Config.Common.WorldGenerator.generatorPlan.set(EDhApiGeneratorPlan.DISABLED);
               }
            }

            returnFuture.complete(requestedDataSource);
         } catch (Throwable e) {
            requestedDataSource.close();
            returnFuture.completeExceptionally(e);
         }
      });
      return returnFuture;
   }

   private CompletableFuture<FullDataSourceV2> startApiDataSourceGenerationEvent(
      DataSourceRetrievalTask task, DhChunkPos chunkPosMin, EDhApiDistantGeneratorMode generatorMode
   ) {
      CompletableFuture<FullDataSourceV2> returnFuture = new CompletableFuture<>();
      FullDataSourceV2 pooledDataSource = FullDataSourceV2.createEmpty(task.pos);
      pooledDataSource.setRunApiSetterValidation(this.generator.runApiValidation());
      pooledDataSource.applyToChildren = DhSectionPos.getDetailLevel(pooledDataSource.getPos()) > 6;
      pooledDataSource.applyToParent = DhSectionPos.getDetailLevel(pooledDataSource.getPos()) < 14;
      CompletableFuture<Void> lodGenFuture = this.generator
         .generateLod(
            chunkPosMin.getX(),
            chunkPosMin.getZ(),
            DhSectionPos.getX(task.pos),
            DhSectionPos.getZ(task.pos),
            (byte)(DhSectionPos.getDetailLevel(task.pos) - 6),
            pooledDataSource,
            generatorMode,
            ThreadPoolUtil.getWorldGenExecutor(),
            apiDataSource -> {}
         );
      lodGenFuture.exceptionally(throwable -> {
         returnFuture.completeExceptionally(throwable);
         pooledDataSource.recordLastSeen();
         pooledDataSource.close();
         return null;
      });
      lodGenFuture.thenRun(() -> {
         pooledDataSource.recordLastSeen();
         returnFuture.complete(pooledDataSource);
      });
      return returnFuture;
   }

   @Override
   public int getWaitingTaskCount() {
      return this.waitingTaskByPos.size();
   }

   @Override
   public int getInProgressTaskCount() {
      return this.inProgressGenTasksByLodPos.size();
   }

   @Override
   public byte lowestDataDetail() {
      return this.generator.getLargestDataDetailLevel();
   }

   @Override
   public byte highestDataDetail() {
      return this.generator.getSmallestDataDetailLevel();
   }

   @Override
   public String getRetrievalTypeName() {
      return "generating chunks";
   }

   @Override
   public long getRetrievalEstimatedRemainingChunkCount() {
      return this.estimatedRemainingChunkCount;
   }

   @Override
   public void setRetrievalEstimatedRemainingChunkCount(long newEstimate) {
      this.estimatedRemainingChunkCount = newEstimate;
   }

   @Override
   public void addDebugMenuStringsToList(List<String> messageList) {
   }

   @Override
   public int getQueuedChunkCount() {
      int chunkCount = 0;

      for (long pos : this.waitingTaskByPos.keySet()) {
         int chunkWidth = DhSectionPos.getBlockWidth(pos) / 16;
         chunkCount += chunkWidth * chunkWidth;
      }

      return chunkCount;
   }

   @Override
   public void debugRender(IDhApiDebugWireframeRenderer renderer) {
      int levelMinY = this.level.getLevelWrapper().getMinHeight();
      int levelMaxY = this.level.getLevelWrapper().getMaxHeight();
      int levelHeightRange = levelMaxY - levelMinY;
      int maxY = levelMaxY - levelHeightRange / 2;
      this.waitingTaskByPos.keySet().forEach(pos -> renderer.renderBox(new DebugWireframeHandler.Box(pos, levelMinY, maxY, 0.05F, Color.blue)));
      this.inProgressGenTasksByLodPos.forEach((pos, task) -> renderer.renderBox(new DebugWireframeHandler.Box(pos, levelMinY, maxY, 0.05F, Color.red)));
   }

   @Override
   public CompletableFuture<Void> startClosingAsync(boolean cancelCurrentGeneration, boolean alsoInterruptRunning) {
      LOGGER.info("Closing world gen queue");
      this.queueingThread.shutdownNow();
      ArrayList<CompletableFuture<Void>> inProgressTasksCancelingFutures = new ArrayList<>(this.inProgressGenTasksByLodPos.size());
      this.inProgressGenTasksByLodPos
         .values()
         .forEach(
            genTask -> {
               CompletableFuture<DataSourceRetrievalResult> genFuture = genTask.future;
               if (cancelCurrentGeneration) {
                  genFuture.cancel(alsoInterruptRunning);
               }

               inProgressTasksCancelingFutures.add(
                  genFuture.handle(
                     (result, throwable) -> {
                        if (throwable instanceof CompletionException) {
                           throwable = throwable.getCause();
                        }

                        if (!UncheckedInterruptedException.isInterrupt(throwable) && !(throwable instanceof CancellationException)) {
                           LOGGER.error(
                              "Error when terminating data generation for pos: ["
                                 + DhSectionPos.toString(genTask.pos)
                                 + "], error: ["
                                 + throwable.getMessage()
                                 + "].",
                              throwable
                           );
                        }

                        if (result != null && result.dataSource != null) {
                           result.dataSource.close();
                        }

                        return null;
                     }
                  )
               );
            }
         );
      this.generatorClosingFuture = CompletableFuture.allOf(inProgressTasksCancelingFutures.toArray(new CompletableFuture[0]));
      return this.generatorClosingFuture;
   }

   @Override
   public void close() {
      LOGGER.info("Closing " + WorldGenerationQueue.class.getSimpleName() + "...");
      if (this.generatorClosingFuture == null) {
         this.startClosingAsync(true, true);
      }

      LodUtil.assertTrue(this.generatorClosingFuture != null);
      LOGGER.info("Shutting down world generator thread pool...");
      PriorityTaskPicker.Executor executor = ThreadPoolUtil.getWorldGenExecutor();
      if (executor != null) {
         int queueSize = executor.getQueueSize();
         executor.clearQueue();
         LOGGER.info("World generator thread pool shutdown with [" + queueSize + "] incomplete tasks.");
      }

      this.inProgressGenTasksByLodPos.values().forEach(inProgressWorldGenTaskGroup -> inProgressWorldGenTaskGroup.future.cancel(true));
      this.waitingTaskByPos.values().forEach(worldGenTask -> worldGenTask.future.cancel(true));
      this.generator.close();
      DEBUG_RENDERER.unregister(this, Config.Client.Advanced.Debugging.DebugWireframe.showWorldGenQueue);

      try {
         this.generatorClosingFuture.cancel(true);
      } catch (Throwable e) {
         LOGGER.warn("Failed to close generation queue: ", e);
      }

      LOGGER.info("Finished closing " + WorldGenerationQueue.class.getSimpleName());
   }

   private static class TaskDistancePair {
      public final DataSourceRetrievalTask task;
      public final int dist;

      public TaskDistancePair(DataSourceRetrievalTask task, int dist) {
         this.task = task;
         this.dist = dist;
      }
   }
}
