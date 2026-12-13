package net.caffeinemc.mods.sodium.client.render;

import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import java.util.Collection;
import java.util.Collections;
import java.util.SortedSet;
import java.util.function.Consumer;
import net.caffeinemc.mods.sodium.client.SodiumClientMod;
import net.caffeinemc.mods.sodium.client.render.chunk.ChunkRenderMatrices;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSection;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSectionManager;
import net.caffeinemc.mods.sodium.client.render.chunk.UniformBufferManager;
import net.caffeinemc.mods.sodium.client.render.chunk.lists.ChunkRenderList;
import net.caffeinemc.mods.sodium.client.render.chunk.map.ChunkTracker;
import net.caffeinemc.mods.sodium.client.render.chunk.map.ChunkTrackerHolder;
import net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegion;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.DefaultTerrainRenderPasses;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.SortBehavior;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.trigger.CameraMovement;
import net.caffeinemc.mods.sodium.client.render.viewport.CameraTransform;
import net.caffeinemc.mods.sodium.client.render.viewport.Viewport;
import net.caffeinemc.mods.sodium.client.services.PlatformRuntimeInformation;
import net.caffeinemc.mods.sodium.client.util.FogParameters;
import net.caffeinemc.mods.sodium.client.util.NativeBuffer;
import net.caffeinemc.mods.sodium.client.util.iterator.ByteIterator;
import net.caffeinemc.mods.sodium.client.world.LevelRendererExtension;
import net.caffeinemc.mods.sodium.mixin.core.render.world.EntityRendererAccessor;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.chunk.ChunkSectionLayerGroup;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;

public class SodiumWorldRenderer {
   private final Minecraft client;
   private ClientLevel level;
   private int renderDistance;
   private Vector3d lastCameraPos;
   private double lastCameraPitch;
   private double lastCameraYaw;
   private FogParameters lastFogParameters = FogParameters.NONE;
   private Matrix4f cullMatrix;
   private boolean useEntityCulling;
   private boolean useTranslucencySorting;
   private RenderSectionManager renderSectionManager;
   private UniformBufferManager uniformBufferManager;
   private static final double MAX_ENTITY_CHECK_VOLUME = 204800.0;

   public static SodiumWorldRenderer instance() {
      SodiumWorldRenderer instance = instanceNullable();
      if (instance == null) {
         throw new IllegalStateException("No renderer attached to active level");
      } else {
         return instance;
      }
   }

   public static SodiumWorldRenderer instanceNullable() {
      return Minecraft.getInstance().levelRenderer instanceof LevelRendererExtension extension ? extension.sodium$getWorldRenderer() : null;
   }

   public SodiumWorldRenderer(Minecraft client) {
      this.client = client;
   }

   public void setLevel(ClientLevel level) {
      if (this.level != level) {
         if (this.level != null) {
            this.unloadLevel();
         }

         if (level != null) {
            this.loadLevel(level);
         }
      }
   }

   private void loadLevel(ClientLevel level) {
      this.level = level;
      this.initRenderer();
   }

   private void deleteRendererState() {
      if (this.renderSectionManager != null) {
         this.renderSectionManager.destroy();
         this.renderSectionManager = null;
      }

      if (this.uniformBufferManager != null) {
         this.uniformBufferManager.delete();
         this.uniformBufferManager = null;
      }
   }

   private void unloadLevel() {
      this.deleteRendererState();
      this.level = null;
   }

   public int getVisibleChunkCount() {
      return this.renderSectionManager.getVisibleChunkCount();
   }

   public void scheduleTerrainUpdate() {
      if (this.renderSectionManager != null) {
         this.renderSectionManager.markGraphDirty();
      }
   }

   public boolean isTerrainRenderComplete() {
      return this.renderSectionManager.getBuilder().isBuildQueueEmpty();
   }

   public void updateFogColor(Vector4f fogColor) {
      this.lastFogParameters = new FogParameters(fogColor, this.lastFogParameters);
   }

   public void setupTerrain(
      Camera camera, Viewport viewport, FogParameters fogParameters, boolean useOcclusionCulling, boolean updateChunksImmediately, Matrix4f cullMatrix
   ) {
      NativeBuffer.reclaim(false);
      this.useEntityCulling = SodiumClientMod.options().performance.useEntityCulling;
      this.processChunkEvents();
      if (this.client.options.getEffectiveRenderDistance() != this.renderDistance) {
         this.reload();
      }

      ProfilerFiller profiler = Profiler.get();
      profiler.push("camera_setup");
      LocalPlayer player = this.client.player;
      if (player == null) {
         throw new IllegalStateException("Client instance has no active player entity");
      }

      Vec3 posRaw = camera.position();
      Vector3d pos = new Vector3d(posRaw.x(), posRaw.y(), posRaw.z());
      float pitch = camera.xRot();
      float yaw = camera.yRot();
      if (this.lastCameraPos == null) {
         this.lastCameraPos = pos;
      }

      if (this.cullMatrix == null) {
         this.cullMatrix = new Matrix4f(cullMatrix);
      }

      boolean cameraLocationChanged = !pos.equals(this.lastCameraPos);
      boolean fogDistanceChanged = fogParameters.cullDistance() != this.lastFogParameters.cullDistance();
      boolean cameraAngleChanged = pitch != this.lastCameraPitch || yaw != this.lastCameraYaw;
      boolean cameraProjectionChanged = !cullMatrix.equals(this.cullMatrix, 1.0E-4F);
      this.cullMatrix.set(cullMatrix);
      this.lastCameraPitch = pitch;
      this.lastCameraYaw = yaw;
      if (cameraLocationChanged || fogDistanceChanged || cameraAngleChanged || cameraProjectionChanged) {
         this.renderSectionManager.notifyChangedCamera();
      }

      this.lastFogParameters = fogParameters;
      this.renderSectionManager.prepareFrame(pos);
      this.uniformBufferManager.prepareFrame();
      if (cameraLocationChanged) {
         profiler.popPush("translucent_triggering");
         this.renderSectionManager.processGFNIMovement(new CameraMovement(this.lastCameraPos, pos));
         this.lastCameraPos = pos;
      }

      int maxChunkUpdates = updateChunksImmediately ? this.renderDistance : 1;

      for (int i = 0; i < maxChunkUpdates; i++) {
         this.renderSectionManager.prepareRender();
         profiler.popPush("chunk_render_lists");
         this.renderSectionManager.prepareRenderTrees(viewport, fogParameters, useOcclusionCulling);
         profiler.popPush("chunk_update");
         this.renderSectionManager.cleanupAndFlip(this.uniformBufferManager);
         this.renderSectionManager.updateChunks(viewport, updateChunksImmediately);
         profiler.popPush("chunk_upload");
         this.renderSectionManager.processChunkBuilds(viewport, this.uniformBufferManager);
         if (!this.renderSectionManager.needsUpdate()) {
            break;
         }
      }

      profiler.popPush("chunk_render_lists");
      this.renderSectionManager.finalizeRenderLists(camera, viewport, fogParameters, updateChunksImmediately);
      profiler.popPush("chunk_render_tick");
      this.renderSectionManager.tickVisibleRenders();
      profiler.pop();
      Entity.setViewScale(
         Mth.clamp(this.client.options.getEffectiveRenderDistance() / 8.0, 1.0, 2.5) * (Double)this.client.options.entityDistanceScaling().get()
      );
   }

   private void processChunkEvents() {
      this.renderSectionManager.beforeSectionUpdates();
      ChunkTracker tracker = ChunkTrackerHolder.get(this.level);
      tracker.forEachEvent(this.renderSectionManager::onChunkAdded, this.renderSectionManager::onChunkRemoved);
   }

   public void drawChunkLayer(ChunkSectionLayerGroup group, ChunkRenderMatrices matrices, double x, double y, double z, GpuSampler terrainSampler) {
      if (group == ChunkSectionLayerGroup.OPAQUE) {
         this.renderLayer(matrices, DefaultTerrainRenderPasses.SOLID, x, y, z, this.lastFogParameters, terrainSampler);
         this.renderLayer(matrices, DefaultTerrainRenderPasses.CUTOUT, x, y, z, this.lastFogParameters, terrainSampler);
      } else if (group == ChunkSectionLayerGroup.TRANSLUCENT) {
         this.renderLayer(matrices, DefaultTerrainRenderPasses.TRANSLUCENT, x, y, z, this.lastFogParameters, terrainSampler);
      }
   }

   public void renderLayer(
      ChunkRenderMatrices matrices, TerrainRenderPass pass, double x, double y, double z, FogParameters fogParameters, GpuSampler terrainSampler
   ) {
      this.uniformBufferManager.update(matrices, fogParameters);
      this.renderSectionManager
         .getChunkRenderer()
         .render(
            matrices,
            this.renderSectionManager.getRenderLists(),
            pass,
            new CameraTransform(x, y, z),
            fogParameters,
            this.useTranslucencySorting,
            terrainSampler,
            this.uniformBufferManager.getUniformBuffer(),
            this.uniformBufferManager.getSectionTimeInfo()
         );
   }

   public void reload() {
      if (this.level != null) {
         this.initRenderer();
      }
   }

   public void endFrame() {
      if (this.uniformBufferManager != null) {
         this.uniformBufferManager.endFrame();
      }
   }

   private void initRenderer() {
      this.deleteRendererState();
      this.useTranslucencySorting = !PlatformRuntimeInformation.getInstance().isDevelopmentEnvironment()
         || SodiumClientMod.options().debug.terrainSortingEnabled;
      SortBehavior sortBehavior = this.useTranslucencySorting ? SortBehavior.DYNAMIC_DEFER_NEARBY_ZERO_FRAMES : SortBehavior.OFF;
      this.renderDistance = this.client.options.getEffectiveRenderDistance();
      this.renderSectionManager = new RenderSectionManager(this.level, this.renderDistance, sortBehavior);
      this.uniformBufferManager = new UniformBufferManager(this.level, this.renderDistance);
      ChunkTracker tracker = ChunkTrackerHolder.get(this.level);
      ChunkTracker.forEachChunk(tracker.getReadyChunks(), this.renderSectionManager::onChunkAdded);
   }

   public void extractBlockEntities(
      Camera camera, float tickDelta, Long2ObjectMap<SortedSet<BlockDestructionProgress>> progression, LevelRenderState levelRenderState
   ) {
      PoseStack stack = new PoseStack();

      for (ChunkRenderList renderList : this.renderSectionManager.getRenderLists()) {
         RenderRegion renderRegion = renderList.getRegion();
         ByteIterator renderSectionIterator = renderList.sectionsWithEntitiesIterator();
         if (renderSectionIterator != null) {
            while (renderSectionIterator.hasNext()) {
               int renderSectionId = renderSectionIterator.nextByteAsInt();
               BlockEntity[] blockEntities = renderRegion.getCulledBlockEntities(renderSectionId);
               if (blockEntities != null) {
                  for (BlockEntity blockEntity : blockEntities) {
                     this.extractBlockEntity(blockEntity, stack, camera, tickDelta, progression, levelRenderState, false);
                  }
               }
            }
         }
      }

      for (RenderSection renderSection : this.renderSectionManager.getSectionsWithGlobalEntities()) {
         BlockEntity[] blockEntities = renderSection.getRegion().getGlobalBlockEntities(renderSection.getSectionIndex());
         if (blockEntities != null) {
            for (BlockEntity blockEntity : blockEntities) {
               this.extractBlockEntity(blockEntity, stack, camera, tickDelta, progression, levelRenderState, true);
            }
         }
      }
   }

   private void extractBlockEntity(
      BlockEntity blockEntity,
      PoseStack poseStack,
      Camera camera,
      float tickDelta,
      Long2ObjectMap<SortedSet<BlockDestructionProgress>> progression,
      LevelRenderState levelRenderState,
      boolean global
   ) {
      BlockPos blockPos = blockEntity.getBlockPos();
      SortedSet<BlockDestructionProgress> sortedSet = (SortedSet<BlockDestructionProgress>)progression.get(blockPos.asLong());
      CrumblingOverlay crumblingOverlay;
      if (sortedSet != null && !sortedSet.isEmpty()) {
         poseStack.pushPose();
         poseStack.translate(blockPos.getX() - camera.position().x, blockPos.getY() - camera.position().y, blockPos.getZ() - camera.position().z);
         crumblingOverlay = new CrumblingOverlay(sortedSet.last().getProgress(), poseStack.last());
         poseStack.popPose();
      } else {
         crumblingOverlay = null;
      }

      BlockEntityRenderState blockEntityRenderState = Minecraft.getInstance()
         .getBlockEntityRenderDispatcher()
         .tryExtractRenderState(blockEntity, tickDelta, crumblingOverlay, global);
      if (blockEntityRenderState != null) {
         levelRenderState.blockEntityRenderStates.add(blockEntityRenderState);
      }
   }

   public void iterateVisibleBlockEntities(Consumer<BlockEntity> blockEntityConsumer) {
      for (ChunkRenderList renderList : this.renderSectionManager.getRenderLists()) {
         RenderRegion renderRegion = renderList.getRegion();
         ByteIterator renderSectionIterator = renderList.sectionsWithEntitiesIterator();
         if (renderSectionIterator != null) {
            while (renderSectionIterator.hasNext()) {
               int renderSectionId = renderSectionIterator.nextByteAsInt();
               BlockEntity[] blockEntities = renderRegion.getCulledBlockEntities(renderSectionId);
               if (blockEntities != null) {
                  for (BlockEntity blockEntity : blockEntities) {
                     blockEntityConsumer.accept(blockEntity);
                  }
               }
            }
         }
      }

      for (RenderSection renderSection : this.renderSectionManager.getSectionsWithGlobalEntities()) {
         BlockEntity[] blockEntities = renderSection.getRegion().getGlobalBlockEntities(renderSection.getSectionIndex());
         if (blockEntities != null) {
            for (BlockEntity blockEntity : blockEntities) {
               blockEntityConsumer.accept(blockEntity);
            }
         }
      }
   }

   public <T extends Entity, S extends EntityRenderState> boolean isEntityVisible(EntityRenderer<T, S> renderer, T entity) {
      if (!this.useEntityCulling) {
         return true;
      } else if (!this.client.shouldEntityAppearGlowing(entity) && !entity.shouldShowName()) {
         AABB bb = ((EntityRendererAccessor)renderer).sodium$getBoundingBoxForCulling(entity);
         double entityVolume = (bb.maxX - bb.minX) * (bb.maxY - bb.minY) * (bb.maxZ - bb.minZ);
         return entityVolume > 204800.0 ? true : this.isBoxVisible(bb.minX, bb.minY, bb.minZ, bb.maxX, bb.maxY, bb.maxZ);
      } else {
         return true;
      }
   }

   public boolean isBoxVisible(double x1, double y1, double z1, double x2, double y2, double z2) {
      return !(y2 < this.level.getMinY() + 0.5) && !(y1 > this.level.getMaxY() - 0.5) ? this.renderSectionManager.isBoxVisible(x1, y1, z1, x2, y2, z2) : true;
   }

   public @Nullable String getChunksDebugString() {
      return this.renderSectionManager == null ? null : this.renderSectionManager.getChunksDebugString();
   }

   public void scheduleRebuildForBlockArea(int minX, int minY, int minZ, int maxX, int maxY, int maxZ, boolean playerChanged) {
      this.scheduleRebuildForChunks(minX >> 4, minY >> 4, minZ >> 4, maxX >> 4, maxY >> 4, maxZ >> 4, playerChanged);
   }

   public void scheduleRebuildForChunks(int minX, int minY, int minZ, int maxX, int maxY, int maxZ, boolean playerChanged) {
      for (int chunkX = minX; chunkX <= maxX; chunkX++) {
         for (int chunkY = minY; chunkY <= maxY; chunkY++) {
            for (int chunkZ = minZ; chunkZ <= maxZ; chunkZ++) {
               this.scheduleRebuildForChunk(chunkX, chunkY, chunkZ, playerChanged);
            }
         }
      }
   }

   public void scheduleRebuildForChunk(int x, int y, int z, boolean playerChanged) {
      this.renderSectionManager.scheduleRebuild(x, y, z, playerChanged);
   }

   public Collection<String> getDebugStrings(boolean verbose) {
      return this.renderSectionManager == null ? Collections.emptyList() : this.renderSectionManager.getDebugStrings(verbose);
   }

   public boolean isSectionReady(int x, int y, int z) {
      return this.renderSectionManager.isSectionBuilt(x, y, z);
   }

   public void renderBufferDebug(GuiGraphicsExtractor guiGraphics) {
      if (this.renderSectionManager != null) {
         this.renderSectionManager.renderBufferDebug(guiGraphics);
      }
   }
}
