package net.caffeinemc.mods.sodium.api.vertex.attributes.common;

import net.caffeinemc.mods.sodium.api.memory.MemoryIntrinsics;
import org.joml.Vector2f;

public class TextureAttribute {
   public static void put(long ptr, Vector2f vec) {
      put(ptr, vec.x(), vec.y());
   }

   public static void put(long ptr, float u, float v) {
      MemoryIntrinsics.putFloat(ptr + 0L, u);
      MemoryIntrinsics.putFloat(ptr + 4L, v);
   }

   public static Vector2f get(long ptr) {
      return new Vector2f(getU(ptr), getV(ptr));
   }

   public static float getU(long ptr) {
      return MemoryIntrinsics.getFloat(ptr + 0L);
   }

   public static float getV(long ptr) {
      return MemoryIntrinsics.getFloat(ptr + 4L);
   }
}
