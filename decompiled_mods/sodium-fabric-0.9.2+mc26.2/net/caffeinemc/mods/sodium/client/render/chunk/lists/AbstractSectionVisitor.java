package net.caffeinemc.mods.sodium.client.render.chunk.lists;

import net.caffeinemc.mods.sodium.client.render.chunk.occlusion.OcclusionCuller;
import net.caffeinemc.mods.sodium.client.render.viewport.Viewport;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;

public abstract class AbstractSectionVisitor implements OcclusionCuller.GraphOcclusionVisitor {
   protected final boolean isFrustumTested;
   protected final int baseOffsetX;
   protected final int baseOffsetY;
   protected final int baseOffsetZ;
   protected final int cameraX;
   protected final int cameraY;
   protected final int cameraZ;

   public AbstractSectionVisitor(Viewport viewport, float buildDistance, boolean frustumTested) {
      this.isFrustumTested = frustumTested;
      int offsetDistance = Mth.ceil(buildDistance / 16.0F) + 1;
      SectionPos sectionPos = viewport.getChunkCoord();
      int cameraSectionX = sectionPos.getX();
      int cameraSectionY = sectionPos.getY();
      int cameraSectionZ = sectionPos.getZ();
      this.baseOffsetX = cameraSectionX - offsetDistance;
      this.baseOffsetY = cameraSectionY - offsetDistance;
      this.baseOffsetZ = cameraSectionZ - offsetDistance;
      if (frustumTested) {
         BlockPos blockPos = viewport.getBlockCoord();
         this.cameraX = blockPos.getX();
         this.cameraY = blockPos.getY();
         this.cameraZ = blockPos.getZ();
      } else {
         this.cameraX = cameraSectionX << 4;
         this.cameraY = cameraSectionY << 4;
         this.cameraZ = cameraSectionZ << 4;
      }
   }
}
