package mezz.jei.gui.recipes.lookups;

import com.google.common.base.Preconditions;
import java.util.Collections;
import java.util.List;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.common.transfer.RecipeTransferService;
import mezz.jei.common.util.MathUtil;
import mezz.jei.gui.recipes.RecipeGuiScrollState;
import mezz.jei.gui.recipes.RecipeSortUtil;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.Nullable;

public class IngredientLookupState implements ILookupState {
   private final IRecipeManager recipeManager;
   private final IFocusGroup focuses;
   private final @Unmodifiable List<IRecipeCategory<?>> recipeCategories;
   private int recipeCategoryIndex = 0;
   private int recipeIndex = 0;
   private int recipesPerPage = 1;
   private final RecipeGuiScrollState scrollState = new RecipeGuiScrollState();
   private @Nullable IFocusedRecipes<?> focusedRecipes;

   public static ILookupState create(
      IRecipeManager recipeManager, IFocusGroup focusGroup, List<IRecipeCategory<?>> recipeCategories, RecipeTransferService recipeTransferService
   ) {
      recipeCategories = RecipeSortUtil.sortRecipeCategories(recipeCategories, recipeTransferService);
      return new IngredientLookupState(recipeManager, focusGroup, recipeCategories);
   }

   private IngredientLookupState(IRecipeManager recipeManager, IFocusGroup focuses, List<IRecipeCategory<?>> recipeCategories) {
      this.recipeManager = recipeManager;
      this.focuses = focuses;
      this.recipeCategories = Collections.unmodifiableList(recipeCategories);
   }

   @Override
   public IFocusGroup getFocuses() {
      return this.focuses;
   }

   @Override
   public @Unmodifiable List<IRecipeCategory<?>> getRecipeCategories() {
      return this.recipeCategories;
   }

   public int getRecipeCategoryIndex() {
      return this.recipeCategoryIndex;
   }

   @Override
   public boolean moveToRecipeCategory(IRecipeCategory<?> recipeCategory) {
      int recipeCategoryIndex = this.recipeCategories.indexOf(recipeCategory);
      if (recipeCategoryIndex >= 0) {
         this.moveToRecipeCategoryIndex(recipeCategoryIndex);
         return true;
      } else {
         return false;
      }
   }

   private boolean moveToRecipeCategoryIndex(int recipeCategoryIndex) {
      Preconditions.checkArgument(recipeCategoryIndex >= 0, "Recipe category index cannot be negative.");
      if (this.recipeCategoryIndex != recipeCategoryIndex) {
         this.recipeCategoryIndex = recipeCategoryIndex;
         this.recipeIndex = 0;
         this.focusedRecipes = null;
         this.scrollState.scrollToRecipe(0);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean nextRecipeCategory() {
      int recipesTypesCount = this.getRecipeCategories().size();
      return this.moveToRecipeCategoryIndex((this.getRecipeCategoryIndex() + 1) % recipesTypesCount);
   }

   @Override
   public boolean previousRecipeCategory() {
      int recipesTypesCount = this.getRecipeCategories().size();
      return this.moveToRecipeCategoryIndex((recipesTypesCount + this.getRecipeCategoryIndex() - 1) % recipesTypesCount);
   }

   @Override
   public void goToFirstPage() {
      this.recipeIndex = 0;
      this.scrollState.scrollToRecipe(0);
   }

   @Override
   public boolean nextPage() {
      int originalIndex = this.recipeIndex - this.recipeIndex % this.recipesPerPage;
      int recipeCount = this.recipeCount();
      this.recipeIndex = originalIndex + this.recipesPerPage;
      if (this.recipeIndex >= recipeCount) {
         this.recipeIndex = 0;
      }

      return this.recipeIndex != originalIndex;
   }

   @Override
   public boolean previousPage() {
      int originalIndex = this.recipeIndex - this.recipeIndex % this.recipesPerPage;
      this.recipeIndex = originalIndex - this.recipesPerPage;
      if (this.recipeIndex < 0) {
         int pageCount = this.pageCount();
         this.recipeIndex = (pageCount - 1) * this.recipesPerPage;
      }

      return this.recipeIndex != originalIndex;
   }

   public int recipeCount() {
      return this.getFocusedRecipes().getRecipes().size();
   }

   @Override
   public int pageCount() {
      int recipeCount = this.recipeCount();
      return recipeCount <= 1 ? 1 : MathUtil.divideCeil(recipeCount, this.recipesPerPage);
   }

   @Override
   public RecipeGuiScrollState getScrollState() {
      return this.scrollState;
   }

   @Override
   public void setRecipeIndex(int recipeIndex) {
      this.recipeIndex = recipeIndex;
   }

   @Override
   public int getRecipeIndex() {
      return this.recipeIndex;
   }

   @Override
   public int getRecipesPerPage() {
      return this.recipesPerPage;
   }

   @Override
   public void setRecipesPerPage(int recipesPerPage) {
      this.recipesPerPage = recipesPerPage;
   }

   @Override
   public IFocusedRecipes<?> getFocusedRecipes() {
      if (this.focusedRecipes == null) {
         IRecipeCategory<?> recipeCategory = this.recipeCategories.get(this.recipeCategoryIndex);
         this.focusedRecipes = FocusedRecipes.create(this.focuses, this.recipeManager, recipeCategory);
      }

      return this.focusedRecipes;
   }
}
