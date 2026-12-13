package mezz.jei.common.config;

import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.placement.VerticalAlignment;
import net.mezzdev.config.api.schema.builder.IConfigCategoryBuilder;
import net.mezzdev.config.api.value.IConfigValue;
import net.mezzdev.config.api.value.editor.ConfigValueEditMode;

public class IngredientGridConfig implements IIngredientGridConfig {
   private static final int minNumRows = 1;
   private static final int defaultNumRows = 16;
   private static final int largestNumRows = 100;
   private static final int minNumColumns = 2;
   private static final int defaultNumColumns = 9;
   private static final int largestNumColumns = 100;
   private static final VerticalAlignment defaultVerticalAlignment = VerticalAlignment.TOP;
   private static final IngredientGridLayoutMode defaultLayoutMode = IngredientGridLayoutMode.RECTANGULAR;
   private final IConfigValue<Integer> maxRows;
   private final IConfigValue<Integer> maxColumns;
   private final IConfigValue<HorizontalAlignment> horizontalAlignment;
   private final IConfigValue<VerticalAlignment> verticalAlignment;
   private final IConfigValue<IngredientGridLayoutMode> layoutMode;
   private final IngredientGridSharedConfig sharedConfig;

   IngredientGridConfig(IConfigCategoryBuilder category, HorizontalAlignment defaultHorizontalAlignment, IngredientGridSharedConfig sharedConfig) {
      this.maxRows = category.addInteger("maxRows", 16, 1, 100).setEditMode(ConfigValueEditMode.IMMEDIATE).build();
      this.maxColumns = category.addInteger("maxColumns", 9, 2, 100).setEditMode(ConfigValueEditMode.IMMEDIATE).build();
      this.horizontalAlignment = category.addEnum("horizontalAlignment", defaultHorizontalAlignment).setEditMode(ConfigValueEditMode.IMMEDIATE).build();
      this.verticalAlignment = category.addEnum("verticalAlignment", defaultVerticalAlignment).setEditMode(ConfigValueEditMode.IMMEDIATE).build();
      this.layoutMode = category.addEnum("layoutMode", defaultLayoutMode).setEditMode(ConfigValueEditMode.IMMEDIATE).build();
      this.sharedConfig = sharedConfig;
   }

   @Override
   public int getMinColumns() {
      return 2;
   }

   @Override
   public int getMinRows() {
      return 1;
   }

   @Override
   public IConfigValue<Integer> maxColumns() {
      return this.maxColumns;
   }

   @Override
   public IConfigValue<Integer> maxRows() {
      return this.maxRows;
   }

   @Override
   public IConfigValue<IngredientGridBackgroundStyle> backgroundStyle() {
      return this.sharedConfig.backgroundStyle();
   }

   @Override
   public IConfigValue<IngredientGridLayoutMode> layoutMode() {
      return this.layoutMode;
   }

   @Override
   public IConfigValue<IngredientGridNavigationMode> navigationMode() {
      return this.sharedConfig.navigationMode();
   }

   @Override
   public IConfigValue<HorizontalAlignment> horizontalAlignment() {
      return this.horizontalAlignment;
   }

   @Override
   public IConfigValue<VerticalAlignment> verticalAlignment() {
      return this.verticalAlignment;
   }

   @Override
   public IConfigValue<NavigationVisibility> navigationVisibility() {
      return this.sharedConfig.navigationVisibility();
   }

   @Override
   public IConfigValue<Boolean> shrinkToFit() {
      return this.sharedConfig.shrinkToFit();
   }
}
