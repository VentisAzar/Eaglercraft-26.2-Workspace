package mezz.jei.library.recipes;

import com.google.common.collect.ImmutableListMultimap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.advanced.IRecipeManagerPlugin;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.runtime.IIngredientVisibility;
import mezz.jei.common.util.ErrorUtil;
import mezz.jei.library.config.RecipeCategorySortingConfig;
import mezz.jei.library.ingredients.IIngredientManagerInternal;
import mezz.jei.library.ingredients.RecipeIngredientSupplier;
import mezz.jei.library.ingredients.SimpleIngredientAcceptor;
import mezz.jei.library.recipes.collect.RecipeIngredientRoleMap;
import mezz.jei.library.recipes.collect.RecipeTypeData;
import mezz.jei.library.recipes.collect.RecipeTypeDataMap;
import mezz.jei.library.util.IngredientSupplierHelper;
import mezz.jei.library.util.RecipeDebugUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextMap;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.Nullable;

public class RecipeManagerInternal implements IIngredientVisibility.IListener {
   private static final Logger LOGGER = LogManager.getLogger();
   private final @Unmodifiable List<IRecipeCategory<?>> recipeCategories;
   private final IIngredientManagerInternal ingredientManager;
   private final ContextMap contextMap;
   private final RecipeTypeDataMap recipeTypeDataMap;
   private final Comparator<IRecipeCategory<?>> recipeCategoryComparator;
   private final EnumMap<RecipeIngredientRole, RecipeIngredientRoleMap> recipeIngredientRoleMaps;
   private final PluginManager pluginManager;
   private final Set<IRecipeType<?>> hiddenRecipeTypes = new HashSet<>();
   private final IIngredientVisibility ingredientVisibility;
   private final RecipeCategorySortingConfig recipeCategorySortingConfig;
   private final List<IRecipeType<?>> recipeTypes;
   private final Runnable removeRecipeCategorySortingConfigChangeListener;
   private @Nullable @Unmodifiable List<IRecipeCategory<?>> recipeCategoriesVisibleCache = null;

   public RecipeManagerInternal(
      List<IRecipeCategory<?>> recipeCategories,
      ImmutableListMultimap<IRecipeType<?>, Consumer<IIngredientAcceptor<?>>> craftingStations,
      IIngredientManagerInternal ingredientManager,
      ContextMap contextMap,
      RecipeCategorySortingConfig recipeCategorySortingConfig,
      IIngredientVisibility ingredientVisibility
   ) {
      ErrorUtil.checkNotEmpty(recipeCategories, "recipeCategories");
      this.ingredientManager = ingredientManager;
      this.contextMap = contextMap;
      this.ingredientVisibility = ingredientVisibility;
      this.ingredientVisibility.registerListener(this);
      this.recipeCategorySortingConfig = recipeCategorySortingConfig;
      this.removeRecipeCategorySortingConfigChangeListener = this.recipeCategorySortingConfig.addChangeListener(this::onRecipeCategorySortingConfigChanged);
      this.recipeTypes = recipeCategories.stream().map(IRecipeCategory::getRecipeType).toList();
      Comparator<IRecipeType<?>> recipeTypeComparator = recipeCategorySortingConfig.getComparator(this.recipeTypes);
      this.recipeIngredientRoleMaps = new EnumMap<>(RecipeIngredientRole.class);

      for (RecipeIngredientRole role : RecipeIngredientRole.values()) {
         RecipeIngredientRoleMap recipeIngredientRoleMap = new RecipeIngredientRoleMap(recipeTypeComparator, ingredientManager, role);
         this.recipeIngredientRoleMaps.put(role, recipeIngredientRoleMap);
      }

      this.recipeCategoryComparator = Comparator.comparing(IRecipeCategory::getRecipeType, recipeTypeComparator);
      this.recipeCategories = recipeCategories.stream().sorted(this.recipeCategoryComparator).toList();
      RecipeIngredientRoleMap craftingStationRoleMap = this.recipeIngredientRoleMaps.get(RecipeIngredientRole.CRAFTING_STATION);
      CraftingStationBuilder craftingStationBuilder = new CraftingStationBuilder(craftingStationRoleMap);

      for (IRecipeCategory<?> recipeCategory : recipeCategories) {
         IRecipeType<?> recipeType = recipeCategory.getRecipeType();
         List<Consumer<IIngredientAcceptor<?>>> categoryCraftingStations = craftingStations.get(recipeType);
         craftingStationBuilder.addCategoryCraftingStations(recipeCategory, categoryCraftingStations, this::resolveCraftingStation);
      }

      ImmutableListMultimap<IRecipeCategory<?>, Consumer<IIngredientAcceptor<?>>> craftingStationMap = craftingStationBuilder.build();
      this.recipeTypeDataMap = new RecipeTypeDataMap(recipeCategories, craftingStationMap);
      IRecipeManagerPlugin internalRecipeManagerPlugin = new InternalRecipeManagerPlugin(
         ingredientManager, this.recipeTypeDataMap, this.recipeIngredientRoleMaps
      );
      this.pluginManager = new PluginManager(internalRecipeManagerPlugin);
   }

   public void addPlugins(List<IRecipeManagerPlugin> plugins) {
      this.pluginManager.addAll(plugins);
   }

   public <T> void addRecipes(IRecipeType<T> recipeType, List<T> recipes, ContextMap contextMap) {
      LOGGER.debug("Adding recipes: {}", recipeType);
      RecipeTypeData<T> recipeTypeData = this.recipeTypeDataMap.get(recipeType);
      IRecipeCategory<T> recipeCategory = recipeTypeData.getRecipeCategory();
      Set<T> hiddenRecipes = recipeTypeData.getHiddenRecipes();
      List<T> addedRecipes = new ArrayList<>(recipes.size());

      for (T recipe : recipes) {
         RecipeIngredientSupplier ingredientSupplier = this.addRecipe(recipeCategory, recipe, hiddenRecipes, contextMap);
         if (ingredientSupplier != null) {
            addedRecipes.add(recipe);
            recipeTypeData.addFocusLinks(recipe, ingredientSupplier.getFocusLinks());
         }
      }

      if (!addedRecipes.isEmpty()) {
         recipeTypeData.addRecipes(addedRecipes);
         this.recipeCategoriesVisibleCache = null;
      }
   }

   private <T> @Nullable RecipeIngredientSupplier addRecipe(IRecipeCategory<T> recipeCategory, T recipe, Set<T> hiddenRecipes, ContextMap contextMap) {
      IRecipeType<T> recipeType = recipeCategory.getRecipeType();
      if (hiddenRecipes.contains(recipe)) {
         if (LOGGER.isDebugEnabled()) {
            String recipeInfo = RecipeDebugUtil.getDebugInfoFromRecipe(recipe, recipeCategory, this.ingredientManager, contextMap);
            LOGGER.debug("Recipe not added because it is hidden: {}", recipeInfo);
         }

         return null;
      } else if (!recipeCategory.isHandled(recipe)) {
         if (LOGGER.isDebugEnabled()) {
            String recipeInfo = RecipeDebugUtil.getDebugInfoFromRecipe(recipe, recipeCategory, this.ingredientManager, contextMap);
            LOGGER.debug("Recipe not added because the recipe category cannot handle it: {}", recipeInfo);
         }

         return null;
      } else {
         RecipeIngredientSupplier ingredientSupplier = IngredientSupplierHelper.getIngredientSupplier(
            recipe, recipeCategory, this.ingredientManager, contextMap
         );

         try {
            for (RecipeIngredientRoleMap recipeIngredientRoleMap : this.recipeIngredientRoleMaps.values()) {
               recipeIngredientRoleMap.addRecipe(recipeType, recipe, ingredientSupplier);
            }

            return ingredientSupplier;
         } catch (RuntimeException | LinkageError e) {
            String recipeInfo = RecipeDebugUtil.getDebugInfoFromRecipe(recipe, recipeCategory, this.ingredientManager, contextMap);
            LOGGER.error("Found a broken recipe, failed to addRecipe: {}\n", recipeInfo, e);
            return null;
         }
      }
   }

   public boolean isCategoryHidden(IRecipeCategory<?> recipeCategory, IFocusGroup focuses) {
      IRecipeType<?> recipeType = recipeCategory.getRecipeType();
      if (this.isRecipeTypeHidden(recipeType)) {
         return true;
      }

      if (this.hasCraftingStations(recipeType, true) && !this.hasCraftingStations(recipeType, false)) {
         return true;
      }

      Stream<?> visibleRecipes = this.getRecipesStream(recipeType, focuses, false);
      return visibleRecipes.findAny().isEmpty();
   }

   private boolean hasCraftingStations(IRecipeType<?> recipeType, boolean includeHidden) {
      return this.getCraftingStations(recipeType, includeHidden).findAny().isPresent();
   }

   public Stream<IRecipeCategory<?>> getRecipeCategoriesForTypes(Collection<IRecipeType<?>> recipeTypes, IFocusGroup focuses, boolean includeHidden) {
      List<IRecipeCategory<?>> recipeCategories = recipeTypes.stream().map(this.recipeTypeDataMap::get).map(RecipeTypeData::getRecipeCategory).toList();
      return this.getRecipeCategoriesCached(recipeCategories, focuses, includeHidden);
   }

   public <T> IRecipeCategory<T> getRecipeCategory(IRecipeType<T> recipeType) {
      RecipeTypeData<T> value = this.recipeTypeDataMap.get(recipeType);
      return value.getRecipeCategory();
   }

   private Stream<IRecipeCategory<?>> getRecipeCategoriesCached(Collection<IRecipeCategory<?>> recipeCategories, IFocusGroup focuses, boolean includeHidden) {
      if (recipeCategories.isEmpty() && focuses.isEmpty() && !includeHidden) {
         if (this.recipeCategoriesVisibleCache == null) {
            this.recipeCategoriesVisibleCache = this.getRecipeCategoriesUncached(recipeCategories, focuses, false).toList();
         }

         return this.recipeCategoriesVisibleCache.stream();
      } else {
         return this.getRecipeCategoriesUncached(recipeCategories, focuses, includeHidden);
      }
   }

   private Stream<IRecipeCategory<?>> getRecipeCategoriesUncached(Collection<IRecipeCategory<?>> recipeCategories, IFocusGroup focuses, boolean includeHidden) {
      Stream<IRecipeCategory<?>> categoryStream;
      if (focuses.isEmpty()) {
         if (recipeCategories.isEmpty()) {
            categoryStream = this.recipeCategories.stream();
         } else {
            categoryStream = recipeCategories.stream().distinct();
         }
      } else {
         categoryStream = this.pluginManager.getRecipeTypes(focuses).map(this.recipeTypeDataMap::get).map(RecipeTypeData::getRecipeCategory);
         if (!recipeCategories.isEmpty()) {
            categoryStream = categoryStream.filter(recipeCategories::contains);
         }
      }

      if (!includeHidden) {
         categoryStream = categoryStream.filter(c -> !this.isCategoryHidden((IRecipeCategory<?>)c, focuses));
      }

      return categoryStream.sorted(this.recipeCategoryComparator);
   }

   public <T> Stream<T> getRecipesStream(IRecipeType<T> recipeType, IFocusGroup focuses, boolean includeHidden) {
      if (!includeHidden && this.isRecipeTypeHidden(recipeType)) {
         return Stream.empty();
      }

      RecipeTypeData<T> recipeTypeData = this.recipeTypeDataMap.get(recipeType);
      Stream<T> recipes = this.pluginManager.getRecipes(recipeType, recipeTypeData, focuses, includeHidden);
      if (!includeHidden) {
         recipes = recipes.filter(recipe -> this.isRecipeVisible(recipeTypeData, (T)recipe, focuses));
      }

      return recipes;
   }

   public <T> boolean isRecipeVisible(IRecipeCategory<T> recipeCategory, T recipe, IFocusGroup focuses) {
      RecipeTypeData<T> recipeTypeData = this.recipeTypeDataMap.get(recipeCategory.getRecipeType());
      return recipeTypeData.getHiddenRecipes().contains(recipe) ? false : this.isRecipeVisible(recipeTypeData, recipe, focuses);
   }

   private <T> boolean isRecipeVisible(RecipeTypeData<T> recipeTypeData, T recipe, IFocusGroup focuses) {
      for (RecipeIngredientSupplier.FocusLink focusLink : this.getFocusLinks(recipeTypeData, recipe)) {
         Set<Integer> visibleIndexes = focusLink.getVisibleIngredientIndexes(
            focuses, this.ingredientManager, ingredient -> this.ingredientVisibility.isIngredientVisible(ingredient, UidContext.Recipe)
         );
         if (visibleIndexes == null) {
            return false;
         }
      }

      return true;
   }

   private <T> List<RecipeIngredientSupplier.FocusLink> getFocusLinks(RecipeTypeData<T> recipeTypeData, T recipe) {
      List<RecipeIngredientSupplier.FocusLink> focusLinks = recipeTypeData.getFocusLinks(recipe);
      if (focusLinks != null) {
         return focusLinks;
      }

      RecipeIngredientSupplier ingredientSupplier = IngredientSupplierHelper.getIngredientSupplier(
         recipe, recipeTypeData.getRecipeCategory(), this.ingredientManager, this.contextMap
      );
      return ingredientSupplier.getFocusLinks();
   }

   public <T> Stream<Consumer<IIngredientAcceptor<?>>> getCraftingStations(IRecipeType<T> recipeType, boolean includeHidden) {
      Stream<Consumer<IIngredientAcceptor<?>>> craftingStations = this.recipeTypeDataMap.get(recipeType).getCraftingStations().stream();
      if (!includeHidden) {
         craftingStations = craftingStations.filter(
            craftingStation -> this.getCraftingStationIngredients((Consumer<IIngredientAcceptor<?>>)craftingStation, false).findAny().isPresent()
         );
      }

      return craftingStations;
   }

   public Stream<ITypedIngredient<?>> getCraftingStationIngredients(Consumer<IIngredientAcceptor<?>> craftingStation, boolean includeHidden) {
      Stream<ITypedIngredient<?>> ingredients = this.resolveCraftingStation(craftingStation);
      if (!includeHidden) {
         ingredients = ingredients.filter(this::isCraftingStationVisible);
      }

      return ingredients;
   }

   private Stream<ITypedIngredient<?>> resolveCraftingStation(Consumer<IIngredientAcceptor<?>> craftingStation) {
      SimpleIngredientAcceptor acceptor = new SimpleIngredientAcceptor(this.ingredientManager, this.contextMap, RecipeIngredientRole.CRAFTING_STATION);
      craftingStation.accept(acceptor);
      return acceptor.getAllSlotIngredients()
         .stream()
         .map(slotIngredient -> slotIngredient.typedIngredient())
         .map(this.ingredientManager::normalizeTypedIngredient);
   }

   private boolean isCraftingStationVisible(ITypedIngredient<?> craftingStation) {
      return this.ingredientVisibility.isIngredientVisible(craftingStation, UidContext.Recipe);
   }

   @Override
   public <V> void onIngredientVisibilityChanged(ITypedIngredient<V> ingredient, boolean visible) {
      this.recipeCategoriesVisibleCache = null;
   }

   @Override
   public <V> void onIngredientsVisibilityChanged(Collection<ITypedIngredient<V>> ingredients, Collection<UidContext> contexts, boolean visible) {
      if (contexts.contains(UidContext.Recipe)) {
         this.recipeCategoriesVisibleCache = null;
      }
   }

   private boolean isRecipeTypeHidden(IRecipeType<?> recipeType) {
      return this.hiddenRecipeTypes.contains(recipeType) || !this.recipeCategorySortingConfig.isRecipeCategoryVisible(this.recipeTypes, recipeType);
   }

   private void onRecipeCategorySortingConfigChanged() {
      this.recipeCategoriesVisibleCache = null;
   }

   public void onRuntimeStopped() {
      this.removeRecipeCategorySortingConfigChangeListener.run();
   }

   public <T> void hideRecipes(IRecipeType<T> recipeType, Collection<T> recipes) {
      RecipeTypeData<T> recipeTypeData = this.recipeTypeDataMap.get(recipeType);
      Set<T> hiddenRecipes = recipeTypeData.getHiddenRecipes();
      hiddenRecipes.addAll(recipes);
      this.recipeCategoriesVisibleCache = null;
   }

   public <T> void unhideRecipes(IRecipeType<T> recipeType, Collection<T> recipes) {
      RecipeTypeData<T> recipeTypeData = this.recipeTypeDataMap.get(recipeType);
      Set<T> hiddenRecipes = recipeTypeData.getHiddenRecipes();
      hiddenRecipes.removeAll(recipes);
      this.recipeCategoriesVisibleCache = null;
   }

   public void hideRecipeCategory(IRecipeType<?> recipeType) {
      this.hiddenRecipeTypes.add(recipeType);
      this.recipeCategoriesVisibleCache = null;
   }

   public void unhideRecipeCategory(IRecipeType<?> recipeType) {
      this.recipeTypeDataMap.validate(recipeType);
      this.hiddenRecipeTypes.remove(recipeType);
      this.recipeCategoriesVisibleCache = null;
   }

   public <T> Optional<IRecipeType<T>> getRecipeType(Identifier recipeUid, Class<? extends T> recipeClass) {
      return this.recipeTypeDataMap.getType(recipeUid, recipeClass);
   }

   public Optional<IRecipeType<?>> getRecipeType(Identifier recipeUid) {
      return this.recipeTypeDataMap.getType(recipeUid);
   }

   public void compact() {
      this.recipeIngredientRoleMaps.values().forEach(RecipeIngredientRoleMap::compact);
   }

   public boolean isCraftingStation(IRecipeType<?> recipeType, IFocus<?> focus) {
      RecipeIngredientRoleMap recipeIngredientRoleMap = this.recipeIngredientRoleMaps.get(focus.getRole());
      return recipeIngredientRoleMap.isCraftingStationForRecipeCategory(recipeType, focus.getTypedValue());
   }
}
