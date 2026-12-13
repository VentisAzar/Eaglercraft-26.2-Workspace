package dev.tr7zw.entityculling.versionless.occlusionculling.cache;

import java.util.Arrays;

public class FastBrickedCache extends SizeLimitedCache {
   private final byte[] cache;
   private final int tileYShift;
   private final int tileZShift;
   private int entry;
   private int offset;

   public FastBrickedCache(int reach) {
      super(reach);
      int width = reach * 2;
      int p2Width = Integer.highestOneBit(Math.max(width - 1, 1)) << 1;
      int tilesPerAxis = p2Width >> 3;
      this.tileYShift = Integer.numberOfTrailingZeros(tilesPerAxis);
      this.tileZShift = this.tileYShift * 2;
      int totalTiles = tilesPerAxis * tilesPerAxis * tilesPerAxis;
      this.cache = new byte[totalTiles * 128];
   }

   @Override
   public void resetCache() {
      Arrays.fill(this.cache, (byte)0);
   }

   private int computeIndex(int x, int y, int z) {
      int tileIdx = x >> 3 | y >> 3 << this.tileYShift | z >> 3 << this.tileZShift;
      int localIdx = x & 7 | (y & 7) << 3 | (z & 7) << 6;
      return tileIdx << 9 | localIdx;
   }

   @Override
   public void setVisible(int x, int y, int z) {
      int idx = this.computeIndex(x, y, z);
      this.cache[idx >> 2] = (byte)(this.cache[idx >> 2] | (byte)(1 << ((idx & 3) << 1)));
   }

   @Override
   public void setHidden(int x, int y, int z) {
      int idx = this.computeIndex(x, y, z);
      this.cache[idx >> 2] = (byte)(this.cache[idx >> 2] | (byte)(1 << ((idx & 3) << 1) + 1));
   }

   @Override
   public int getState(int x, int y, int z) {
      int tileIdx = x >> 3 | y >> 3 << this.tileYShift | z >> 3 << this.tileZShift;
      int localIdx = x & 7 | (y & 7) << 3 | (z & 7) << 6;
      int idx = tileIdx << 9 | localIdx;
      this.entry = idx >> 2;
      this.offset = (idx & 3) << 1;
      return this.cache[this.entry] >> this.offset & 3;
   }

   @Override
   public void setLastVisible() {
      this.cache[this.entry] = (byte)(this.cache[this.entry] | (byte)(1 << this.offset));
   }

   @Override
   public void setLastHidden() {
      this.cache[this.entry] = (byte)(this.cache[this.entry] | (byte)(1 << this.offset + 1));
   }
}
