package net.fabricmc.fabric.api.registry;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.core.Holder;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing.Builder;
import net.minecraft.world.item.crafting.Ingredient;

public interface FabricPotionBrewingBuilder {
   Event<FabricPotionBrewingBuilder.BuildCallback> BUILD = EventFactory.createArrayBacked(
      FabricPotionBrewingBuilder.BuildCallback.class, listeners -> builder -> {
         for (FabricPotionBrewingBuilder.BuildCallback listener : listeners) {
            listener.build(builder);
         }
      }
   );

   default void registerItemRecipe(Item input, Ingredient ingredient, Item output) {
      throw new AssertionError("Must be implemented via interface injection");
   }

   default void registerPotionRecipe(Holder<Potion> input, Ingredient ingredient, Holder<Potion> output) {
      throw new AssertionError("Must be implemented via interface injection");
   }

   default void registerRecipes(Ingredient ingredient, Holder<Potion> potion) {
      throw new AssertionError("Must be implemented via interface injection");
   }

   default FeatureFlagSet getEnabledFeatures() {
      throw new AssertionError("Must be implemented via interface injection");
   }

   @FunctionalInterface
   interface BuildCallback {
      void build(Builder var1);
   }
}
