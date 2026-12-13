package net.fabricmc.fabric.api.object.builder.v1.entity;

import java.util.Collection;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.fabricmc.fabric.mixin.object.builder.DefaultAttributesAccessor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FabricDefaultAttributeRegistry {
   private static final Logger LOGGER = LoggerFactory.getLogger(FabricDefaultAttributeRegistry.class);
   public static final Event<FabricDefaultAttributeRegistry.ModifyDefaultAttribute> MODIFY = EventFactory.createArrayBacked(
      FabricDefaultAttributeRegistry.ModifyDefaultAttribute.class, listeners -> context -> {
         for (FabricDefaultAttributeRegistry.ModifyDefaultAttribute listener : listeners) {
            listener.modify(context);
         }
      }
   );

   private FabricDefaultAttributeRegistry() {
   }

   public static void register(EntityType<? extends LivingEntity> type, Builder builder) {
      register(type, builder.build());
   }

   public static void register(EntityType<? extends LivingEntity> type, AttributeSupplier container) {
      if (DefaultAttributesAccessor.getRegistry().put(type, container) != null) {
         LOGGER.debug("Overriding existing registration for entity type {}", BuiltInRegistries.ENTITY_TYPE.getKey(type));
      }
   }

   @FunctionalInterface
   public interface ModifyConsumer {
      void accept(EntityType<? extends LivingEntity> var1, Builder var2);
   }

   @NonExtendable
   public interface ModifyContext {
      void modify(Predicate<EntityType<? extends LivingEntity>> var1, FabricDefaultAttributeRegistry.ModifyConsumer var2);

      default void modify(EntityType<? extends LivingEntity> entityType, FabricDefaultAttributeRegistry.ModifyConsumer consumer) {
         this.modify(Predicate.isEqual(entityType), consumer);
      }

      default void modify(Collection<EntityType<? extends LivingEntity>> entityTypes, FabricDefaultAttributeRegistry.ModifyConsumer consumer) {
         this.modify(entityTypes::contains, consumer);
      }

      default void modifyAll(FabricDefaultAttributeRegistry.ModifyConsumer consumer) {
         this.modify(var0 -> true, consumer);
      }
   }

   @FunctionalInterface
   public interface ModifyDefaultAttribute {
      void modify(FabricDefaultAttributeRegistry.ModifyContext var1);
   }
}
