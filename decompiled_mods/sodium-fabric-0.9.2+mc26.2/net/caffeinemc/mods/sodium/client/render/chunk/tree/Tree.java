package net.caffeinemc.mods.sodium.client.render.chunk.tree;

public abstract class Tree {
   public static final int OUT_OF_BOUNDS = -1;
   public static final int NOT_PRESENT = 0;
   public static final int PRESENT = 1;
   protected final long[] tree = new long[4096];
   protected final int offsetX;
   protected final int offsetY;
   protected final int offsetZ;

   public Tree(int offsetX, int offsetY, int offsetZ) {
      this.offsetX = offsetX;
      this.offsetY = offsetY;
      this.offsetZ = offsetZ;
   }

   public static boolean isOutOfBounds(int x, int y, int z) {
      return x > 63 || y > 63 || z > 63 || x < 0 || y < 0 || z < 0;
   }

   protected static int interleave6x3(int x, int y, int z) {
      return interleave6(x) | interleave6(y) << 1 | interleave6(z) << 2;
   }

   private static int interleave6(int n) {
      n &= 63;
      n = (n | n << 4 | n << 8) & 12483;
      return (n | n << 2) & 37449;
   }

   protected static int deinterleave6(int n) {
      n &= 37449;
      n = (n | n >> 2) & 12483;
      return (n | n >> 4 | n >> 8) & 63;
   }

   public int add(int x, int y, int z) {
      x -= this.offsetX;
      y -= this.offsetY;
      z -= this.offsetZ;
      if (isOutOfBounds(x, y, z)) {
         return -1;
      }

      int bitIndex = interleave6x3(x, y, z);
      int entryIndex = bitIndex >> 6;
      long entry = this.tree[entryIndex];
      long newEntry = entry | 1L << (bitIndex & 63);
      this.tree[entryIndex] = newEntry;
      return entry == newEntry ? 1 : 0;
   }

   public abstract int getPresence(int var1, int var2, int var3);
}
