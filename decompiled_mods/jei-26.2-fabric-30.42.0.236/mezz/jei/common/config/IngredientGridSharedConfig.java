package mezz.jei.common.config;

import mezz.jei.common.config.legacy.LegacyEnumSerializers;
import net.mezzdev.config.api.schema.builder.IConfigCategoryBuilder;
import net.mezzdev.config.api.value.IConfigValue;
import net.mezzdev.config.api.value.editor.ConfigValueEditMode;

final class IngredientGridSharedConfig {
   private static final IngredientGridBackgroundStyle defaultBackgroundStyle = IngredientGridBackgroundStyle.NONE;
   private static final IngredientGridNavigationMode defaultNavigationMode = IngredientGridNavigationMode.PAGED;
   private static final NavigationVisibility defaultNavigationVisibility = NavigationVisibility.ENABLED;
   private final IConfigValue<IngredientGridBackgroundStyle> backgroundStyle;
   private final IConfigValue<IngredientGridNavigationMode> navigationMode;
   private final IConfigValue<NavigationVisibility> navigationVisibility;
   private final IConfigValue<Boolean> shrinkToFit;

   IngredientGridSharedConfig(IConfigCategoryBuilder category) {
      this.backgroundStyle = category.addValue(
            "drawBackground",
            defaultBackgroundStyle,
            LegacyEnumSerializers.enumOrBoolean(IngredientGridBackgroundStyle.class, IngredientGridBackgroundStyle::fromBoolean)
         )
         .addLegacyValue("ingredientList", "drawBackground")
         .setEditMode(ConfigValueEditMode.IMMEDIATE)
         .build();
      this.navigationMode = category.addValue(
            "navigationMode",
            defaultNavigationMode,
            LegacyEnumSerializers.enumWithLegacyName(IngredientGridNavigationMode.class, "SMOOTH_SCROLLING", IngredientGridNavigationMode.SCROLLING)
         )
         .addLegacyValue("ingredientList", "navigationMode")
         .setEditMode(ConfigValueEditMode.IMMEDIATE)
         .build();
      this.navigationVisibility = category.addEnum("navigationVisibility", defaultNavigationVisibility)
         .addLegacyValue("ingredientList", "navigationVisibility")
         .addLegacyValue("ingredientList", "buttonNavigationVisibility")
         .setEditMode(ConfigValueEditMode.IMMEDIATE)
         .build();
      this.shrinkToFit = category.addBoolean("shrinkToFit", true).setEditMode(ConfigValueEditMode.IMMEDIATE).build();
   }

   IConfigValue<IngredientGridBackgroundStyle> backgroundStyle() {
      return this.backgroundStyle;
   }

   IConfigValue<IngredientGridNavigationMode> navigationMode() {
      return this.navigationMode;
   }

   IConfigValue<NavigationVisibility> navigationVisibility() {
      return this.navigationVisibility;
   }

   IConfigValue<Boolean> shrinkToFit() {
      return this.shrinkToFit;
   }
}
