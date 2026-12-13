package net.mezzdev.config.registration;

import java.io.File;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Optional;
import java.util.ServiceLoader;
import net.mezzdev.config.api.Configs;
import net.mezzdev.config.api.IConfigRegistration;
import net.mezzdev.config.api.schema.ConfigSchemaType;
import net.mezzdev.config.api.schema.IConfigSchema;
import net.mezzdev.config.api.schema.builder.IConfigSchemaBuilder;
import net.mezzdev.config.api.sorting.ISortingConfig;
import net.mezzdev.config.api.value.serializer.IConfigValueSerializer;
import net.mezzdev.config.client.ClientWorldConfigPathUtil;
import net.mezzdev.config.file.ConfigFileWatcherSettings;
import net.mezzdev.config.file.ConfigManager;
import net.mezzdev.config.file.MezzConfigSettings;
import net.mezzdev.config.schema.ClientWorldConfigSchemaPathResolver;
import net.mezzdev.config.schema.ConfigSchemaBuilder;
import net.mezzdev.config.schema.ConfigSchemaPathResolver;
import net.mezzdev.config.schema.LayeredConfigSchemaPathResolver;
import net.mezzdev.config.schema.StaticConfigSchemaPathResolver;
import net.mezzdev.config.serializers.StringSerializer;
import net.mezzdev.config.server.ServerConfigKey;
import net.mezzdev.config.server.ServerConfigPathResolver;
import net.mezzdev.config.util.ErrorUtil;

public final class ConfigProvider implements Configs.IConfigProvider {
   private static final ConfigPhysicalSideProvider PHYSICAL_SIDE_PROVIDER = loadPhysicalSideProvider();
   private static final boolean CLIENT_CONFIGS_AVAILABLE = PHYSICAL_SIDE_PROVIDER.isPhysicalClient();
   private static final ConfigManager CONFIG_MANAGER = createConfigManager();

   public static ConfigPhysicalSideProvider getEnvironment() {
      return PHYSICAL_SIDE_PROVIDER;
   }

   public static ConfigManager getConfigManager() {
      return CONFIG_MANAGER;
   }

   @Override
   public Collection<? extends IConfigSchema> getSchemas() {
      return CONFIG_MANAGER.getSchemas();
   }

   @Override
   public IConfigRegistration createRegistration(String modId) {
      return createRegistration(PHYSICAL_SIDE_PROVIDER.getConfigRoot(), modId);
   }

   static IConfigRegistration createRegistration(Path configRootDir, String modId) {
      configRootDir = ErrorUtil.checkNotNull(configRootDir, "configRootDir").toAbsolutePath().normalize();
      modId = validateModDirectory(modId);
      Path modDirectory = configRootDir.resolve(modId).normalize();
      return new ConfigProvider.Registration(modId, modDirectory, getConfigManager());
   }

   private static String validateModDirectory(String modId) {
      modId = ErrorUtil.checkNotBlank(modId, "modId");
      Path relativeModDirectory = Path.of(modId).normalize();
      if (!relativeModDirectory.isAbsolute()
         && !relativeModDirectory.startsWith("..")
         && relativeModDirectory.getNameCount() == 1
         && !relativeModDirectory.toString().isEmpty()) {
         return modId;
      } else {
         throw new IllegalArgumentException("modId must identify a directory inside the config root: " + modId);
      }
   }

   private static ConfigManager createConfigManager() {
      if (CLIENT_CONFIGS_AVAILABLE) {
         ConfigManager configManager = MezzConfigSettings.createManager(
            "MezzConfig File Watcher", PHYSICAL_SIDE_PROVIDER.getConfigRoot(), PHYSICAL_SIDE_PROVIDER.isDevelopmentEnvironment()
         );
         configManager.startWatching();
         return configManager;
      } else {
         ConfigManager configManager = new ConfigManager(
            "MezzConfig File Watcher",
            ConfigFileWatcherSettings.clientDefaults(),
            ConfigFileWatcherSettings.serverDefaults(),
            PHYSICAL_SIDE_PROVIDER.isDevelopmentEnvironment()
         );
         configManager.startWatching();
         return configManager;
      }
   }

   private static ConfigPhysicalSideProvider loadPhysicalSideProvider() {
      Iterator<ConfigPhysicalSideProvider> providers = ServiceLoader.load(ConfigPhysicalSideProvider.class, ConfigProvider.class.getClassLoader()).iterator();
      if (!providers.hasNext()) {
         throw new IllegalStateException("MezzConfig physical-side provider is not present.");
      } else {
         ConfigPhysicalSideProvider provider = providers.next();
         if (providers.hasNext()) {
            throw new IllegalStateException("More than one MezzConfig physical-side provider is present.");
         } else {
            return provider;
         }
      }
   }

   private static Path getRelativeConfigFile(String configFileName) {
      configFileName = ErrorUtil.checkNotBlank(configFileName, "configFileName");
      Path relativeConfigFile = Path.of(configFileName).normalize();
      if (!relativeConfigFile.isAbsolute() && !relativeConfigFile.startsWith("..") && !relativeConfigFile.toString().isEmpty()) {
         return relativeConfigFile;
      } else {
         throw new IllegalArgumentException("configFileName must be a relative path inside the mod's config directory: " + configFileName);
      }
   }

   private record Registration(String modId, Path modDirectory, ConfigManager configManager) implements IConfigRegistration {
      @Override
      public IConfigSchemaBuilder createClientSchemaBuilder(String configFileName, String localizationPath) {
         localizationPath = ErrorUtil.checkNotNull(localizationPath, "localizationPath");
         Path relativeConfigFile = ConfigProvider.getRelativeConfigFile(configFileName);
         String id = getSchemaId(relativeConfigFile);
         Path ownershipDirectory = this.modDirectory.resolve("client");
         Path defaultConfigFile = ownershipDirectory.resolve("default").resolve(relativeConfigFile).normalize();
         Path configFile = ownershipDirectory.resolve(relativeConfigFile).normalize();
         ConfigSchemaPathResolver pathResolver = new LayeredConfigSchemaPathResolver(defaultConfigFile, new StaticConfigSchemaPathResolver(configFile));
         return this.createClientSchemaBuilder(id, pathResolver, localizationPath, ConfigSchemaType.CLIENT);
      }

      @Override
      public IConfigSchemaBuilder createClientPerWorldSchemaBuilder(String configFileName, String localizationPath) {
         localizationPath = ErrorUtil.checkNotNull(localizationPath, "localizationPath");
         Path relativeConfigFile = ConfigProvider.getRelativeConfigFile(configFileName);
         String id = getSchemaId(relativeConfigFile);
         Path ownershipDirectory = this.modDirectory.resolve("client");
         Path defaultConfigFile = ClientWorldConfigPathUtil.getDefaultWorldPath(ownershipDirectory).resolve(relativeConfigFile).normalize();
         ClientWorldConfigSchemaPathResolver activePathResolver = new ClientWorldConfigSchemaPathResolver(
            relativeConfigFile, () -> ClientWorldConfigPathUtil.getWorldPath(ownershipDirectory)
         );
         ConfigSchemaPathResolver pathResolver = new LayeredConfigSchemaPathResolver(defaultConfigFile, activePathResolver);
         return this.createClientSchemaBuilder(id, pathResolver, localizationPath, ConfigSchemaType.CLIENT_PER_WORLD);
      }

      @Override
      public IConfigSchemaBuilder createClientSchemaBuilder(Path configFile, String localizationPath) {
         configFile = ErrorUtil.checkNotNull(configFile, "configFile").toAbsolutePath().normalize();
         localizationPath = ErrorUtil.checkNotNull(localizationPath, "localizationPath");
         return this.createClientSchemaBuilder(
            getSchemaId(configFile), new StaticConfigSchemaPathResolver(configFile), localizationPath, ConfigSchemaType.CLIENT
         );
      }

      private IConfigSchemaBuilder createClientSchemaBuilder(String id, ConfigSchemaPathResolver pathResolver, String localizationPath, ConfigSchemaType type) {
         return !ConfigProvider.CLIENT_CONFIGS_AVAILABLE
            ? new ConfigSchemaBuilder(id, this.modId, Optional::empty, localizationPath, this.configManager, type, null, false)
            : new ConfigSchemaBuilder(id, this.modId, pathResolver, localizationPath, this.configManager, type, null, true);
      }

      @Override
      public IConfigSchemaBuilder createServerSchemaBuilder(String configFileName, String localizationPath) {
         localizationPath = ErrorUtil.checkNotNull(localizationPath, "localizationPath");
         Path relativeConfigFile = ConfigProvider.getRelativeConfigFile(configFileName);
         String normalizedFileName = getSchemaId(relativeConfigFile);
         Path ownershipDirectory = this.modDirectory.resolve("server");
         ServerConfigKey key = new ServerConfigKey(this.modId, normalizedFileName);
         Path defaultConfigFile = ownershipDirectory.resolve("world").resolve("default").resolve(relativeConfigFile).normalize();
         ConfigSchemaPathResolver pathResolver = new ServerConfigPathResolver(key, relativeConfigFile, defaultConfigFile);
         return new ConfigSchemaBuilder(normalizedFileName, this.modId, pathResolver, localizationPath, this.configManager, ConfigSchemaType.SERVER, key, true);
      }

      private static String getSchemaId(Path configFile) {
         return configFile.toString().replace(File.separatorChar, '/');
      }

      @Override
      public ISortingConfig<String> createSortingConfig(String configFileName, Comparator<String> defaultSortOrder, boolean allowsRemovingValues) {
         return this.createSortingConfig(configFileName, StringSerializer.INSTANCE, defaultSortOrder, allowsRemovingValues);
      }

      @Override
      public <T> ISortingConfig<T> createSortingConfig(
         String configFileName, IConfigValueSerializer<T> serializer, Comparator<T> defaultSortOrder, boolean allowsRemovingValues
      ) {
         Path relativeConfigFile = ConfigProvider.getRelativeConfigFile(configFileName);
         if (!ConfigProvider.CLIENT_CONFIGS_AVAILABLE) {
            return this.configManager.createInMemorySortingConfig(serializer, defaultSortOrder, allowsRemovingValues);
         }

         Path configFile = this.modDirectory.resolve("client").resolve(relativeConfigFile).normalize();
         return this.configManager.createSortingConfig(configFile, serializer, defaultSortOrder, allowsRemovingValues);
      }
   }
}
