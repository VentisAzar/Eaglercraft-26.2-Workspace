package net.mezzdev.config.file;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import net.mezzdev.config.api.schema.ConfigSchemaType;
import net.mezzdev.config.api.value.editor.ConfigValueRestartRequirement;
import net.mezzdev.config.modshade.net.mezzdev.deduplicatingrunner.DelayedExecutor;
import net.mezzdev.config.modshade.net.mezzdev.deduplicatingrunner.DelayedTaskScheduler;
import net.mezzdev.config.schema.ConfigCategory;
import net.mezzdev.config.schema.ConfigCategoryBuilder;
import net.mezzdev.config.schema.ConfigSchemaDefinition;
import net.mezzdev.config.schema.LayeredConfigSchemaPathResolver;
import net.mezzdev.config.schema.StaticConfigSchemaPathResolver;
import net.mezzdev.config.util.ErrorUtil;
import net.mezzdev.config.value.ConfigValue;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public final class MezzConfigSettings {
   private static final String MOD_ID = "mezz_config";
   private static final String CONFIG_FILE_NAME = "settings.ini";
   private static final String LOCALIZATION_PATH = "mezz_config.config";

   private MezzConfigSettings() {
   }

   public static ConfigManager createManager(String fileWatcherThreadName, Path configRootDir, boolean developmentEnvironment) {
      configRootDir = ErrorUtil.checkNotNull(configRootDir, "configRootDir").toAbsolutePath().normalize();
      MezzConfigSettings.StartupSettings startupSettings = readStartupSettings(configRootDir, developmentEnvironment);
      DelayedExecutor saveExecutor = ConfigManager.createSaveExecutor();
      ConfigManager configManager = new ConfigManager(
         fileWatcherThreadName,
         startupSettings.fileWatcherSettings(),
         ConfigFileWatcherSettings.serverDefaults(),
         startupSettings.logUntranslatedKeys(),
         saveExecutor
      );
      ConfigSchemaDefinition definition = createDefinition(configRootDir, developmentEnvironment, saveExecutor);
      configManager.registerSchema(definition);
      return configManager;
   }

   static MezzConfigSettings.StartupSettings readStartupSettings(Path configRootDir, boolean developmentEnvironment) {
      MezzConfigSettings.SettingsValues values = createValues(developmentEnvironment);
      List<ConfigCategory> categories = values.categoryBuilders().stream().map(ConfigCategoryBuilder::build).toList();
      Path clientConfigDirectory = configRootDir.resolve("mezz_config").resolve("client");
      loadSettingsFile(clientConfigDirectory.resolve("default").resolve("settings.ini"), categories);
      loadSettingsFile(clientConfigDirectory.resolve("settings.ini"), categories);
      return values.startupSettings();
   }

   private static void loadSettingsFile(Path path, List<ConfigCategory> categories) {
      if (Files.exists(path)) {
         try {
            ConfigSerializer.loadWithoutNotifyingUnconditionally(path, categories, ConfigSerializer.INSTALLATION_SETTINGS);
         } catch (IOException e) {
            throw new UncheckedIOException("Failed to load startup settings: " + path, e);
         }
      }
   }

   private static ConfigSchemaDefinition createDefinition(Path configRootDir, boolean developmentEnvironment, DelayedTaskScheduler saveScheduler) {
      saveScheduler = ErrorUtil.checkNotNull(saveScheduler, "saveScheduler");
      MezzConfigSettings.SettingsValues values = createValues(developmentEnvironment);
      Path clientConfigDirectory = configRootDir.resolve("mezz_config").resolve("client");
      return new ConfigSchemaDefinition(
         "settings.ini",
         "mezz_config",
         new LayeredConfigSchemaPathResolver(
            clientConfigDirectory.resolve("default").resolve("settings.ini"), new StaticConfigSchemaPathResolver(clientConfigDirectory.resolve("settings.ini"))
         ),
         values.categoryBuilders(),
         List.copyOf(values.categoryBuilders()),
         saveScheduler,
         ConfigSchemaType.CLIENT,
         null,
         null
      );
   }

   private static MezzConfigSettings.SettingsValues createValues(boolean developmentEnvironment) {
      ConfigFileWatcherSettings defaults = ConfigFileWatcherSettings.clientDefaults();
      ConfigCategoryBuilder fileWatcher = new ConfigCategoryBuilder("mezz_config.config", "fileWatcher");
      ConfigValue<Boolean> enabled = fileWatcher.addBoolean("enabled", defaults.enabled())
         .setRestartRequirement(ConfigValueRestartRequirement.GAME_RESTART)
         .build();
      ConfigValue<Long> settlingDelay = fileWatcher.addLong("changeSettlingDelayMilliseconds", defaults.changeSettlingDelay().toMillis(), 1L, Long.MAX_VALUE)
         .setRestartRequirement(ConfigValueRestartRequirement.GAME_RESTART)
         .build();
      ConfigValue<Long> retryInterval = fileWatcher.addLong(
            "missingDirectoryRetryIntervalMilliseconds", defaults.missingDirectoryRetryInterval().toMillis(), 1L, Long.MAX_VALUE
         )
         .setRestartRequirement(ConfigValueRestartRequirement.GAME_RESTART)
         .build();
      ConfigCategoryBuilder logging = new ConfigCategoryBuilder("mezz_config.config", "logging");
      ConfigValue<Boolean> logUntranslatedKeys = logging.addBoolean("logUntranslatedKeys", developmentEnvironment)
         .setRestartRequirement(ConfigValueRestartRequirement.GAME_RESTART)
         .build();
      return new MezzConfigSettings.SettingsValues(List.of(fileWatcher, logging), enabled, settlingDelay, retryInterval, logUntranslatedKeys);
   }

   private record SettingsValues(
      List<ConfigCategoryBuilder> categoryBuilders,
      ConfigValue<Boolean> enabled,
      ConfigValue<Long> settlingDelay,
      ConfigValue<Long> retryInterval,
      ConfigValue<Boolean> logUntranslatedKeysValue
   ) {
      private MezzConfigSettings.StartupSettings startupSettings() {
         return new MezzConfigSettings.StartupSettings(
            new ConfigFileWatcherSettings(
               this.enabled.getPendingValue(), Duration.ofMillis(this.settlingDelay.getPendingValue()), Duration.ofMillis(this.retryInterval.getPendingValue())
            ),
            this.logUntranslatedKeysValue.getPendingValue()
         );
      }
   }

   record StartupSettings(ConfigFileWatcherSettings fileWatcherSettings, boolean logUntranslatedKeys) {
   }
}
