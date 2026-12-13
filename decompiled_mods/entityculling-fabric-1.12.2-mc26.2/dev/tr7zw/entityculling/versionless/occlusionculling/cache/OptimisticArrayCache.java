package dev.tr7zw.entityculling.versionless.occlusionculling.cache;

import java.util.Arrays;

public class OptimisticArrayCache extends SizeLimitedCache {
   private static final int MAX_DIRTY = 8192;
   private final int reachX2;
   private final byte[] cache;
   private final int[] dirty = new int[8192];
   private int dirtyCount;
   private boolean dirtyOverflow;
   private int positionKey;
   private int entry;
   private int offset;

   public OptimisticArrayCache(int reach) {
      super(reach);
      this.reachX2 = reach * 2;
      this.cache = new byte[this.reachX2 * this.reachX2 * this.reachX2 / 4];
   }

   @Override
   public void resetCache() {
      if (this.dirtyOverflow) {
         Arrays.fill(this.cache, (byte)0);
      } else {
         for (int i = 0; i < this.dirtyCount; i++) {
            this.cache[this.dirty[i]] = 0;
         }
      }

      this.dirtyCount = 0;
      this.dirtyOverflow = false;
   }

   @Override
   public void setVisible(int x, int y, int z) {
      this.positionKey = x + y * this.reachX2 + z * this.reachX2 * this.reachX2;
      this.entry = this.positionKey / 4;
      this.offset = this.positionKey % 4 * 2;
      this.markDirty();
      this.cache[this.entry] = (byte)(this.cache[this.entry] | 1 << this.offset);
   }

   @Override
   public void setHidden(int x, int y, int z) {
      this.positionKey = x + y * this.reachX2 + z * this.reachX2 * this.reachX2;
      this.entry = this.positionKey / 4;
      this.offset = this.positionKey % 4 * 2;
      this.markDirty();
      this.cache[this.entry] = (byte)(this.cache[this.entry] | 1 << this.offset + 1);
   }

   @Override
   public int getState(int x, int y, int z) {
      this.positionKey = x + y * this.reachX2 + z * this.reachX2 * this.reachX2;
      this.entry = this.positionKey / 4;
      this.offset = this.positionKey % 4 * 2;
      return this.cache[this.entry] >> this.offset & 3;
   }

   @Override
   public void setLastVisible() {
      this.markDirty();
      this.cache[this.entry] = (byte)(this.cache[this.entry] | 1 << this.offset);
   }

   @Override
   public void setLastHidden() {
      this.markDirty();
      this.cache[this.entry] = (byte)(this.cache[this.entry] | 1 << this.offset + 1);
   }

   private void markDirty() {
      if (this.cache[this.entry] == 0 && !this.dirtyOverflow) {
         if (this.dirtyCount == 8192) {
            this.dirtyOverflow = true;
         } else {
            this.dirty[this.dirtyCount++] = this.entry;
         }
      }
   }
}
