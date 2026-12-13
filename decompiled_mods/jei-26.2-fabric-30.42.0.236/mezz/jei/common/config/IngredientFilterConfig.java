package mezz.jei.common.config;

import net.mezzdev.config.api.schema.builder.IConfigCategoryBuilder;
import net.mezzdev.config.api.value.IConfigValue;

public class IngredientFilterConfig implements IIngredientFilterConfig {
   private final IConfigValue<SearchMode> modNameSearchMode;
   private final IConfigValue<SearchMode> tooltipSearchMode;
   private final IConfigValue<SearchMode> tagSearchMode;
   private final IConfigValue<SearchMode> colorSearchMode;
   private final IConfigValue<SearchMode> identifierSearchMode;
   private final IConfigValue<SearchMode> creativeTabSearchMode;
   private final IConfigValue<Boolean> searchAdvancedTooltips;
   private final IConfigValue<Boolean> searchModIds;
   private final IConfigValue<Boolean> searchModAliases;
   private final IConfigValue<Boolean> searchShortModNames;
   private final IConfigValue<Boolean> searchIngredientAliases;

   public IngredientFilterConfig(IConfigCategoryBuilder search) {
      this.modNameSearchMode = search.addEnum("modNameSearchMode", SearchMode.REQUIRE_PREFIX).build();
      this.tagSearchMode = search.addEnum("tagSearchMode", SearchMode.REQUIRE_PREFIX).build();
      this.tooltipSearchMode = search.addEnum("tooltipSearchMode", SearchMode.ENABLED).build();
      this.colorSearchMode = search.addEnum("colorSearchMode", SearchMode.DISABLED).build();
      this.identifierSearchMode = search.addEnum("identifierSearchMode", SearchMode.DISABLED).addLegacyValue("search", "resourceLocationSearchMode").build();
      this.creativeTabSearchMode = search.addEnum("creativeTabSearchMode", SearchMode.DISABLED).build();
      this.searchAdvancedTooltips = search.addBoolean("searchAdvancedTooltips", false).build();
      this.searchModIds = search.addBoolean("searchModIds", true).build();
      this.searchModAliases = search.addBoolean("searchModAliases", true).build();
      this.searchShortModNames = search.addBoolean("searchShortModNames", false).build();
      this.searchIngredientAliases = search.addBoolean("searchIngredientAliases", true).build();
   }

   @Override
   public IConfigValue<SearchMode> modNameSearchMode() {
      return this.modNameSearchMode;
   }

   @Override
   public IConfigValue<SearchMode> tooltipSearchMode() {
      return this.tooltipSearchMode;
   }

   @Override
   public IConfigValue<SearchMode> tagSearchMode() {
      return this.tagSearchMode;
   }

   @Override
   public IConfigValue<SearchMode> colorSearchMode() {
      return this.colorSearchMode;
   }

   @Override
   public IConfigValue<SearchMode> identifierSearchMode() {
      return this.identifierSearchMode;
   }

   @Override
   public IConfigValue<SearchMode> creativeTabSearchMode() {
      return this.creativeTabSearchMode;
   }

   @Override
   public IConfigValue<Boolean> searchAdvancedTooltips() {
      return this.searchAdvancedTooltips;
   }

   @Override
   public IConfigValue<Boolean> searchModIds() {
      return this.searchModIds;
   }

   @Override
   public IConfigValue<Boolean> searchModAliases() {
      return this.searchModAliases;
   }

   @Override
   public IConfigValue<Boolean> searchIngredientAliases() {
      return this.searchIngredientAliases;
   }

   @Override
   public IConfigValue<Boolean> searchShortModNames() {
      return this.searchShortModNames;
   }
}
