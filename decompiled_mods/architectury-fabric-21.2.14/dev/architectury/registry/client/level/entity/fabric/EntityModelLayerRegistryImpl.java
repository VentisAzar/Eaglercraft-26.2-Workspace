package dev.architectury.registry.client.level.entity.fabric;

import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;

public class EntityModelLayerRegistryImpl {
   public static void register(ModelLayerLocation location, Supplier<LayerDefinition> definition) {
      ModelLayerRegistry.registerModelLayer(location, definition::get);
   }
}
