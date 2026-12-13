package net.caffeinemc.mods.lithium.common.explosion;

import it.unimi.dsi.fastutil.HashCommon;
import java.util.Arrays;
import net.minecraft.world.phys.AABB;

public record DirectMappedPos2AABBsCache(long[] directMappedTags, AABB[][] directMappedStates) {
   private static final int DIRECT_CACHE_BITS = 6;
   private static final int DIRECT_CACHE_SIZE = 64;
   private static final int DIRECT_CACHE_MASK = 63;
   public static final ThreadLocal<DirectMappedPos2AABBsCache> BLOCK_CACHE_TL = ThreadLocal.withInitial(() -> new DirectMappedPos2AABBsCache(64));

   public DirectMappedPos2AABBsCache(int size) {
      this(new long[size], new AABB[size][]);
   }

   public AABB[] getEntry(long posLong) {
      int index = posToCacheIndex(posLong);
      return this.directMappedTags[index] == posLong ? this.directMappedStates[index] : null;
   }

   public void cacheEntry(AABB[] collisionShape, long posLong) {
      int index = posToCacheIndex(posLong);
      this.directMappedTags[index] = posLong;
      this.directMappedStates[index] = collisionShape;
   }

   private static int posToCacheIndex(long posLong) {
      return (int)HashCommon.mix(posLong) & 63;
   }

   public void invalidate() {
      Arrays.fill(this.directMappedTags, Long.MIN_VALUE);
   }
}
