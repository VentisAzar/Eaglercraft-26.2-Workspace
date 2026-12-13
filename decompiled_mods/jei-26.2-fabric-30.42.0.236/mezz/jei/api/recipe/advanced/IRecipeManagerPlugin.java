package mezz.jei.api.recipe.advanced;

import java.util.List;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.types.IRecipeType;

public interface IRecipeManagerPlugin {
   <V> List<IRecipeType<?>> getRecipeTypes(IFocus<V> var1);

   <T, V> List<T> getRecipes(IRecipeType<T> var1, IFocus<V> var2);

   <T> List<T> getRecipes(IRecipeType<T> var1);
}
