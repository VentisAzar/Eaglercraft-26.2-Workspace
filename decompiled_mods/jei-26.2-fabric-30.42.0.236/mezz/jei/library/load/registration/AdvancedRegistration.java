package mezz.jei.library.load.registration;

import com.google.common.collect.ImmutableListMultimap;
import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.advanced.IRecipeButtonControllerFactory;
import mezz.jei.api.recipe.advanced.IRecipeManagerPlugin;
import mezz.jei.api.recipe.advanced.IRecipeManagerPluginHelper;
import mezz.jei.api.recipe.advanced.ISimpleRecipeManagerPlugin;
import mezz.jei.api.recipe.category.extensions.IRecipeCategoryDecorator;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IAdvancedRegistration;
import mezz.jei.api.runtime.IJeiFeatures;
import mezz.jei.common.collect.ListMultiMap;
import mezz.jei.common.util.ErrorUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Unmodifiable;

public class AdvancedRegistration implements IAdvancedRegistration {
   private static final Logger LOGGER = LogManager.getLogger();
   private final List<IRecipeManagerPlugin> recipeManagerPlugins = new ArrayList<>();
   private final ListMultiMap<IRecipeType<?>, IRecipeCategoryDecorator<?>> recipeCategoryDecorators = new ListMultiMap<>();
   private final List<IRecipeButtonControllerFactory> recipeButtonControllerFactories = new ArrayList<>();
   private final IJeiHelpers jeiHelpers;
   private final IJeiFeatures jeiFeatures;
   private final IRecipeManagerPluginHelper pluginHelper;

   public AdvancedRegistration(IJeiHelpers jeiHelpers, IJeiFeatures jeiFeatures, IRecipeManagerPluginHelper pluginHelper) {
      this.jeiHelpers = jeiHelpers;
      this.jeiFeatures = jeiFeatures;
      this.pluginHelper = pluginHelper;
   }

   @Override
   public void addRecipeManagerPlugin(IRecipeManagerPlugin recipeManagerPlugin) {
      ErrorUtil.checkNotNull(recipeManagerPlugin, "recipeManagerPlugin");
      LOGGER.info("Added recipe manager plugin: {}", recipeManagerPlugin.getClass());
      this.recipeManagerPlugins.add(recipeManagerPlugin);
   }

   @Override
   public <T> void addSimpleRecipeManagerPlugin(IRecipeType<T> recipeType, ISimpleRecipeManagerPlugin<T> recipeManagerPlugin) {
      ErrorUtil.checkNotNull(recipeType, "recipeType");
      ErrorUtil.checkNotNull(recipeManagerPlugin, "recipeManagerPlugin");
      SingleTypeRecipeManagerPluginAdapter<T> adapter = new SingleTypeRecipeManagerPluginAdapter<>(this.pluginHelper, recipeType, recipeManagerPlugin);
      LOGGER.info("Added typed recipe manager plugin: {}", recipeManagerPlugin.getClass());
      this.recipeManagerPlugins.add(adapter);
   }

   @Override
   public <T> void addRecipeCategoryDecorator(IRecipeType<T> recipeType, IRecipeCategoryDecorator<T> decorator) {
      ErrorUtil.checkNotNull(recipeType, "recipeType");
      ErrorUtil.checkNotNull(decorator, "decorator");
      LOGGER.info("Added recipe category decorator: {} for recipe type: {}", decorator.getClass(), recipeType.getUid());
      this.recipeCategoryDecorators.put(recipeType, decorator);
   }

   @Override
   public void addRecipeButtonFactory(IRecipeButtonControllerFactory recipeButtonControllerFactory) {
      this.recipeButtonControllerFactories.add(recipeButtonControllerFactory);
   }

   @Override
   public IJeiHelpers getJeiHelpers() {
      return this.jeiHelpers;
   }

   @Deprecated(forRemoval = true, since = "30.14.0")
   @Override
   public IJeiFeatures getJeiFeatures() {
      return this.jeiFeatures;
   }

   @Override
   public IRecipeManagerPluginHelper getRecipeManagerPluginHelper() {
      return this.pluginHelper;
   }

   public @Unmodifiable List<IRecipeManagerPlugin> getRecipeManagerPlugins() {
      return List.copyOf(this.recipeManagerPlugins);
   }

   public @Unmodifiable List<IRecipeButtonControllerFactory> getRecipeButtonControllerFactories() {
      return List.copyOf(this.recipeButtonControllerFactories);
   }

   public @Unmodifiable ImmutableListMultimap<IRecipeType<?>, IRecipeCategoryDecorator<?>> getRecipeCategoryDecorators() {
      return this.recipeCategoryDecorators.toImmutable();
   }
}
