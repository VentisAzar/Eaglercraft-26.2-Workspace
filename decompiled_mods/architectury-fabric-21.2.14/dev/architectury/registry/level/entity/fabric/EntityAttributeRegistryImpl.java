package dev.architectury.registry.level.entity.fabric;

import java.util.function.Supplier;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;

public class EntityAttributeRegistryImpl {
   public static void register(Supplier<? extends EntityType<? extends LivingEntity>> type, Supplier<Builder> attribute) {
      FabricDefaultAttributeRegistry.register(type.get(), attribute.get());
   }
}
