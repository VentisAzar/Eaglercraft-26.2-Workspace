package net.fabricmc.fabric.mixin.item;

import java.util.List;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantment.Builder;
import net.minecraft.world.item.enchantment.Enchantment.EnchantmentDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Builder.class)
public interface EnchantmentBuilderAccessor {
   @Accessor("definition")
   EnchantmentDefinition getDefinition();

   @Accessor("exclusiveSet")
   HolderSet<Enchantment> getExclusiveSet();

   @Accessor("effectMapBuilder")
   net.minecraft.core.component.DataComponentMap.Builder getEffectMap();

   @Invoker("getEffectsList")
   <E> List<E> invokeGetEffectsList(DataComponentType<List<E>> var1);
}
