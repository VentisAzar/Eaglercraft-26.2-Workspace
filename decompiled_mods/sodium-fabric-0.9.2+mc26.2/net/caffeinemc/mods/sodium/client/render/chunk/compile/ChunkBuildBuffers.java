package net.caffeinemc.mods.sodium.client.render.chunk.compile;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import java.nio.ByteBuffer;
import net.caffeinemc.mods.sodium.client.model.quad.properties.ModelQuadFacing;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.buffers.BakedChunkModelBuilder;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.buffers.ChunkModelBuilder;
import net.caffeinemc.mods.sodium.client.render.chunk.data.BuiltSectionInfo;
import net.caffeinemc.mods.sodium.client.render.chunk.data.BuiltSectionMeshParts;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.DefaultTerrainRenderPasses;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.material.Material;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.bsp_tree.UpdatedQuadsList;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.data.TranslucentData;
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.builder.ChunkMeshBufferBuilder;
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.ChunkVertexType;
import net.caffeinemc.mods.sodium.client.util.NativeBuffer;

public class ChunkBuildBuffers {
   private static final int UNASSIGNED_SEGMENT_INDEX = ModelQuadFacing.UNASSIGNED.ordinal() << 1;
   private final Reference2ReferenceOpenHashMap<TerrainRenderPass, BakedChunkModelBuilder> builders = new Reference2ReferenceOpenHashMap();
   private final ChunkVertexType vertexType;

   public ChunkBuildBuffers(ChunkVertexType vertexType) {
      this.vertexType = vertexType;

      for (TerrainRenderPass pass : DefaultTerrainRenderPasses.ALL) {
         ChunkMeshBufferBuilder[] vertexBuffers = new ChunkMeshBufferBuilder[ModelQuadFacing.COUNT];

         for (int facing = 0; facing < ModelQuadFacing.COUNT; facing++) {
            vertexBuffers[facing] = new ChunkMeshBufferBuilder(this.vertexType, 131072);
         }

         this.builders.put(pass, new BakedChunkModelBuilder(vertexBuffers));
      }
   }

   public void init(BuiltSectionInfo.Builder renderData, int sectionIndex) {
      ObjectIterator var3 = this.builders.values().iterator();

      while (var3.hasNext()) {
         BakedChunkModelBuilder builder = (BakedChunkModelBuilder)var3.next();
         builder.begin(renderData, sectionIndex);
      }
   }

   public ChunkModelBuilder get(Material material) {
      return (ChunkModelBuilder)this.builders.get(material.pass);
   }

   public ChunkModelBuilder get(TerrainRenderPass pass) {
      return (ChunkModelBuilder)this.builders.get(pass);
   }

   public static int[] makeVertexSegments() {
      return new int[ModelQuadFacing.COUNT << 1];
   }

   public BuiltSectionMeshParts createMesh(TerrainRenderPass pass, int visibleSlices, boolean forceUnassigned, boolean sliceReordering) {
      BakedChunkModelBuilder builder = (BakedChunkModelBuilder)this.builders.get(pass);
      int[] vertexSegments = makeVertexSegments();
      int vertexTotal = 0;

      for (ModelQuadFacing facing : ModelQuadFacing.VALUES) {
         vertexTotal += builder.getVertexBuffer(facing).count();
      }

      if (vertexTotal == 0) {
         return null;
      }

      NativeBuffer mergedBuffer = new NativeBuffer(vertexTotal * this.vertexType.getVertexFormat().getVertexSize());
      ByteBuffer mergedBufferBuilder = mergedBuffer.getDirectBuffer();
      if (sliceReordering) {
         ChunkMeshBufferBuilder unassignedBuffer = builder.getVertexBuffer(ModelQuadFacing.UNASSIGNED);
         int vertexSegmentCount = 0;
         vertexSegments[vertexSegmentCount++] = unassignedBuffer.count();
         vertexSegments[vertexSegmentCount++] = ModelQuadFacing.UNASSIGNED.ordinal();
         if (!unassignedBuffer.isEmpty()) {
            mergedBufferBuilder.put(unassignedBuffer.slice());
         }

         for (int step = 0; step < 2; step++) {
            for (ModelQuadFacing facing : ModelQuadFacing.VALUES) {
               int facingIndex = facing.ordinal();
               if (facing != ModelQuadFacing.UNASSIGNED && (visibleSlices >> facingIndex & 1) != step) {
                  ChunkMeshBufferBuilder buffer = builder.getVertexBuffer(facing);
                  vertexSegments[vertexSegmentCount++] = buffer.count();
                  vertexSegments[vertexSegmentCount++] = facingIndex;
                  if (!buffer.isEmpty()) {
                     mergedBufferBuilder.put(buffer.slice());
                  }
               }
            }
         }
      } else {
         if (forceUnassigned) {
            vertexSegments[UNASSIGNED_SEGMENT_INDEX] = vertexTotal;
            vertexSegments[UNASSIGNED_SEGMENT_INDEX + 1] = ModelQuadFacing.UNASSIGNED.ordinal();
         }

         for (ModelQuadFacing facing : ModelQuadFacing.VALUES) {
            ChunkMeshBufferBuilder buffer = builder.getVertexBuffer(facing);
            if (!buffer.isEmpty()) {
               if (!forceUnassigned) {
                  int facingIndex = facing.ordinal();
                  int segmentIndex = facingIndex << 1;
                  vertexSegments[segmentIndex] = buffer.count();
                  vertexSegments[segmentIndex + 1] = facingIndex;
               }

               mergedBufferBuilder.put(buffer.slice());
            }
         }
      }

      return new BuiltSectionMeshParts(mergedBuffer, vertexSegments);
   }

   public BuiltSectionMeshParts createModifiedTranslucentMesh(UpdatedQuadsList updatedQuads) {
      BakedChunkModelBuilder builder = (BakedChunkModelBuilder)this.builders.get(DefaultTerrainRenderPasses.TRANSLUCENT);
      int stride = this.vertexType.getVertexFormat().getVertexSize();
      int vertexTotal = TranslucentData.quadCountToVertexCount(updatedQuads.getMeshQuadCount());
      NativeBuffer mergedBuffer = new NativeBuffer(vertexTotal * stride);
      ByteBuffer mergedBufferBuilder = mergedBuffer.getDirectBuffer();

      for (ModelQuadFacing facing : ModelQuadFacing.VALUES) {
         ChunkMeshBufferBuilder buffer = builder.getVertexBuffer(facing);
         if (!buffer.isEmpty()) {
            mergedBufferBuilder.put(buffer.slice());
         }
      }

      updatedQuads.applyBufferUpdates(builder.getVertexBuffer(ModelQuadFacing.UNASSIGNED), mergedBufferBuilder);
      int[] vertexSegments = makeVertexSegments();
      vertexSegments[UNASSIGNED_SEGMENT_INDEX] = vertexTotal;
      vertexSegments[UNASSIGNED_SEGMENT_INDEX + 1] = ModelQuadFacing.UNASSIGNED.ordinal();
      return new BuiltSectionMeshParts(mergedBuffer, vertexSegments);
   }

   public void destroy() {
      ObjectIterator var1 = this.builders.values().iterator();

      while (var1.hasNext()) {
         BakedChunkModelBuilder builder = (BakedChunkModelBuilder)var1.next();
         builder.destroy();
      }
   }
}
