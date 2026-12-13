package com.noxcrew.noxesium.api.nms.serialization;

import com.mojang.serialization.Codec;
import com.noxcrew.noxesium.api.component.NoxesiumComponentListener;
import com.noxcrew.noxesium.api.component.NoxesiumComponentType;
import com.noxcrew.noxesium.api.registry.NoxesiumRegistry;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.Nullable;

public class ComponentSerializerRegistry {
   private static final Map<NoxesiumRegistry<NoxesiumComponentType<?>>, Map<NoxesiumComponentType<?>, ComponentSerializers<?>>> serializers = new HashMap<>();

   @Nullable
   public static <T> ComponentSerializers<T> getSerializers(NoxesiumRegistry<NoxesiumComponentType<?>> registry, NoxesiumComponentType<T> component) {
      Map<NoxesiumComponentType<?>, ComponentSerializers<?>> registryEntries = serializers.get(registry);
      return registryEntries != null ? (ComponentSerializers)registryEntries.get(component) : null;
   }

   public static <T> void registerSerializers(
      NoxesiumRegistry<NoxesiumComponentType<?>> registry,
      NoxesiumComponentType<T> component,
      Codec<T> codec,
      @Nullable StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec,
      @Nullable NoxesiumComponentListener<T, ?> listener
   ) {
      serializers.computeIfAbsent(registry, ignored -> new HashMap<>())
         .put(component, new ComponentSerializers(new PlaySerializerPair<>(codec, streamCodec), listener));
   }
}
