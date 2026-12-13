package dev.tr7zw.entityculling.versionless.occlusionculling.provider;

public interface DataProvider {
   boolean prepareChunk(int var1, int var2, int var3);

   boolean isOpaqueFullCube(int var1, int var2, int var3);

   default void onChange(ChunkSectionProvider chunk, int x, int y, int z, boolean isOpaque) {
   }

   default void recalcBlockCounts(ChunkSectionProvider chunk) {
   }

   default void postRay() {
   }

   default void postAABB() {
   }

   default void postRun() {
   }
}
