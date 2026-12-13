package net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.data;

import java.nio.IntBuffer;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.SortType;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.TranslucentGeometryCollector;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.bsp_tree.UpdatedQuadsList;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.quad.TQuad;
import net.minecraft.core.SectionPos;

public abstract class TranslucentData {
   public static final int INDICES_PER_QUAD = 6;
   public static final int VERTICES_PER_QUAD = 4;
   public static final int BYTES_PER_INDEX = 4;
   public static final int BYTES_PER_QUAD = 24;
   public final SectionPos sectionPos;

   TranslucentData(SectionPos sectionPos) {
      this.sectionPos = sectionPos;
   }

   public abstract SortType getSortType();

   public abstract boolean oldDataMatches(TranslucentGeometryCollector var1, SortType var2, TQuad[] var3);

   public UpdatedQuadsList getUpdatedQuads() {
      return null;
   }

   public boolean meshesWereModified() {
      return false;
   }

   public void prepareTrigger(boolean isAngleTrigger) {
   }

   public static int quadCountToIndexBytes(int quadCount) {
      return quadCount * 24;
   }

   public static int quadCountToVertexCount(int quadCount) {
      return quadCount * 4;
   }

   public static void writeQuadVertexIndexes(IntBuffer intBuffer, int quadIndex) {
      int vertexOffset = quadIndex * 4;
      intBuffer.put(vertexOffset + 0);
      intBuffer.put(vertexOffset + 1);
      intBuffer.put(vertexOffset + 2);
      intBuffer.put(vertexOffset + 2);
      intBuffer.put(vertexOffset + 3);
      intBuffer.put(vertexOffset + 0);
   }

   public static void writeQuadVertexIndexes(IntBuffer intBuffer, int[] quadIndexes) {
      for (int quadIndexPos = 0; quadIndexPos < quadIndexes.length; quadIndexPos++) {
         writeQuadVertexIndexes(intBuffer, quadIndexes[quadIndexPos]);
      }
   }
}
