package net.fabricmc.fabric.api.datagen.v1.recipe;

import net.minecraft.resources.Identifier;

public interface FabricRecipeOutput {
   default Identifier getRecipeIdentifier(Identifier recipeId) {
      return recipeId;
   }
}
