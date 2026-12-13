package mezz.jei.api.registration;

import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.advanced.IRecipeButtonControllerFactory;
import mezz.jei.api.recipe.advanced.IRecipeManagerPlugin;
import mezz.jei.api.recipe.advanced.IRecipeManagerPluginHelper;
import mezz.jei.api.recipe.advanced.ISimpleRecipeManagerPlugin;
import mezz.jei.api.recipe.category.extensions.IRecipeCategoryDecorator;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.runtime.IJeiFeatures;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface IAdvancedRegistration {
   IJeiHelpers getJeiHelpers();

   IRecipeManagerPluginHelper getRecipeManagerPluginHelper();

   void addRecipeManagerPlugin(IRecipeManagerPlugin var1);

   <T> void addSimpleRecipeManagerPlugin(IRecipeType<T> var1, ISimpleRecipeManagerPlugin<T> var2);

   @Deprecated(forRemoval = true, since = "20.0.0")
   default <T> void addTypedRecipeManagerPlugin(IRecipeType<T> recipeType, ISimpleRecipeManagerPlugin<T> recipeManagerPlugin) {
      this.addSimpleRecipeManagerPlugin(recipeType, recipeManagerPlugin);
   }

   <T> void addRecipeCategoryDecorator(IRecipeType<T> var1, IRecipeCategoryDecorator<T> var2);

   void addRecipeButtonFactory(IRecipeButtonControllerFactory var1);

   @Deprecated(forRemoval = true, since = "30.14.0")
   IJeiFeatures getJeiFeatures();
}
