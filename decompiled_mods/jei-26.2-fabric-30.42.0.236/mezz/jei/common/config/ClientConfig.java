package mezz.jei.common.config;

import com.google.common.base.Preconditions;
import java.util.List;
import mezz.jei.common.config.legacy.LegacyEnumSerializers;
import net.mezzdev.config.api.schema.builder.IConfigCategoryBuilder;
import net.mezzdev.config.api.schema.builder.IConfigEditorCategoryBuilder;
import net.mezzdev.config.api.value.IConfigValue;
import net.mezzdev.config.api.value.editor.ConfigValueEditMode;
import net.mezzdev.config.api.value.serializer.IConfigListValueSerializer;
import org.jspecify.annotations.Nullable;

public final class ClientConfig implements IClientConfig {
   private static @Nullable IClientConfig instance;
   private final IConfigValue<SearchBarPosition> searchBarPosition;
   private final IConfigValue<Integer> maxRecipeGuiHeight;
   private final IConfigValue<Integer> recipeGuiWidth;
   private final IConfigValue<Integer> maxRecipeGuiColumns;
   private final IConfigValue<RecipeGuiNavigationMode> recipeGuiNavigationMode;
   private final IConfigValue<Boolean> toastReflowEnabled;
   private final IConfigValue<Boolean> compactInventoryEffects;
   private final IConfigValue<GiveMode> giveMode;
   private final IConfigValue<Boolean> cheatToHotbarUsingHotkeysEnabled;
   private final IConfigValue<Boolean> showHiddenIngredients;
   private final IConfigValue<BookmarkAddPosition> bookmarkAddPosition;
   private final IConfigValue<Boolean> bookmarkOutputAsRecipe;
   private final IConfigValue<Boolean> bookmarkTooltipPreviewEnabled;
   private final IConfigValue<Boolean> bookmarkTooltipIngredientsEnabled;
   private final IConfigValue<Boolean> holdShiftToShowBookmarkTooltipFeaturesEnabled;
   private final IConfigValue<Boolean> dragToRearrangeBookmarksEnabled;
   private final IConfigValue<Boolean> lookupHistoryEnabled;
   private final IConfigValue<Integer> maxLookupHistoryRows;
   private final IConfigValue<Integer> maxLookupHistoryColumns;
   private final IConfigValue<Integer> maxLookupHistoryIngredients;
   private final IConfigValue<HistoryDisplaySide> lookupHistoryDisplaySide;
   private final IConfigValue<Boolean> ingredientsSummaryEnabled;
   private final IConfigValue<Boolean> showTagRecipesEnabled;
   private final IConfigValue<Boolean> lowMemorySlowSearchEnabled;
   private final IConfigValue<Boolean> catchRenderErrorsEnabled;
   private final IConfigValue<Boolean> recipeSyncWarningEnabled;
   private final IConfigValue<Boolean> lookupFluidContentsEnabled;
   private final IConfigValue<Boolean> lookupBlockTagsEnabled;
   private final IConfigValue<Boolean> showCreativeTabNamesEnabled;
   private final IConfigValue<Boolean> searchCompletionEnabled;
   private final IConfigValue<Integer> maxSearchCompletionRows;
   private final IConfigValue<Boolean> guiResizeEnabled;
   private final IConfigValue<Integer> dragDelayMs;
   private final IConfigValue<Boolean> smoothScrollingEnabled;
   private final IConfigValue<Integer> smoothScrollRate;
   private final IConfigValue<Boolean> recipeSlotCyclingEnabled;
   private final IConfigValue<List<IngredientSortStage>> ingredientSorterStages;
   private final IConfigValue<Boolean> recipeSortingBookmarksEnabled;
   private final IConfigValue<Boolean> recipeSortingCraftableEnabled;
   private final IConfigValue<Boolean> tagContentTooltipEnabled;
   private final IConfigValue<Boolean> hideSingleTagContentTooltipEnabled;

   public ClientConfig(
      IConfigCategoryBuilder search,
      IConfigCategoryBuilder ingredientList,
      IConfigEditorCategoryBuilder ingredientSorting,
      IConfigCategoryBuilder bookmarkList,
      IConfigCategoryBuilder input,
      IConfigCategoryBuilder recipes,
      IConfigCategoryBuilder tooltips,
      IConfigCategoryBuilder lookups,
      IConfigCategoryBuilder cheating,
      IConfigCategoryBuilder advanced,
      boolean isDev
   ) {
      instance = this;
      this.searchCompletionEnabled = search.addBoolean("searchCompletionEnabled", false).setEditMode(ConfigValueEditMode.IMMEDIATE).build();
      this.maxSearchCompletionRows = search.addInteger("maxSearchCompletionRows", 5, 1, 100).setEditMode(ConfigValueEditMode.IMMEDIATE).build();
      this.searchBarPosition = search.addValue(
            "centerSearch",
            SearchBarPosition.fromCentered(false),
            LegacyEnumSerializers.enumOrBoolean(SearchBarPosition.class, SearchBarPosition::fromCentered)
         )
         .addLegacyValue("appearance", "centerSearch")
         .setEditMode(ConfigValueEditMode.IMMEDIATE)
         .build();
      IConfigListValueSerializer<IngredientSortStage> ingredientSorterStagesSerializer = LegacyEnumSerializers.list(IngredientSortStage.class);
      this.ingredientSorterStages = ingredientList.addEnumList("ingredientSortStages", IngredientSortStage.defaultStages, IngredientSortStage.class)
         .addLegacyValueMigration("sorting", "ingredientSortStages", ingredientSorterStagesSerializer, List::copyOf)
         .addEditorCategory(ingredientSorting)
         .setEditMode(ConfigValueEditMode.BATCH)
         .build();
      this.toastReflowEnabled = ingredientList.addBoolean("toastReflowEnabled", true)
         .addLegacyValue("appearance", "toastReflowEnabled")
         .setEditMode(ConfigValueEditMode.IMMEDIATE)
         .build();
      this.compactInventoryEffects = ingredientList.addBoolean("compactInventoryEffects", true).setEditMode(ConfigValueEditMode.IMMEDIATE).build();
      this.bookmarkAddPosition = bookmarkList.addValue(
            "addBookmarksToFrontEnabled",
            BookmarkAddPosition.END,
            LegacyEnumSerializers.enumOrBoolean(BookmarkAddPosition.class, ClientConfig::bookmarkAddPositionFromLegacyBoolean)
         )
         .addLegacyValue("bookmarks", "addBookmarksToFrontEnabled")
         .setEditMode(ConfigValueEditMode.IMMEDIATE)
         .build();
      this.bookmarkOutputAsRecipe = bookmarkList.addBoolean("bookmarkOutputAsRecipe", true)
         .addLegacyValue("bookmarks", "bookmarkOutputAsRecipe")
         .setEditMode(ConfigValueEditMode.IMMEDIATE)
         .build();
      this.dragToRearrangeBookmarksEnabled = bookmarkList.addBoolean("dragToRearrangeBookmarksEnabled", true)
         .addLegacyValue("bookmarks", "dragToRearrangeBookmarksEnabled")
         .setEditMode(ConfigValueEditMode.IMMEDIATE)
         .build();
      IConfigListValueSerializer<BookmarkTooltipFeature> bookmarkTooltipFeaturesSerializer = LegacyEnumSerializers.list(BookmarkTooltipFeature.class);
      this.bookmarkTooltipPreviewEnabled = bookmarkList.addBoolean("bookmarkTooltipPreview", true)
         .addLegacyValue("tooltips", "bookmarkTooltipPreview")
         .addLegacyValueMigration(
            "tooltips", "bookmarkTooltipFeatures", bookmarkTooltipFeaturesSerializer, values -> values.contains(BookmarkTooltipFeature.PREVIEW)
         )
         .setEditMode(ConfigValueEditMode.IMMEDIATE)
         .build();
      this.bookmarkTooltipIngredientsEnabled = bookmarkList.addBoolean("bookmarkTooltipIngredients", false)
         .addLegacyValue("tooltips", "bookmarkTooltipIngredients")
         .addLegacyValueMigration(
            "tooltips", "bookmarkTooltipFeatures", bookmarkTooltipFeaturesSerializer, values -> values.contains(BookmarkTooltipFeature.INGREDIENTS)
         )
         .setEditMode(ConfigValueEditMode.IMMEDIATE)
         .build();
      this.holdShiftToShowBookmarkTooltipFeaturesEnabled = bookmarkList.addBoolean("holdShiftToShowBookmarkTooltipFeatures", true)
         .addLegacyValue("tooltips", "holdShiftToShowBookmarkTooltipFeatures")
         .setEditMode(ConfigValueEditMode.IMMEDIATE)
         .build();
      this.guiResizeEnabled = input.addBoolean("guiResizeEnabled", true).setEditMode(ConfigValueEditMode.IMMEDIATE).build();
      this.dragDelayMs = input.addInteger("dragDelayInMilliseconds", 150, 0, 1000).setEditMode(ConfigValueEditMode.IMMEDIATE).build();
      this.smoothScrollingEnabled = input.addBoolean("smoothScrollingEnabled", true).setEditMode(ConfigValueEditMode.IMMEDIATE).build();
      this.smoothScrollRate = input.addInteger("smoothScrollRate", 9, 1, 50).setEditMode(ConfigValueEditMode.IMMEDIATE).build();
      this.recipeSlotCyclingEnabled = input.addBoolean("recipeSlotCyclingEnabled", true).setEditMode(ConfigValueEditMode.IMMEDIATE).build();
      this.showTagRecipesEnabled = recipes.addBoolean("showTagRecipesEnabled", true)
         .addLegacyValue("cheating", "showTagRecipesEnabled")
         .setEditMode(ConfigValueEditMode.BATCH)
         .build();
      this.maxRecipeGuiHeight = recipes.addInteger("recipeGuiHeight", 350, 175, Integer.MAX_VALUE)
         .addLegacyValue("appearance", "recipeGuiHeight")
         .setEditMode(ConfigValueEditMode.IMMEDIATE)
         .build();
      this.recipeGuiWidth = recipes.addInteger("recipeGuiWidth", 198, 198, Integer.MAX_VALUE).setEditMode(ConfigValueEditMode.IMMEDIATE).build();
      this.maxRecipeGuiColumns = recipes.addInteger("maxRecipeGuiColumns", 2, 1, 10).setEditMode(ConfigValueEditMode.IMMEDIATE).build();
      this.recipeGuiNavigationMode = recipes.addEnum("navigationMode", RecipeGuiNavigationMode.PAGED).setEditMode(ConfigValueEditMode.IMMEDIATE).build();
      IConfigListValueSerializer<RecipeSorterStage> recipeSorterStagesSerializer = LegacyEnumSerializers.list(RecipeSorterStage.class);
      this.recipeSortingBookmarksEnabled = recipes.addBoolean("recipeSortingBookmarks", true)
         .addLegacyValue("sorting", "recipeSortingBookmarks")
         .addLegacyValueMigration("sorting", "recipeSorterStages", recipeSorterStagesSerializer, values -> values.contains(RecipeSorterStage.BOOKMARKED))
         .setEditMode(ConfigValueEditMode.IMMEDIATE)
         .build();
      this.recipeSortingCraftableEnabled = recipes.addBoolean("recipeSortingCraftable", true)
         .addLegacyValue("sorting", "recipeSortingCraftable")
         .addLegacyValueMigration("sorting", "recipeSorterStages", recipeSorterStagesSerializer, values -> values.contains(RecipeSorterStage.CRAFTABLE))
         .setEditMode(ConfigValueEditMode.IMMEDIATE)
         .build();
      this.ingredientsSummaryEnabled = recipes.addBoolean("enableRecipesGuiIngredientsSummary", false)
         .addLegacyValue("tooltips", "enableRecipesGuiIngredientsSummary")
         .setEditMode(ConfigValueEditMode.IMMEDIATE)
         .build();
      this.showCreativeTabNamesEnabled = tooltips.addBoolean("showCreativeTabNamesEnabled", false).setEditMode(ConfigValueEditMode.IMMEDIATE).build();
      this.tagContentTooltipEnabled = tooltips.addBoolean("tagContentTooltipEnabled", true).setEditMode(ConfigValueEditMode.IMMEDIATE).build();
      this.hideSingleTagContentTooltipEnabled = tooltips.addBoolean("hideSingleTagContentTooltipEnabled", true)
         .setEditMode(ConfigValueEditMode.IMMEDIATE)
         .build();
      this.lookupFluidContentsEnabled = lookups.addBoolean("lookupFluidContentsEnabled", false).setEditMode(ConfigValueEditMode.IMMEDIATE).build();
      this.lookupBlockTagsEnabled = lookups.addBoolean("lookupBlockTagsEnabled", true).setEditMode(ConfigValueEditMode.IMMEDIATE).build();
      this.lookupHistoryEnabled = lookups.addBoolean("enabled", false)
         .addLegacyValue("lookupHistory", "enabled")
         .setEditMode(ConfigValueEditMode.IMMEDIATE)
         .build();
      this.maxLookupHistoryRows = lookups.addInteger("maxRows", 2, 1, 7)
         .addLegacyValue("lookupHistory", "maxRows")
         .setEditMode(ConfigValueEditMode.IMMEDIATE)
         .build();
      this.maxLookupHistoryColumns = lookups.addInteger("maxColumns", 9, 2, 100).setEditMode(ConfigValueEditMode.IMMEDIATE).build();
      this.maxLookupHistoryIngredients = lookups.addInteger("maxIngredients", 100, 10, 1000)
         .addLegacyValue("lookupHistory", "maxIngredients")
         .setEditMode(ConfigValueEditMode.IMMEDIATE)
         .build();
      this.lookupHistoryDisplaySide = lookups.addEnum("displaySide", HistoryDisplaySide.LEFT)
         .addLegacyValue("lookupHistory", "displaySide")
         .setEditMode(ConfigValueEditMode.IMMEDIATE)
         .build();
      this.giveMode = cheating.addEnum("giveMode", GiveMode.defaultGiveMode).setEditMode(ConfigValueEditMode.IMMEDIATE).build();
      this.cheatToHotbarUsingHotkeysEnabled = cheating.addBoolean("cheatToHotbarUsingHotkeysEnabled", false).setEditMode(ConfigValueEditMode.IMMEDIATE).build();
      this.showHiddenIngredients = cheating.addBoolean("showHiddenIngredients", false).setEditMode(ConfigValueEditMode.BATCH).build();
      this.catchRenderErrorsEnabled = advanced.addBoolean("catchRenderErrorsEnabled", !isDev).setEditMode(ConfigValueEditMode.IMMEDIATE).build();
      this.recipeSyncWarningEnabled = advanced.addBoolean("recipeSyncWarningEnabled", true).setEditMode(ConfigValueEditMode.IMMEDIATE).build();
      this.lowMemorySlowSearchEnabled = advanced.addBoolean("lowMemorySlowSearchEnabled", false)
         .addLegacyValue("performance", "lowMemorySlowSearchEnabled")
         .setEditMode(ConfigValueEditMode.BATCH)
         .build();
   }

   private static BookmarkAddPosition bookmarkAddPositionFromLegacyBoolean(boolean value) {
      return value ? BookmarkAddPosition.FRONT : BookmarkAddPosition.END;
   }

   @Deprecated
   public static IClientConfig getInstance() {
      Preconditions.checkNotNull(instance);
      return instance;
   }

   @Override
   public IConfigValue<SearchBarPosition> searchBarPosition() {
      return this.searchBarPosition;
   }

   @Override
   public IConfigValue<Integer> maxRecipeGuiHeight() {
      return this.maxRecipeGuiHeight;
   }

   @Override
   public IConfigValue<Integer> recipeGuiWidth() {
      return this.recipeGuiWidth;
   }

   @Override
   public IConfigValue<RecipeGuiNavigationMode> recipeGuiNavigationMode() {
      return this.recipeGuiNavigationMode;
   }

   @Override
   public IConfigValue<Integer> maxRecipeGuiColumns() {
      return this.maxRecipeGuiColumns;
   }

   @Override
   public IConfigValue<Boolean> toastReflowEnabled() {
      return this.toastReflowEnabled;
   }

   @Override
   public IConfigValue<Boolean> compactInventoryEffects() {
      return this.compactInventoryEffects;
   }

   @Override
   public IConfigValue<GiveMode> giveMode() {
      return this.giveMode;
   }

   @Override
   public IConfigValue<Boolean> cheatToHotbarUsingHotkeysEnabled() {
      return this.cheatToHotbarUsingHotkeysEnabled;
   }

   @Override
   public IConfigValue<Boolean> showHiddenIngredients() {
      return this.showHiddenIngredients;
   }

   @Override
   public IConfigValue<Boolean> showTagRecipesEnabled() {
      return this.showTagRecipesEnabled;
   }

   @Override
   public IConfigValue<BookmarkAddPosition> bookmarkAddPosition() {
      return this.bookmarkAddPosition;
   }

   @Override
   public IConfigValue<Boolean> bookmarkOutputAsRecipe() {
      return this.bookmarkOutputAsRecipe;
   }

   @Override
   public IConfigValue<Boolean> bookmarkTooltipPreviewEnabled() {
      return this.bookmarkTooltipPreviewEnabled;
   }

   @Override
   public IConfigValue<Boolean> bookmarkTooltipIngredientsEnabled() {
      return this.bookmarkTooltipIngredientsEnabled;
   }

   @Override
   public IConfigValue<Boolean> holdShiftToShowBookmarkTooltipFeaturesEnabled() {
      return this.holdShiftToShowBookmarkTooltipFeaturesEnabled;
   }

   @Override
   public IConfigValue<Boolean> dragToRearrangeBookmarksEnabled() {
      return this.dragToRearrangeBookmarksEnabled;
   }

   @Override
   public IConfigValue<Boolean> lookupHistoryEnabled() {
      return this.lookupHistoryEnabled;
   }

   @Override
   public IConfigValue<Integer> maxLookupHistoryRows() {
      return this.maxLookupHistoryRows;
   }

   @Override
   public IConfigValue<Integer> maxLookupHistoryColumns() {
      return this.maxLookupHistoryColumns;
   }

   @Override
   public IConfigValue<Integer> maxLookupHistoryIngredients() {
      return this.maxLookupHistoryIngredients;
   }

   @Override
   public IConfigValue<HistoryDisplaySide> lookupHistoryDisplaySide() {
      return this.lookupHistoryDisplaySide;
   }

   @Override
   public IConfigValue<Boolean> ingredientsSummaryEnabled() {
      return this.ingredientsSummaryEnabled;
   }

   @Override
   public IConfigValue<Boolean> lowMemorySlowSearchEnabled() {
      return this.lowMemorySlowSearchEnabled;
   }

   @Override
   public IConfigValue<Boolean> catchRenderErrorsEnabled() {
      return this.catchRenderErrorsEnabled;
   }

   @Override
   public IConfigValue<Boolean> recipeSyncWarningEnabled() {
      return this.recipeSyncWarningEnabled;
   }

   @Override
   public IConfigValue<Boolean> lookupFluidContentsEnabled() {
      return this.lookupFluidContentsEnabled;
   }

   @Override
   public IConfigValue<Boolean> lookupBlockTagsEnabled() {
      return this.lookupBlockTagsEnabled;
   }

   @Override
   public IConfigValue<Boolean> showCreativeTabNamesEnabled() {
      return this.showCreativeTabNamesEnabled;
   }

   @Override
   public IConfigValue<Boolean> guiResizeEnabled() {
      return this.guiResizeEnabled;
   }

   @Override
   public IConfigValue<Integer> dragDelayMs() {
      return this.dragDelayMs;
   }

   @Override
   public IConfigValue<Boolean> smoothScrollingEnabled() {
      return this.smoothScrollingEnabled;
   }

   @Override
   public IConfigValue<Integer> smoothScrollRate() {
      return this.smoothScrollRate;
   }

   @Override
   public IConfigValue<Boolean> searchCompletionEnabled() {
      return this.searchCompletionEnabled;
   }

   @Override
   public IConfigValue<Integer> maxSearchCompletionRows() {
      return this.maxSearchCompletionRows;
   }

   @Override
   public IConfigValue<Boolean> recipeSlotCyclingEnabled() {
      return this.recipeSlotCyclingEnabled;
   }

   @Override
   public IConfigValue<List<IngredientSortStage>> ingredientSorterStages() {
      return this.ingredientSorterStages;
   }

   @Override
   public IConfigValue<Boolean> recipeSortingBookmarksEnabled() {
      return this.recipeSortingBookmarksEnabled;
   }

   @Override
   public IConfigValue<Boolean> recipeSortingCraftableEnabled() {
      return this.recipeSortingCraftableEnabled;
   }

   @Override
   public IConfigValue<Boolean> tagContentTooltipEnabled() {
      return this.tagContentTooltipEnabled;
   }

   @Override
   public IConfigValue<Boolean> hideSingleTagContentTooltipEnabled() {
      return this.hideSingleTagContentTooltipEnabled;
   }
}
