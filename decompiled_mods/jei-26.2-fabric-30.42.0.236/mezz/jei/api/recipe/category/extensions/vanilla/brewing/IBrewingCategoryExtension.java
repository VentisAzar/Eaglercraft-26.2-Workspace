package mezz.jei.api.recipe.category.extensions.vanilla.brewing;

import java.util.List;
import mezz.jei.api.recipe.vanilla.IJeiBrewingRecipe;
import mezz.jei.api.recipe.vanilla.IVanillaRecipeFactory;
import net.minecraft.util.context.ContextMap;

@FunctionalInterface
public interface IBrewingCategoryExtension<R> {
   List<IJeiBrewingRecipe> getBrewingRecipes(R var1, IVanillaRecipeFactory var2, ContextMap var3);
}
