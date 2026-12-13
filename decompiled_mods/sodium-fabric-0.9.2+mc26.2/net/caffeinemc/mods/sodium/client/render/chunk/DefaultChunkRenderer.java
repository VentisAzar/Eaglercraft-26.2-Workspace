package net.caffeinemc.mods.sodium.client.render.chunk;

import com.mojang.blaze3d.IndexType;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import java.util.Iterator;
import java.util.Optional;
import java.util.OptionalDouble;
import net.caffeinemc.mods.sodium.client.SodiumClientMod;
import net.caffeinemc.mods.sodium.client.gpu.device.batch.MultiDrawBatch;
import net.caffeinemc.mods.sodium.client.gpu.device.context.DrawContext;
import net.caffeinemc.mods.sodium.client.model.quad.properties.ModelQuadFacing;
import net.caffeinemc.mods.sodium.client.render.chunk.data.SectionRenderDataStorage;
import net.caffeinemc.mods.sodium.client.render.chunk.data.SectionRenderDataUnsafe;
import net.caffeinemc.mods.sodium.client.render.chunk.lists.ChunkRenderList;
import net.caffeinemc.mods.sodium.client.render.chunk.lists.ChunkRenderListIterable;
import net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegion;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass;
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.ChunkVertexType;
import net.caffeinemc.mods.sodium.client.render.viewport.CameraTransform;
import net.caffeinemc.mods.sodium.client.util.BitwiseMath;
import net.caffeinemc.mods.sodium.client.util.FogParameters;
import net.caffeinemc.mods.sodium.client.util.UInt32;
import net.caffeinemc.mods.sodium.client.util.iterator.ByteIterator;
import net.minecraft.client.Minecraft;

public class DefaultChunkRenderer extends ShaderChunkRenderer {
   private final SharedQuadIndexBuffer sharedIndexBuffer;
   private final DrawContext drawContext = DrawContext.create();
   private static final int MODEL_UNASSIGNED = ModelQuadFacing.UNASSIGNED.ordinal();
   private static final int MODEL_POS_X = ModelQuadFacing.POS_X.ordinal();
   private static final int MODEL_POS_Y = ModelQuadFacing.POS_Y.ordinal();
   private static final int MODEL_POS_Z = ModelQuadFacing.POS_Z.ordinal();
   private static final int MODEL_NEG_X = ModelQuadFacing.NEG_X.ordinal();
   private static final int MODEL_NEG_Y = ModelQuadFacing.NEG_Y.ordinal();
   private static final int MODEL_NEG_Z = ModelQuadFacing.NEG_Z.ordinal();

   public DefaultChunkRenderer(ChunkVertexType vertexType) {
      super(vertexType);
      this.sharedIndexBuffer = new SharedQuadIndexBuffer(SharedQuadIndexBuffer.IndexFormat.INTEGER);
   }

   @Override
   public void render(
      ChunkRenderMatrices matrices,
      ChunkRenderListIterable renderLists,
      TerrainRenderPass renderPass,
      CameraTransform camera,
      FogParameters parameters,
      boolean indexedRenderingEnabled,
      GpuSampler terrainSampler,
      GpuBufferSlice uniformData,
      GpuBuffer sectionTimeInfo
   ) {
      super.begin(renderPass, parameters, terrainSampler);
      boolean useBlockFaceCulling = SodiumClientMod.options().performance.useBlockFaceCulling;
      boolean useIndexedTessellation = renderPass.isTranslucent() && indexedRenderingEnabled;
      Iterator<ChunkRenderList> iterator = renderLists.iterator(renderPass.isTranslucent());
      boolean hasDrawBatches = false;

      while (iterator.hasNext()) {
         ChunkRenderList renderList = iterator.next();
         RenderRegion region = renderList.getRegion();
         SectionRenderDataStorage storage = region.getStorage(renderPass);
         if (storage != null) {
            RenderRegion.DeviceResources resources = region.getResources();
            if (resources == null) {
               region.clearCachedBatchFor(renderPass);
            } else {
               MultiDrawBatch batch = region.getCachedBatch(renderPass);
               if (!batch.isFilled) {
                  fillCommandBuffer(batch, region, storage, renderList, camera, renderPass, useBlockFaceCulling, useIndexedTessellation);
               }

               if (!batch.isEmpty()) {
                  hasDrawBatches = true;
                  if (!useIndexedTessellation) {
                     this.sharedIndexBuffer.ensureCapacity(batch.getMaxElementCount());
                  }
               }
            }
         }
      }

      if (!hasDrawBatches) {
         super.end(renderPass);
      } else {
         iterator = renderLists.iterator(renderPass.isTranslucent());
         CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
         RenderPass pass = encoder.createRenderPass(
            () -> "Terrain",
            renderPass.getTarget().getColorTextureView(),
            Optional.empty(),
            renderPass.getTarget().getDepthTextureView(),
            OptionalDouble.empty()
         );

         try {
            pass.setPipeline(this.activeProgram);
            this.drawContext.setContext(pass, this.activeProgram);
            if (!useIndexedTessellation && this.sharedIndexBuffer.getBufferObject() != null) {
               pass.setIndexBuffer(this.sharedIndexBuffer.getBufferObject(), IndexType.INT);
            }

            pass.setUniform("u_Globals", uniformData);
            pass.setUniform("u_SectionTimeInfo", sectionTimeInfo);
            pass.bindTexture("u_LightTex", Minecraft.getInstance().gameRenderer.lightmap(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
            pass.bindTexture("u_BlockTex", renderPass.getAtlas(), terrainSampler);

            while (iterator.hasNext()) {
               ChunkRenderList renderList = iterator.next();
               RenderRegion region = renderList.getRegion();
               SectionRenderDataStorage storage = region.getStorage(renderPass);
               if (storage != null) {
                  RenderRegion.DeviceResources resources = region.getResources();
                  if (resources != null) {
                     MultiDrawBatch batch = region.getCachedBatch(renderPass);
                     if (!batch.isEmpty()) {
                        if (useIndexedTessellation) {
                           pass.setIndexBuffer(resources.getIndexBuffer(), IndexType.INT);
                        }

                        pass.setVertexBuffer(0, resources.getGeometryBuffer().slice());
                        this.drawContext.updateData(region, camera);
                        batch.draw(this.drawContext);
                     }
                  }
               }
            }
         } catch (Throwable var22) {
            if (pass != null) {
               try {
                  pass.close();
               } catch (Throwable var21) {
                  var22.addSuppressed(var21);
               }
            }

            throw var22;
         }

         if (pass != null) {
            pass.close();
         }

         this.drawContext.endDraw();
         super.end(renderPass);
      }
   }

   @Override
   public void rotate() {
      this.drawContext.rotate();
   }

   private static void fillCommandBuffer(
      MultiDrawBatch batch,
      RenderRegion renderRegion,
      SectionRenderDataStorage renderDataStorage,
      ChunkRenderList renderList,
      CameraTransform camera,
      TerrainRenderPass pass,
      boolean useBlockFaceCulling,
      boolean useIndexedTessellation
   ) {
      batch.isFilled = true;
      ByteIterator iterator = renderList.sectionsWithGeometryIterator(pass.isTranslucent());
      if (iterator != null) {
         int originX = renderRegion.getChunkX();
         int originY = renderRegion.getChunkY();
         int originZ = renderRegion.getChunkZ();

         while (iterator.hasNext()) {
            int sectionIndex = iterator.nextByteAsInt();
            long pMeshData = renderDataStorage.getDataPointer(sectionIndex);
            int chunkX = originX + LocalSectionIndex.unpackX(sectionIndex);
            int chunkY = originY + LocalSectionIndex.unpackY(sectionIndex);
            int chunkZ = originZ + LocalSectionIndex.unpackZ(sectionIndex);
            int slices;
            if (useBlockFaceCulling) {
               slices = getVisibleFaces(camera.intX, camera.intY, camera.intZ, chunkX, chunkY, chunkZ);
            } else {
               slices = ModelQuadFacing.ALL;
            }

            slices &= SectionRenderDataUnsafe.getSliceMask(pMeshData);
            if (slices != 0) {
               if (useIndexedTessellation && SectionRenderDataUnsafe.isLocalIndex(pMeshData)) {
                  addLocalIndexedDrawCommands(batch, pMeshData, slices);
               } else {
                  addSharedIndexedDrawCommands(batch, pMeshData, slices);
               }
            }
         }
      }
   }

   private static void addLocalIndexedDrawCommands(MultiDrawBatch batch, long pMeshData, int mask) {
      int size = batch.size;
      long elementOffset = SectionRenderDataUnsafe.getBaseElement(pMeshData);
      long baseVertex = SectionRenderDataUnsafe.getBaseVertex(pMeshData);

      for (int facing = 0; facing < ModelQuadFacing.COUNT; facing++) {
         long vertexCount = SectionRenderDataUnsafe.getVertexCount(pMeshData, facing);
         long elementCount = (vertexCount >> 2) * 6L;
         batch.put(size, UInt32.uncheckedDowncast(elementCount), UInt32.uncheckedDowncast(baseVertex), elementOffset);
         baseVertex += vertexCount;
         elementOffset += elementCount;
         size += mask >> facing & 1;
      }

      batch.size = size;
   }

   private static void addSharedIndexedDrawCommands(MultiDrawBatch batch, long pMeshData, int mask) {
      long elementOffsetBytes = SectionRenderDataUnsafe.getBaseElement(pMeshData);
      long facingList = SectionRenderDataUnsafe.getFacingList(pMeshData);
      int size = batch.size;
      long groupVertexCount = 0L;
      long baseVertex = SectionRenderDataUnsafe.getBaseVertex(pMeshData);
      int lastMaskBit = 0;

      for (int i = 0; i <= ModelQuadFacing.COUNT; i++) {
         int maskBit = 0;
         long vertexCount = 0L;
         if (i < ModelQuadFacing.COUNT) {
            vertexCount = SectionRenderDataUnsafe.getVertexCount(pMeshData, i);
            if (vertexCount != 0L) {
               long facing = facingList >>> i * 8 & 255L;
               maskBit = mask >>> (int)facing & 1;
            }
         }

         if (maskBit == 0) {
            if (lastMaskBit == 1) {
               if (i < ModelQuadFacing.COUNT && vertexCount == 0L) {
                  continue;
               }

               batch.put(size, UInt32.uncheckedDowncast((groupVertexCount >> 2) * 6L), UInt32.uncheckedDowncast(baseVertex), elementOffsetBytes);
               size++;
               baseVertex += groupVertexCount;
               groupVertexCount = 0L;
            }

            baseVertex += vertexCount;
         } else {
            groupVertexCount += vertexCount;
         }

         lastMaskBit = maskBit;
      }

      batch.size = size;
   }

   public static int getVisibleFaces(int originX, int originY, int originZ, int chunkX, int chunkY, int chunkZ) {
      int boundsMinX = chunkX << 4;
      int boundsMaxX = boundsMinX + 16;
      int boundsMinY = chunkY << 4;
      int boundsMaxY = boundsMinY + 16;
      int boundsMinZ = chunkZ << 4;
      int boundsMaxZ = boundsMinZ + 16;
      int planes = 1 << MODEL_UNASSIGNED;
      planes |= BitwiseMath.greaterThan(originX, boundsMinX - 3) << MODEL_POS_X;
      planes |= BitwiseMath.greaterThan(originY, boundsMinY - 3) << MODEL_POS_Y;
      planes |= BitwiseMath.greaterThan(originZ, boundsMinZ - 3) << MODEL_POS_Z;
      planes |= BitwiseMath.lessThan(originX, boundsMaxX + 3) << MODEL_NEG_X;
      planes |= BitwiseMath.lessThan(originY, boundsMaxY + 3) << MODEL_NEG_Y;
      return planes | BitwiseMath.lessThan(originZ, boundsMaxZ + 3) << MODEL_NEG_Z;
   }

   @Override
   public void delete() {
      super.delete();
      this.sharedIndexBuffer.delete();
      this.drawContext.delete();
   }
}
