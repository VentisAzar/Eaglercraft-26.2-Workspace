package net.caffeinemc.mods.sodium.client.render.chunk.lists;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.caffeinemc.mods.sodium.client.render.chunk.LocalSectionIndex;
import net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegion;
import net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegionManager;

public class VisibleChunkCollector implements CoordinateSectionVisitor, RenderListProvider {
   private final RenderRegionManager regions;
   private final int frame;
   private final ObjectArrayList<ChunkRenderList> sortedRenderLists;
   private static int[] sortItems = new int[256];

   public VisibleChunkCollector(RenderRegionManager regions, int frame) {
      this.regions = regions;
      this.frame = frame;
      this.sortedRenderLists = new ObjectArrayList();
   }

   @Override
   public void visit(int x, int y, int z) {
      RenderRegion region = this.regions.getForChunk(x, y, z);
      if (region != null) {
         int rX = x & 7;
         int rY = y & 3;
         int rZ = z & 7;
         int sectionIndex = LocalSectionIndex.pack(rX, rY, rZ);
         ChunkRenderList renderList = region.getRenderList();
         if (renderList.getLastVisibleFrame() != this.frame) {
            renderList.reset(this.frame);
            this.sortedRenderLists.add(renderList);
         }

         renderList.add(sectionIndex);
      }
   }

   @Override
   public ObjectArrayList<ChunkRenderList> getUnsortedRenderLists() {
      return this.sortedRenderLists;
   }

   @Override
   public int[] getCachedSortItems() {
      return sortItems;
   }

   @Override
   public void setCachedSortItems(int[] sortItems) {
      VisibleChunkCollector.sortItems = sortItems;
   }
}
