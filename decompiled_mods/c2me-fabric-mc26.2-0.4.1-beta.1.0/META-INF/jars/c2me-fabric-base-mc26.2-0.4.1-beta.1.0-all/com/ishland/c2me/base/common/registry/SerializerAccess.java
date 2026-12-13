package com.ishland.c2me.base.common.registry;

import com.ibm.asyncutil.util.Either;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;

public class SerializerAccess {
   private static final SerializerAccess.Serializer VANILLA = serializable -> Either.left(serializable.write());
   private static SerializerAccess.Serializer activeSerializer = null;

   public static void registerSerializer(SerializerAccess.Serializer serializer) {
      if (serializer == null) {
         throw new NullPointerException("serializer");
      }

      if (activeSerializer != null) {
         throw new IllegalStateException("Serializer already registered");
      }

      activeSerializer = serializer;
   }

   public static SerializerAccess.Serializer getSerializer() {
      return activeSerializer == null ? VANILLA : activeSerializer;
   }

   public interface Serializer {
      Either<CompoundTag, byte[]> serialize(SerializableChunkData var1);
   }
}
