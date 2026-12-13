package net.caffeinemc.mods.sodium.api.memory;

import java.lang.reflect.Field;
import org.lwjgl.system.Pointer;
import sun.misc.Unsafe;

public class MemoryIntrinsics {
   private static final Unsafe UNSAFE;
   private static final boolean BITS32 = Pointer.BITS32;

   public static void copyMemory(long src, long dst, int length) {
      UNSAFE.copyMemory(src, dst, length);
   }

   public static void putInt(long address, int value) {
      UNSAFE.putInt(address, value);
   }

   public static void putFloat(long address, float value) {
      UNSAFE.putFloat(address, value);
   }

   public static void putLong(long address, long value) {
      UNSAFE.putLong(address, value);
   }

   public static void putShort(long address, short value) {
      UNSAFE.putShort(address, value);
   }

   public static void putByte(long address, byte b) {
      UNSAFE.putByte(address, b);
   }

   public static int getInt(long address) {
      return UNSAFE.getInt(address);
   }

   public static float getFloat(long address) {
      return UNSAFE.getFloat(address);
   }

   public static long getLong(long address) {
      return UNSAFE.getLong(address);
   }

   public static short getShort(long address) {
      return UNSAFE.getShort(address);
   }

   public static byte getByte(long address) {
      return UNSAFE.getByte(address);
   }

   public static void putAddress(long address, long value) {
      if (BITS32) {
         UNSAFE.putInt(address, (int)value);
      } else {
         UNSAFE.putLong(address, value);
      }
   }

   public static long getAddress(long address) {
      return BITS32 ? UNSAFE.getInt(address) & 4294967295L : UNSAFE.getLong(address);
   }

   static {
      try {
         Field field = Unsafe.class.getDeclaredField("theUnsafe");
         field.setAccessible(true);
         UNSAFE = (Unsafe)field.get(null);
      } catch (NoSuchFieldException | IllegalAccessException e) {
         throw new RuntimeException("Couldn't obtain reference to sun.misc.Unsafe", e);
      }
   }
}
