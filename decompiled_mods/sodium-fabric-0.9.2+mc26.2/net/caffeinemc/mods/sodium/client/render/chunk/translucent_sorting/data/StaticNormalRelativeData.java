package net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.data;

import java.nio.IntBuffer;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.SortType;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.quad.TQuad;
import net.caffeinemc.mods.sodium.client.util.MathUtil;
import net.caffeinemc.mods.sodium.client.util.sorting.RadixSort;
import net.minecraft.core.SectionPos;

public class StaticNormalRelativeData extends PresentTranslucentData {
   private Sorter sorterOnce;

   public StaticNormalRelativeData(SectionPos sectionPos, int inputQuadCount) {
      super(sectionPos, inputQuadCount);
   }

   @Override
   public SortType getSortType() {
      return SortType.STATIC_NORMAL_RELATIVE;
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

   private static StaticNormalRelativeData fromDoubleUnaligned(TQuad[] quads, SectionPos sectionPos) {
      StaticNormalRelativeData snrData = new StaticNormalRelativeData(sectionPos, quads.length);
      StaticSorter sorter = new StaticSorter(quads.length);
      snrData.sorterOnce = sorter;
      IntBuffer indexBuffer = sorter.getIntBuffer();
      if (quads.length <= 1) {
         TranslucentData.writeQuadVertexIndexes(indexBuffer, 0);
      } else {
         int[] keys = new int[quads.length];
         int[] perm = new int[quads.length];

         for (int q = 0; q < quads.length; perm[q] = q++) {
            keys[q] = MathUtil.floatToComparableInt(quads[q].getAccurateDotProduct());
         }

         RadixSort.sortIndirect(perm, keys, false);

         for (int i = 0; i < quads.length; i++) {
            TranslucentData.writeQuadVertexIndexes(indexBuffer, perm[i]);
         }
      }

      return snrData;
   }

   private static StaticNormalRelativeData fromMixed(int[] meshFacingCounts, TQuad[] quads, SectionPos sectionPos) {
      StaticNormalRelativeData snrData = new StaticNormalRelativeData(sectionPos, quads.length);
      StaticSorter sorter = new StaticSorter(quads.length);
      snrData.sorterOnce = sorter;
      IntBuffer indexBuffer = sorter.getIntBuffer();
      int maxQuadCount = 0;

      for (int quadCount : meshFacingCounts) {
         if (quadCount != -1) {
            maxQuadCount = Math.max(maxQuadCount, quadCount);
         }
      }

      int quadIndex = 0;

      for (int quadCount : meshFacingCounts) {
         if (quadCount != -1 && quadCount != 0) {
            if (quadCount == 1) {
               TranslucentData.writeQuadVertexIndexes(indexBuffer, 0);
               quadIndex++;
            } else {
               int[] keys = new int[quadCount];
               int[] perm = new int[quadCount];

               for (int idx = 0; idx < quadCount; perm[idx] = idx++) {
                  keys[idx] = MathUtil.floatToComparableInt(quads[quadIndex++].getAccurateDotProduct());
               }

               RadixSort.sortIndirect(perm, keys, false);

               for (int idx = 0; idx < quadCount; idx++) {
                  TranslucentData.writeQuadVertexIndexes(indexBuffer, perm[idx]);
               }
            }
         }
      }

      return snrData;
   }

   public static StaticNormalRelativeData fromMesh(int[] meshFacingCounts, TQuad[] quads, SectionPos sectionPos, boolean isDoubleUnaligned) {
      return isDoubleUnaligned ? fromDoubleUnaligned(quads, sectionPos) : fromMixed(meshFacingCounts, quads, sectionPos);
   }
}
