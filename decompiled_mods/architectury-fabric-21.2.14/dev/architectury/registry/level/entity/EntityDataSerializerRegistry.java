package dev.architectury.registry.level.entity;

import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import dev.architectury.registry.level.entity.fabric.EntityDataSerializerRegistryImpl;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.resources.Identifier;

public final class EntityDataSerializerRegistry {
   private EntityDataSerializerRegistry() {
   }

   @ExpectPlatform
   @Transformed
   public static <T> void register(Identifier id, EntityDataSerializer<T> serializer) {
      EntityDataSerializerRegistryImpl.register(id, serializer);
   }
}
