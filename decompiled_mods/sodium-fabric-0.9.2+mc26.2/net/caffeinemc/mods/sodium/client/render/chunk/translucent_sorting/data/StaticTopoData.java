package net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.data;

import java.nio.IntBuffer;
import java.util.function.IntConsumer;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.SortType;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.quad.TQuad;
import net.minecraft.core.SectionPos;

public class StaticTopoData extends PresentTranslucentData {
   private Sorter sorterOnce;

   StaticTopoData(SectionPos sectionPos, int inputQuadCount) {
      super(sectionPos, inputQuadCount);
   }

   @Override
   public SortType getSortType() {
      return SortType.STATIC_TOPO;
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

   public static StaticTopoData fromMesh(TQuad[] quads, SectionPos sectionPos, boolean failOnIntersection) {
      StaticSorter sorter = new StaticSorter(quads.length);
      StaticTopoData.QuadIndexConsumerIntoBuffer indexWriter = new StaticTopoData.QuadIndexConsumerIntoBuffer(sorter.getIntBuffer());
      if (!TopoGraphSorting.topoGraphSort(indexWriter, quads, null, null, failOnIntersection)) {
         sorter.getIndexBuffer().free();
         return null;
      } else {
         StaticTopoData staticTopoData = new StaticTopoData(sectionPos, quads.length);
         staticTopoData.sorterOnce = sorter;
         return staticTopoData;
      }
   }

   private record QuadIndexConsumerIntoBuffer(IntBuffer buffer) implements IntConsumer {
      @Override
      public void accept(int value) {
         TranslucentData.writeQuadVertexIndexes(this.buffer, value);
      }
   }
}
