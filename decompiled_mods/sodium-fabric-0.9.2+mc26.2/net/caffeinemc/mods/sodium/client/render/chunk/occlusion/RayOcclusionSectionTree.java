package net.caffeinemc.mods.sodium.client.render.chunk.occlusion;

import net.caffeinemc.mods.sodium.client.render.chunk.RenderSection;
import net.caffeinemc.mods.sodium.client.render.chunk.tree.BaseBiForest;
import net.caffeinemc.mods.sodium.client.render.chunk.tree.BaseMultiForest;
import net.caffeinemc.mods.sodium.client.render.chunk.tree.Forest;
import net.caffeinemc.mods.sodium.client.render.chunk.tree.Tree;
import net.caffeinemc.mods.sodium.client.render.viewport.CameraTransform;
import net.caffeinemc.mods.sodium.client.render.viewport.Viewport;
import net.minecraft.world.level.Level;

public class RayOcclusionSectionTree extends SectionTree implements OcclusionCuller.VisibilityTestingVisitor {
   private static final float SECTION_HALF_DIAGONAL = (float)Math.sqrt(192.0);
   private static final float RAY_MIN_STEP_SIZE_INV = 1.0F / (SECTION_HALF_DIAGONAL * 2.0F);
   private static final int RAY_TEST_MAX_STEPS = 12;
   private static final int MIN_RAY_TEST_DISTANCE_SQ = (int)Math.pow(48.0, 2.0);
   private final CameraTransform transform;
   private final int minSection;
   private final int maxSection;
   private final Forest<RayOcclusionSectionTree.FlatTree> portalTree;

   public RayOcclusionSectionTree(Viewport viewport, float buildDistance, int frame, CullType cullType, Level level) {
      super(viewport, buildDistance, frame, cullType, level);
      this.transform = viewport.getTransform();
      this.portalTree = createPortalTree(this.baseOffsetX, this.baseOffsetY, this.baseOffsetZ, buildDistance, level);
      this.minSection = level.getMinSectionY();
      this.maxSection = level.getMaxSectionY();
   }

   @Override
   public boolean visitTestVisible(RenderSection section) {
      if (this.isRayBlockedStepped(section)) {
         return false;
      }

      this.visit(section, true);
      return true;
   }

   @Override
   public void visit(RenderSection section, boolean inFrustum) {
      super.visit(section, inFrustum);
      this.portalTree.add(section);
   }

   private boolean isRayBlockedStepped(RenderSection section) {
      float x = section.getCenterX();
      float y = section.getCenterY();
      float z = section.getCenterZ();
      float dX = (float)(this.transform.x - x);
      float dY = (float)(this.transform.y - y);
      float dZ = (float)(this.transform.z - z);
      float distanceSquared = dX * dX + dY * dY + dZ * dZ;
      if (distanceSquared < MIN_RAY_TEST_DISTANCE_SQ) {
         return false;
      }

      float length = (float)Math.sqrt(distanceSquared);
      int steps = Math.min((int)(length * RAY_MIN_STEP_SIZE_INV), 12);
      float stepsInv = 1.0F / steps;
      dX *= stepsInv;
      dY *= stepsInv;
      dZ *= stepsInv;

      for (int i = 1; i < steps; i++) {
         x += dX;
         y += dY;
         z += dZ;
         int result = this.blockHasObstruction((int)x, (int)y, (int)z);
         if (result == 0) {
            float radius = SECTION_HALF_DIAGONAL * (steps - i) * stepsInv;
            boolean hasPath = false;

            for (int corner = 0; corner < 8; corner++) {
               float offsetX = (corner & 1) == 0 ? -radius : radius;
               float offsetY = (corner & 2) == 0 ? -radius : radius;
               float offsetZ = (corner & 4) == 0 ? -radius : radius;
               if (this.blockHasObstruction((int)(x + offsetX), (int)(y + offsetY), (int)(z + offsetZ)) != 0) {
                  hasPath = true;
                  break;
               }
            }

            if (!hasPath) {
               return true;
            }
         } else if (result == -1) {
            break;
         }
      }

      return false;
   }

   private int blockHasObstruction(int x, int y, int z) {
      x >>= 4;
      y >>= 4;
      z >>= 4;
      return y >= this.minSection && y <= this.maxSection ? this.portalTree.getPresence(x, y, z) : -1;
   }

   private static Forest<RayOcclusionSectionTree.FlatTree> createPortalTree(int baseOffsetX, int baseOffsetY, int baseOffsetZ, float buildDistance, Level level) {
      return BaseBiForest.checkApplicable(buildDistance, level)
         ? new RayOcclusionSectionTree.PortalBiForest(baseOffsetX, baseOffsetY, baseOffsetZ, buildDistance)
         : new RayOcclusionSectionTree.PortalMultiForest(baseOffsetX, baseOffsetY, baseOffsetZ, buildDistance);
   }

   protected static class FlatTree extends Tree {
      public FlatTree(int offsetX, int offsetY, int offsetZ) {
         super(offsetX, offsetY, offsetZ);
      }

      @Override
      public int getPresence(int x, int y, int z) {
         x -= this.offsetX;
         y -= this.offsetY;
         z -= this.offsetZ;
         if (isOutOfBounds(x, y, z)) {
            return -1;
         }

         int bitIndex = interleave6x3(x, y, z);
         long mask = 1L << (bitIndex & 63);
         return (this.tree[bitIndex >> 6] & mask) == 0L ? 0 : 1;
      }
   }

   private static class PortalBiForest extends BaseBiForest<RayOcclusionSectionTree.FlatTree> {
      public PortalBiForest(int baseOffsetX, int baseOffsetY, int baseOffsetZ, float buildDistance) {
         super(baseOffsetX, baseOffsetY, baseOffsetZ, buildDistance);
      }

      protected RayOcclusionSectionTree.FlatTree makeTree(int offsetX, int offsetY, int offsetZ) {
         return new RayOcclusionSectionTree.FlatTree(offsetX, offsetY, offsetZ);
      }
   }

   private static class PortalMultiForest extends BaseMultiForest<RayOcclusionSectionTree.FlatTree> {
      public PortalMultiForest(int baseOffsetX, int baseOffsetY, int baseOffsetZ, float buildDistance) {
         super(baseOffsetX, baseOffsetY, baseOffsetZ, buildDistance);
      }

      protected RayOcclusionSectionTree.FlatTree makeTree(int offsetX, int offsetY, int offsetZ) {
         return new RayOcclusionSectionTree.FlatTree(offsetX, offsetY, offsetZ);
      }

      protected RayOcclusionSectionTree.FlatTree[] makeTrees(int length) {
         return new RayOcclusionSectionTree.FlatTree[length];
      }
   }
}
