package dev.architectury.registry.level.entity.fabric;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityDataRegistry;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.resources.Identifier;

public class EntityDataSerializerRegistryImpl {
   public static <T> void register(Identifier id, EntityDataSerializer<T> serializer) {
      FabricEntityDataRegistry.register(id, serializer);
   }
}
