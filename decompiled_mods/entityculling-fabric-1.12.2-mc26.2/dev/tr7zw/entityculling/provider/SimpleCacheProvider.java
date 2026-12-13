package dev.tr7zw.entityculling.provider;

import dev.tr7zw.entityculling.access.ChunkSectionAccess;
import dev.tr7zw.entityculling.util.ECUtil;
import dev.tr7zw.entityculling.versionless.occlusionculling.provider.ChunkSectionProvider;
import dev.tr7zw.entityculling.versionless.occlusionculling.provider.DataProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.PalettedContainer;

@Deprecated
public class SimpleCacheProvider implements DataProvider {
   private final Minecraft client = Minecraft.getInstance();
   private ClientLevel world = null;
   private SimpleCacheProvider.SimpleCache cache = null;
   private int curX = Integer.MIN_VALUE;
   private int curY = Integer.MIN_VALUE;
   private int curZ = Integer.MIN_VALUE;

   @Override
   public boolean prepareChunk(int chunkX, int chunkY, int chunkZ) {
      if (this.curX == chunkX && this.curY == chunkY && this.curZ == chunkZ) {
         return this.cache != null;
      }

      this.curX = chunkX;
      this.curY = chunkY;
      this.curZ = chunkZ;
      this.world = this.client.level;
      if (this.world != null) {
         ChunkSectionAccess access = ECUtil.resolveSection(this.world, chunkX, chunkY, chunkZ);
         if (access != null) {
            this.cache = access.ec$getProviderData(SimpleCacheProvider.SimpleCache.class);
            return this.cache != null;
         }
      }

      return false;
   }

   @Override
   public boolean isOpaqueFullCube(int x, int y, int z) {
      return this.cache == null ? false : this.cache.isOpaque(x & 15, y & 15, z & 15);
   }

   @Override
   public void postRun() {
      this.world = null;
      this.cache = null;
      this.curX = Integer.MIN_VALUE;
      this.curY = Integer.MIN_VALUE;
      this.curZ = Integer.MIN_VALUE;
   }

   @Override
   public void onChange(ChunkSectionProvider chunk, int x, int y, int z, boolean isOpaque) {
      if (chunk instanceof ChunkSectionAccess access) {
         SimpleCacheProvider.SimpleCache localCache = access.ec$getProviderData(SimpleCacheProvider.SimpleCache.class);
         if (localCache != null) {
            localCache.setOpaque(x & 15, y & 15, z & 15, isOpaque);
         } else {
            this.rebuild(access);
         }
      }
   }

   @Override
   public void recalcBlockCounts(ChunkSectionProvider chunk) {
   }

   private void rebuild(ChunkSectionAccess access) {
      SimpleCacheProvider.SimpleCache localCache = access.ec$getProviderData(SimpleCacheProvider.SimpleCache.class);
      if (localCache == null) {
         localCache = new SimpleCacheProvider.SimpleCache();
         access.ec$setProviderData(localCache);
      }

      PalettedContainer<BlockState> states = access.entityCulling$getStates();

      for (int x = 0; x < 16; x++) {
         for (int y = 0; y < 16; y++) {
            for (int z = 0; z < 16; z++) {
               localCache.setOpaque(x, y, z, ECUtil.isOpaqueFullCube((BlockState)states.get(x, y, z)));
            }
         }
      }

      access.ec$setDirty(false);
   }

   private static class SimpleCache {
      private final long[] cache = new long[64];

      public void setOpaque(int x, int y, int z, boolean opaque) {
         int index = x & 15 | (y & 15) << 4 | (z & 15) << 8;
         int arrayIndex = index >>> 6;
         long bitMask = 1L << (index & 63);
         if (opaque) {
            this.cache[arrayIndex] = this.cache[arrayIndex] | bitMask;
         } else {
            this.cache[arrayIndex] = this.cache[arrayIndex] & ~bitMask;
         }
      }

      public boolean isOpaque(int x, int y, int z) {
         int index = x & 15 | (y & 15) << 4 | (z & 15) << 8;
         return (this.cache[index >>> 6] & 1L << (index & 63)) != 0L;
      }
   }
}
