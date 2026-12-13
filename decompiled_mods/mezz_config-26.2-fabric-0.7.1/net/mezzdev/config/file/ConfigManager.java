package net.mezzdev.config.file;

import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.mezzdev.config.api.schema.ConfigSchemaType;
import net.mezzdev.config.api.schema.IConfigSchema;
import net.mezzdev.config.api.value.serializer.IConfigValueSerializer;
import net.mezzdev.config.modshade.net.mezzdev.deduplicatingrunner.DelayedExecutor;
import net.mezzdev.config.modshade.net.mezzdev.deduplicatingrunner.DelayedTaskScheduler;
import net.mezzdev.config.modshade.net.mezzdev.filewatcher.FileWatcher;
import net.mezzdev.config.modshade.net.mezzdev.filewatcher.FileWatcherUnavailableException;
import net.mezzdev.config.schema.ConfigSchema;
import net.mezzdev.config.schema.ConfigSchemaDefinition;
import net.mezzdev.config.serializers.StringSerializer;
import net.mezzdev.config.server.ServerConfigKey;
import net.mezzdev.config.server.ServerConfigRuntime;
import net.mezzdev.config.sorting.SortingConfig;
import net.mezzdev.config.util.ErrorUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Nullable;

public class ConfigManager {
   private static final Logger LOGGER = LogManager.getLogger();
   private static final Duration SAVE_SHUTDOWN_TIMEOUT = Duration.ofSeconds(10L);
   private static final String SAVE_SCHEDULER_THREAD_NAME = "MezzConfig Save Scheduler";
   private final ConfigManager.FileWatcherRegistration clientFileWatcher;
   private final ConfigManager.FileWatcherRegistration serverFileWatcher;
   private final DelayedExecutor saveExecutor;
   private final List<ConfigSchema> schemas = new ArrayList<>();
   private final Map<ConfigManager.RegistrationKey, ConfigSchema> schemasByKey = new LinkedHashMap<>();
   private final Set<ConfigManager.RegistrationKey> reservedKeys = new HashSet<>();
   private final ConfigPathReservations pathReservations = new ConfigPathReservations();
   private final boolean logUntranslatedKeys;

   public ConfigManager() {
      this("Config File Watcher");
   }

   public ConfigManager(String fileWatcherThreadName) {
      this(fileWatcherThreadName, ConfigFileWatcherSettings.clientDefaults(), ConfigFileWatcherSettings.serverDefaults());
   }

   public ConfigManager(String fileWatcherThreadName, ConfigFileWatcherSettings clientFileWatcherSettings, ConfigFileWatcherSettings serverFileWatcherSettings) {
      this(fileWatcherThreadName, clientFileWatcherSettings, serverFileWatcherSettings, false);
   }

   public ConfigManager(
      String fileWatcherThreadName,
      ConfigFileWatcherSettings clientFileWatcherSettings,
      ConfigFileWatcherSettings serverFileWatcherSettings,
      boolean logUntranslatedKeys
   ) {
      this(fileWatcherThreadName, clientFileWatcherSettings, serverFileWatcherSettings, logUntranslatedKeys, createSaveExecutor());
   }

   ConfigManager(
      String fileWatcherThreadName,
      ConfigFileWatcherSettings clientFileWatcherSettings,
      ConfigFileWatcherSettings serverFileWatcherSettings,
      boolean logUntranslatedKeys,
      DelayedExecutor saveExecutor
   ) {
      fileWatcherThreadName = ErrorUtil.checkNotNull(fileWatcherThreadName, "fileWatcherThreadName");
      clientFileWatcherSettings = ErrorUtil.checkNotNull(clientFileWatcherSettings, "clientFileWatcherSettings");
      serverFileWatcherSettings = ErrorUtil.checkNotNull(serverFileWatcherSettings, "serverFileWatcherSettings");
      this.saveExecutor = ErrorUtil.checkNotNull(saveExecutor, "saveExecutor");
      this.clientFileWatcher = new ConfigManager.FileWatcherRegistration(fileWatcherThreadName, clientFileWatcherSettings, "client");
      this.serverFileWatcher = new ConfigManager.FileWatcherRegistration(fileWatcherThreadName, serverFileWatcherSettings, "server");
      this.logUntranslatedKeys = logUntranslatedKeys;
      Runtime.getRuntime().addShutdownHook(new Thread(saveExecutor::shutdown, "MezzConfig Save Scheduler Shutdown"));
   }

   static DelayedExecutor createSaveExecutor() {
      return new DelayedExecutor(SAVE_SHUTDOWN_TIMEOUT, "MezzConfig Save Scheduler");
   }

   public DelayedTaskScheduler getSaveScheduler() {
      return this.saveExecutor;
   }

   public ConfigSchema registerSchema(ConfigSchemaDefinition definition) {
      ConfigManager.RegistrationKey key = this.reserve(definition);

      ConfigSchema schema;
      try {
         FileWatcher fileWatcher = this.getFileWatcher(definition.getType());
         schema = definition.initialize(
            fileWatcher,
            this.logUntranslatedKeys,
            paths -> this.pathReservations.replace(definition, getSchemaDescription(definition), (Collection<Path>)paths),
            initializedSchema -> this.publish(key, initializedSchema)
         );
      } catch (RuntimeException | Error e) {
         this.cancelReservation(key);
         throw e;
      }

      schema.getServerSynchronization().ifPresent(synchronization -> {
         try {
            ServerConfigRuntime.onServerSchemaRegistered(synchronization);
         } catch (RuntimeException e) {
            LOGGER.error("Failed to synchronize newly registered server config schema: {}", synchronization.getKey(), ex);
         }
      });
      return schema;
   }

   public <T> SortingConfig<T> createSortingConfig(
      Path path, IConfigValueSerializer<T> serializer, Comparator<T> defaultSortOrder, boolean allowsRemovingValues
   ) {
      SortingConfig<T> sortingConfig = new SortingConfig<>(path, serializer, defaultSortOrder, allowsRemovingValues);
      this.pathReservations.replace(sortingConfig, "a sorting config", List.of(path));
      return sortingConfig;
   }

   public SortingConfig<String> createSortingConfig(Path path, Comparator<String> defaultSortOrder, boolean allowsRemovingValues) {
      return this.createSortingConfig(path, StringSerializer.INSTANCE, defaultSortOrder, allowsRemovingValues);
   }

   public <T> SortingConfig<T> createInMemorySortingConfig(IConfigValueSerializer<T> serializer, Comparator<T> defaultSortOrder, boolean allowsRemovingValues) {
      return SortingConfig.inMemory(serializer, defaultSortOrder, allowsRemovingValues);
   }

   public SortingConfig<String> createInMemorySortingConfig(Comparator<String> defaultSortOrder, boolean allowsRemovingValues) {
      return this.createInMemorySortingConfig(StringSerializer.INSTANCE, defaultSortOrder, allowsRemovingValues);
   }

   private static String getSchemaDescription(ConfigSchemaDefinition definition) {
      return "a %s config schema for mod '%s'".formatted(definition.getType().name().toLowerCase(Locale.ROOT), definition.getModId());
   }

   @Nullable
   private FileWatcher getFileWatcher(ConfigSchemaType type) {
      return type == ConfigSchemaType.SERVER ? this.serverFileWatcher.getOrCreate() : this.clientFileWatcher.getOrCreate();
   }

   private synchronized ConfigManager.RegistrationKey reserve(ConfigSchemaDefinition definition) {
      ConfigManager.RegistrationKey key = getRegistrationKey(definition);
      if (!this.schemasByKey.containsKey(key) && this.reservedKeys.add(key)) {
         return key;
      } else {
         throw new IllegalArgumentException("There is already a config schema registered for: " + key);
      }
   }

   private synchronized void cancelReservation(ConfigManager.RegistrationKey key) {
      this.reservedKeys.remove(key);
   }

   private synchronized void publish(ConfigManager.RegistrationKey key, ConfigSchema schema) {
      if (!this.reservedKeys.remove(key)) {
         throw new IllegalStateException("Config schema identity was not reserved: " + key);
      }

      if (this.schemasByKey.putIfAbsent(key, schema) != null) {
         throw new IllegalStateException("Config schema identity was published while reserved: " + key);
      }

      this.schemas.add(schema);
   }

   private static ConfigManager.RegistrationKey getRegistrationKey(ConfigSchemaDefinition definition) {
      if (definition.getType() == ConfigSchemaType.SERVER) {
         return new ConfigManager.RegistrationKey(definition.getType(), definition.getServerKey());
      } else if (definition.getType() == ConfigSchemaType.CLIENT) {
         Path path = definition.getRegistrationPath()
            .orElseThrow(() -> new IllegalArgumentException("Client schemas must have a backing file."))
            .toAbsolutePath()
            .normalize();
         return new ConfigManager.RegistrationKey(definition.getType(), path);
      } else if (definition.getType() == ConfigSchemaType.CLIENT_PER_WORLD) {
         Path path = definition.getDefaultPath()
            .orElseThrow(() -> new IllegalArgumentException("Client-world schemas must have a default file."))
            .toAbsolutePath()
            .normalize();
         return new ConfigManager.RegistrationKey(definition.getType(), path);
      } else {
         throw new IllegalArgumentException("Unsupported config schema type: " + definition.getType());
      }
   }

   public void startWatching() {
      this.clientFileWatcher.start();
      this.serverFileWatcher.start();
   }

   public void onWorldStarted() {
      List<ConfigSchema> schemas = this.getConfigSchemaSnapshot();
      schemas.forEach(ConfigSchema::invalidatePaths);
      schemas.forEach(ConfigSchema::promotePendingValuesAfterWorldRestart);
   }

   public void onClientServerIdentityReceived() {
      List<ConfigSchema> schemas = this.getClientWorldSchemas();
      schemas.forEach(ConfigSchema::invalidatePaths);
      schemas.forEach(ConfigSchema::promotePendingValuesAfterWorldRestart);
   }

   public void onClientWorldStopped() {
      List<ConfigSchema> schemas = this.getClientWorldSchemas();
      schemas.forEach(ConfigSchema::invalidatePaths);
      schemas.forEach(ConfigSchema::loadIfNeeded);
   }

   public void onServerStopped() {
      Collection<ConfigSchema.ServerSynchronization> synchronizations = this.getServerSynchronizations();
      synchronizations.forEach(synchronization -> synchronization.getSchema().invalidatePaths());
      synchronizations.forEach(synchronization -> {
         synchronization.clearRemoteSnapshot();
         synchronization.getSchema().loadIfNeeded();
      });
   }

   public void logUntranslatedKeysIfReady() {
      if (this.logUntranslatedKeys) {
         this.getConfigSchemaSnapshot().forEach(ConfigSchema::logUntranslatedKeysIfReady);
      }
   }

   public Collection<? extends IConfigSchema> getSchemas() {
      return this.getConfigSchemaSnapshot();
   }

   public Collection<ConfigSchema.ServerSynchronization> getServerSynchronizations() {
      return this.getConfigSchemaSnapshot().stream().flatMap(schema -> schema.getServerSynchronization().stream()).toList();
   }

   private List<ConfigSchema> getClientWorldSchemas() {
      return this.getConfigSchemaSnapshot().stream().filter(schema -> schema.getType() == ConfigSchemaType.CLIENT_PER_WORLD).toList();
   }

   public Optional<ConfigSchema.ServerSynchronization> getServerSynchronization(ServerConfigKey key) {
      ConfigManager.RegistrationKey registrationKey = new ConfigManager.RegistrationKey(ConfigSchemaType.SERVER, key);
      ConfigSchema schema;
      synchronized (this) {
         schema = this.schemasByKey.get(registrationKey);
      }

      return Optional.ofNullable(schema).flatMap(ConfigSchema::getServerSynchronization);
   }

   private synchronized List<ConfigSchema> getConfigSchemaSnapshot() {
      return List.copyOf(this.schemas);
   }

   private static final class FileWatcherRegistration {
      private final String threadName;
      private final ConfigFileWatcherSettings settings;
      private final String ownershipName;
      private boolean initialized;
      private boolean startRequested;
      @Nullable
      private FileWatcher fileWatcher;

      private FileWatcherRegistration(String threadName, ConfigFileWatcherSettings settings, String ownershipName) {
         this.threadName = threadName;
         this.settings = settings;
         this.ownershipName = ownershipName;
      }

      @Nullable
      private synchronized FileWatcher getOrCreate() {
         if (!this.initialized) {
            this.initialized = true;
            this.fileWatcher = this.createFileWatcher();
            if (this.startRequested && this.fileWatcher != null) {
               this.fileWatcher.start();
            }
         }

         return this.fileWatcher;
      }

      private synchronized void start() {
         if (!this.startRequested) {
            this.startRequested = true;
            if (this.fileWatcher != null) {
               this.fileWatcher.start();
            }
         }
      }

      @Nullable
      private FileWatcher createFileWatcher() {
         if (!this.settings.enabled()) {
            ConfigManager.LOGGER.info("Automatic {} config file watching is disabled.", this.ownershipName);
            return null;
         }

         try {
            return new FileWatcher(
               this.threadName + " " + this.ownershipName, this.settings.changeSettlingDelay(), this.settings.missingDirectoryRetryInterval()
            );
         } catch (FileWatcherUnavailableException e) {
            ConfigManager.LOGGER.error("Automatic {} config file watching is unavailable.", this.ownershipName, e);
            return null;
         }
      }
   }

   private record RegistrationKey(ConfigSchemaType type, Object identity) {
   }
}
