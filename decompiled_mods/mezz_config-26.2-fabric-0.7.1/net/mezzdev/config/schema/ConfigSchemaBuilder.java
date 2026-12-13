package net.mezzdev.config.schema;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.mezzdev.config.api.migration.IConfigMigrator;
import net.mezzdev.config.api.schema.ConfigSchemaType;
import net.mezzdev.config.api.schema.builder.IConfigSchemaBuilder;
import net.mezzdev.config.file.ConfigManager;
import net.mezzdev.config.server.ServerConfigKey;
import net.mezzdev.config.util.ConfigNameUtil;
import net.mezzdev.config.util.ErrorUtil;
import org.jetbrains.annotations.Nullable;

public class ConfigSchemaBuilder implements IConfigSchemaBuilder {
   private static final String DEFAULT_MOD_ID = "mezz_config";
   private final Set<String> categoryNames = new HashSet<>();
   private final List<ConfigCategoryBuilder> categoryBuilders = new ArrayList<>();
   private final List<ConfigEditorCategoryBuilder> editorCategoryBuilders = new ArrayList<>();
   private final String id;
   private final String modId;
   private final ConfigSchemaPathResolver pathResolver;
   private final String localizationPath;
   private final ConfigManager configManager;
   private final ConfigSchemaType type;
   @Nullable
   private final ServerConfigKey serverKey;
   private final boolean registrationEnabled;
   @Nullable
   private ConfigMigrationSpec migrationSpec;
   private boolean built;

   public ConfigSchemaBuilder(Path configFile, String localizationPath, ConfigManager configManager) {
      this("mezz_config", new StaticConfigSchemaPathResolver(configFile), localizationPath, configManager);
   }

   public ConfigSchemaBuilder setLegacySources(List<Path> legacyPaths) {
      this.checkCanRegisterMigration();
      this.migrationSpec = ConfigMigrationSpec.alternateSources(legacyPaths);
      return this;
   }

   public ConfigSchemaBuilder setLegacyMigration(List<Path> legacyPaths, IConfigMigrator migrator) {
      this.checkCanRegisterMigration();
      this.migrationSpec = ConfigMigrationSpec.custom(legacyPaths, migrator);
      return this;
   }

   private void checkCanRegisterMigration() {
      this.checkNotBuilt();
      if (this.migrationSpec != null) {
         throw new IllegalStateException("A legacy source or migration is already registered for this schema.");
      }
   }

   public ConfigSchemaBuilder(ConfigSchemaPathResolver pathResolver, String localizationPath, ConfigManager configManager) {
      this("mezz_config", pathResolver, localizationPath, configManager);
   }

   public ConfigSchemaBuilder(String modId, Path configFile, String localizationPath, ConfigManager configManager) {
      this(modId, new StaticConfigSchemaPathResolver(configFile), localizationPath, configManager);
   }

   public ConfigSchemaBuilder(String modId, ConfigSchemaPathResolver pathResolver, String localizationPath, ConfigManager configManager) {
      this(modId, pathResolver, localizationPath, configManager, ConfigSchemaType.CLIENT, null);
   }

   public ConfigSchemaBuilder(
      String modId,
      ConfigSchemaPathResolver pathResolver,
      String localizationPath,
      ConfigManager configManager,
      ConfigSchemaType type,
      @Nullable ServerConfigKey serverKey
   ) {
      this(modId, pathResolver, localizationPath, configManager, type, serverKey, true);
   }

   public ConfigSchemaBuilder(
      String modId,
      ConfigSchemaPathResolver pathResolver,
      String localizationPath,
      ConfigManager configManager,
      ConfigSchemaType type,
      @Nullable ServerConfigKey serverKey,
      boolean registrationEnabled
   ) {
      this(getDefaultId(modId, serverKey), modId, pathResolver, localizationPath, configManager, type, serverKey, registrationEnabled);
   }

   private static String getDefaultId(String modId, @Nullable ServerConfigKey serverKey) {
      return serverKey == null ? modId : serverKey.configFileName();
   }

   public ConfigSchemaBuilder(
      String id,
      String modId,
      ConfigSchemaPathResolver pathResolver,
      String localizationPath,
      ConfigManager configManager,
      ConfigSchemaType type,
      @Nullable ServerConfigKey serverKey,
      boolean registrationEnabled
   ) {
      this.id = ErrorUtil.checkNotNull(id, "id");
      this.modId = ErrorUtil.checkNotBlank(modId, "modId");
      this.pathResolver = ErrorUtil.checkNotNull(pathResolver, "pathResolver");
      this.localizationPath = ErrorUtil.checkNotNull(localizationPath, "localizationPath");
      this.configManager = ErrorUtil.checkNotNull(configManager, "configManager");
      this.type = ErrorUtil.checkNotNull(type, "type");
      this.serverKey = serverKey;
      ConfigSchemaDefinition.validateServerKey(type, serverKey);
      this.registrationEnabled = registrationEnabled;
   }

   public ConfigCategoryBuilder addCategory(String name) {
      this.checkNotBuilt();
      name = ConfigNameUtil.validateConfigName(name, "categoryName");
      if (!this.categoryNames.add(name)) {
         throw new IllegalArgumentException("There is already a category named: " + name);
      }

      ConfigCategoryBuilder category = new ConfigCategoryBuilder(this, this.localizationPath, name);
      this.categoryBuilders.add(category);
      this.editorCategoryBuilders.add(category);
      return category;
   }

   public ConfigEditorCategoryBuilder addEditorCategory(String name) {
      this.checkNotBuilt();
      name = ConfigNameUtil.validateConfigName(name, "categoryName");
      if (!this.categoryNames.add(name)) {
         throw new IllegalArgumentException("There is already a category named: " + name);
      }

      ConfigEditorCategoryBuilder category = new ConfigEditorCategoryBuilder(this, this.localizationPath, name);
      this.editorCategoryBuilders.add(category);
      return category;
   }

   public ConfigSchema build() {
      this.checkNotBuilt();
      if (this.categoryBuilders.isEmpty()) {
         throw new IllegalStateException("Config schema must have at least one storage category.");
      }

      this.built = true;
      ConfigSchemaDefinition definition = new ConfigSchemaDefinition(
         this.id,
         this.modId,
         this.pathResolver,
         this.categoryBuilders,
         this.editorCategoryBuilders,
         this.configManager.getSaveScheduler(),
         this.type,
         this.serverKey,
         this.migrationSpec
      );
      return this.registrationEnabled ? this.configManager.registerSchema(definition) : definition.createInactive();
   }

   private void checkNotBuilt() {
      if (this.built) {
         throw new IllegalStateException("Config schema has already been built.");
      }
   }
}
