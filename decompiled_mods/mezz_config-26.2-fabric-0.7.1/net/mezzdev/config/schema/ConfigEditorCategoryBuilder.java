package net.mezzdev.config.schema;

import net.mezzdev.config.api.schema.builder.IConfigEditorCategoryBuilder;
import net.mezzdev.config.util.ConfigNameUtil;
import net.mezzdev.config.util.ErrorUtil;
import org.jetbrains.annotations.Nullable;

public class ConfigEditorCategoryBuilder implements IConfigEditorCategoryBuilder {
   private final String name;
   private final String localizationKey;
   @Nullable
   private final ConfigSchemaBuilder schemaBuilder;

   public ConfigEditorCategoryBuilder(String localizationPath, String name) {
      this(null, localizationPath, name);
   }

   ConfigEditorCategoryBuilder(@Nullable ConfigSchemaBuilder schemaBuilder, String localizationPath, String name) {
      this.name = ConfigNameUtil.validateConfigName(name, "categoryName");
      localizationPath = ErrorUtil.checkNotNull(localizationPath, "localizationPath");
      this.localizationKey = localizationPath + "." + this.name;
      this.schemaBuilder = schemaBuilder;
   }

   public String getName() {
      return this.name;
   }

   public String getLocalizationKey() {
      return this.localizationKey;
   }

   @Nullable
   public ConfigSchemaBuilder getSchemaBuilder() {
      return this.schemaBuilder;
   }

   public ConfigEditorCategory build() {
      return new ConfigEditorCategory(this.localizationKey, this.name);
   }
}
