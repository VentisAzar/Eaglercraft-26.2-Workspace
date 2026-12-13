package mezz.jei.library.recipes;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableListMultimap;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.drawable.IScalableDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.ingredients.IIngredientSupplier;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.ICraftingStationLookup;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.IRecipeCatalystLookup;
import mezz.jei.api.recipe.IRecipeCategoriesLookup;
import mezz.jei.api.recipe.IRecipeLookup;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.advanced.IRecipeButtonControllerFactory;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.category.extensions.IRecipeCategoryDecorator;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.common.Internal;
import mezz.jei.common.gui.RecipeLayoutDrawableErrored;
import mezz.jei.common.gui.elements.DrawableBlank;
import mezz.jei.common.recipes.IRecipeVisibility;
import mezz.jei.common.util.ErrorUtil;
import mezz.jei.library.focus.FocusGroup;
import mezz.jei.library.gui.ingredients.CycleTimer;
import mezz.jei.library.gui.recipes.RecipeLayout;
import mezz.jei.library.gui.recipes.layout.builder.RecipeSlotBuilder;
import mezz.jei.library.ingredients.IIngredientManagerInternal;
import mezz.jei.library.util.IngredientSupplierHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextMap;
import org.jetbrains.annotations.Unmodifiable;

public class RecipeManager implements IRecipeManager, IRecipeVisibility {
   private final RecipeManagerInternal internal;
   private final IIngredientManagerInternal ingredientManager;
   private final ImmutableListMultimap<IRecipeType<?>, IRecipeCategoryDecorator<?>> recipeCategoryDecorators;
   private final List<IRecipeButtonControllerFactory> recipeButtonControllerFactories;
   private final ContextMap contextMap;

   public RecipeManager(
      RecipeManagerInternal internal,
      IIngredientManagerInternal ingredientManager,
      ImmutableListMultimap<IRecipeType<?>, IRecipeCategoryDecorator<?>> recipeCategoryDecorators,
      List<IRecipeButtonControllerFactory> recipeButtonControllerFactories,
      ContextMap contextMap
   ) {
      this.internal = internal;
      this.ingredientManager = ingredientManager;
      this.recipeCategoryDecorators = recipeCategoryDecorators;
      this.recipeButtonControllerFactories = recipeButtonControllerFactories;
      this.contextMap = contextMap;
   }

   public void onRuntimeStopped() {
      this.internal.onRuntimeStopped();
   }

   @Override
   public <R> IRecipeLookup<R> createRecipeLookup(IRecipeType<R> recipeType) {
      ErrorUtil.checkNotNull(recipeType, "recipeType");
      return new RecipeLookup<>(recipeType, this.internal, this.ingredientManager);
   }

   @Override
   public <T> boolean isRecipeVisible(IRecipeCategory<T> recipeCategory, T recipe, IFocusGroup focuses) {
      return this.internal.isRecipeVisible(recipeCategory, recipe, focuses);
   }

   @Override
   public IRecipeCategoriesLookup createRecipeCategoryLookup() {
      return new RecipeCategoriesLookup(this.internal, this.ingredientManager);
   }

   @Override
   public <T> IRecipeCategory<T> getRecipeCategory(IRecipeType<T> recipeType) {
      return this.internal.getRecipeCategory(recipeType);
   }

   @Override
   public IRecipeCatalystLookup createRecipeCatalystLookup(IRecipeType<?> recipeType) {
      return new CraftingStationLookup(recipeType, this.internal);
   }

   @Override
   public ICraftingStationLookup createCraftingStationLookup(IRecipeType<?> recipeType) {
      return new CraftingStationLookup(recipeType, this.internal);
   }

   @Override
   public <T> void addRecipes(IRecipeType<T> recipeType, List<T> recipes) {
      ErrorUtil.checkNotNull(recipeType, "recipeType");
      ErrorUtil.checkNotNull(recipes, "recipes");
      ErrorUtil.validateRecipes(recipeType, recipes);
      ErrorUtil.assertMainThread();
      this.internal.addRecipes(recipeType, recipes, this.contextMap);
   }

   private <T> @Unmodifiable List<IRecipeCategoryDecorator<T>> getRecipeCategoryDecorators(IRecipeType<T> recipeType) {
      ImmutableList<IRecipeCategoryDecorator<?>> decorators = this.recipeCategoryDecorators.get(recipeType);
      return (List<IRecipeCategoryDecorator<T>>)decorators;
   }

   @Override
   public <T> IRecipeLayoutDrawable<T> createRecipeLayoutDrawableOrShowError(IRecipeCategory<T> recipeCategory, T recipe, IFocusGroup focusGroup) {
      ErrorUtil.checkNotNull(recipeCategory, "recipeCategory");
      ErrorUtil.checkNotNull(recipe, "recipe");
      ErrorUtil.checkNotNull(focusGroup, "focusGroup");
      IRecipeType<T> recipeType = recipeCategory.getRecipeType();
      Collection<IRecipeCategoryDecorator<T>> decorators = this.getRecipeCategoryDecorators(recipeType);
      IScalableDrawable recipeBackground;
      int borderPadding;
      if (recipeCategory.needsRecipeBorder()) {
         recipeBackground = Internal.getTextures().getRecipeBackground();
         borderPadding = 4;
      } else {
         recipeBackground = DrawableBlank.EMPTY;
         borderPadding = 0;
      }

      IFocusGroup checkedFocusGroup = FocusGroup.checkOne(focusGroup, this.ingredientManager);
      return RecipeLayout.create(
            recipeCategory, decorators, recipe, checkedFocusGroup, this.ingredientManager, recipeBackground, borderPadding, this.contextMap
         )
         .orElseGet(() -> new RecipeLayoutDrawableErrored<>(recipeCategory, recipe, recipeBackground, borderPadding));
   }

   @Override
   public <T> Optional<IRecipeLayoutDrawable<T>> createRecipeLayoutDrawable(IRecipeCategory<T> recipeCategory, T recipe, IFocusGroup focusGroup) {
      ErrorUtil.checkNotNull(recipeCategory, "recipeCategory");
      ErrorUtil.checkNotNull(recipe, "recipe");
      ErrorUtil.checkNotNull(focusGroup, "focusGroup");
      IRecipeType<T> recipeType = recipeCategory.getRecipeType();
      Collection<IRecipeCategoryDecorator<T>> decorators = this.getRecipeCategoryDecorators(recipeType);
      IScalableDrawable recipeBackground;
      int borderPadding;
      if (recipeCategory.needsRecipeBorder()) {
         recipeBackground = Internal.getTextures().getRecipeBackground();
         borderPadding = 4;
      } else {
         recipeBackground = DrawableBlank.EMPTY;
         borderPadding = 0;
      }

      IFocusGroup checkedFocusGroup = FocusGroup.checkOne(focusGroup, this.ingredientManager);
      return RecipeLayout.create(
         recipeCategory, decorators, recipe, checkedFocusGroup, this.ingredientManager, recipeBackground, borderPadding, this.contextMap
      );
   }

   @Override
   public <T> Optional<IRecipeLayoutDrawable<T>> createRecipeLayoutDrawable(
      IRecipeCategory<T> recipeCategory, T recipe, IFocusGroup focusGroup, IScalableDrawable background, int borderSize
   ) {
      ErrorUtil.checkNotNull(recipeCategory, "recipeCategory");
      ErrorUtil.checkNotNull(recipe, "recipe");
      ErrorUtil.checkNotNull(focusGroup, "focusGroup");
      ErrorUtil.checkNotNull(background, "background");
      IRecipeType<T> recipeType = recipeCategory.getRecipeType();
      Collection<IRecipeCategoryDecorator<T>> decorators = this.getRecipeCategoryDecorators(recipeType);
      IFocusGroup checkedFocusGroup = FocusGroup.checkOne(focusGroup, this.ingredientManager);
      return RecipeLayout.create(recipeCategory, decorators, recipe, checkedFocusGroup, this.ingredientManager, background, borderSize, this.contextMap);
   }

   @Deprecated(since = "30.32.0", forRemoval = true)
   @Override
   public IRecipeSlotDrawable createRecipeSlotDrawable(
      RecipeIngredientRole role, List<Optional<ITypedIngredient<?>>> ingredients, Set<Integer> focusedIngredients, int ingredientCycleOffset
   ) {
      RecipeSlotBuilder builder = new RecipeSlotBuilder(this.ingredientManager, this.contextMap, 0, role);
      builder.addOptionalTypedIngredients(ingredients);
      CycleTimer cycleTimer = CycleTimer.create(ingredientCycleOffset);
      return builder.build(focusedIngredients, FocusGroup.EMPTY, cycleTimer).second();
   }

   @Override
   public <T> IIngredientSupplier getRecipeIngredients(IRecipeCategory<T> recipeCategory, T recipe) {
      return IngredientSupplierHelper.getIngredientSupplier(recipe, recipeCategory, this.ingredientManager, this.contextMap);
   }

   @Override
   public <T> void hideRecipes(IRecipeType<T> recipeType, Collection<T> recipes) {
      ErrorUtil.checkNotNull(recipes, "recipe");
      ErrorUtil.checkNotNull(recipeType, "recipeType");
      ErrorUtil.validateRecipes(recipeType, recipes);
      ErrorUtil.assertMainThread();
      this.internal.hideRecipes(recipeType, recipes);
   }

   @Override
   public <T> void unhideRecipes(IRecipeType<T> recipeType, Collection<T> recipes) {
      ErrorUtil.checkNotNull(recipes, "recipe");
      ErrorUtil.checkNotNull(recipeType, "recipeType");
      ErrorUtil.validateRecipes(recipeType, recipes);
      ErrorUtil.assertMainThread();
      this.internal.unhideRecipes(recipeType, recipes);
   }

   @Override
   public void hideRecipeCategory(IRecipeType<?> recipeType) {
      ErrorUtil.checkNotNull(recipeType, "recipeType");
      ErrorUtil.assertMainThread();
      this.internal.hideRecipeCategory(recipeType);
   }

   @Override
   public void unhideRecipeCategory(IRecipeType<?> recipeType) {
      ErrorUtil.checkNotNull(recipeType, "recipeType");
      ErrorUtil.assertMainThread();
      this.internal.unhideRecipeCategory(recipeType);
   }

   @Override
   public <T> Optional<IRecipeType<T>> getRecipeType(Identifier recipeUid, Class<? extends T> recipeClass) {
      return this.internal.getRecipeType(recipeUid, recipeClass);
   }

   @Override
   public Optional<IRecipeType<?>> getRecipeType(Identifier recipeUid) {
      return this.internal.getRecipeType(recipeUid);
   }

   @Override
   public List<IRecipeButtonControllerFactory> getRecipeButtonControllerFactories() {
      return this.recipeButtonControllerFactories;
   }
}
