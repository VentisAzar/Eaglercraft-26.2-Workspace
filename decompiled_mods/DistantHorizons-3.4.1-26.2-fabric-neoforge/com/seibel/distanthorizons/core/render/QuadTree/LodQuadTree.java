package com.seibel.distanthorizons.core.render.QuadTree;

import com.seibel.distanthorizons.api.enums.config.EDhApiMaxHorizontalResolution;
import com.seibel.distanthorizons.api.interfaces.render.IDhApiCustomRenderRegister;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiDebugWireframeRenderer;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.config.listeners.IConfigListener;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.enums.EDhDirection;
import com.seibel.distanthorizons.core.file.fullDatafile.V2.FullDataSourceProviderV2;
import com.seibel.distanthorizons.core.file.fullDatafile.V2.FullDataUpdatePropagatorV2;
import com.seibel.distanthorizons.core.generation.tasks.DataSourceRetrievalResult;
import com.seibel.distanthorizons.core.generation.tasks.ERetrievalResultState;
import com.seibel.distanthorizons.core.level.IDhClientLevel;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.pos.DhSectionPos;
import com.seibel.distanthorizons.core.pos.blockPos.DhBlockPos;
import com.seibel.distanthorizons.core.pos.blockPos.DhBlockPos2D;
import com.seibel.distanthorizons.core.render.CameraZoom;
import com.seibel.distanthorizons.core.render.renderer.BeaconRenderHandler;
import com.seibel.distanthorizons.core.render.renderer.DebugWireframeHandler;
import com.seibel.distanthorizons.core.render.renderer.IDebugRenderable;
import com.seibel.distanthorizons.core.sql.dto.BeaconBeamDTO;
import com.seibel.distanthorizons.core.sql.repo.BeaconBeamRepo;
import com.seibel.distanthorizons.core.util.LodUtil;
import com.seibel.distanthorizons.core.util.ThreadUtil;
import com.seibel.distanthorizons.core.util.WorldGenUtil;
import com.seibel.distanthorizons.core.util.objects.quadTree.QuadNode;
import com.seibel.distanthorizons.core.util.objects.quadTree.QuadTree;
import com.seibel.distanthorizons.core.util.threading.PriorityTaskPicker;
import com.seibel.distanthorizons.core.util.threading.ThreadPoolUtil;
import com.seibel.distanthorizons.coreapi.util.MathUtil;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongIterator;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.AbstractExecutorService;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.ReentrantLock;
import javax.annotation.WillNotClose;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class LodQuadTree extends QuadTree<LodRenderSection> implements IDebugRenderable, IConfigListener, AutoCloseable {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final DebugWireframeHandler DEBUG_RENDERER = SingletonInjector.INSTANCE.get(DebugWireframeHandler.class);
   public final int blockRenderDistanceDiameter;
   @WillNotClose
   private final FullDataSourceProviderV2 fullDataSourceProvider;
   private final ThreadPoolExecutor fullDataRetrievalQueueThread;
   private final ConcurrentLinkedQueue<Long> sectionsToReload = new ConcurrentLinkedQueue<>();
   private final IDhClientLevel level;
   private final ReentrantLock treeTickLock = new ReentrantLock();
   private final AtomicBoolean requeueAllRetrievalTasksRef = new AtomicBoolean(false);
   private final AtomicBoolean queueThreadRunningRef = new AtomicBoolean(false);
   private final ArrayList<BeaconRenderHandler.BeaconBeamWithWidth> beaconList = new ArrayList<>();
   @Nullable
   private final BeaconRenderHandler beaconRenderHandler;
   @Nullable
   private final BeaconBeamRepo beaconBeamRepo;
   @NotNull
   private CompletableFuture<Void> beaconUpdateFuture = CompletableFuture.completedFuture(null);
   private byte maxLeafRenderDetailLevel;
   private byte minRootRenderDetailLevel;
   private double detailDropOffDistanceUnit;
   private double detailDropOffLogBase;
   private final Set<Long> missingGenerationPosSet = Collections.newSetFromMap(new ConcurrentHashMap<>());
   private final Set<Long> queuedGenerationPosSet = Collections.newSetFromMap(new ConcurrentHashMap<>());
   private final ArrayList<Long> sortedMissingPosList = new ArrayList<>();
   private long lastRegenTaskCountQueryMs = 0L;
   private long cachedRegenTaskCount = 0L;
   private int lastCompletedRenderLoadCount = 0;
   private int waitingRenderLoadCount = 0;
   private final ArrayList<LodRenderSection> debugNodeList = new ArrayList<>();
   private final QuadTreeTickNodeHolder tickNodeHolder = new QuadTreeTickNodeHolder();
   private ArrayList<LodRenderSection> enabledSections = new ArrayList<>();
   private ArrayList<LodRenderSection> altEnabledSections = new ArrayList<>();
   private final ReentrantLock enabledRenderSectionLock = new ReentrantLock();

   public LodQuadTree(
      IDhClientLevel level, int viewDiameterInBlocks, int initialPlayerBlockX, int initialPlayerBlockZ, FullDataSourceProviderV2 fullDataSourceProvider
   ) {
      super(viewDiameterInBlocks, 64, new DhBlockPos2D(initialPlayerBlockX, initialPlayerBlockZ), (byte)6);
      DEBUG_RENDERER.register(this, Config.Client.Advanced.Debugging.DebugWireframe.showQuadTreeRenderStatus);
      this.level = level;
      this.fullDataSourceProvider = fullDataSourceProvider;
      this.blockRenderDistanceDiameter = viewDiameterInBlocks;
      this.fullDataRetrievalQueueThread = ThreadUtil.makeSingleDaemonThreadPool(
         "[" + this.level.getLevelWrapper().getDimensionName() + "] LodQuadTree Data Retrieval Queue"
      );
      IDhApiCustomRenderRegister genericObjectRenderer = this.level.getGenericRendererRegister();
      this.beaconRenderHandler = genericObjectRenderer != null ? new BeaconRenderHandler(genericObjectRenderer) : null;
      this.beaconBeamRepo = this.level.getBeaconBeamRepo();
      Config.Common.WorldGenerator.generatorPlan.addListener(this);
   }

   public void populateListWithEnabledRenderSections(ArrayList<LodRenderSection> tempProcessNodeList) {
      try {
         this.enabledRenderSectionLock.lock();
         tempProcessNodeList.clear();

         for (int i = 0; i < this.enabledSections.size(); i++) {
            tempProcessNodeList.add(this.enabledSections.get(i));
         }
      } finally {
         this.enabledRenderSectionLock.unlock();
      }
   }

   public int getWaitingRenderLoadCount() {
      return this.waitingRenderLoadCount;
   }

   public void tryTick(DhBlockPos2D playerPos) {
      if (this.level != null) {
         if (this.treeTickLock.tryLock()) {
            this.updateDetailLevelVariables();

            try {
               this.updateAllRenderSections(playerPos);
            } catch (Exception e) {
               LOGGER.error("Quad Tree tick exception for level: [" + this.level.getLevelWrapper().getDhIdentifier() + "], error: [" + e.getMessage() + "].", e);
            } finally {
               this.treeTickLock.unlock();
            }
         }
      }
   }

   private void updateAllRenderSections(DhBlockPos2D playerPos) {
      this.tickNodeHolder.clear();
      this.setCenterBlockPos(playerPos, renderSection -> {
         if (renderSection != null) {
            this.fullDataSourceProvider.removeRetrievalRequestIf(genPos -> DhSectionPos.contains(renderSection.pos, genPos));
            this.missingGenerationPosSet.removeIf(genPos -> DhSectionPos.contains(renderSection.pos, genPos));
            this.queuedGenerationPosSet.removeIf(genPos -> DhSectionPos.contains(renderSection.pos, genPos));
            renderSection.close();
         }
      }, renderSection -> {
         if (renderSection != null) {
            renderSection.renderDataDirty = true;
         }
      });
      this.reloadQueuedSections();
      LongIterator rootPosIterator = this.rootNodePosIterator();

      while (rootPosIterator.hasNext()) {
         long rootPos = rootPosIterator.nextLong();
         if (this.getNode(rootPos) == null) {
            this.setValue(rootPos, new LodRenderSection(rootPos, this, this.level, this.fullDataSourceProvider));
         }

         QuadNode<LodRenderSection> rootNode = this.getNode(rootPos);
         LodUtil.assertTrue(rootNode != null, "All root nodes should have been created by this point.");
         this.recursivelyUpdateRenderSectionNode(playerPos, rootNode, null, rootNode, rootNode.sectionPos);
      }

      if (this.requeueAllRetrievalTasksRef.getAndSet(false)) {
         Iterator<QuadNode<LodRenderSection>> nodeIterator = this.nodeIterator();

         while (nodeIterator.hasNext()) {
            QuadNode<LodRenderSection> node = nodeIterator.next();
            if (node != null && node.value != null) {
               node.value.queuedMissingSectionsForRetrieval = false;
            }
         }
      }

      this.loadQueuedSections(playerPos, this.tickNodeHolder.getLoadSections());
      this.altEnabledSections.clear();

      for (QuadNode<LodRenderSection> node : this.tickNodeHolder.getEnabledNodes()) {
         if (node != null && node.value != null) {
            node.value.setRenderingEnabled(true);
            this.altEnabledSections.add(node.value);
         }
      }

      for (QuadNode<LodRenderSection> node : this.tickNodeHolder.getEnableDeleteChildrenNodes()) {
         if (node != null && node.value != null) {
            node.value.setRenderingEnabled(true);
            this.altEnabledSections.add(node.value);
         }
      }

      try {
         this.enabledRenderSectionLock.lock();
         ArrayList<LodRenderSection> temp = this.enabledSections;
         this.enabledSections = this.altEnabledSections;
         this.altEnabledSections = temp;
      } finally {
         this.enabledRenderSectionLock.unlock();
      }

      for (QuadNode<LodRenderSection> node : this.tickNodeHolder.getDisableNodes()) {
         if (node != null && node.value != null) {
            node.value.setRenderingEnabled(false);
         }
      }

      for (QuadNode<LodRenderSection> node : this.tickNodeHolder.getEnableDeleteChildrenNodes()) {
         if (node != null && node.value != null && node.getDirectChildCount() != 0) {
            node.deleteAllChildren(childRenderSection -> {
               if (childRenderSection != null) {
                  childRenderSection.setRenderingEnabled(false);
                  childRenderSection.close();
               }
            });
         }
      }

      this.tryRefreshRenderingBeaconsAsync(playerPos);
      if (this.threadPoolCanAcceptWorldGenTasks() && this.fullDataSourceProvider.canQueueRetrievalNow() && !this.queueThreadRunningRef.get()) {
         this.queueThreadRunningRef.set(true);
         ArrayList<QuadNode<LodRenderSection>> worldGenNodes = this.tickNodeHolder.getWorldGenNodesNearToFar(playerPos);
         this.fullDataRetrievalQueueThread.execute(() -> {
            try {
               for (int i = 0; i < worldGenNodes.size(); i++) {
                  QuadNode<LodRenderSection> nodex = worldGenNodes.get(i);
                  if (nodex != null && nodex.value != null && !nodex.value.queuedMissingSectionsForRetrieval) {
                     nodex.value.queuedMissingSectionsForRetrieval = true;
                     this.tryQueuePosForRetrieval(nodex.value.pos);
                  }
               }

               while (!Thread.interrupted()) {
                  int missingPosCountBeforeQueuing = this.missingGenerationPosSet.size();
                  this.startQueuedRetrievalTasks(playerPos);
                  boolean workRemaining = !this.missingGenerationPosSet.isEmpty();
                  if (!workRemaining) {
                     break;
                  }

                  boolean somethingQueued = this.missingGenerationPosSet.size() != missingPosCountBeforeQueuing;
                  if (!somethingQueued) {
                     break;
                  }
               }
            } catch (Exception e) {
               LOGGER.error("Unexpected error starting queued retrieval tasks, error: [" + e.getMessage() + "].", e);
            } finally {
               this.queueThreadRunningRef.set(false);
            }
         });
      }
   }

   private boolean recursivelyUpdateRenderSectionNode(
      @NotNull DhBlockPos2D playerPos,
      @NotNull QuadNode<LodRenderSection> rootNode,
      @Nullable QuadNode<LodRenderSection> parentNode,
      @Nullable QuadNode<LodRenderSection> quadNode,
      long sectionPos
   ) {
      quadNode = this.tryAddNodeToTree(rootNode, quadNode, sectionPos);
      if (!this.isSectionPosInBounds(quadNode.sectionPos)) {
         this.tickNodeHolder.addDisableNode(quadNode);
         this.recursivelyDisableChildNodes(quadNode);
         return true;
      }

      LodRenderSection renderSection = quadNode.value;
      if (renderSection == null) {
         renderSection = new LodRenderSection(sectionPos, this, this.level, this.fullDataSourceProvider);
         quadNode.setValue(sectionPos, renderSection);
      }

      byte expectedDetailLevel = this.calcExpectedDetailLevel(playerPos, quadNode.sectionPos);
      expectedDetailLevel = (byte)Math.min(expectedDetailLevel, this.minRootRenderDetailLevel);
      expectedDetailLevel = (byte)(expectedDetailLevel + 6);
      boolean rootDetailTooLow = quadNode == rootNode && DhSectionPos.getDetailLevel(quadNode.sectionPos) > expectedDetailLevel;
      boolean waitingForParent = parentNode != null && parentNode != rootNode && !parentNode.value.canRender();
      if (!rootDetailTooLow && !renderSection.gpuUploadInProgress() && !renderSection.gpuUploadComplete()) {
         if (waitingForParent) {
            this.tickNodeHolder.incrementWaitingForParentCount();
         } else {
            this.tickNodeHolder.addLoadSection(renderSection);
         }
      }

      if (DhSectionPos.getDetailLevel(quadNode.sectionPos) > expectedDetailLevel) {
         return this.onDetailLevelTooLow(playerPos, rootNode, quadNode);
      } else if (DhSectionPos.getDetailLevel(quadNode.sectionPos) == expectedDetailLevel
         || DhSectionPos.getDetailLevel(quadNode.sectionPos) == expectedDetailLevel - 1) {
         return this.onDesiredDetailLevel(quadNode, parentNode);
      } else if (CameraZoom.INSTANCE.magnification > 1.0) {
         return this.onDesiredDetailLevel(quadNode, parentNode);
      } else {
         throw new IllegalStateException("LodQuadTree shouldn't be updating renderSections below the expected detail level: [" + expectedDetailLevel + "].");
      }
   }

   private boolean onDetailLevelTooLow(
      @NotNull DhBlockPos2D playerPos, @NotNull QuadNode<LodRenderSection> rootNode, @NotNull QuadNode<LodRenderSection> quadNode
   ) {
      int childNodeRenderCount = 0;

      for (int i = 0; i < 4; i++) {
         long childPos = DhSectionPos.getChildByIndex(quadNode.sectionPos, i);
         QuadNode<LodRenderSection> childNode = quadNode.getChildByIndex(i);
         boolean childCanRender = this.recursivelyUpdateRenderSectionNode(playerPos, rootNode, quadNode, childNode, childPos);
         if (childCanRender) {
            childNodeRenderCount++;
         }
      }

      boolean isRootNode = quadNode == rootNode;
      if (isRootNode) {
         this.tickNodeHolder.addDisableNode(quadNode);
         return false;
      }

      if (childNodeRenderCount >= 4) {
         this.tickNodeHolder.addDisableNode(quadNode);
         return true;
      }

      boolean nodeCanRender = quadNode.value != null && quadNode.value.canRender();
      if (nodeCanRender) {
         this.tickNodeHolder.addEnableNode(quadNode);
         this.recursivelyDisableChildNodes(quadNode);
      } else {
         this.tickNodeHolder.addDisableNode(quadNode);
      }

      return nodeCanRender;
   }

   private boolean onDesiredDetailLevel(@NotNull QuadNode<LodRenderSection> quadNode, @Nullable QuadNode<LodRenderSection> parentNode) {
      if (!this.isSectionPosInBounds(quadNode.sectionPos)) {
         return true;
      }

      if (quadNode.value != null && quadNode.value.canRender()) {
         if (!this.tickNodeHolder.getEnabledNodes().contains(parentNode)) {
            this.tickNodeHolder.addEnableDeleteChildrenNode(quadNode);
            return true;
         } else {
            this.tickNodeHolder.addDisableNode(quadNode);
            return false;
         }
      } else {
         this.tickNodeHolder.addDisableNode(quadNode);
         return false;
      }
   }

   @NotNull
   private QuadNode<LodRenderSection> tryAddNodeToTree(
      @NotNull QuadNode<LodRenderSection> rootNode, @Nullable QuadNode<LodRenderSection> quadNode, long sectionPos
   ) {
      if (quadNode == null) {
         rootNode.setValue(sectionPos, new LodRenderSection(sectionPos, this, this.level, this.fullDataSourceProvider));
         quadNode = rootNode.getNode(sectionPos);
      }

      if (quadNode == null) {
         LodUtil.assertNotReach("Unable to add node with pos [" + DhSectionPos.toString(sectionPos) + "] to tree root [" + rootNode + "].");
      }

      return quadNode;
   }

   private void recursivelyDisableChildNodes(@NotNull QuadNode<LodRenderSection> quadNode) {
      for (int i = 0; i < 4; i++) {
         QuadNode<LodRenderSection> childNode = quadNode.getChildByIndex(i);
         this.tickNodeHolder.removeEnableAndDisableNode(childNode);
         if (childNode != null) {
            this.recursivelyDisableChildNodes(childNode);
         }
      }
   }

   private void reloadQueuedSections() {
      HashSet<Long> positionsToRequeue = new HashSet<>();

      Long pos;
      while ((pos = this.sectionsToReload.poll()) != null) {
         if (!positionsToRequeue.contains(pos)) {
            LodRenderSection renderSection = this.tryGetValue(pos);
            if (renderSection != null) {
               if (renderSection.gpuUploadInProgress()) {
                  positionsToRequeue.add(pos);
               } else if (renderSection.canRender()) {
                  renderSection.renderDataDirty = true;
               }
            }
         }
      }

      this.sectionsToReload.addAll(positionsToRequeue);
   }

   private void loadQueuedSections(DhBlockPos2D playerPos, HashSet<LodRenderSection> nodesNeedingLoading) {
      PriorityTaskPicker.Executor executor = ThreadPoolUtil.getRenderLoadingExecutor();
      if (executor != null) {
         CameraZoom zoom = CameraZoom.INSTANCE.copy();
         boolean zoomedIn = zoom.magnification > 1.0;
         ArrayList<LodRenderSection> loadSectionList = new ArrayList<>(nodesNeedingLoading);
         loadSectionList.sort(
            (a, b) -> {
               boolean aIsReload = a.canRender();
               boolean bIsReload = b.canRender();
               if (aIsReload != bIsReload) {
                  return aIsReload ? 1 : -1;
               }

               boolean aFillsWorld = DhSectionPos.getDetailLevel(a.pos) >= this.treeRootDetailLevel - 1;
               boolean bFillsWorld = DhSectionPos.getDetailLevel(b.pos) >= this.treeRootDetailLevel - 1;
               if (aFillsWorld != bFillsWorld) {
                  return aFillsWorld ? -1 : 1;
               }

               int aCenterBlockPosX = DhSectionPos.getCenterBlockPosX(a.pos);
               int aCenterBlockPosZ = DhSectionPos.getCenterBlockPosZ(a.pos);
               int bCenterBlockPosX = DhSectionPos.getCenterBlockPosX(b.pos);
               int bCenterBlockPosZ = DhSectionPos.getCenterBlockPosZ(b.pos);
               long aParentSectionPos = DhSectionPos.getParentPos(a.pos);
               long bParentSectionPos = DhSectionPos.getParentPos(b.pos);
               if (zoomedIn) {
                  double aBlockRadius = DhSectionPos.getBlockWidth(a.pos) * (Math.sqrt(2.0) / 2.0);
                  double bBlockRadius = DhSectionPos.getBlockWidth(b.pos) * (Math.sqrt(2.0) / 2.0);
                  boolean aInZoom = zoom.coneIntersectsCircle(playerPos.x, playerPos.z, aCenterBlockPosX, aCenterBlockPosZ, aBlockRadius);
                  boolean bInZoom = zoom.coneIntersectsCircle(playerPos.x, playerPos.z, bCenterBlockPosX, bCenterBlockPosZ, bBlockRadius);
                  if (aInZoom != bInZoom) {
                     return aInZoom ? -1 : 1;
                  }

                  if (aInZoom && zoom.hasCrosshairTarget) {
                     int aTargetBlockDistance = DhSectionPos.getChebyshevSignedBlockDistance(
                        aParentSectionPos, (int)zoom.crosshairTargetBlockPosX, (int)zoom.crosshairTargetBlockPosZ
                     );
                     int bTargetBlockDistance = DhSectionPos.getChebyshevSignedBlockDistance(
                        bParentSectionPos, (int)zoom.crosshairTargetBlockPosX, (int)zoom.crosshairTargetBlockPosZ
                     );
                     if (aTargetBlockDistance != bTargetBlockDistance) {
                        return Integer.compare(aTargetBlockDistance, bTargetBlockDistance);
                     }
                  } else if (aInZoom) {
                     double aAngle = zoom.getAngleFromLookDirection(playerPos.x, playerPos.z, aCenterBlockPosX, aCenterBlockPosZ, aBlockRadius);
                     double bAngle = zoom.getAngleFromLookDirection(playerPos.x, playerPos.z, bCenterBlockPosX, bCenterBlockPosZ, bBlockRadius);
                     if (aAngle != bAngle) {
                        return Double.compare(aAngle, bAngle);
                     }
                  }
               }

               int aParentBlockDistance = DhSectionPos.getChebyshevSignedBlockDistance(aParentSectionPos, playerPos);
               int bParentBlockDistance = DhSectionPos.getChebyshevSignedBlockDistance(bParentSectionPos, playerPos);
               if (aParentBlockDistance != bParentBlockDistance) {
                  return Integer.compare(aParentBlockDistance, bParentBlockDistance);
               }

               double aBlockDistance = playerPos.dist(aCenterBlockPosX, aCenterBlockPosZ);
               double bBlockDistance = playerPos.dist(bCenterBlockPosX, bCenterBlockPosZ);
               return Double.compare(aBlockDistance, bBlockDistance);
            }
         );
         int completedCount = executor.getCompletedTaskCount();
         int maxLoadingCount = executor.getPoolSize() + (completedCount - this.lastCompletedRenderLoadCount);
         this.lastCompletedRenderLoadCount = completedCount;
         int loadingCount = executor.getQueueSize() + executor.getRunningTaskCount();
         int queuedCount = 0;

         for (int i = 0; i < loadSectionList.size() && loadingCount + queuedCount < maxLoadingCount; i++) {
            LodRenderSection renderSection = loadSectionList.get(i);
            if (!renderSection.gpuUploadInProgress() && !renderSection.gpuUploadComplete() && renderSection.uploadRenderDataToGpuAsync()) {
               queuedCount++;
            }
         }

         this.waitingRenderLoadCount = loadSectionList.size() - queuedCount + this.tickNodeHolder.getWaitingForParentCount();
      }
   }

   private void startQueuedRetrievalTasks(DhBlockPos2D playerPos) {
      this.sortedMissingPosList.clear();
      this.sortedMissingPosList.addAll(this.missingGenerationPosSet);
      this.sortedMissingPosList.sort((posA, posB) -> {
         int aDist = DhSectionPos.getManhattanBlockDistance(posA, playerPos);
         int bDist = DhSectionPos.getManhattanBlockDistance(posB, playerPos);
         return Integer.compare(aDist, bDist);
      });

      for (int i = 0; i < this.sortedMissingPosList.size() && this.fullDataSourceProvider.canQueueRetrievalNow(); i++) {
         long missingPos = this.sortedMissingPosList.get(i);
         if (this.fullDataSourceProvider.isRetrievalAllowed(missingPos)) {
            CompletableFuture<DataSourceRetrievalResult> genFuture = this.fullDataSourceProvider.queuePositionForRetrieval(missingPos);
            boolean positionQueued = genFuture != null && !genFuture.isCompletedExceptionally();
            if (positionQueued) {
               this.queuedGenerationPosSet.add(missingPos);
               this.missingGenerationPosSet.remove(missingPos);
               genFuture.exceptionally(throwable -> {
                  this.queuedGenerationPosSet.remove(missingPos);
                  this.missingGenerationPosSet.add(missingPos);
                  return null;
               });
               genFuture.thenAccept(result -> {
                  this.queuedGenerationPosSet.remove(missingPos);
                  if (result.state == ERetrievalResultState.REQUIRES_SPLITTING) {
                     DhSectionPos.forEachChild(missingPos, childPos -> this.tryQueuePosForRetrieval(childPos));
                  }
               });
            }
         }
      }

      long totalWorldGenChunkCount = 0L;
      if (!this.sortedMissingPosList.isEmpty()) {
         boolean highDetailRequestPresent = true;

         for (int i = 0; i < this.sortedMissingPosList.size(); i++) {
            long missingPos = this.sortedMissingPosList.get(i);
            long sectionWidthInChunks = DhSectionPos.getChunkWidth(missingPos);
            totalWorldGenChunkCount += sectionWidthInChunks * sectionWidthInChunks;
            if (DhSectionPos.getDetailLevel(missingPos) == 6) {
               highDetailRequestPresent = false;
            }
         }

         this.fullDataSourceProvider.setCanRegenerate(!highDetailRequestPresent);
      } else {
         if (WorldGenUtil.regenAllowed(this.fullDataSourceProvider)) {
            long timeSinceLastQuery = System.currentTimeMillis() - this.lastRegenTaskCountQueryMs;
            if (timeSinceLastQuery > 10000L) {
               int maxRegenDistanceInBlocks = WorldGenUtil.getMaxRegenDistanceInBlocks();
               totalWorldGenChunkCount = this.fullDataSourceProvider.repo.getRegenChunkCount(playerPos.x, playerPos.z, maxRegenDistanceInBlocks);
               this.cachedRegenTaskCount = totalWorldGenChunkCount;
               this.lastRegenTaskCountQueryMs = System.currentTimeMillis();
            } else {
               totalWorldGenChunkCount = this.cachedRegenTaskCount;
            }
         }

         this.fullDataSourceProvider.setCanRegenerate(true);
      }

      this.fullDataSourceProvider.setEstimatedRemainingRetrievalChunkCount(totalWorldGenChunkCount);
   }

   @Override
   public void onConfigValueSet() {
      this.missingGenerationPosSet.clear();
      this.queuedGenerationPosSet.clear();
      this.fullDataSourceProvider.setCanRegenerate(false);
      boolean generatorEnabled = this.fullDataSourceProvider.getGeneratorPlan().generationEnabled;
      if (generatorEnabled) {
         this.requeueAllRetrievalTasksRef.set(true);
      } else {
         this.requeueAllRetrievalTasksRef.set(false);
      }
   }

   private void tryQueuePosForRetrieval(long pos) {
      byte worldGenDetail = DhSectionPos.getDetailLevel(pos);
      LongArrayList missingPosList = this.fullDataSourceProvider.getPositionsToRetrieve(pos, worldGenDetail);
      if (missingPosList != null) {
         for (int i = 0; i < missingPosList.size(); i++) {
            long missingPos = missingPosList.getLong(i);
            if (!this.queuedGenerationPosSet.contains(missingPos)) {
               this.missingGenerationPosSet.add(missingPos);
            }
         }
      }
   }

   private boolean threadPoolCanAcceptWorldGenTasks() {
      PriorityTaskPicker.Executor renderLoadExecutor = ThreadPoolUtil.getRenderLoadingExecutor();
      if (renderLoadExecutor != null
         && renderLoadExecutor.getQueueSize() + this.waitingRenderLoadCount < FullDataUpdatePropagatorV2.getMaxPropagateTaskCount() / 2) {
         PriorityTaskPicker.Executor fileHandlerExecutor = ThreadPoolUtil.getFileHandlerExecutor();
         return fileHandlerExecutor != null && fileHandlerExecutor.getQueueSize() < FullDataUpdatePropagatorV2.getMaxPropagateTaskCount() / 2;
      } else {
         return false;
      }
   }

   private void tryRefreshRenderingBeaconsAsync(DhBlockPos2D playerPos) {
      if (this.beaconBeamRepo != null && this.beaconRenderHandler != null) {
         AbstractExecutorService executor = ThreadPoolUtil.getFileHandlerExecutor();
         if (executor != null) {
            if (this.beaconUpdateFuture.isDone()) {
               CompletableFuture<Void> future = new CompletableFuture<>();
               this.beaconUpdateFuture = future;

               try {
                  executor.execute(() -> {
                     this.refreshRenderingBeacons(playerPos);

                     try {
                        Thread.sleep(2000L);
                     } catch (InterruptedException var4) {
                     }

                     future.complete(null);
                  });
               } catch (RejectedExecutionException e) {
                  future.completeExceptionally(e);
               }
            }
         }
      }
   }

   private void refreshRenderingBeacons(DhBlockPos2D playerPos) {
      if (this.beaconBeamRepo != null && this.beaconRenderHandler != null) {
         try {
            synchronized (this.beaconList) {
               int blockDistanceRadius = this.blockRenderDistanceDiameter / 2;
               int minBlockPosX = playerPos.x - blockDistanceRadius;
               int minBlockPosZ = playerPos.z - blockDistanceRadius;
               int maxBlockPosX = playerPos.x + blockDistanceRadius;
               int maxBlockPosZ = playerPos.z + blockDistanceRadius;
               ArrayList<BeaconBeamDTO> dbBeacons = this.beaconBeamRepo.getAllBeamsInBlockPosRange(minBlockPosX, maxBlockPosX, minBlockPosZ, maxBlockPosZ);
               ArrayList<BeaconRenderHandler.BeaconBeamWithWidth> newBeaconList = new ArrayList<>(this.beaconList.size());

               for (BeaconBeamDTO beaconBeam : dbBeacons) {
                  byte beaconDetailLevel = this.calcExpectedDetailLevel(playerPos, beaconBeam.blockPos.getX(), beaconBeam.blockPos.getZ());
                  newBeaconList.add(new BeaconRenderHandler.BeaconBeamWithWidth(beaconBeam, beaconDetailLevel));
               }

               boolean replaceBeacons = false;
               if (this.beaconList.size() != newBeaconList.size()) {
                  replaceBeacons = true;
               } else {
                  this.beaconList.sort(BeaconRenderHandler.NegativeInfiniteBlockPosComparator.INSTANCE);
                  newBeaconList.sort(BeaconRenderHandler.NegativeInfiniteBlockPosComparator.INSTANCE);

                  for (int i = 0; i < this.beaconList.size(); i++) {
                     BeaconRenderHandler.BeaconBeamWithWidth oldBeam = this.beaconList.get(i);
                     BeaconRenderHandler.BeaconBeamWithWidth newBeam = newBeaconList.get(i);
                     if (!oldBeam.equals(newBeam)) {
                        replaceBeacons = true;
                        break;
                     }
                  }
               }

               if (replaceBeacons) {
                  this.beaconList.clear();
                  this.beaconList.addAll(newBeaconList);
                  this.beaconRenderHandler.replaceRenderingBeacons(this.beaconList);
               }
            }
         } catch (Exception e) {
            LOGGER.error("Unexpected issue updating beacons, error: [" + e.getMessage() + "].", e);
         }
      }
   }

   public byte calcExpectedDetailLevel(DhBlockPos2D playerPos, long sectionPos) {
      double sectionBlockRadius = DhSectionPos.getBlockWidth(sectionPos) * (Math.sqrt(2.0) / 2.0);
      return this.calcExpectedDetailLevel(
         playerPos, sectionPos, DhSectionPos.getCenterBlockPosX(sectionPos), DhSectionPos.getCenterBlockPosZ(sectionPos), sectionBlockRadius
      );
   }

   public byte calcExpectedDetailLevel(DhBlockPos2D playerPos, int targetBlockPosX, int targetBlockPosZ) {
      return this.calcExpectedDetailLevel(
         playerPos, DhSectionPos.encodeContaining((byte)6, new DhBlockPos(targetBlockPosX, 0, targetBlockPosZ)), targetBlockPosX, targetBlockPosZ, 0.0
      );
   }

   private byte calcExpectedDetailLevel(DhBlockPos2D playerPos, long targetSectionPos, int targetBlockPosX, int targetBlockPosZ, double targetBlockRadius) {
      double blockDistance = playerPos.dist(targetBlockPosX, targetBlockPosZ);
      boolean allowZooming = DhSectionPos.getDetailLevel(targetSectionPos) < 12;
      if (allowZooming
         && CameraZoom.INSTANCE.magnification > 1.0
         && CameraZoom.INSTANCE.coneIntersectsCircle(playerPos.x, playerPos.z, targetBlockPosX, targetBlockPosZ, targetBlockRadius)) {
         blockDistance /= CameraZoom.INSTANCE.magnification;
         EDhApiMaxHorizontalResolution maxHorizontalResolution = Config.Client.Advanced.Graphics.Quality.maxHorizontalResolution.get();
         return this.calcDetailLevelFromDistance(blockDistance, maxHorizontalResolution.detailLevel);
      } else {
         return this.calcDetailLevelFromDistance(blockDistance);
      }
   }

   private void updateDetailLevelVariables() {
      this.detailDropOffDistanceUnit = Config.Client.Advanced.Graphics.Quality.horizontalQuality.get().distanceUnitInBlocks * 16;
      this.detailDropOffLogBase = Math.log(Config.Client.Advanced.Graphics.Quality.horizontalQuality.get().quadraticBase);
      this.maxLeafRenderDetailLevel = Config.Client.Advanced.Graphics.Quality.maxHorizontalResolution.get().detailLevel;
      byte minSectionDetailLevel = this.calcDetailLevelFromDistance(this.blockRenderDistanceDiameter);
      minSectionDetailLevel = (byte)Math.min(--minSectionDetailLevel, this.treeRootDetailLevel);
      minSectionDetailLevel = (byte)Math.min(minSectionDetailLevel, 8);
      this.minRootRenderDetailLevel = (byte)Math.max(minSectionDetailLevel, this.maxLeafRenderDetailLevel);
   }

   private byte calcDetailLevelFromDistance(double blockDistance) {
      return this.calcDetailLevelFromDistance(blockDistance, this.maxLeafRenderDetailLevel);
   }

   private byte calcDetailLevelFromDistance(double blockDistance, byte maxDetailLevel) {
      int detailLevel = (int)(Math.log(blockDistance / this.detailDropOffDistanceUnit) / this.detailDropOffLogBase);
      return (byte)MathUtil.clamp(maxDetailLevel, detailLevel, 14);
   }

   public void clearRenderDataCache(boolean clearExistingData) {
      try {
         this.treeTickLock.lock();
         Iterator<QuadNode<LodRenderSection>> nodeIterator = this.nodeIterator();

         while (nodeIterator.hasNext()) {
            QuadNode<LodRenderSection> quadNode = nodeIterator.next();
            if (quadNode.value != null) {
               if (clearExistingData) {
                  quadNode.value.close();
                  quadNode.value = null;
               } else {
                  quadNode.value.renderDataDirty = true;
               }
            }
         }

         LOGGER.info("Render data cleared, please wait a moment for everything to reload...");
      } catch (Exception e) {
         LOGGER.error("Unexpected error when clearing LodQuadTree render cache: " + e.getMessage(), e);
      } finally {
         this.treeTickLock.unlock();
      }
   }

   public void queuePosToReload(long pos) {
      this.sectionsToReload.add(pos);

      for (EDhDirection direction : EDhDirection.CARDINAL_COMPASS) {
         long adjacentPos = DhSectionPos.getAdjacentPos(pos, direction);
         this.sectionsToReload.add(adjacentPos);
      }

      if (DhSectionPos.getDetailLevel(pos) == 6) {
         long northPos = DhSectionPos.getAdjacentPos(pos, EDhDirection.NORTH);
         long southPos = DhSectionPos.getAdjacentPos(pos, EDhDirection.SOUTH);
         this.sectionsToReload.add(DhSectionPos.getAdjacentPos(northPos, EDhDirection.WEST));
         this.sectionsToReload.add(DhSectionPos.getAdjacentPos(northPos, EDhDirection.EAST));
         this.sectionsToReload.add(DhSectionPos.getAdjacentPos(southPos, EDhDirection.WEST));
         this.sectionsToReload.add(DhSectionPos.getAdjacentPos(southPos, EDhDirection.EAST));
      }
   }

   @Override
   public void debugRender(IDhApiDebugWireframeRenderer renderer) {
      this.populateListWithEnabledRenderSections(this.debugNodeList);

      for (int i = 0; i < this.debugNodeList.size(); i++) {
         LodRenderSection renderSection = this.debugNodeList.get(i);
         Color color = Color.BLACK;
         if (renderSection.gpuUploadInProgress()) {
            color = Color.ORANGE;
         } else if (!renderSection.canRender()) {
            color = Color.PINK;
         } else if (renderSection.renderBufferContainer.hasNonNullVbos()) {
            if (renderSection.renderBufferContainer.vboBufferCount() != 0) {
               color = Color.GREEN;
            } else {
               color = Color.RED;
            }
         }

         int levelMinY = this.level.getLevelWrapper().getMinHeight();
         int levelMaxY = this.level.getLevelWrapper().getMaxHeight();
         int levelHeightRange = levelMaxY - levelMinY;
         int maxY = levelMaxY - levelHeightRange / 2;
         renderer.renderBox(new DebugWireframeHandler.Box(renderSection.pos, levelMinY, maxY, 0.05F, color));
      }
   }

   @Override
   public void close() {
      DEBUG_RENDERER.unregister(this, Config.Client.Advanced.Debugging.DebugWireframe.showQuadTreeRenderStatus);
      Config.Common.WorldGenerator.generatorPlan.removeListener(this);
      this.fullDataRetrievalQueueThread.shutdownNow();
      ThreadPoolExecutor mainCleanupExecutor = ThreadPoolUtil.getCleanupExecutor();
      mainCleanupExecutor.execute(() -> {
         this.treeTickLock.lock();

         try {
            Iterator<QuadNode<LodRenderSection>> nodeIterator = this.nodeIterator();

            while (nodeIterator.hasNext()) {
               QuadNode<LodRenderSection> quadNode = nodeIterator.next();
               LodRenderSection renderSection = quadNode.value;
               if (renderSection != null) {
                  renderSection.close();
                  quadNode.value = null;
               }
            }
         } finally {
            this.treeTickLock.unlock();
         }
      });
   }
}
