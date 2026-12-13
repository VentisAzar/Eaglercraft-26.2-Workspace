package net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.data;

import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.SortType;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.TranslucentGeometryCollector;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.quad.TQuad;
import net.minecraft.core.SectionPos;

public class AnyOrderData extends PresentTranslucentData {
   private Sorter sorterOnce;

   AnyOrderData(SectionPos sectionPos, int inputQuadCount) {
      super(sectionPos, inputQuadCount);
   }

   @Override
   public SortType getSortType() {
      return SortType.NONE;
   }

   @Override
   public Sorter getSorter(boolean initial) {
      Sorter sorter = this.sorterOnce;
      if (sorter == null) {
         throw new IllegalStateException("Sorter already used!");
      }

      this.sorterOnce = null;
      return sorter;
   }

   @Override
   public boolean oldDataMatches(TranslucentGeometryCollector collector, SortType sortType, TQuad[] quads) {
      return sortType == SortType.NONE && this.getInputQuadCount() == quads.length;
   }

   public static AnyOrderData fromMesh(TQuad[] quads, SectionPos sectionPos) {
      AnyOrderData anyOrderData = new AnyOrderData(sectionPos, quads.length);
      anyOrderData.sorterOnce = new SharedIndexSorter(quads.length);
      return anyOrderData;
   }
}
