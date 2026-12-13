package net.caffeinemc.mods.sodium.client.render.chunk.lists;

import it.unimi.dsi.fastutil.ints.IntArrays;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegion;
import net.caffeinemc.mods.sodium.client.render.viewport.Viewport;
import net.minecraft.core.SectionPos;

public interface RenderListProvider extends SortItemsProvider {
   ObjectArrayList<ChunkRenderList> getUnsortedRenderLists();

   default SortedRenderLists createRenderLists(Viewport viewport) {
      SectionPos sectionPos = viewport.getChunkCoord();
      ObjectArrayList<ChunkRenderList> unsorted = this.getUnsortedRenderLists();
      int cameraX = sectionPos.getX() >> RenderRegion.REGION_WIDTH_SH;
      int cameraY = sectionPos.getY() >> RenderRegion.REGION_HEIGHT_SH;
      int cameraZ = sectionPos.getZ() >> RenderRegion.REGION_LENGTH_SH;
      int size = unsorted.size();
      int[] sortItems = this.ensureSortItemsOfLength(size);

      for (int i = 0; i < size; i++) {
         RenderRegion region = ((ChunkRenderList)unsorted.get(i)).getRegion();
         int x = Math.abs(region.getX() - cameraX);
         int y = Math.abs(region.getY() - cameraY);
         int z = Math.abs(region.getZ() - cameraZ);
         sortItems[i] = x + y + z << 16 | i;
      }

      IntArrays.unstableSort(sortItems, 0, size);
      ObjectArrayList<ChunkRenderList> sorted = new ObjectArrayList(size);

      for (int i = 0; i < size; i++) {
         int key = sortItems[i];
         ChunkRenderList renderList = (ChunkRenderList)unsorted.get(key & 65535);
         sorted.add(renderList);
      }

      ObjectListIterator var16 = sorted.iterator();

      while (var16.hasNext()) {
         ChunkRenderList list = (ChunkRenderList)var16.next();
         list.prepareForRender(sectionPos, this);
      }

      return new SortedRenderLists(sorted);
   }
}
