package net.caffeinemc.mods.sodium.client.render.chunk.compile.tasks;

import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import java.util.Map;
import net.caffeinemc.mods.sodium.client.render.chunk.DefaultChunkRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.ExtendedBlockEntityType;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSection;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildBuffers;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildContext;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildOutput;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.estimation.MeshTaskSizeEstimator;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderCache;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.data.BuiltSectionInfo;
import net.caffeinemc.mods.sodium.client.render.chunk.data.BuiltSectionMeshParts;
import net.caffeinemc.mods.sodium.client.render.chunk.occlusion.DirectionalVisGraph;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.DefaultTerrainRenderPasses;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.material.DefaultMaterials;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.SortBehavior;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.SortType;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.TranslucentGeometryCollector;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.data.DynamicData;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.data.DynamicSorter;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.data.PresentTranslucentData;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.data.Sorter;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.data.TranslucentData;
import net.caffeinemc.mods.sodium.client.services.PlatformLevelRenderHooks;
import net.caffeinemc.mods.sodium.client.util.task.CancellationToken;
import net.caffeinemc.mods.sodium.client.world.LevelSlice;
import net.caffeinemc.mods.sodium.client.world.cloned.ChunkRenderContext;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.joml.Vector3dc;

public class ChunkBuilderMeshingTask extends ChunkBuilderTask<ChunkBuildOutput> {
   private final ChunkRenderContext renderContext;
   private final SortBehavior sortBehavior;
   private final boolean forceSort;
   private final boolean blockingTask;

   public ChunkBuilderMeshingTask(
      RenderSection render,
      int buildTime,
      Vector3dc absoluteCameraPos,
      ChunkRenderContext renderContext,
      SortBehavior sortBehavior,
      boolean forceSort,
      boolean blockingTask
   ) {
      super(render, buildTime, absoluteCameraPos);
      this.renderContext = renderContext;
      this.sortBehavior = sortBehavior;
      this.forceSort = forceSort;
      this.blockingTask = blockingTask;
   }

   public ChunkBuildOutput execute(ChunkBuildContext buildContext, CancellationToken cancellationToken) {
      ProfilerFiller profiler = Profiler.get();
      BuiltSectionInfo.Builder renderData = new BuiltSectionInfo.Builder();
      DirectionalVisGraph occluder = new DirectionalVisGraph();
      ChunkBuildBuffers buffers = buildContext.buffers;
      buffers.init(renderData, this.section.getSectionIndex());
      BlockRenderCache cache = buildContext.cache;
      cache.init(this.renderContext);
      LevelSlice slice = cache.getWorldSlice();
      int minX = this.section.getOriginX();
      int minY = this.section.getOriginY();
      int minZ = this.section.getOriginZ();
      int maxX = minX + 16;
      int maxY = minY + 16;
      int maxZ = minZ + 16;
      MutableBlockPos blockPos = new MutableBlockPos(minX, minY, minZ);
      MutableBlockPos modelOffset = new MutableBlockPos();
      boolean sortEnabled = this.sortBehavior != SortBehavior.OFF;
      TranslucentGeometryCollector collector;
      if (sortEnabled) {
         collector = new TranslucentGeometryCollector(this.section.getPosition(), this.sortBehavior);
      } else {
         collector = null;
      }

      BlockRenderer blockRenderer = cache.getBlockRenderer();
      blockRenderer.prepare(buffers, slice, collector);
      profiler.push("render blocks");

      try {
         for (int y = minY; y < maxY; y++) {
            if (cancellationToken.isCancelled()) {
               return null;
            }

            for (int z = minZ; z < maxZ; z++) {
               for (int x = minX; x < maxX; x++) {
                  BlockState blockState = slice.getBlockState(x, y, z);
                  if (!blockState.isAir() || blockState.hasBlockEntity()) {
                     blockPos.set(x, y, z);
                     int localX = x & 15;
                     int localY = y & 15;
                     int localZ = z & 15;
                     modelOffset.set(localX, localY, localZ);
                     if (blockState.getRenderShape() == RenderShape.MODEL) {
                        BlockStateModel model = cache.getBlockModels().get(blockState);
                        blockRenderer.renderModel(model, blockState, blockPos, modelOffset);
                     }

                     FluidState fluidState = blockState.getFluidState();
                     if (!fluidState.isEmpty()) {
                        cache.getFluidRenderer().render(slice, blockState, fluidState, blockPos, modelOffset, collector, buffers);
                     }

                     if (blockState.hasBlockEntity()) {
                        BlockEntity entity = slice.getBlockEntity(blockPos);
                        if (entity != null && ExtendedBlockEntityType.shouldRender(entity.getType(), slice, blockPos, entity)) {
                           BlockEntityRenderer<BlockEntity, BlockEntityRenderState> renderer = Minecraft.getInstance()
                              .getBlockEntityRenderDispatcher()
                              .getRenderer(entity);
                           if (renderer != null) {
                              renderData.addBlockEntity(entity, !renderer.shouldRenderOffScreen());
                           }
                        }
                     }

                     if (blockState.isSolidRender()) {
                        occluder.setOpaque(localX, localY, localZ);
                     }
                  }
               }
            }
         }
      } catch (ReportedException ex) {
         throw this.fillCrashInfo(ex.getReport(), slice, blockPos);
      } catch (Exception ex) {
         throw this.fillCrashInfo(CrashReport.forThrowable(ex, "Encountered exception while building chunk meshes"), slice, blockPos);
      }

      profiler.popPush("mesh appenders");
      PlatformLevelRenderHooks.INSTANCE
         .runChunkMeshAppenders(
            this.renderContext.getRenderers(),
            type -> buffers.get(DefaultMaterials.forChunkLayer(type)).asFallbackVertexConsumer(DefaultMaterials.forChunkLayer(type), collector),
            slice,
            this.renderContext.getOrigin().origin()
         );
      blockRenderer.release();
      SortType sortType = SortType.NONE;
      if (sortEnabled) {
         sortType = collector.finishRendering();
      }

      if (cancellationToken.isCancelled()) {
         profiler.pop();
         return null;
      }

      profiler.popPush("translucency sorting");
      boolean reuseUploadedData = false;
      boolean reuseTSData = false;
      TranslucentData translucentData = null;
      DynamicSorter reusedSorter = null;
      if (sortEnabled) {
         TranslucentData oldData = this.section.getTranslucentData();
         if (oldData instanceof DynamicData dynamicData) {
            reusedSorter = dynamicData.getSorter(false);
            if (reusedSorter.getGeometryPlanes() == null) {
               reusedSorter = null;
               oldData = null;
            }
         } else if (this.forceSort) {
            oldData = null;
         }

         try {
            translucentData = collector.getTranslucentData(oldData, this);
         } catch (Exception ex) {
            throw this.fillCrashInfo(CrashReport.forThrowable(ex, "Encountered exception while preparing for translucency sorting"), slice, null);
         }

         reuseTSData = translucentData == oldData;
         reuseUploadedData = !this.forceSort && reuseTSData;
      }

      profiler.popPush("meshing");
      Map<TerrainRenderPass, BuiltSectionMeshParts> meshes = new Reference2ReferenceOpenHashMap();
      int visibleSlices = DefaultChunkRenderer.getVisibleFaces(
         (int)this.absoluteCameraPos.x(),
         (int)this.absoluteCameraPos.y(),
         (int)this.absoluteCameraPos.z(),
         this.section.getChunkX(),
         this.section.getChunkY(),
         this.section.getChunkZ()
      );
      if (translucentData != null && translucentData.meshesWereModified()) {
         meshes.put(DefaultTerrainRenderPasses.TRANSLUCENT, buffers.createModifiedTranslucentMesh(translucentData.getUpdatedQuads()));
         renderData.addRenderPass(DefaultTerrainRenderPasses.TRANSLUCENT);
      }

      for (TerrainRenderPass pass : DefaultTerrainRenderPasses.ALL) {
         if (!meshes.containsKey(pass)) {
            boolean translucentBehavior = sortEnabled && pass.isTranslucent();
            boolean forceUnassigned = translucentBehavior && sortType.needsDirectionMixing;
            boolean sliceReordering = !translucentBehavior || sortType.allowSliceReordering;
            BuiltSectionMeshParts mesh = buffers.createMesh(pass, visibleSlices, forceUnassigned, sliceReordering);
            if (mesh != null) {
               meshes.put(pass, mesh);
               renderData.addRenderPass(pass);
            }
         }
      }

      renderData.setOcclusionData(occluder.resolve());
      ChunkBuildOutput output = new ChunkBuildOutput(this.section, this.submitTime, translucentData, renderData.build(), meshes, this.blockingTask);
      if (sortEnabled) {
         if (reuseTSData) {
            output.setSorter(reusedSorter);
         }

         if (reuseUploadedData) {
            output.setContainsNewIndexData(false);
         } else if (translucentData instanceof PresentTranslucentData present) {
            try {
               Sorter sorter = present.getSorter(true);
               sorter.writeIndexBuffer(this);
               output.setSorter(sorter);
               output.setContainsNewIndexData(true);
            } catch (Exception ex) {
               throw this.fillCrashInfo(CrashReport.forThrowable(ex, "Encountered exception while writing index buffer for translucent geometry"), slice, null);
            }
         }
      }

      profiler.pop();
      return output;
   }

   private ReportedException fillCrashInfo(CrashReport report, LevelSlice slice, BlockPos pos) {
      CrashReportCategory crashReportSection = report.addCategory("Block being rendered", 1);
      if (pos != null) {
         BlockState state = null;

         try {
            state = slice.getBlockState(pos);
         } catch (Exception var7) {
         }

         CrashReportCategory.populateBlockDetails(crashReportSection, slice, pos, state);
      }

      crashReportSection.setDetail("Chunk section", this.section);
      if (this.renderContext != null) {
         crashReportSection.setDetail("Render context volume", this.renderContext.getVolume());
      }

      return new ReportedException(report);
   }

   @Override
   public long estimateTaskSizeWith(MeshTaskSizeEstimator estimator) {
      return estimator.estimateSize(this.section);
   }
}
