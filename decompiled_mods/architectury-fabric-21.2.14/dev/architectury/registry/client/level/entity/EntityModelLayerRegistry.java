package dev.architectury.registry.client.level.entity;

import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import dev.architectury.registry.client.level.entity.fabric.EntityModelLayerRegistryImpl;
import java.util.function.Supplier;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;

public class EntityModelLayerRegistry {
   @ExpectPlatform
   @Transformed
   public static void register(ModelLayerLocation location, Supplier<LayerDefinition> definition) {
      EntityModelLayerRegistryImpl.register(location, definition);
   }
}
