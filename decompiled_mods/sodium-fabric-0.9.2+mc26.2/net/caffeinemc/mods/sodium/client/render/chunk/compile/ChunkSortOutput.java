package net.caffeinemc.mods.sodium.client.render.chunk.compile;

import net.caffeinemc.mods.sodium.client.render.chunk.RenderSection;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.data.Sorter;
import net.caffeinemc.mods.sodium.client.util.NativeBuffer;

public class ChunkSortOutput extends BuilderTaskOutput {
   private Sorter sorter;
   private boolean containsNewIndexData;

   public ChunkSortOutput(RenderSection render, int buildTime) {
      super(render, buildTime);
   }

   public ChunkSortOutput(RenderSection render, int buildTime, Sorter data) {
      this(render, buildTime);
      this.setSorter(data);
      this.setContainsNewIndexData(true);
   }

   public void setSorter(Sorter sorter) {
      this.sorter = sorter;
   }

   public void setContainsNewIndexData(boolean containsNewIndexData) {
      this.containsNewIndexData = containsNewIndexData;
   }

   public Sorter getSorter() {
      return this.sorter;
   }

   public boolean containsNewIndexData() {
      return this.containsNewIndexData;
   }

   @Override
   public void destroy() {
      super.destroy();
      if (this.sorter != null) {
         this.sorter.destroy();
      }
   }

   @Override
   protected long calculateResultSize() {
      if (this.sorter == null) {
         return 0L;
      }

      NativeBuffer indexBuffer = this.sorter.getIndexBuffer();
      return indexBuffer == null ? 0L : indexBuffer.getLength();
   }
}
