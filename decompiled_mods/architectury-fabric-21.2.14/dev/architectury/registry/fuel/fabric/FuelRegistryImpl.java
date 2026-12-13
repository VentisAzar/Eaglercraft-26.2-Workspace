package dev.architectury.registry.fuel.fabric;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.registry.FuelValueEvents;
import net.fabricmc.fabric.api.registry.FuelValueEvents.BuildCallback;
import net.fabricmc.fabric.api.registry.FuelValueEvents.ExclusionsCallback;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.entity.FuelValues;
import org.jetbrains.annotations.Nullable;

public class FuelRegistryImpl {
   private static final List<BuildCallback> CALLBACKS = new ArrayList<>();
   private static final List<ExclusionsCallback> EXCLUSIONS_CALLBACKS = new ArrayList<>();

   public static void register(int time, ItemLike... items) {
      CALLBACKS.add((builder, context) -> {
         for (ItemLike item : items) {
            if (time >= 0) {
               builder.add(item, time);
            }
         }
      });
      EXCLUSIONS_CALLBACKS.add((builder, context) -> {
         for (ItemLike item : items) {
            if (time < 0) {
               builder.values.keySet().remove(item.asItem());
            }
         }
      });
   }

   public static int get(ItemStack stack, @Nullable RecipeType<?> recipeType, FuelValues fuelValues) {
      return fuelValues.burnDuration(stack);
   }

   static {
      FuelValueEvents.BUILD.register((BuildCallback)(builder, context) -> {
         for (BuildCallback callback : CALLBACKS) {
            callback.build(builder, context);
         }
      });
      FuelValueEvents.EXCLUSIONS.register((ExclusionsCallback)(builder, context) -> {
         for (ExclusionsCallback callback : EXCLUSIONS_CALLBACKS) {
            callback.buildExclusions(builder, context);
         }
      });
   }
}
