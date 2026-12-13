package com.seibel.distanthorizons.common.wrappers.worldGeneration.chunkFileHandling;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import org.jetbrains.annotations.Nullable;

public class CompoundTagUtil {
   public static boolean getBoolean(CompoundTag tag, String key) {
      return tag.getBoolean(key).orElse(false);
   }

   public static byte getByte(CompoundTag tag, String key) {
      return tag.getByte(key).orElse((byte)0);
   }

   public static short getShort(ListTag tag, int index) {
      return tag.getShort(index).orElse((short)0);
   }

   public static int getInt(CompoundTag tag, String key) {
      return tag.getInt(key).orElse(0);
   }

   public static long getLong(CompoundTag tag, String key) {
      return tag.getLong(key).orElse(0L);
   }

   @Nullable
   public static String getString(CompoundTag tag, String key) {
      return (String)tag.getString(key).orElse(null);
   }

   @Nullable
   public static byte[] getByteArray(CompoundTag tag, String key) {
      return (byte[])tag.getByteArray(key).orElse(null);
   }

   @Nullable
   public static CompoundTag getCompoundTag(CompoundTag tag, String key) {
      return (CompoundTag)tag.getCompound(key).orElse(null);
   }

   @Nullable
   public static CompoundTag getCompoundTag(ListTag tag, int index) {
      return (CompoundTag)tag.getCompound(index).orElse(null);
   }

   @Nullable
   public static ListTag getListTag(CompoundTag tag, String key, int elementType) {
      return (ListTag)tag.getList(key).orElse(null);
   }

   @Nullable
   public static ListTag getListTag(ListTag tag, int index) {
      return (ListTag)tag.getList(index).orElse(null);
   }

   public static boolean contains(CompoundTag tag, String key, int index) {
      return tag.contains(key);
   }
}
