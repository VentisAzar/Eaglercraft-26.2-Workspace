package mezz.jei.api.recipe.advanced;

import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.types.IRecipeType;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface IRecipeManagerPluginHelper {
   boolean isCraftingStation(IRecipeType<?> var1, IFocus<?> var2);

   @Deprecated(forRemoval = true, since = "20.0.0")
   default boolean isRecipeCatalyst(IRecipeType<?> recipeType, IFocus<?> focus) {
      return this.isCraftingStation(recipeType, focus);
   }
}
