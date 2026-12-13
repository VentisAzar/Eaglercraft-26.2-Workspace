package net.caffeinemc.mods.sodium.client.render.chunk.region;

import it.unimi.dsi.fastutil.longs.Long2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceMap.Entry;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceMap.FastEntrySet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import net.caffeinemc.mods.sodium.client.gpu.arena.ArenaAggregator;
import net.caffeinemc.mods.sodium.client.gpu.arena.PendingUpload;
import net.caffeinemc.mods.sodium.client.gpu.arena.RegionAllocatorHandle;
import net.caffeinemc.mods.sodium.client.gpu.arena.staging.MojangStagingBuffer;
import net.caffeinemc.mods.sodium.client.gpu.arena.staging.StagingBuffer;
import net.caffeinemc.mods.sodium.client.render.chunk.IntPool;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSection;
import net.caffeinemc.mods.sodium.client.render.chunk.UniformBufferManager;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.BuilderTaskOutput;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildOutput;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkSortOutput;
import net.caffeinemc.mods.sodium.client.render.chunk.data.BuiltSectionMeshParts;
import net.caffeinemc.mods.sodium.client.render.chunk.data.SectionRenderDataStorage;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.DefaultTerrainRenderPasses;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.data.SharedIndexSorter;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.data.Sorter;
import net.caffeinemc.mods.sodium.client.util.NativeBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;

public class RenderRegionManager {
   private final Long2ReferenceOpenHashMap<RenderRegion> regions = new Long2ReferenceOpenHashMap();
   private final StagingBuffer stagingBuffer;
   private final IntPool freeIds = new IntPool();
   private final ArenaAggregator arenaAggregator;

   public RenderRegionManager() {
      this.stagingBuffer = createStagingBuffer();
      this.arenaAggregator = new ArenaAggregator(this.stagingBuffer);
   }

   public void update(UniformBufferManager ubm) {
      this.stagingBuffer.flip();
      this.arenaAggregator.update();
      Iterator<RenderRegion> it = this.regions.values().iterator();

      while (it.hasNext()) {
         RenderRegion region = it.next();
         region.update();
         if (region.isEmpty()) {
            region.delete();
            if (region.getId() != -1) {
               this.freeIds.release(region.getId());
               ubm.clearRegionTimes(region.getId());
            }

            it.remove();
         }
      }
   }

   public void uploadResults(Collection<BuilderTaskOutput> results, UniformBufferManager uniforms) {
      ObjectIterator var3 = this.createMeshUploadQueues(results).iterator();

      while (var3.hasNext()) {
         Entry<RenderRegion, List<BuilderTaskOutput>> entry = (Entry<RenderRegion, List<BuilderTaskOutput>>)var3.next();
         this.uploadResults((RenderRegion)entry.getKey(), (Collection<BuilderTaskOutput>)entry.getValue(), uniforms);
      }
   }

   private void uploadResults(RenderRegion region, Collection<BuilderTaskOutput> results, UniformBufferManager uniforms) {
      ArrayList<RenderRegionManager.PendingSectionMeshUpload> uploads = new ArrayList<>();
      ArrayList<RenderRegionManager.PendingSectionIndexBufferUpload> indexUploads = new ArrayList<>();
      int translucentPassIndex = DefaultTerrainRenderPasses.getPassIndex(DefaultTerrainRenderPasses.TRANSLUCENT);

      for (BuilderTaskOutput result : results) {
         int renderSectionIndex = result.section.getSectionIndex();
         if (result.section.isDisposed()) {
            throw new IllegalStateException("Render section is disposed");
         }

         if (result instanceof ChunkBuildOutput chunkBuildOutput) {
            int meshTime = -1;
            if (result.section.consumeFade()) {
               meshTime = Math.toIntExact(System.currentTimeMillis() - region.getCreationTime());
            }

            for (int passIndex = 0; passIndex < DefaultTerrainRenderPasses.ALL.length; passIndex++) {
               TerrainRenderPass pass = DefaultTerrainRenderPasses.ALL[passIndex];
               SectionRenderDataStorage storage = region.getStorage(pass);
               if (storage != null) {
                  storage.removeVertexData(renderSectionIndex);
                  region.clearCachedBatchFor(pass);
               }

               BuiltSectionMeshParts mesh = chunkBuildOutput.getMesh(pass);
               if (mesh != null) {
                  uploads.add(
                     new RenderRegionManager.PendingSectionMeshUpload(
                        result.section,
                        meshTime,
                        mesh,
                        pass,
                        new PendingUpload(mesh.getVertexData(), RenderRegion.packOwnerIndex(renderSectionIndex, passIndex))
                     )
                  );
               }
            }
         }

         if (result instanceof ChunkSortOutput indexDataOutput && indexDataOutput.containsNewIndexData()) {
            Sorter sorter = indexDataOutput.getSorter();
            if (sorter instanceof SharedIndexSorter sharedIndexSorter) {
               SectionRenderDataStorage storage = region.createStorage(DefaultTerrainRenderPasses.TRANSLUCENT);
               storage.removeIndexData(renderSectionIndex);
               if (storage.setSharedIndexUsage(renderSectionIndex, sharedIndexSorter.quadCount())) {
                  region.clearCachedBatchFor(DefaultTerrainRenderPasses.TRANSLUCENT);
               }
            } else {
               SectionRenderDataStorage storage = region.getStorage(DefaultTerrainRenderPasses.TRANSLUCENT);
               if (storage != null) {
                  storage.removeIndexData(renderSectionIndex);
                  storage.setSharedIndexUsage(renderSectionIndex, 0);
                  region.clearCachedBatchFor(DefaultTerrainRenderPasses.TRANSLUCENT);
               }

               if (sorter != null) {
                  NativeBuffer buffer = sorter.getIndexBuffer();
                  if (buffer != null) {
                     indexUploads.add(
                        new RenderRegionManager.PendingSectionIndexBufferUpload(
                           result.section, new PendingUpload(buffer, RenderRegion.packOwnerIndex(renderSectionIndex, translucentPassIndex))
                        )
                     );
                  }
               }
            }
         }
      }

      ProfilerFiller profiler = Profiler.get();
      SectionRenderDataStorage translucentStorage = region.getStorage(DefaultTerrainRenderPasses.TRANSLUCENT);
      boolean needsSharedIndexUpdate = translucentStorage != null && translucentStorage.needsSharedIndexUpdate();
      if (!uploads.isEmpty() || !indexUploads.isEmpty() || needsSharedIndexUpdate) {
         Vec3 cameraPosition = Minecraft.getInstance().gameRenderer.mainCamera().position();
         RenderRegion.DeviceResources resources = region.createResources();
         profiler.push("upload_vertices");
         if (!uploads.isEmpty()) {
            RegionAllocatorHandle allocator = resources.getGeometryAllocator();
            boolean bufferChanged = allocator.upload(uploads.stream().map(uploadx -> uploadx.vertexUpload));
            if (bufferChanged) {
               region.onGeometryBufferChange();
            }

            for (RenderRegionManager.PendingSectionMeshUpload upload : uploads) {
               SectionRenderDataStorage storage = region.createStorage(upload.pass);
               if (upload.relativeBuiltTime != -1) {
                  double dx = upload.section.getCenterX() - cameraPosition.x;
                  double dy = upload.section.getCenterY() - cameraPosition.y;
                  double dz = upload.section.getCenterZ() - cameraPosition.z;
                  double distanceToPlayer = dx * dx + dy * dy + dz * dz;
                  int relativeBuiltTime = distanceToPlayer < 768.0 ? -1 : upload.relativeBuiltTime;
                  uniforms.writeMeshTimes(region.getOrAcquireId(this.freeIds), upload.section.getSectionIndex(), relativeBuiltTime);
               }

               storage.setVertexData(upload.section.getSectionIndex(), upload.vertexUpload.getResult(), upload.meshData.getVertexSegments());
            }
         }

         profiler.popPush("upload_indices");
         boolean indexBufferChanged = false;
         if (!indexUploads.isEmpty()) {
            RegionAllocatorHandle allocator = resources.getIndexAllocator();
            indexBufferChanged = allocator.upload(indexUploads.stream().map(uploadx -> uploadx.indexBufferUpload));

            for (RenderRegionManager.PendingSectionIndexBufferUpload upload : indexUploads) {
               SectionRenderDataStorage storage = region.createStorage(DefaultTerrainRenderPasses.TRANSLUCENT);
               storage.setIndexData(upload.section.getSectionIndex(), upload.indexBufferUpload.getResult());
            }
         }

         if (needsSharedIndexUpdate) {
            indexBufferChanged |= translucentStorage.updateSharedIndexData(resources.getIndexAllocator());
         }

         if (indexBufferChanged) {
            region.onIndexBufferChange();
         }

         profiler.pop();
      }
   }

   private FastEntrySet<RenderRegion, List<BuilderTaskOutput>> createMeshUploadQueues(Collection<BuilderTaskOutput> results) {
      Reference2ReferenceOpenHashMap<RenderRegion, List<BuilderTaskOutput>> map = new Reference2ReferenceOpenHashMap();

      for (BuilderTaskOutput result : results) {
         List<BuilderTaskOutput> queue = (List<BuilderTaskOutput>)map.computeIfAbsent(result.section.getRegion(), k -> new ArrayList());
         queue.add(result);
      }

      return map.reference2ReferenceEntrySet();
   }

   public void delete() {
      ObjectIterator var1 = this.regions.values().iterator();

      while (var1.hasNext()) {
         RenderRegion region = (RenderRegion)var1.next();
         region.delete();
         if (region.getId() != -1) {
            this.freeIds.release(region.getId());
         }
      }

      this.regions.clear();
      this.stagingBuffer.delete();
      this.arenaAggregator.delete();
   }

   public Collection<RenderRegion> getLoadedRegions() {
      return this.regions.values();
   }

   public StagingBuffer getStagingBuffer() {
      return this.stagingBuffer;
   }

   public ArenaAggregator getArenaAggregator() {
      return this.arenaAggregator;
   }

   public RenderRegion createForChunk(int chunkX, int chunkY, int chunkZ) {
      return this.create(chunkX >> RenderRegion.REGION_WIDTH_SH, chunkY >> RenderRegion.REGION_HEIGHT_SH, chunkZ >> RenderRegion.REGION_LENGTH_SH);
   }

   public RenderRegion getForChunk(int chunkX, int chunkY, int chunkZ) {
      return (RenderRegion)this.regions
         .get(RenderRegion.key(chunkX >> RenderRegion.REGION_WIDTH_SH, chunkY >> RenderRegion.REGION_HEIGHT_SH, chunkZ >> RenderRegion.REGION_LENGTH_SH));
   }

   private @NonNull RenderRegion create(int x, int y, int z) {
      long key = RenderRegion.key(x, y, z);
      RenderRegion instance = (RenderRegion)this.regions.get(key);
      if (instance == null) {
         this.regions.put(key, instance = new RenderRegion(x, y, z, this.arenaAggregator));
      }

      return instance;
   }

   private static StagingBuffer createStagingBuffer() {
      return new MojangStagingBuffer(32000000);
   }

   private record PendingSectionIndexBufferUpload(RenderSection section, PendingUpload indexBufferUpload) {
   }

   private record PendingSectionMeshUpload(
      RenderSection section, int relativeBuiltTime, BuiltSectionMeshParts meshData, TerrainRenderPass pass, PendingUpload vertexUpload
   ) {
   }
}
