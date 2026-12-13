package dev.architectury.registry.level.entity;

import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import dev.architectury.registry.level.entity.fabric.EntityAttributeRegistryImpl;
import java.util.function.Supplier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;

public final class EntityAttributeRegistry {
   private EntityAttributeRegistry() {
   }

   @ExpectPlatform
   @Transformed
   public static void register(Supplier<? extends EntityType<? extends LivingEntity>> type, Supplier<Builder> attribute) {
      EntityAttributeRegistryImpl.register(type, attribute);
   }
}
