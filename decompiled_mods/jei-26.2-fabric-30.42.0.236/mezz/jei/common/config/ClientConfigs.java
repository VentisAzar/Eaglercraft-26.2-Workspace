package mezz.jei.common.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import net.mezzdev.config.api.schema.builder.IConfigCategoryBuilder;
import net.mezzdev.config.api.schema.builder.IConfigEditorCategoryBuilder;
import net.mezzdev.config.api.schema.builder.IConfigSchemaBuilder;
import net.mezzdev.config.api.sorting.ISortingConfig;

public class ClientConfigs implements IClientConfigs {
   private final IClientConfig clientConfig;
   private final IIngredientFilterConfig ingredientFilterConfig;
   private final IIngredientGridConfig ingredientListConfig;
   private final IIngredientGridConfig bookmarkListConfig;
   private final ISortingConfig<String> recipeCategorySortingConfig;
   private final List<Runnable> runtimeListenerRemovals = new ArrayList<>();

   public ClientConfigs(IConfigSchemaBuilder builder, boolean isDev, ISortingConfig<String> recipeCategorySortingConfig) {
      IConfigCategoryBuilder search = builder.addCategory("search");
      IConfigCategoryBuilder lists = builder.addCategory("lists");
      IConfigCategoryBuilder ingredientList = builder.addCategory("ingredientList");
      IConfigEditorCategoryBuilder ingredientSorting = builder.addEditorCategory("ingredientSorting");
      IConfigCategoryBuilder bookmarkList = builder.addCategory("bookmarkList");
      IConfigCategoryBuilder input = builder.addCategory("input");
      IConfigCategoryBuilder recipes = builder.addCategory("recipes");
      IConfigCategoryBuilder tooltips = builder.addCategory("tooltips");
      IConfigCategoryBuilder lookups = builder.addCategory("lookups");
      IConfigCategoryBuilder cheating = builder.addCategory("cheating");
      IConfigCategoryBuilder advanced = builder.addCategory("advanced");
      IngredientGridSharedConfig ingredientGridSharedConfig = new IngredientGridSharedConfig(lists);
      IngredientGridConfig ingredientListConfig = new IngredientGridConfig(ingredientList, HorizontalAlignment.RIGHT, ingredientGridSharedConfig);
      IngredientGridConfig bookmarkListConfig = new IngredientGridConfig(bookmarkList, HorizontalAlignment.LEFT, ingredientGridSharedConfig);
      this.clientConfig = new ClientConfig(
         search, ingredientList, ingredientSorting, bookmarkList, input, recipes, tooltips, lookups, cheating, advanced, isDev
      );
      IngredientFilterConfig ingredientFilterConfig = new IngredientFilterConfig(search);
      this.ingredientFilterConfig = ingredientFilterConfig;
      this.ingredientListConfig = ingredientListConfig;
      this.bookmarkListConfig = bookmarkListConfig;
      this.recipeCategorySortingConfig = Objects.requireNonNull(recipeCategorySortingConfig);
      builder.build();
   }

   @Override
   public IClientConfig getClientConfig() {
      return this.clientConfig;
   }

   @Override
   public IIngredientFilterConfig getIngredientFilterConfig() {
      return this.ingredientFilterConfig;
   }

   @Override
   public IIngredientGridConfig getIngredientListConfig() {
      return this.ingredientListConfig;
   }

   @Override
   public IIngredientGridConfig getBookmarkListConfig() {
      return this.bookmarkListConfig;
   }

   @Override
   public ISortingConfig<String> getRecipeCategorySortingConfig() {
      return this.recipeCategorySortingConfig;
   }

   @Override
   public void registerRuntimeListenerRemoval(Runnable listenerRemoval) {
      synchronized (this.runtimeListenerRemovals) {
         this.runtimeListenerRemovals.add(Objects.requireNonNull(listenerRemoval));
      }
   }

   @Override
   public void onRuntimeStopped() {
      List<Runnable> listenerRemovals;
      synchronized (this.runtimeListenerRemovals) {
         listenerRemovals = List.copyOf(this.runtimeListenerRemovals);
         this.runtimeListenerRemovals.clear();
      }

      listenerRemovals.forEach(Runnable::run);
   }
}
