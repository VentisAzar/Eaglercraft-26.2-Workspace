package net.fabricmc.fabric.impl.object.builder;

import java.util.function.Predicate;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.mixin.object.builder.AttributeSupplierAccessor;
import net.fabricmc.fabric.mixin.object.builder.AttributeSupplierBuilderAccessor;
import net.fabricmc.fabric.mixin.object.builder.DefaultAttributesAccessor;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;

public final class FabricDefaultAttributeRegistryImpl {
   public static void invokeModify() {
      ((FabricDefaultAttributeRegistry.ModifyDefaultAttribute)FabricDefaultAttributeRegistry.MODIFY.invoker())
         .modify(new FabricDefaultAttributeRegistryImpl.ModifyContextImpl());
   }

   private static Builder createFromExistingSupplier(AttributeSupplier supplier) {
      Builder builder = AttributeSupplier.builder();
      ((AttributeSupplierBuilderAccessor)builder).getBuilder().putAll(((AttributeSupplierAccessor)supplier).getInstances());
      return builder;
   }

   private FabricDefaultAttributeRegistryImpl() {
   }

   static class ModifyContextImpl implements FabricDefaultAttributeRegistry.ModifyContext {
      @Override
      public void modify(Predicate<EntityType<? extends LivingEntity>> entityTypePredicate, FabricDefaultAttributeRegistry.ModifyConsumer consumer) {
         DefaultAttributesAccessor.getRegistry().forEach((type, supplier) -> {
            if (entityTypePredicate.test((EntityType<? extends LivingEntity>)type)) {
               Builder builder = FabricDefaultAttributeRegistryImpl.createFromExistingSupplier(supplier);
               consumer.accept((EntityType<? extends LivingEntity>)type, builder);
               DefaultAttributesAccessor.getRegistry().put((EntityType<? extends LivingEntity>)type, builder.build());
            }
         });
      }
   }
}
