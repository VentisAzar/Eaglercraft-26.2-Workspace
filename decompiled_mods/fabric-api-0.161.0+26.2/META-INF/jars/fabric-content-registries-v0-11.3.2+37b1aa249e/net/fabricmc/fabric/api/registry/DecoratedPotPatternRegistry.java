package net.fabricmc.fabric.api.registry;

import net.fabricmc.fabric.impl.content.registry.DecoratedPotPatternRegistryImpl;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.DecoratedPotPattern;

public final class DecoratedPotPatternRegistry {
   private DecoratedPotPatternRegistry() {
   }

   public static void registerPattern(ResourceKey<Item> sherd, ResourceKey<DecoratedPotPattern> pattern) {
      DecoratedPotPatternRegistryImpl.registerPattern(sherd, pattern);
   }
}
