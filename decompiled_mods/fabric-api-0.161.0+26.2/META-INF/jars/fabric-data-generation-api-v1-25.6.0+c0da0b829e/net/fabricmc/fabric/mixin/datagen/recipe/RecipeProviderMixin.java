package net.fabricmc.fabric.mixin.datagen.recipe;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.packs.VanillaRecipeProvider;
import net.minecraft.world.level.ItemLike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(RecipeProvider.class)
abstract class RecipeProviderMixin {
   @ModifyArg(
      method = "stonecutterResultFromBase(Lnet/minecraft/data/recipes/RecipeCategory;Lnet/minecraft/world/level/ItemLike;Lnet/minecraft/world/level/ItemLike;I)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/data/recipes/SingleItemRecipeBuilder;save(Lnet/minecraft/data/recipes/RecipeOutput;Ljava/lang/String;)V"
      ),
      index = 1
   )
   private String adjustId(String path, @Local(name = "result", argsOnly = true) ItemLike result) {
      return this instanceof VanillaRecipeProvider ? path : BuiltInRegistries.ITEM.getKey(result.asItem()).getNamespace() + ":" + path;
   }
}
