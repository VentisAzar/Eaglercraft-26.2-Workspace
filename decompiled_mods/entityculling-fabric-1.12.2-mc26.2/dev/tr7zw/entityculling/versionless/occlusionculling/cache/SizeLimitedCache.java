package dev.tr7zw.entityculling.versionless.occlusionculling.cache;

import dev.tr7zw.entityculling.versionless.occlusionculling.util.MathUtilities;
import dev.tr7zw.entityculling.versionless.occlusionculling.util.Vec3d;

public abstract class SizeLimitedCache implements OcclusionCache {
   private final int reach;

   public SizeLimitedCache(int reach) {
      this.reach = reach;
   }

   @Override
   public int getCacheValue(int[] cameraPos, int x, int y, int z) {
      x -= cameraPos[0];
      y -= cameraPos[1];
      z -= cameraPos[2];
      return Math.abs(x) <= this.reach - 2 && Math.abs(y) <= this.reach - 2 && Math.abs(z) <= this.reach - 2
         ? this.getState(x + this.reach, y + this.reach, z + this.reach)
         : -1;
   }

   @Override
   public void cacheResult(int[] cameraPos, int x, int y, int z, boolean result) {
      int cx = x - cameraPos[0] + this.reach;
      int cy = y - cameraPos[1] + this.reach;
      int cz = z - cameraPos[2] + this.reach;
      if (result) {
         this.setVisible(cx, cy, cz);
      } else {
         this.setHidden(cx, cy, cz);
      }
   }

   @Override
   public void cacheResult(int[] cameraPos, Vec3d vector, boolean result) {
      int cx = MathUtilities.floor(vector.x) - cameraPos[0] + this.reach;
      int cy = MathUtilities.floor(vector.y) - cameraPos[1] + this.reach;
      int cz = MathUtilities.floor(vector.z) - cameraPos[2] + this.reach;
      if (result) {
         this.setVisible(cx, cy, cz);
      } else {
         this.setHidden(cx, cy, cz);
      }
   }
}
