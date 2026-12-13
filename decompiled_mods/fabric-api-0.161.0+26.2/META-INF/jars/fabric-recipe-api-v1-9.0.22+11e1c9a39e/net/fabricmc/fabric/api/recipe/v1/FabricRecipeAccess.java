package net.fabricmc.fabric.api.recipe.v1;

import net.fabricmc.fabric.api.recipe.v1.sync.SynchronizedRecipes;
import net.fabricmc.fabric.impl.recipe.sync.SynchronizedRecipesImpl;

public interface FabricRecipeAccess {
   default SynchronizedRecipes getSynchronizedRecipes() {
      return SynchronizedRecipesImpl.EMPTY;
   }
}
