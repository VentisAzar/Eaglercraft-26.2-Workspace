package com.noxcrew.noxesium.api.nms.serialization;

import com.noxcrew.noxesium.api.network.NoxesiumPacket;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PacketSerializerRegistry {
   private static final Map<Class<?>, StreamCodec<? super RegistryFriendlyByteBuf, ?>> serializers = new HashMap<>();

   @NotNull
   public static <T extends NoxesiumPacket> StreamCodec<RegistryFriendlyByteBuf, T> getSerializers(Class<T> classType) {
      if (!serializers.containsKey(classType)) {
         throw new IllegalArgumentException("No serializer defined for packet class '" + classType + "'");
      } else {
         return (StreamCodec<RegistryFriendlyByteBuf, T>)serializers.get(classType);
      }
   }

   public static <T extends NoxesiumPacket> void registerSerializer(Class<T> classType, @Nullable StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
      serializers.put(classType, streamCodec);
   }
}
