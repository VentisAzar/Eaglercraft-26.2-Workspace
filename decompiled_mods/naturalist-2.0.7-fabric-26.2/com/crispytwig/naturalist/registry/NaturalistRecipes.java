package com.crispytwig.naturalist.registry;

import com.crispytwig.naturalist.platform.registry.DeferredHolder;
import com.crispytwig.naturalist.platform.registry.DeferredRegister;
import com.crispytwig.naturalist.world.item.crafting.BugNetInteractionRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public class NaturalistRecipes {
   public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(BuiltInRegistries.RECIPE_TYPE, "naturalist");
   public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER, "naturalist");
   public static final DeferredHolder<RecipeType<?>, RecipeType<BugNetInteractionRecipe>> BUG_NET = RECIPE_TYPES.register(
      "net", () -> new RecipeType<BugNetInteractionRecipe>() {
         @Override
         public String toString() {
            return "naturalist:net";
         }
      }
   );
   public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<BugNetInteractionRecipe>> BUG_NET_SERIALIZER = RECIPE_SERIALIZERS.register(
      "net", () -> BugNetInteractionRecipe.SERIALIZER
   );
}
