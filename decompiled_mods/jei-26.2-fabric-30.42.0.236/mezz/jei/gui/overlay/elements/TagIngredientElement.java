package mezz.jei.gui.overlay.elements;

import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.stream.Stream;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.runtime.IRecipesGui;
import mezz.jei.common.recipes.TagRecipeUtil;
import mezz.jei.gui.util.FocusUtil;
import net.minecraft.tags.TagKey;

public class TagIngredientElement<T> extends IngredientElement<T> {
   private final TagKey<?> tagKey;
   private final IRecipeManager recipeManager;
   private final BooleanSupplier isRecipeCyclingPaused;

   public TagIngredientElement(ITypedIngredient<T> ingredient, TagKey<?> tagKey, IRecipeManager recipeManager, BooleanSupplier isRecipeCyclingPaused) {
      super(ingredient);
      this.tagKey = tagKey;
      this.recipeManager = recipeManager;
      this.isRecipeCyclingPaused = isRecipeCyclingPaused;
   }

   @Override
   public void show(IRecipesGui recipesGui, FocusUtil focusUtil, List<RecipeIngredientRole> roles) {
      if (this.isRecipeCyclingPaused.getAsBoolean() || !roles.contains(RecipeIngredientRole.OUTPUT) || !this.showTagRecipe(recipesGui)) {
         super.show(recipesGui, focusUtil, roles);
      }
   }

   private boolean showTagRecipe(IRecipesGui recipesGui) {
      return this.recipeManager
         .getRecipeType(TagRecipeUtil.getRecipeTypeUid(this.tagKey))
         .map(recipeType -> this.showTagRecipe(recipesGui, (IRecipeType<?>)recipeType))
         .orElse(false);
   }

   private <R> boolean showTagRecipe(IRecipesGui recipesGui, IRecipeType<R> recipeType) {
      boolean categoryVisible = this.recipeManager.createRecipeCategoryLookup().limitTypes(List.of(recipeType)).get().findAny().isPresent();
      if (!categoryVisible) {
         return false;
      }

      IRecipeCategory<R> recipeCategory = this.recipeManager.getRecipeCategory(recipeType);
      Optional<R> recipe = findTagRecipe(this.tagKey, recipeCategory, this.recipeManager.createRecipeLookup(recipeType).get());
      return recipe.<Boolean>map(r -> {
         recipesGui.showRecipes(recipeCategory, List.of((R)r), List.of());
         return true;
      }).orElse(false);
   }

   static <R> Optional<R> findTagRecipe(TagKey<?> tagKey, IRecipeCategory<R> recipeCategory, Stream<R> recipes) {
      return recipes.filter(recipe -> tagKey.location().equals(recipeCategory.getIdentifier((R)recipe))).findFirst();
   }
}
