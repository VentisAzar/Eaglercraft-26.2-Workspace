package net.caffeinemc.mods.sodium.client.util;

import java.nio.ByteOrder;

public class Int2 {
   public static long pack(int a, int b) {
      return ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN
         ? (a & 4294967295L) << 0 | (b & 4294967295L) << 32
         : (a & 4294967295L) << 32 | (b & 4294967295L) << 0;
   }
}
