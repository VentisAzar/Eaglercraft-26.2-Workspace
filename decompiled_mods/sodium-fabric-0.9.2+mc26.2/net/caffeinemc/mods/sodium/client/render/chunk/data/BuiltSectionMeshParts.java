package net.caffeinemc.mods.sodium.client.render.chunk.data;

import net.caffeinemc.mods.sodium.client.model.quad.properties.ModelQuadFacing;
import net.caffeinemc.mods.sodium.client.util.NativeBuffer;

public class BuiltSectionMeshParts {
   private final int[] vertexSegments;
   private final NativeBuffer buffer;

   public BuiltSectionMeshParts(NativeBuffer buffer, int[] vertexSegments) {
      this.vertexSegments = vertexSegments;
      this.buffer = buffer;
   }

   public NativeBuffer getVertexData() {
      return this.buffer;
   }

   public int[] getVertexSegments() {
      return this.vertexSegments;
   }

   public int[] computeVertexCounts() {
      int[] vertexCounts = new int[ModelQuadFacing.COUNT];

      for (int i = 0; i < this.vertexSegments.length; i += 2) {
         int vertexCount = this.vertexSegments[i];
         if (vertexCount != 0) {
            vertexCounts[this.vertexSegments[i + 1]] = vertexCount;
         }
      }

      return vertexCounts;
   }
}
