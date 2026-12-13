package dev.tr7zw.entityculling.versionless.occlusionculling.cache;

import dev.tr7zw.entityculling.versionless.occlusionculling.util.Vec3d;

public interface OcclusionCache {
   void resetCache();

   void setVisible(int var1, int var2, int var3);

   void setHidden(int var1, int var2, int var3);

   int getState(int var1, int var2, int var3);

   void setLastHidden();

   void setLastVisible();

   int getCacheValue(int[] var1, int var2, int var3, int var4);

   void cacheResult(int[] var1, int var2, int var3, int var4, boolean var5);

   void cacheResult(int[] var1, Vec3d var2, boolean var3);
}
