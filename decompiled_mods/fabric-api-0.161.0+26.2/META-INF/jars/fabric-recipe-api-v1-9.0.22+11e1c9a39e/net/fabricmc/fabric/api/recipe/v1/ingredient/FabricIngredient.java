package net.fabricmc.fabric.api.recipe.v1.ingredient;

import org.jspecify.annotations.Nullable;

public interface FabricIngredient {
   default @Nullable CustomIngredient getCustomIngredient() {
      return null;
   }

   default boolean requiresTesting() {
      return this.getCustomIngredient() != null && this.getCustomIngredient().requiresTesting();
   }
}
