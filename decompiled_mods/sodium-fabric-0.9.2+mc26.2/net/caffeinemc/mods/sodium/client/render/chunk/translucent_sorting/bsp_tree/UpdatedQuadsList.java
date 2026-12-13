package net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.bsp_tree;

import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import java.nio.ByteBuffer;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.quad.FullTQuad;
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.builder.ChunkMeshBufferBuilder;

public class UpdatedQuadsList extends ReferenceArrayList<FullTQuad> {
   private int meshQuadCount;
   private int indexQuadCount;

   public int getMeshQuadCount() {
      return this.meshQuadCount;
   }

   public int getIndexQuadCount() {
      return this.indexQuadCount;
   }

   public void setQuadCounts(int meshQuadCount, int indexQuadCount) {
      this.meshQuadCount = meshQuadCount;
      this.indexQuadCount = indexQuadCount;
   }

   public void applyBufferUpdates(ChunkMeshBufferBuilder builder, ByteBuffer buffer) {
      ObjectListIterator var3 = this.iterator();

      while (var3.hasNext()) {
         FullTQuad quad = (FullTQuad)var3.next();
         quad.writeToBuffer(builder, buffer);
      }
   }
}
