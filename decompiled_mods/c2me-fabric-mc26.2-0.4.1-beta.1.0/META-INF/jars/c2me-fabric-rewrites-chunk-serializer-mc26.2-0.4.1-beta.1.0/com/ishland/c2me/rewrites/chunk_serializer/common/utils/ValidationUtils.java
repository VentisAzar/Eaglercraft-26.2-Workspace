package com.ishland.c2me.rewrites.chunk_serializer.common.utils;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;

public class ValidationUtils {
   private static final boolean VALIDATION_ENABLED = Boolean.getBoolean("c2me.gcFreeChunkSerializer.validateNbt");

   public static void validateNbt(byte[] bytes) {
      if (VALIDATION_ENABLED) {
         try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(bytes))) {
            CompoundTag var2 = NbtIo.read(in);
         } catch (Throwable e) {
            throw new RuntimeException(e);
         }
      }
   }

   static {
      if (VALIDATION_ENABLED) {
         System.out.println("NBT validation for gcFreeChunkSerializer is enabled. This *will* impact performance.");
      }
   }
}
