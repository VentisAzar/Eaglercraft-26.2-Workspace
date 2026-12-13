package net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.bsp_tree;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.QuadSplittingMode;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.quad.FullTQuad;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.quad.TQuad;
import net.minecraft.core.SectionPos;
import org.joml.Vector3fc;

class BSPWorkspace extends ObjectArrayList<TQuad> {
   final BSPResult result = new BSPResult();
   private final SectionPos sectionPos;
   boolean prepareNodeReuse;
   final boolean allowNodeReuse;
   final boolean quantizeTriggerNormals;
   private int quadCount;
   private final int maxQuadCount;
   private IntArrayList availableQuadIndexes;
   private UpdatedQuadsList updatedQuads;

   BSPWorkspace(TQuad[] quads, SectionPos sectionPos, boolean prepareNodeReuse, boolean allowNodeReuse, QuadSplittingMode quadSplittingMode) {
      super(quads);
      this.sectionPos = sectionPos;
      this.prepareNodeReuse = prepareNodeReuse;
      this.allowNodeReuse = allowNodeReuse;
      this.quantizeTriggerNormals = quadSplittingMode.quantizeTriggerNormals();
      this.quadCount = quads.length;
      if (quadSplittingMode.allowsSplitting()) {
         this.maxQuadCount = quadSplittingMode.getMaxTotalQuads(this.quadCount);
      } else {
         this.maxQuadCount = this.quadCount;
      }
   }

   boolean canSplitQuads() {
      return this.quadCount < this.maxQuadCount;
   }

   void addAlignedPartitionPlane(int axis, float distance) {
      this.result.addDoubleSidedAlignedPlane(this.sectionPos, axis, distance);
   }

   void addUnalignedPartitionPlane(Vector3fc planeNormal, float distance) {
      this.result.addDoubleSidedUnalignedPlane(this.sectionPos, planeNormal, distance);
   }

   private void registerQuadUpdate(FullTQuad quad) {
      if (quad.triggerAndSetUpdatedVertices()) {
         if (this.updatedQuads == null) {
            this.updatedQuads = new UpdatedQuadsList();
         }

         this.updatedQuads.add(quad);
      }

      this.prepareNodeReuse = false;
   }

   public UpdatedQuadsList getFinalizedUpdatedQuads() {
      if (this.updatedQuads != null) {
         this.updatedQuads.setQuadCounts(this.size(), this.quadCount);
      }

      return this.updatedQuads;
   }

   int pushQuad(FullTQuad quad) {
      if (quad != null && !quad.isInvalid()) {
         int index;
         if (this.availableQuadIndexes != null && !this.availableQuadIndexes.isEmpty()) {
            index = this.availableQuadIndexes.removeInt(this.availableQuadIndexes.size() - 1);
            this.set(index, quad);
         } else {
            index = this.size();
            this.add(quad);
         }

         quad.setWriteToIndex(index);
         this.quadCount++;
         this.registerQuadUpdate(quad);
         return index;
      } else {
         return -1;
      }
   }

   int updateQuad(FullTQuad quad, int quadIndex) {
      if (quad == null) {
         return -1;
      }

      if (quad.isInvalid()) {
         int lastIndex = this.size() - 1;
         if (quadIndex == lastIndex) {
            this.remove(lastIndex);
         } else {
            this.set(quadIndex, null);
            if (this.availableQuadIndexes == null) {
               this.availableQuadIndexes = new IntArrayList();
            }

            this.availableQuadIndexes.add(quadIndex);
         }

         quad.setNoWrite();
         this.registerQuadUpdate(quad);
         this.quadCount--;
         return -1;
      } else {
         quad.setWriteToIndex(quadIndex);
         this.registerQuadUpdate(quad);
         return quadIndex;
      }
   }
}
