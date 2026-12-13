package mezz.jei.api.recipe;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.drawable.IScalableDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.ingredients.IIngredientSupplier;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.advanced.IRecipeButtonControllerFactory;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface IRecipeManager {
   <R> IRecipeLookup<R> createRecipeLookup(IRecipeType<R> var1);

   IRecipeCategoriesLookup createRecipeCategoryLookup();

   <T> IRecipeCategory<T> getRecipeCategory(IRecipeType<T> var1);

   @Deprecated(forRemoval = true, since = "20.0.0")
   IRecipeCatalystLookup createRecipeCatalystLookup(IRecipeType<?> var1);

   ICraftingStationLookup createCraftingStationLookup(IRecipeType<?> var1);

   <T> void hideRecipes(IRecipeType<T> var1, Collection<T> var2);

   <T> void unhideRecipes(IRecipeType<T> var1, Collection<T> var2);

   <T> void addRecipes(IRecipeType<T> var1, List<T> var2);

   void hideRecipeCategory(IRecipeType<?> var1);

   void unhideRecipeCategory(IRecipeType<?> var1);

   <T> IRecipeLayoutDrawable<T> createRecipeLayoutDrawableOrShowError(IRecipeCategory<T> var1, T var2, IFocusGroup var3);

   <T> Optional<IRecipeLayoutDrawable<T>> createRecipeLayoutDrawable(IRecipeCategory<T> var1, T var2, IFocusGroup var3);

   <T> Optional<IRecipeLayoutDrawable<T>> createRecipeLayoutDrawable(IRecipeCategory<T> var1, T var2, IFocusGroup var3, IScalableDrawable var4, int var5);

   @Deprecated(since = "30.32.0", forRemoval = true)
   IRecipeSlotDrawable createRecipeSlotDrawable(RecipeIngredientRole var1, List<Optional<ITypedIngredient<?>>> var2, Set<Integer> var3, int var4);

   <T> IIngredientSupplier getRecipeIngredients(IRecipeCategory<T> var1, T var2);

   <T> Optional<IRecipeType<T>> getRecipeType(Identifier var1, Class<? extends T> var2);

   Optional<IRecipeType<?>> getRecipeType(Identifier var1);

   List<IRecipeButtonControllerFactory> getRecipeButtonControllerFactories();
}
