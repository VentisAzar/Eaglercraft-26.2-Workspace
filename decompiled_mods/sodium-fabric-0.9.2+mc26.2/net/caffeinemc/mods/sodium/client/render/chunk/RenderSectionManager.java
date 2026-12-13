package net.caffeinemc.mods.sodium.client.render.chunk;

import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import it.unimi.dsi.fastutil.objects.ReferenceLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import it.unimi.dsi.fastutil.objects.ReferenceSet;
import it.unimi.dsi.fastutil.objects.ReferenceSets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import net.caffeinemc.mods.sodium.api.texture.SpriteUtil;
import net.caffeinemc.mods.sodium.client.SodiumClientMod;
import net.caffeinemc.mods.sodium.client.gpu.arena.ArenaAggregator;
import net.caffeinemc.mods.sodium.client.gpu.arena.RegionAllocatorHandle;
import net.caffeinemc.mods.sodium.client.render.chunk.async.CullResult;
import net.caffeinemc.mods.sodium.client.render.chunk.async.CullTask;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.BuilderTaskOutput;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildOutput;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkSortOutput;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.estimation.JobDurationEstimator;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.estimation.JobEffort;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.estimation.LimitedResourceBudget;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.estimation.MeshResultSize;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.estimation.MeshTaskSizeEstimator;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.estimation.UnlimitedResourceBudget;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.estimation.UploadDuration;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.estimation.UploadDurationEstimator;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.estimation.UploadResourceBudget;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.executor.ChunkBuilder;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.executor.ChunkJobCollector;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.executor.ChunkJobResult;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.executor.ChunkJobTyped;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.tasks.ChunkBuilderMeshingTask;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.tasks.ChunkBuilderSortingTask;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.tasks.ChunkBuilderTask;
import net.caffeinemc.mods.sodium.client.render.chunk.data.BuiltSectionInfo;
import net.caffeinemc.mods.sodium.client.render.chunk.lists.ChunkRenderList;
import net.caffeinemc.mods.sodium.client.render.chunk.lists.DeferredTaskList;
import net.caffeinemc.mods.sodium.client.render.chunk.lists.FallbackVisibleChunkCollector;
import net.caffeinemc.mods.sodium.client.render.chunk.lists.SortedRenderLists;
import net.caffeinemc.mods.sodium.client.render.chunk.lists.VisibleChunkCollector;
import net.caffeinemc.mods.sodium.client.render.chunk.occlusion.AsyncCameraTimingControl;
import net.caffeinemc.mods.sodium.client.render.chunk.occlusion.CullType;
import net.caffeinemc.mods.sodium.client.render.chunk.occlusion.GraphDirection;
import net.caffeinemc.mods.sodium.client.render.chunk.occlusion.OcclusionCuller;
import net.caffeinemc.mods.sodium.client.render.chunk.occlusion.SectionTree;
import net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegion;
import net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegionManager;
import net.caffeinemc.mods.sodium.client.render.chunk.storage.QueuedSectionStorage;
import net.caffeinemc.mods.sodium.client.render.chunk.storage.SectionStorage;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.SortBehavior;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.data.DynamicData;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.data.DynamicSorter;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.data.DynamicTopoData;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.data.NoData;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.data.TranslucentData;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.trigger.CameraMovement;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.trigger.SortTriggering;
import net.caffeinemc.mods.sodium.client.render.chunk.tree.RemovableMultiForest;
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.ChunkMeshFormats;
import net.caffeinemc.mods.sodium.client.render.util.RenderAsserts;
import net.caffeinemc.mods.sodium.client.render.viewport.Viewport;
import net.caffeinemc.mods.sodium.client.services.PlatformRuntimeInformation;
import net.caffeinemc.mods.sodium.client.util.FogParameters;
import net.caffeinemc.mods.sodium.client.util.MathUtil;
import net.caffeinemc.mods.sodium.client.util.iterator.ByteIterator;
import net.caffeinemc.mods.sodium.client.world.LevelSlice;
import net.caffeinemc.mods.sodium.client.world.cloned.ChunkRenderContext;
import net.caffeinemc.mods.sodium.client.world.cloned.ClonedChunkSectionCache;
import net.minecraft.client.Camera;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.apache.commons.lang3.ArrayUtils;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3dc;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class RenderSectionManager {
   private static final float NEARBY_REBUILD_DISTANCE = Mth.square(16.0F);
   private static final float IMMEDIATE_PRESENT_DISTANCE = Mth.square(64.0F);
   private static final float NEARBY_SORT_DISTANCE = Mth.square(25.0F);
   private static final float FRAME_DURATION_UPLOAD_FRACTION = 0.3F;
   private static final long MIN_UPLOAD_DURATION_BUDGET = 10000000L;
   private final ChunkBuilder builder;
   public final RenderRegionManager regions;
   private final ClonedChunkSectionCache sectionCache;
   private final SectionStorage renderSections = new QueuedSectionStorage();
   private final ConcurrentLinkedDeque<ChunkJobResult<? extends BuilderTaskOutput>> buildResults = new ConcurrentLinkedDeque<>();
   private final JobDurationEstimator jobDurationEstimator = new JobDurationEstimator();
   private final MeshTaskSizeEstimator meshTaskSizeEstimator;
   private final UploadDurationEstimator jobUploadDurationEstimator = new UploadDurationEstimator();
   private ChunkJobCollector lastBlockingCollector;
   private int thisFrameBlockingTasks;
   private int nextFrameBlockingTasks;
   private int deferredTasks;
   private final ChunkRenderer chunkRenderer;
   private final ClientLevel level;
   private final ReferenceSet<RenderSection> sectionsWithGlobalEntities = new ReferenceOpenHashSet();
   private final OcclusionCuller occlusionCuller;
   private final int renderDistance;
   private final SortBehavior sortBehavior;
   private final SortTriggering sortTriggering;
   private @NonNull SortedRenderLists renderLists;
   private DeferredTaskList taskLists;
   private final EnumMap<DeferMode, ReferenceLinkedOpenHashSet<RenderSection>> importantTasks;
   private int frame;
   private long lastFrameDuration = -1L;
   private long averageFrameDuration = -1L;
   private long lastFrameAtTime = System.nanoTime();
   private static final float FRAME_DURATION_UPDATE_RATIO = 0.05F;
   private boolean needsGraphUpdate = true;
   private boolean needsRenderListUpdate = true;
   private boolean cameraChanged = false;
   private int cameraStableSince = -1;
   private @Nullable Vector3dc cameraPosition;
   private final ExecutorService asyncCullExecutor = Executors.newSingleThreadExecutor(RenderSectionManager::makeAsyncCullThread);
   private CullTask pendingTask = null;
   private long averageCullDurationNanos = -1L;
   private static final float CULL_DURATION_UPDATE_RATIO = 0.2F;
   private SectionTree renderTree = null;
   private final Map<CullType, SectionTree> cullResults = new EnumMap<>(CullType.class);
   private final RemovableMultiForest renderableSectionTree;
   private final AsyncCameraTimingControl cameraTimingControl = new AsyncCameraTimingControl();

   public RenderSectionManager(ClientLevel level, int renderDistance, SortBehavior sortBehavior) {
      this.meshTaskSizeEstimator = new MeshTaskSizeEstimator(level);
      this.chunkRenderer = new DefaultChunkRenderer(ChunkMeshFormats.getCurrent());
      this.level = level;
      this.builder = new ChunkBuilder(level, ChunkMeshFormats.getCurrent());
      this.renderDistance = renderDistance;
      this.sortBehavior = sortBehavior;
      if (this.sortBehavior != SortBehavior.OFF) {
         this.sortTriggering = new SortTriggering();
      } else {
         this.sortTriggering = null;
      }

      this.regions = new RenderRegionManager();
      this.sectionCache = new ClonedChunkSectionCache(this.level);
      this.renderLists = SortedRenderLists.empty();
      this.occlusionCuller = new OcclusionCuller(this.renderSections, this.level);
      this.renderableSectionTree = new RemovableMultiForest(renderDistance);
      this.importantTasks = new EnumMap<>(DeferMode.class);

      for (DeferMode deferMode : DeferMode.values()) {
         this.importantTasks.put(deferMode, new ReferenceLinkedOpenHashSet());
      }
   }

   public void prepareFrame(Vector3dc cameraPosition) {
      this.cameraPosition = cameraPosition;
      long now = System.nanoTime();
      this.lastFrameDuration = now - this.lastFrameAtTime;
      this.lastFrameAtTime = now;
      if (this.averageFrameDuration == -1L) {
         this.averageFrameDuration = this.lastFrameDuration;
      } else {
         this.averageFrameDuration = MathUtil.exponentialMovingAverage(this.averageFrameDuration, this.lastFrameDuration, 0.05F);
      }

      this.averageFrameDuration = Mth.clamp(this.averageFrameDuration, 1000100L, 100000000L);
   }

   public void prepareRender() {
      this.frame++;
      if (this.cameraChanged) {
         this.invalidateRenderLists();
      }

      this.chunkRenderer.rotate();
   }

   public void prepareRenderTrees(Viewport viewport, FogParameters fogParameters, boolean useOcclusionCulling) {
      if (this.pendingTask != null && this.pendingTask.cancelIfNotStarted()) {
         this.pendingTask = null;
         this.renderSections.endSafeReadPhase();
      }

      this.consumeCullTaskResults(false);
      if (this.cameraChanged) {
         this.cullResults.remove(CullType.LOCAL);
      }

      if (!this.isOutOfGraph(viewport.getChunkCoord()) && (this.cameraChanged || this.needsGraphUpdate)) {
         this.scheduleAsyncWork(viewport, fogParameters, useOcclusionCulling);
      }
   }

   public void finalizeRenderLists(Camera camera, Viewport viewport, FogParameters fogParameters, boolean updateChunksImmediately) {
      boolean syncRender = this.cameraTimingControl.getShouldRenderSync(camera);
      if (!updateChunksImmediately && (!syncRender || !this.needsGraphUpdate && !this.needsRenderListUpdate)) {
         if (this.needsRenderListUpdate) {
            this.readRenderListFromTree(viewport, fogParameters);
         }
      } else {
         this.renderOutOfGraph(viewport, fogParameters);
      }

      this.needsRenderListUpdate = false;
      this.cameraChanged = false;
   }

   private void consumeCullTaskResults(boolean waitForCompletion) {
      if (this.pendingTask != null) {
         if (waitForCompletion || this.pendingTask.isDone()) {
            CullResult result = this.pendingTask.getResult();
            long elapsedNanos = this.pendingTask.getElapsedNanos();
            if (this.averageCullDurationNanos == -1L) {
               this.averageCullDurationNanos = elapsedNanos;
            } else {
               this.averageCullDurationNanos = MathUtil.exponentialMovingAverage(this.averageCullDurationNanos, elapsedNanos, 0.2F);
            }

            if (this.cameraStableSince <= this.pendingTask.getFrame()) {
               this.cullResults.put(CullType.LOCAL, result.getCullTreeLocal());
            }

            this.cullResults.put(CullType.REGULAR, result.getCullTreeRegular());
            this.cullResults.put(CullType.WIDE, result.getCullTreeWide());
            this.taskLists = result.getPendingTaskLists();
            this.invalidateRenderLists();
            this.pendingTask = null;
            this.renderSections.endSafeReadPhase();
         }
      }
   }

   private static Thread makeAsyncCullThread(Runnable runnable) {
      Thread thread = new Thread(runnable);
      thread.setName("Sodium Async Cull Thread");
      return thread;
   }

   private void scheduleAsyncWork(Viewport viewport, FogParameters fogParameters, boolean useOcclusionCulling) {
      if (this.pendingTask == null) {
         float searchDistanceRegular = this.getSearchDistanceForCullType(CullType.REGULAR, fogParameters);
         float searchDistanceLocal = this.getSearchDistanceForCullType(CullType.LOCAL, fogParameters);
         this.pendingTask = new CullTask(
            viewport, searchDistanceRegular, searchDistanceLocal, this.frame, this.occlusionCuller, useOcclusionCulling, this.level
         );
         this.renderSections.startSafeReadPhase();
         this.pendingTask.submitTo(this.asyncCullExecutor);
         this.needsGraphUpdate = false;
      }
   }

   private SectionTree findBestTree(Viewport viewport, FogParameters fogParameters) {
      for (CullType type : CullType.NARROW_TO_WIDE) {
         SectionTree tree = this.cullResults.get(type);
         if (tree != null) {
            float searchDistance = this.getSearchDistanceForCullType(type, fogParameters);
            if (tree.isValidFor(viewport, searchDistance)) {
               return tree;
            }
         }
      }

      return null;
   }

   private void readRenderListFromTree(Viewport viewport, FogParameters fogParameters) {
      SectionTree bestTree = this.findBestTree(viewport, fogParameters);
      if (bestTree == null && this.isOutOfGraph(viewport.getChunkCoord())) {
         this.renderOutOfGraph(viewport, fogParameters);
      } else {
         if (bestTree == null) {
            this.consumeCullTaskResults(true);
            bestTree = this.findBestTree(viewport, fogParameters);
         }

         if (bestTree == null) {
            this.renderOutOfGraph(viewport, fogParameters);
         } else {
            VisibleChunkCollector visibleCollector = new VisibleChunkCollector(this.regions, this.frame);
            bestTree.traverse(visibleCollector, viewport, this.getSearchDistance(fogParameters));
            this.renderLists = visibleCollector.createRenderLists(viewport);
            this.renderTree = bestTree;
         }
      }
   }

   private void renderOutOfGraph(Viewport viewport, FogParameters fogParameters) {
      float searchDistance = this.getSearchDistance(fogParameters);
      FallbackVisibleChunkCollector visitor = new FallbackVisibleChunkCollector(
         viewport, searchDistance, this.frame, this.renderSections, this.regions, this.level
      );
      this.renderableSectionTree.prepareForTraversal();
      this.renderableSectionTree.traverse(visitor, viewport, searchDistance);
      this.renderLists = visitor.createRenderLists(viewport);
      this.taskLists = visitor.getPendingTaskLists();
      visitor.prepareForTraversal();
      this.renderTree = visitor;
   }

   private boolean isOutOfGraph(SectionPos pos) {
      int sectionY = pos.getY();
      return this.level.getMinSectionY() <= sectionY && sectionY <= this.level.getMaxSectionY() && !this.renderSections.hasSectionConsistent(pos.asLong());
   }

   public void markGraphDirty() {
      this.needsGraphUpdate = true;
   }

   public void notifyChangedCamera() {
      this.cameraChanged = true;
      this.cameraStableSince = this.frame;
   }

   public boolean needsUpdate() {
      return this.needsGraphUpdate;
   }

   private void invalidateRenderLists() {
      this.needsRenderListUpdate = true;
   }

   private float getSearchDistanceForCullType(CullType cullType, FogParameters fogParameters) {
      return cullType.isFogCulled ? this.getSearchDistance(fogParameters) : this.getRenderDistance();
   }

   private float getSearchDistance(FogParameters fogParameters) {
      float distance;
      if (SodiumClientMod.options().performance.useFogOcclusion) {
         distance = this.getEffectiveRenderDistance(fogParameters);
      } else {
         distance = this.getRenderDistance();
      }

      return distance;
   }

   public void beforeSectionUpdates() {
      this.renderableSectionTree.ensureCapacity(this.getRenderDistance());
   }

   public void onSectionAdded(int x, int y, int z) {
      long key = SectionPos.asLong(x, y, z);
      if (!this.renderSections.hasSectionConsistent(key)) {
         RenderRegion region = this.regions.createForChunk(x, y, z);
         RenderSection renderSection = new RenderSection(region, x, y, z);
         region.addSection(renderSection);
         this.renderSections.queuePut(key, renderSection);
         ChunkAccess chunk = this.level.getChunk(x, z);
         LevelChunkSection section = chunk.getSections()[this.level.getSectionIndexFromSectionY(y)];
         if (section.hasOnlyAir()) {
            this.updateSectionInfo(renderSection, BuiltSectionInfo.EMPTY);
         } else {
            this.renderableSectionTree.add(renderSection);
            renderSection.setPendingUpdate(8, this.lastFrameAtTime);
         }

         this.connectNeighborNodes(renderSection);
         this.markGraphDirty();
      }
   }

   public void onSectionRemoved(int x, int y, int z) {
      long sectionPos = SectionPos.asLong(x, y, z);
      RenderSection section = this.renderSections.queueRemove(sectionPos);
      if (section != null) {
         this.renderableSectionTree.remove(x, y, z);
         if (section.getTranslucentData() != null) {
            this.sortTriggering.removeSection(section.getTranslucentData(), sectionPos);
         }

         RenderRegion region = section.getRegion();
         if (region != null) {
            region.removeSection(section);
         }

         this.disconnectNeighborNodes(section);
         this.updateSectionInfo(section, null);
         section.delete();
         this.markGraphDirty();
      }
   }

   public void tickVisibleRenders() {
      for (ChunkRenderList renderList : this.renderLists) {
         RenderRegion region = renderList.getRegion();
         ByteIterator iterator = renderList.sectionsWithSpritesIterator();
         if (iterator != null) {
            while (iterator.hasNext()) {
               TextureAtlasSprite[] sprites = region.getAnimatedSprites(iterator.nextByteAsInt());
               if (sprites != null) {
                  for (TextureAtlasSprite sprite : sprites) {
                     SpriteUtil.INSTANCE.markSpriteActive(sprite);
                  }
               }
            }
         }
      }
   }

   private boolean isSectionEmpty(int x, int y, int z) {
      RenderSection section = this.renderSections.getCurrent(x, y, z);
      return section == null ? true : section.isInvisible();
   }

   public boolean isBoxVisible(double x1, double y1, double z1, double x2, double y2, double z2) {
      return this.renderTree == null || this.renderTree.isBoxVisible(x1, y1, z1, x2, y2, z2, this::isSectionEmpty);
   }

   public void processChunkBuilds(Viewport viewport, UniformBufferManager uniforms) {
      ArrayList<BuilderTaskOutput> results = this.collectChunkBuildResults();
      if (!results.isEmpty()) {
         int changes = this.processChunkBuildResults(results, viewport, uniforms);
         if ((changes & 1) != 0) {
            this.markGraphDirty();
         }

         if ((changes & 2) != 0) {
            this.invalidateRenderLists();
         }

         for (BuilderTaskOutput result : results) {
            result.destroy();
         }
      }
   }

   private boolean isSectionImmediatePresentationCandidate(Viewport viewport, RenderSection section) {
      if (this.cameraPosition == null) {
         return false;
      } else if (this.renderTree == null) {
         return true;
      } else {
         float distanceSquared = section.getSquaredDistance((float)this.cameraPosition.x(), (float)this.cameraPosition.y(), (float)this.cameraPosition.z());
         if (distanceSquared < NEARBY_REBUILD_DISTANCE) {
            return true;
         } else {
            return distanceSquared >= IMMEDIATE_PRESENT_DISTANCE
               ? false
               : section.getAdjacentMask() != 63
                  || this.renderTree.isSectionVisible(viewport, section)
                  || this.renderTree.isSectionVisible(viewport, section.adjacentDown)
                  || this.renderTree.isSectionVisible(viewport, section.adjacentUp)
                  || this.renderTree.isSectionVisible(viewport, section.adjacentNorth)
                  || this.renderTree.isSectionVisible(viewport, section.adjacentSouth)
                  || this.renderTree.isSectionVisible(viewport, section.adjacentWest)
                  || this.renderTree.isSectionVisible(viewport, section.adjacentEast);
         }
      }
   }

   private int processChunkBuildResults(ArrayList<BuilderTaskOutput> results, Viewport viewport, UniformBufferManager uniforms) {
      List<RenderSection> sectionsWithOutputs = this.applyBuildOutputs(results);
      ArrayList<BuilderTaskOutput> outputs = new ArrayList<>();
      List<RenderSection> pendingPresentPatches = null;
      if (this.pendingTask != null) {
         pendingPresentPatches = new ReferenceArrayList();
      }

      int changes = 0;
      long totalUploadSize = 0L;

      for (RenderSection section : sectionsWithOutputs) {
         ChunkBuildOutput buildOutput = section.retrievePendingBuildOutput();
         if (buildOutput != null) {
            long resultSize = buildOutput.getResultSize();
            TranslucentData oldData = section.getTranslucentData();
            changes |= this.updateWithResult(viewport, section, buildOutput, pendingPresentPatches);
            section.setLastMeshResultSize(resultSize);
            this.meshTaskSizeEstimator.addData(this.meshTaskSizeEstimator.resultForSection(section, resultSize));
            if (buildOutput.translucentData != null) {
               this.sortTriggering
                  .integrateTranslucentData(oldData, buildOutput.translucentData, buildOutput.getSorter(), this.cameraPosition, this::scheduleSort);
               section.setTranslucentData(buildOutput.translucentData);
            }

            outputs.add(buildOutput);
            totalUploadSize += resultSize;
         }

         ChunkSortOutput sortOutput = section.retrievePendingDynamicSortOutput(buildOutput);
         if (sortOutput != null
            && section.getTranslucentData() instanceof DynamicData dynamicData
            && sortOutput.getSorter() instanceof DynamicSorter dynamicSorter
            && dynamicData.isMatchingSorter(dynamicSorter)) {
            if (dynamicData instanceof DynamicTopoData data && sortOutput.getSorter() instanceof DynamicTopoData.DynamicTopoSorter topoSorter) {
               this.sortTriggering.applyTopoSortingTriggerChanges(data, topoSorter, section.getPosition(), this.cameraPosition);
            }

            outputs.add(sortOutput);
            totalUploadSize += sortOutput.getResultSize();
         }
      }

      this.meshTaskSizeEstimator.updateModels();
      if (pendingPresentPatches != null && !pendingPresentPatches.isEmpty() && this.pendingTask != null) {
         this.pendingTask.registerPresentPatches(pendingPresentPatches);
      }

      long uploadStart = System.nanoTime();
      this.regions.uploadResults(outputs, uniforms);
      long uploadDuration = System.nanoTime() - uploadStart;
      if (!outputs.isEmpty()) {
         int outputCount = outputs.size();
         this.jobUploadDurationEstimator.addData(new UploadDuration(uploadDuration / outputCount, totalUploadSize / outputCount));
         this.jobUploadDurationEstimator.updateModels();
      }

      return changes;
   }

   private int updateWithResult(Viewport viewport, RenderSection section, ChunkBuildOutput chunkBuildOutput, List<RenderSection> pendingPresentPatches) {
      int index = section.getSectionIndex();
      int prevFlags = section.getRegion().getSectionFlags(index);
      int changes = this.updateSectionInfo(section, chunkBuildOutput.info);
      if (this.renderTree != null
         && (chunkBuildOutput.blockingTask || this.isSectionImmediatePresentationCandidate(viewport, section))
         && RenderSectionFlags.renderingMoreTypesNow(prevFlags, chunkBuildOutput.info.flags)) {
         int chunkX = section.getChunkX();
         int chunkY = section.getChunkY();
         int chunkZ = section.getChunkZ();

         for (SectionTree tree : this.cullResults.values()) {
            if (tree.patchMarkPresent(chunkX, chunkY, chunkZ)) {
               changes |= 2;
            }
         }

         if (pendingPresentPatches != null) {
            pendingPresentPatches.add(section);
         }
      }

      return changes;
   }

   private int updateSectionInfo(RenderSection render, BuiltSectionInfo info) {
      if (info != null && !RenderSectionFlags.isInvisible(info.flags)) {
         this.renderableSectionTree.add(render);
      } else {
         this.renderableSectionTree.remove(render);
      }

      int changes = render.setInfo(info);
      boolean globalSetChanged;
      if (info != null && !ArrayUtils.isEmpty(info.globalBlockEntities)) {
         globalSetChanged = this.sectionsWithGlobalEntities.add(render);
      } else {
         globalSetChanged = this.sectionsWithGlobalEntities.remove(render);
      }

      if (globalSetChanged) {
         changes |= 2;
      }

      return changes;
   }

   private List<RenderSection> applyBuildOutputs(ArrayList<BuilderTaskOutput> outputs) {
      ReferenceArrayList<RenderSection> sectionsWithPendingOutputs = new ReferenceArrayList();

      for (BuilderTaskOutput output : outputs) {
         if (!output.section.isDisposed() && output.section.addBuildOutput(output)) {
            sectionsWithPendingOutputs.add(output.section);
         }
      }

      return sectionsWithPendingOutputs;
   }

   private ArrayList<BuilderTaskOutput> collectChunkBuildResults() {
      ArrayList<BuilderTaskOutput> results = new ArrayList<>();

      ChunkJobResult<? extends BuilderTaskOutput> result;
      while ((result = this.buildResults.poll()) != null) {
         results.add(result.unwrap());
         result.clearJobFromSection();
         JobEffort jobEffort = result.getJobEffort();
         if (jobEffort != null) {
            this.jobDurationEstimator.addData(jobEffort);
         }
      }

      this.jobDurationEstimator.updateModels();
      return results;
   }

   public void cleanupAndFlip(UniformBufferManager ubm) {
      this.sectionCache.cleanup();
      this.regions.update(ubm);
   }

   public void updateChunks(Viewport viewport, boolean updateImmediately) {
      this.thisFrameBlockingTasks = 0;
      this.nextFrameBlockingTasks = 0;
      this.deferredTasks = 0;
      ChunkJobCollector thisFrameBlockingCollector = this.lastBlockingCollector;
      this.lastBlockingCollector = null;
      if (thisFrameBlockingCollector == null) {
         thisFrameBlockingCollector = new ChunkJobCollector(this.buildResults::add);
      }

      if (updateImmediately) {
         this.submitSectionTasks(thisFrameBlockingCollector, thisFrameBlockingCollector, thisFrameBlockingCollector, UnlimitedResourceBudget.INSTANCE, viewport);
         this.thisFrameBlockingTasks = thisFrameBlockingCollector.getSubmittedTaskCount();
         thisFrameBlockingCollector.awaitCompletion(this.builder);
      } else {
         long remainingDuration = this.builder.getTotalRemainingDuration(this.averageFrameDuration);
         LimitedResourceBudget uploadBudget = new LimitedResourceBudget(
            Math.max((long)((float)this.averageFrameDuration * 0.3F), 10000000L), this.regions.getStagingBuffer().getUploadSizeLimit(this.averageFrameDuration)
         );
         ChunkJobCollector nextFrameBlockingCollector = new ChunkJobCollector(this.buildResults::add);
         ChunkJobCollector deferredCollector = new ChunkJobCollector(remainingDuration, this.buildResults::add);
         this.submitSectionTasks(thisFrameBlockingCollector, nextFrameBlockingCollector, deferredCollector, uploadBudget, viewport);
         this.thisFrameBlockingTasks = thisFrameBlockingCollector.getSubmittedTaskCount();
         this.nextFrameBlockingTasks = nextFrameBlockingCollector.getSubmittedTaskCount();
         this.deferredTasks = deferredCollector.getSubmittedTaskCount();
         thisFrameBlockingCollector.awaitCompletion(this.builder);
         this.lastBlockingCollector = nextFrameBlockingCollector;
      }
   }

   private void submitSectionTasks(
      ChunkJobCollector importantCollector,
      ChunkJobCollector semiImportantCollector,
      ChunkJobCollector deferredCollector,
      UploadResourceBudget uploadBudget,
      Viewport viewport
   ) {
      this.submitImportantSectionTasks(importantCollector, uploadBudget, DeferMode.ZERO_FRAMES, viewport);
      this.submitImportantSectionTasks(semiImportantCollector, uploadBudget, DeferMode.ONE_FRAME, viewport);
      this.submitImportantSectionTasks(deferredCollector, uploadBudget, DeferMode.ALWAYS, viewport);
      this.submitDeferredSectionTasks(deferredCollector, uploadBudget);
   }

   private void submitDeferredSectionTasks(ChunkJobCollector collector, UploadResourceBudget uploadBudget) {
      if (this.taskLists != null) {
         while (!this.taskLists.isEmpty() && collector.hasBudgetRemaining() && uploadBudget.isAvailable()) {
            RenderSection section = this.renderSections.getConsistent(this.taskLists.dequeueNextSectionPos());
            if (section != null) {
               this.submitSectionTask(collector, section, uploadBudget);
            }
         }
      }
   }

   private DeferMode getDeferModeForPendingUpdate(int type) {
      return ChunkUpdateTypes.getDeferMode(type, SodiumClientMod.options().performance.chunkBuildDeferMode, this.sortBehavior.getDeferMode());
   }

   private void submitImportantSectionTasks(ChunkJobCollector collector, UploadResourceBudget uploadBudget, DeferMode deferMode, Viewport viewport) {
      ObjectListIterator<RenderSection> it = this.importantTasks.get(deferMode).iterator();

      while (it.hasNext() && collector.hasBudgetRemaining() && (deferMode.allowsUnlimitedUploadDuration() || uploadBudget.isAvailable())) {
         RenderSection section = (RenderSection)it.next();
         int pendingUpdate = section.getPendingUpdate();
         if (pendingUpdate != 0 && this.getDeferModeForPendingUpdate(pendingUpdate) == deferMode && this.shouldPrioritizeTask(section, NEARBY_SORT_DISTANCE)) {
            if (this.renderTree != null && !this.renderTree.isSectionVisible(viewport, section)) {
               continue;
            }

            this.submitSectionTask(collector, section, pendingUpdate, uploadBudget, deferMode == DeferMode.ZERO_FRAMES);
         }

         it.remove();
      }
   }

   private void submitSectionTask(ChunkJobCollector collector, @NotNull RenderSection section, UploadResourceBudget uploadBudget) {
      int type = section.getPendingUpdate();
      if (type != 0) {
         this.submitSectionTask(collector, section, type, uploadBudget, false);
      }
   }

   private void submitSectionTask(ChunkJobCollector collector, @NonNull RenderSection section, int type, UploadResourceBudget uploadBudget, boolean blocking) {
      if (!section.isDisposed()) {
         ChunkBuilderTask<? extends BuilderTaskOutput> task;
         if (!ChunkUpdateTypes.isInitialBuild(type) && !ChunkUpdateTypes.isRebuild(type)) {
            task = this.createSortTask(section, this.frame);
            if (task == null) {
               section.clearPendingUpdate();
               return;
            }
         } else {
            task = this.createRebuildTask(section, this.frame, blocking);
            if (task == null) {
               TranslucentData translucentData = null;
               if (this.sortBehavior != SortBehavior.OFF) {
                  translucentData = NoData.forEmptySection(section.getPosition());
               }

               ChunkJobResult<ChunkBuildOutput> result = ChunkJobResult.successfully(
                  new ChunkBuildOutput(section, this.frame, translucentData, BuiltSectionInfo.EMPTY, Collections.emptyMap(), false)
               );
               this.buildResults.add(result);
            }
         }

         if (task != null) {
            ChunkJobTyped<? extends ChunkBuilderTask<?>, ?> job = this.builder.scheduleTask(task, ChunkUpdateTypes.isImportant(type), collector::onJobFinished);
            collector.addSubmittedJob(job);
            uploadBudget.consume(task.getEstimatedUploadDuration(), task.getEstimatedSize());
            section.addRunningJob(job);
         }

         section.clearPendingUpdate();
      }
   }

   public @Nullable ChunkBuilderMeshingTask createRebuildTask(RenderSection render, int frame, boolean blocking) {
      ChunkRenderContext context = LevelSlice.prepare(this.level, render.getPosition(), this.sectionCache);
      if (context == null) {
         return null;
      }

      ChunkBuilderMeshingTask task = new ChunkBuilderMeshingTask(
         render, frame, this.cameraPosition, context, this.sortBehavior, ChunkUpdateTypes.isRebuildWithSort(render.getPendingUpdate()), blocking
      );
      task.calculateEstimations(this.jobDurationEstimator, this.meshTaskSizeEstimator, this.jobUploadDurationEstimator);
      return task;
   }

   public ChunkBuilderSortingTask createSortTask(RenderSection render, int frame) {
      ChunkBuilderSortingTask task = ChunkBuilderSortingTask.createTask(render, frame, this.cameraPosition);
      if (task != null) {
         task.calculateEstimations(this.jobDurationEstimator, this.meshTaskSizeEstimator, this.jobUploadDurationEstimator);
      }

      return task;
   }

   public void processGFNIMovement(CameraMovement movement) {
      if (this.sortTriggering != null) {
         this.sortTriggering.triggerSections(this::scheduleSort, movement);
      }
   }

   public ChunkBuilder getBuilder() {
      return this.builder;
   }

   public void destroy() {
      this.builder.shutdown();
      this.asyncCullExecutor.shutdownNow();

      try {
         if (!this.asyncCullExecutor.awaitTermination(10L, TimeUnit.SECONDS)) {
            throw new RuntimeException("Shutting down async culling task executor timed out");
         }
      } catch (InterruptedException e) {
         throw new RuntimeException("Interrupted while waiting for async culling task executor to shutdown", e);
      }

      for (BuilderTaskOutput result : this.collectChunkBuildResults()) {
         result.destroy();
      }

      this.renderSections.deleteAll();
      this.sectionsWithGlobalEntities.clear();
      this.renderLists = SortedRenderLists.empty();
      this.regions.delete();
      this.chunkRenderer.delete();
   }

   public int getTotalSections() {
      return this.renderSections.size();
   }

   public int getVisibleChunkCount() {
      int sections = 0;

      for (ChunkRenderList renderList : this.renderLists) {
         sections += renderList.getSectionsWithGeometryCount();
      }

      return sections;
   }

   private boolean upgradePendingUpdate(RenderSection section, int updateType) {
      if (updateType == 0) {
         return false;
      }

      int current = section.getPendingUpdate();
      int joined = ChunkUpdateTypes.join(current, updateType);
      if (joined == current) {
         return false;
      }

      section.setPendingUpdate(joined, this.lastFrameAtTime);
      if (ChunkUpdateTypes.isImportant(joined)) {
         this.importantTasks.get(this.getDeferModeForPendingUpdate(joined)).add(section);
      }

      this.markGraphDirty();
      return true;
   }

   public void scheduleSort(long sectionPos, boolean isDirectTrigger) {
      RenderSection section = this.renderSections.getConsistent(sectionPos);
      if (section != null) {
         int pendingUpdate = 1;
         SortBehavior.PriorityMode priorityMode = this.sortBehavior.getPriorityMode();
         if (priorityMode == SortBehavior.PriorityMode.NEARBY && this.shouldPrioritizeTask(section, NEARBY_SORT_DISTANCE)
            || priorityMode == SortBehavior.PriorityMode.ALL) {
            pendingUpdate = ChunkUpdateTypes.join(pendingUpdate, 4);
         }

         if (this.upgradePendingUpdate(section, pendingUpdate)) {
            section.prepareTrigger(isDirectTrigger);
         }
      }
   }

   public void scheduleRebuild(int x, int y, int z, boolean playerChanged) {
      RenderAsserts.validateCurrentThread();
      long key = SectionPos.asLong(x, y, z);
      this.sectionCache.invalidate(key);
      RenderSection section = this.renderSections.getConsistent(key);
      if (section != null && section.isBuilt()) {
         int pendingUpdate;
         if (playerChanged && this.shouldPrioritizeTask(section, NEARBY_REBUILD_DISTANCE)) {
            pendingUpdate = ChunkUpdateTypes.join(2, 4);
         } else {
            pendingUpdate = 2;
         }

         this.upgradePendingUpdate(section, pendingUpdate);
      }
   }

   private boolean shouldPrioritizeTask(RenderSection section, float distance) {
      return this.cameraPosition != null
         && section.getSquaredDistance((float)this.cameraPosition.x(), (float)this.cameraPosition.y(), (float)this.cameraPosition.z()) < distance;
   }

   private float getEffectiveRenderDistance(FogParameters fogParameters) {
      float alpha = fogParameters.alpha();
      float renderDistance = this.getRenderDistance();
      return !Mth.equal(alpha, 1.0F) ? renderDistance : Math.min(renderDistance, fogParameters.cullDistance() + 0.5F);
   }

   private float getRenderDistance() {
      return this.renderDistance * 16.0F;
   }

   private void connectNeighborNodes(RenderSection render) {
      for (int direction = 0; direction < 6; direction++) {
         RenderSection adj = this.getRenderSection(
            render.getChunkX() + GraphDirection.x(direction),
            render.getChunkY() + GraphDirection.y(direction),
            render.getChunkZ() + GraphDirection.z(direction)
         );
         if (adj != null) {
            adj.setAdjacentNode(GraphDirection.opposite(direction), render);
            render.setAdjacentNode(direction, adj);
         }
      }
   }

   private void disconnectNeighborNodes(RenderSection render) {
      for (int direction = 0; direction < 6; direction++) {
         RenderSection adj = render.getAdjacent(direction);
         if (adj != null) {
            adj.setAdjacentNode(GraphDirection.opposite(direction), null);
            render.setAdjacentNode(direction, null);
         }
      }
   }

   private RenderSection getRenderSection(int x, int y, int z) {
      return this.renderSections.getConsistent(SectionPos.asLong(x, y, z));
   }

   public Collection<String> getDebugStrings(boolean verbose) {
      List<String> list = new ArrayList<>();
      int count = 0;
      long geometryDeviceUsed = 0L;
      long geometryDeviceAllocated = 0L;
      long indexDeviceUsed = 0L;
      long indexDeviceAllocated = 0L;

      for (RenderRegion region : this.regions.getLoadedRegions()) {
         RenderRegion.DeviceResources resources = region.getResources();
         if (resources != null) {
            RegionAllocatorHandle geometryArena = resources.getGeometryAllocator();
            if (geometryArena.isSingleOwner()) {
               geometryDeviceUsed += geometryArena.getDeviceUsedMemory();
               geometryDeviceAllocated += geometryArena.getDeviceAllocatedMemory();
               count++;
            }

            RegionAllocatorHandle indexArena = resources.getIndexAllocator();
            if (indexArena.isSingleOwner()) {
               indexDeviceUsed += indexArena.getDeviceUsedMemory();
               indexDeviceAllocated += indexArena.getDeviceAllocatedMemory();
               count++;
            }
         }
      }

      ArenaAggregator aggregator = this.regions.getArenaAggregator();
      geometryDeviceUsed += aggregator.getGeometryDeviceUsedMemory();
      geometryDeviceAllocated += aggregator.getGeometryDeviceAllocatedMemory();
      indexDeviceUsed += aggregator.getIndexDeviceUsedMemory();
      indexDeviceAllocated += aggregator.getIndexDeviceAllocatedMemory();
      count += aggregator.getBufferCount();
      if (verbose) {
         list.add(
            String.format(
               "Pools: Geometry %d/%d MiB, Index %d/%d MiB, Misc %d MiB, %d buffers",
               MathUtil.toMib(geometryDeviceUsed),
               MathUtil.toMib(geometryDeviceAllocated),
               MathUtil.toMib(indexDeviceUsed),
               MathUtil.toMib(indexDeviceAllocated),
               aggregator.getMiscAllocatedMemory(),
               count
            )
         );
         list.add(String.format("Transfer Queue: %s", this.regions.getStagingBuffer().toString()));
      } else {
         list.add(
            String.format(
               "G:%d/%d I:%d/%d MiB TQ: %s #%d",
               MathUtil.toMib(geometryDeviceUsed),
               MathUtil.toMib(geometryDeviceAllocated),
               MathUtil.toMib(indexDeviceUsed),
               MathUtil.toMib(indexDeviceAllocated),
               this.regions.getStagingBuffer().toString(),
               count
            )
         );
      }

      if (verbose) {
         list.add(
            String.format(
               "Chunk Builder: Schd=%02d | Busy=%02d (%04d%%) | Total=%02d",
               this.builder.getScheduledJobCount(),
               this.builder.getBusyThreadCount(),
               (int)(this.builder.getBusyFraction(this.lastFrameDuration) * 100.0F),
               this.builder.getTotalThreadCount()
            )
         );
      } else {
         list.add(
            String.format("B: S%02d/B%02d/T%02d", this.builder.getScheduledJobCount(), this.builder.getBusyThreadCount(), this.builder.getTotalThreadCount())
         );
      }

      if (verbose) {
         list.add(
            String.format(
               "Tasks: N0=%03d | N1=%03d | Def=%03d, Recv=%03d",
               this.thisFrameBlockingTasks,
               this.nextFrameBlockingTasks,
               this.deferredTasks,
               this.buildResults.size()
            )
         );
      }

      if (verbose && PlatformRuntimeInformation.getInstance().isDevelopmentEnvironment()) {
         String meshTaskParameters = this.jobDurationEstimator.toString(ChunkBuilderMeshingTask.class);
         String sortTaskParameters = this.jobDurationEstimator.toString(ChunkBuilderSortingTask.class);
         String uploadDurationParameters = this.jobUploadDurationEstimator.toString(null);
         list.add(String.format("Duration: Mesh %s, Sort %s, Upload %s", meshTaskParameters, sortTaskParameters, uploadDurationParameters));
         ReferenceArrayList<String> sizeEstimates = new ReferenceArrayList();

         for (MeshResultSize.SectionCategory type : MeshResultSize.SectionCategory.values()) {
            sizeEstimates.add(String.format("%s=%s", type, this.meshTaskSizeEstimator.toString(type)));
         }

         list.add(String.format("Size: %s", String.join(", ", sizeEstimates)));
      }

      if (this.sortBehavior != SortBehavior.OFF) {
         this.sortTriggering.addDebugStrings(list, this.sortBehavior, verbose);
      } else {
         list.add("TS OFF");
      }

      String cullState = this.pendingTask == null ? "Idle" : (this.pendingTask.isDone() ? "Done" : "Running");
      String cullDuration = this.averageCullDurationNanos == -1L ? "?" : String.format("%.1fms", this.averageCullDurationNanos / 1000000.0);
      if (verbose) {
         list.add(String.format("%s AC: %s (avg %s)", this.renderSections.getDebugInfo(), cullState, cullDuration));
      } else {
         list.add(String.format("Async Culling: %s (avg %s)", cullState, cullDuration));
      }

      return list;
   }

   public String getChunksDebugString() {
      return String.format("C: %d/%d (%s) D: %d", this.getVisibleChunkCount(), this.getTotalSections(), this.getCullTypeName(), this.renderDistance);
   }

   private String getCullTypeName() {
      CullType renderTreeCullType = null;

      for (CullType type : CullType.values()) {
         if (this.cullResults.get(type) == this.renderTree) {
            renderTreeCullType = type;
            break;
         }
      }

      String cullTypeName = "-";
      if (renderTreeCullType != null) {
         cullTypeName = renderTreeCullType.abbreviation;
      }

      return cullTypeName;
   }

   public @NonNull SortedRenderLists getRenderLists() {
      return this.renderLists;
   }

   public ChunkRenderer getChunkRenderer() {
      return this.chunkRenderer;
   }

   public int getFrame() {
      return this.frame;
   }

   public boolean isSectionBuilt(int x, int y, int z) {
      RenderSection section = this.getRenderSection(x, y, z);
      return section != null && section.isBuilt();
   }

   public void onChunkAdded(int x, int z) {
      for (int y = this.level.getMinSectionY(); y <= this.level.getMaxSectionY(); y++) {
         this.onSectionAdded(x, y, z);
      }
   }

   public void onChunkRemoved(int x, int z) {
      for (int y = this.level.getMinSectionY(); y <= this.level.getMaxSectionY(); y++) {
         this.onSectionRemoved(x, y, z);
      }
   }

   public Collection<RenderSection> getSectionsWithGlobalEntities() {
      return ReferenceSets.unmodifiable(this.sectionsWithGlobalEntities);
   }

   public void renderBufferDebug(GuiGraphicsExtractor guiGraphics) {
      this.regions.getArenaAggregator().renderBufferDebug(guiGraphics);
   }
}
