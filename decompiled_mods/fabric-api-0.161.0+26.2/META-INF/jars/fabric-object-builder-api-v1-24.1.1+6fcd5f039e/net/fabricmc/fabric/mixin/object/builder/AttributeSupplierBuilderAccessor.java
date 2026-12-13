package net.fabricmc.fabric.mixin.object.builder;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Builder.class)
public interface AttributeSupplierBuilderAccessor {
   @Accessor("builder")
   com.google.common.collect.ImmutableMap.Builder<Holder<Attribute>, AttributeInstance> getBuilder();
}
