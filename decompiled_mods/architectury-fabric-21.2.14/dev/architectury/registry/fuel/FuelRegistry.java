package dev.architectury.registry.fuel;

import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import dev.architectury.registry.fuel.fabric.FuelRegistryImpl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.entity.FuelValues;
import org.jetbrains.annotations.Nullable;

public final class FuelRegistry {
   private FuelRegistry() {
   }

   @ExpectPlatform
   @Transformed
   public static void register(int time, ItemLike... items) {
      FuelRegistryImpl.register(time, items);
   }

   @ExpectPlatform
   @Transformed
   public static int get(ItemStack stack, @Nullable RecipeType<?> recipeType, FuelValues fuelValues) {
      return FuelRegistryImpl.get(stack, recipeType, fuelValues);
   }
}
