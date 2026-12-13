package net.mezzdev.config.schema;

import com.google.gson.JsonElement;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.mezzdev.config.api.migration.ConfigMigrationStatus;
import net.mezzdev.config.api.schema.ConfigSchemaType;
import net.mezzdev.config.api.schema.IConfigSchema;
import net.mezzdev.config.api.schema.update.IConfigBatchUpdater;
import net.mezzdev.config.api.value.change.IAppliedConfigValueChange;
import net.mezzdev.config.api.value.change.IConfigValueBatchChangeListener;
import net.mezzdev.config.api.value.editor.ConfigValueRestartRequirement;
import net.mezzdev.config.api.value.serializer.IDeserializeResult;
import net.mezzdev.config.file.ConfigFileReader;
import net.mezzdev.config.file.ConfigFileTransaction;
import net.mezzdev.config.file.ConfigFileUtil;
import net.mezzdev.config.file.ConfigFileValueAdapter;
import net.mezzdev.config.file.ConfigFileValueCodec;
import net.mezzdev.config.file.ConfigSerializer;
import net.mezzdev.config.migration.ConfigMigrationResult;
import net.mezzdev.config.modshade.net.mezzdev.deduplicatingrunner.DeduplicatingRunner;
import net.mezzdev.config.modshade.net.mezzdev.filewatcher.FileWatcher;
import net.mezzdev.config.server.ServerConfigKey;
import net.mezzdev.config.server.ServerConfigRuntime;
import net.mezzdev.config.server.ServerConfigValueData;
import net.mezzdev.config.sorting.SortingConfig;
import net.mezzdev.config.util.ErrorUtil;
import net.mezzdev.config.util.ListenerList;
import net.mezzdev.config.value.AppliedConfigValueChange;
import net.mezzdev.config.value.ConfigValue;
import net.mezzdev.config.value.ConfigValueOwner;
import net.mezzdev.config.value.ConfigValueUpdate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Nullable;

public final class ConfigSchema implements IConfigSchema, ConfigValueOwner {
   private static final Logger LOGGER = LogManager.getLogger();
   private static final Duration SAVE_DELAY_TIME = Duration.ofSeconds(2L);
   private static final int LOCALIZATION_SAVE_RETRY_LIMIT = 30;
   private final ConfigSchemaDefinition definition;
   private final ConfigSchemaPathResolver pathResolver;
   private final EnumSet<ConfigSchema.PendingLoad> pendingLoad = EnumSet.allOf(ConfigSchema.PendingLoad.class);
   private final AtomicLong changeVersion = new AtomicLong();
   private final DeduplicatingRunner delayedSave;
   @Nullable
   private final FileWatcher fileWatcher;
   private ConfigSchema.ActiveFiles activeFiles = ConfigSchema.ActiveFiles.NONE;
   @Nullable
   private Path pendingSavePath;
   private final Set<Path> pendingFileChanges = new HashSet<>();
   @Nullable
   private final ConfigSchema.ServerSynchronization serverSynchronization;
   private boolean restartValuesInitialized;
   private final boolean logUntranslatedKeys;
   private boolean translationKeysChecked;
   private volatile boolean remotelyActive;
   private boolean migrationCompleted;
   private final Consumer<? super Collection<Path>> pathReservation;
   @Nullable
   private List<Runnable> pendingNotifications;

   private ConfigSchema(
      ConfigSchemaDefinition definition,
      ConfigSchemaPathResolver pathResolver,
      @Nullable FileWatcher fileWatcher,
      boolean logUntranslatedKeys,
      Consumer<? super Collection<Path>> pathReservation
   ) {
      this.definition = definition;
      this.pathResolver = pathResolver;
      this.fileWatcher = fileWatcher;
      this.logUntranslatedKeys = logUntranslatedKeys;
      this.pathReservation = pathReservation;
      this.delayedSave = new DeduplicatingRunner(SAVE_DELAY_TIME, definition.scheduler);
      if (definition.serverKey == null) {
         this.serverSynchronization = null;
      } else {
         this.serverSynchronization = new ConfigSchema.ServerSynchronization(definition.serverKey);
      }
   }

   static ConfigSchema create(
      ConfigSchemaDefinition definition,
      @Nullable FileWatcher fileWatcher,
      boolean logUntranslatedKeys,
      Consumer<? super Collection<Path>> pathReservation,
      Consumer<ConfigSchema> publish
   ) {
      ErrorUtil.checkNotNull(pathReservation, "pathReservation");
      ErrorUtil.checkNotNull(publish, "publish");
      ConfigSchema schema = new ConfigSchema(definition, definition.pathResolver, fileWatcher, logUntranslatedKeys, pathReservation);

      try {
         schema.withLock(() -> {
            pathReservation.accept(definition.pathResolver.getPersistentReservationPaths());
            schema.loadInitialValues();
         });
         publish.accept(schema);
         return schema;
      } catch (RuntimeException | Error e) {
         schema.withLock(() -> {
            schema.closeFailedInitialization(e);
            definition.resetValues();
            schema.pendingNotifications = null;
         });
         throw e;
      }
   }

   static ConfigSchema createInactive(ConfigSchemaDefinition definition) {
      ConfigSchema schema = new ConfigSchema(definition, Optional::empty, null, false, paths -> {});
      schema.withLock(() -> {
         schema.pendingLoad.clear();
         definition.bindValues(schema);
         schema.completeInactiveMigration();
      });
      return schema;
   }

   private void withLock(Runnable action) {
      this.withLock(() -> {
         action.run();
         return null;
      });
   }

   private <T> T withLock(Supplier<T> action) {
      if (Thread.holdsLock(this)) {
         return action.get();
      }

      List<Runnable> notifications = null;

      Object var4;
      try {
         synchronized (this) {
            try {
               var4 = action.get();
            } finally {
               notifications = this.pendingNotifications;
               this.pendingNotifications = null;
            }
         }
      } finally {
         if (notifications != null) {
            notifications.forEach(Runnable::run);
         }
      }

      return (T)var4;
   }

   private void queueNotification(Runnable notification) {
      if (this.pendingNotifications == null) {
         this.pendingNotifications = new ArrayList<>();
      }

      this.pendingNotifications.add(notification);
   }

   public void loadIfNeeded() {
      this.withLock(() -> {
         if (!this.pendingLoad.isEmpty()) {
            this.loadFiles().ifPresent(loaded -> this.finishLoad(this.validateReload(loaded)));
         }
      });
   }

   private void loadInitialValues() {
      this.loadFiles().ifPresent(loaded -> {
         if (this.isSynchronizedServerSchema()) {
            this.validateCurrentServerSnapshot();
         }

         ConfigSchema.LoadResult result = this.createLoadResult(loaded.previousState(), loaded.initialSaves());
         this.saveInitialFiles(result.initialSaves());
         this.definition.bindValues(this);
         this.notifyChanges(result.effectiveChanges(), result.pendingChanges());
      });
   }

   private void finishLoad(ConfigSchema.LoadResult loadResult) {
      this.notifyChanges(loadResult.effectiveChanges(), loadResult.pendingChanges());
      this.saveInitialFiles(loadResult.initialSaves());
   }

   private void saveInitialFiles(List<ConfigSchema.InitialSave> initialSaves) {
      for (ConfigSchema.InitialSave initialSave : initialSaves) {
         if (this.definition.mode.synchronousFileAccess()) {
            this.saveInitialFile(initialSave);
         } else {
            this.saveInitialFileAfterLocalizationLoads(initialSave, 0);
         }
      }
   }

   private Optional<ConfigSchema.FileLoadResult> loadFiles() {
      Path previousDefaultPath = this.activeFiles.defaultPath();
      Path previousPath = this.activeFiles.path();
      Path defaultPath = previousDefaultPath;
      Path path = previousPath;
      if (this.pendingLoad.contains(ConfigSchema.PendingLoad.CHECK_PATHS)) {
         defaultPath = this.pathResolver.resolveDefaultPath().map(Path::normalize).orElse(null);
         path = this.pathResolver.resolvePath().map(Path::normalize).orElse(null);
      }

      boolean activePathChanged = !Objects.equals(path, previousPath);
      boolean pathsChanged = activePathChanged || !Objects.equals(defaultPath, previousDefaultPath);
      boolean reloadValues = pathsChanged || this.pendingLoad.contains(ConfigSchema.PendingLoad.RELOAD_VALUES);
      boolean switchingFromRemoteValues = this.remotelyActive && path != null;
      if (!reloadValues && !switchingFromRemoteValues) {
         this.pendingLoad.clear();
         return Optional.empty();
      }

      ConfigSchema.LoadState previousState = new ConfigSchema.LoadState(
         this.getEffectiveValues(), this.getPendingValues(), this.restartValuesInitialized, this.remotelyActive, this.usesDeclaredDefaults()
      );
      if (pathsChanged) {
         this.transitionActivePaths(defaultPath, path, previousDefaultPath, previousPath);
      }

      this.pendingLoad.clear();
      if (this.isSynchronizedServerSchema() && this.remotelyActive && path == null) {
         this.pendingFileChanges.clear();
         return Optional.of(new ConfigSchema.FileLoadResult(previousState, List.of()));
      }

      if (path != null) {
         this.remotelyActive = false;
      }

      if (path == null) {
         this.pendingFileChanges.clear();
         List<ConfigSchema.InitialSave> initialSaves = getInitialSaves(defaultPath, null, activePathChanged, false, true, null);
         if (previousPath != null) {
            this.resetValuesToDefaults();
         }

         return Optional.of(new ConfigSchema.FileLoadResult(previousState, initialSaves));
      } else {
         if (!reloadValues) {
            return Optional.of(new ConfigSchema.FileLoadResult(previousState, List.of()));
         }

         Map<Path, ConfigFileReader.Contents> preparedFileLoads = new LinkedHashMap<>();
         if (!this.pendingFileChanges.isEmpty()) {
            boolean allFilesUnchanged = true;

            for (Path changedPath : this.pendingFileChanges) {
               try {
                  ConfigFileReader.Contents contents = ConfigFileReader.read(changedPath);
                  preparedFileLoads.put(changedPath, contents);
                  allFilesUnchanged &= ConfigSerializer.isFileUnchangedSinceLastSave(changedPath, contents.fingerprint());
               } catch (IOException | ConfigFileReader.MalformedFileException e) {
                  ConfigSerializer.clearLastSavedFileFingerprint(changedPath);
                  allFilesUnchanged = false;
               }
            }

            this.pendingFileChanges.clear();
            if (allFilesUnchanged) {
               return Optional.of(new ConfigSchema.FileLoadResult(previousState, List.of()));
            }
         }

         this.resetValuesToDefaults();
         this.load(defaultPath, preparedFileLoads);
         ConfigSchema.MigrationAttempt migrationAttempt = this.attemptMigration(path);
         String loadedFingerprint = null;
         if (migrationAttempt != ConfigSchema.MigrationAttempt.MIGRATED) {
            loadedFingerprint = this.load(path, preparedFileLoads);
         }

         if (!this.restartValuesInitialized) {
            this.promotePendingValuesWithoutNotifying(ConfigValueRestartRequirement.GAME_RESTART);
            this.restartValuesInitialized = true;
         }

         return Optional.of(
            new ConfigSchema.FileLoadResult(
               previousState,
               getInitialSaves(
                  defaultPath,
                  path,
                  activePathChanged,
                  this.isSynchronizedServerSchema(),
                  migrationAttempt != ConfigSchema.MigrationAttempt.FAILED,
                  loadedFingerprint
               )
            )
         );
      }
   }

   public void invalidatePaths() {
      this.withLock(() -> this.pendingLoad.add(ConfigSchema.PendingLoad.CHECK_PATHS));
   }

   private ConfigSchema.MigrationAttempt attemptMigration(Path destinationPath) {
      ConfigMigrationSpec migrationSpec = this.definition.migrationSpec;
      if (migrationSpec != null && !this.migrationCompleted) {
         ConfigMigrationResult result = this.runMigration(destinationPath);
         this.completeMigration(result);

         return switch (result.getStatus()) {
            case MIGRATED -> ConfigSchema.MigrationAttempt.MIGRATED;
            case FAILED -> ConfigSchema.MigrationAttempt.FAILED;
            default -> ConfigSchema.MigrationAttempt.SKIPPED;
         };
      } else {
         return ConfigSchema.MigrationAttempt.NOT_ATTEMPTED;
      }
   }

   private ConfigMigrationResult runMigration(Path destinationPath) {
      ConfigMigrationSpec migrationSpec = this.definition.migrationSpec;
      if (migrationSpec == null) {
         throw new IllegalStateException("Config schema has no registered legacy source or migration.");
      }

      destinationPath = destinationPath.toAbsolutePath().normalize();
      Path legacyPath = null;
      Path legacyBackupPath = null;
      ConfigMigrationContext context = null;

      try {
         if (Files.exists(destinationPath)) {
            return new ConfigMigrationResult(ConfigMigrationStatus.SKIPPED_DESTINATION_EXISTS, destinationPath, null, null, null);
         }

         legacyPath = migrationSpec.legacyPaths().stream().filter(x$0 -> Files.exists(x$0)).findFirst().orElse(null);
         if (legacyPath == null) {
            return new ConfigMigrationResult(ConfigMigrationStatus.SKIPPED_NO_LEGACY_FILE, destinationPath, null, null, null);
         }

         legacyBackupPath = ConfigFileUtil.backUpFile(legacyPath);
         context = new ConfigMigrationContext(this);

         try {
            if (migrationSpec.loadsAlternateSource()) {
               context.addParseResult(ConfigSerializer.parseMigrationUpdates(legacyPath, this.definition.categories));
            } else {
               migrationSpec.migrate(legacyPath, context);
            }
         } finally {
            context.close();
         }

         if (!context.hasUpdates() && !context.getDiagnostics().isEmpty()) {
            throw new IllegalArgumentException("Legacy config parsing produced no usable updates; see migration diagnostics.");
         }

         this.commitMigration(destinationPath, legacyBackupPath, context);
         ConfigMigrationResult result = new ConfigMigrationResult(
            ConfigMigrationStatus.MIGRATED,
            destinationPath,
            legacyPath,
            legacyBackupPath,
            context.getValueUpdates().size(),
            context.getRejectedValueCount(),
            context.getDiagnostics(),
            null
         );
         LOGGER.info("Migrated legacy config file '{}' to '{}'; the source was preserved and backed up at '{}'.", legacyPath, destinationPath, legacyBackupPath);
         return result;
      } catch (Exception failure) {
         if (failure instanceof InterruptedException) {
            Thread.currentThread().interrupt();
         }

         int rejectedValueCount = 0;
         List<String> diagnostics = List.of();
         if (context != null) {
            rejectedValueCount = context.getRejectedValueCount();
            diagnostics = context.getDiagnostics();
         }

         ConfigMigrationResult result = new ConfigMigrationResult(
            ConfigMigrationStatus.FAILED, destinationPath, legacyPath, legacyBackupPath, 0, rejectedValueCount, diagnostics, failure
         );
         LOGGER.error(
            "Failed to migrate legacy config file '{}' to '{}'; no migration updates were applied and the source was preserved.",
            legacyPath,
            destinationPath,
            failure
         );
         return result;
      }
   }

   private void completeMigration(ConfigMigrationResult result) {
      this.migrationCompleted = true;
      this.queueNotification(() -> {
         try {
            this.definition.migrationSpec.onMigrationComplete(result);
         } catch (RuntimeException callbackFailure) {
            LOGGER.error("Failed to handle the completed legacy config migration for '{}'.", this.definition.id, callbackFailure);
         }
      });
   }

   private void commitMigration(Path destinationPath, Path legacyBackupPath, ConfigMigrationContext context) throws IOException {
      List<ConfigValueUpdate<?>> valueUpdates = context.getValueUpdates();
      this.validateUpdates(valueUpdates);
      Map<ConfigValue<?>, Object> updatedValues = getUpdatedValues(valueUpdates);
      List<String> serializedSchema = ConfigSerializer.serializePendingSave(
         this.definition.categories, this.definition.mode.serializationSettings(), updatedValues
      );
      this.validateProspectiveServerSnapshot(updatedValues);
      List<SortingConfig.MigrationUpdate<?>> sortingUpdates = context.getSortingUpdates();
      Map<Path, List<String>> outputs = new LinkedHashMap<>();
      putMigrationOutput(outputs, destinationPath, serializedSchema);

      for (SortingConfig.MigrationUpdate<?> sortingUpdate : sortingUpdates) {
         putMigrationOutput(outputs, sortingUpdate.path(), sortingUpdate.serialized());
      }

      for (Path legacyPath : this.definition.migrationSpec.legacyPaths()) {
         if (outputs.containsKey(legacyPath)) {
            throw new IllegalArgumentException("Migration updates must not overwrite a registered legacy file: " + legacyPath);
         }
      }

      if (outputs.containsKey(legacyBackupPath)) {
         throw new IllegalArgumentException("Migration updates must not overwrite the legacy file backup: " + legacyBackupPath);
      }

      Map<ConfigValue<?>, Object> previousEffectiveValues = this.getEffectiveValues();
      Map<ConfigValue<?>, Object> previousPendingValues = this.getPendingValues();
      List<SortingConfig.MigrationUpdate<?>> appliedSortingUpdates = new ArrayList<>();
      boolean schemaUpdatesApplied = false;

      try {
         applyUpdatesAtomically(valueUpdates);
         schemaUpdatesApplied = true;

         for (SortingConfig.MigrationUpdate<?> sortingUpdate : sortingUpdates) {
            sortingUpdate.apply();
            appliedSortingUpdates.add(sortingUpdate);
         }

         ConfigFileTransaction.write(outputs, Set.of(destinationPath));
      } catch (IOException | RuntimeException | Error var18) {
         Throwable failure = var18;

         for (int index = appliedSortingUpdates.size() - 1; index >= 0; index--) {
            try {
               appliedSortingUpdates.get(index).rollback();
            } catch (RuntimeException | Error rollbackFailure) {
               failure.addSuppressed(rollbackFailure);
            }
         }

         if (schemaUpdatesApplied) {
            try {
               this.restoreValues(previousEffectiveValues, previousPendingValues);
            } catch (RuntimeException | Error rollbackFailure) {
               failure.addSuppressed(rollbackFailure);
            }
         }

         throw failure;
      }

      for (SortingConfig.MigrationUpdate<?> sortingUpdate : sortingUpdates) {
         this.queueNotification(sortingUpdate::notifyIfChanged);
      }
   }

   private static void putMigrationOutput(Map<Path, List<String>> outputs, Path path, List<String> serialized) {
      path = path.toAbsolutePath().normalize();
      if (outputs.putIfAbsent(path, serialized) != null) {
         throw new IllegalArgumentException("Migration cannot update the same destination more than once: " + path);
      }
   }

   private void completeInactiveMigration() {
      if (this.definition.migrationSpec != null && !this.migrationCompleted) {
         this.completeMigration(new ConfigMigrationResult(ConfigMigrationStatus.SKIPPED_INACTIVE, null, null, null, null));
      }
   }

   private ConfigSchema.LoadResult validateReload(ConfigSchema.FileLoadResult loaded) {
      ConfigSchema.LoadState previousState = loaded.previousState();
      List<ConfigSchema.InitialSave> initialSaves = loaded.initialSaves();
      if (!this.isSynchronizedServerSchema()) {
         return this.createLoadResult(previousState, initialSaves);
      }

      try {
         this.validateCurrentServerSnapshot();
         return this.createLoadResult(previousState, initialSaves);
      } catch (RuntimeException e) {
         this.restoreValues(previousState.effectiveValues(), previousState.pendingValues());
         this.restartValuesInitialized = previousState.restartValuesInitialized();
         this.remotelyActive = previousState.remotelyActive();
         LOGGER.error("Rejected unsynchronizable server config file state for '{}'; keeping the previous authoritative values.", this.activeFiles.path(), e);
         return this.createLoadResult(previousState, List.of());
      }
   }

   private ConfigSchema.LoadResult createLoadResult(ConfigSchema.LoadState previousState, List<ConfigSchema.InitialSave> initialSaves) {
      return new ConfigSchema.LoadResult(
         this.getChanges(previousState.effectiveValues(), false, previousState.usesDeclaredDefaults()),
         this.getChanges(previousState.pendingValues(), true, previousState.usesDeclaredDefaults()),
         List.copyOf(initialSaves)
      );
   }

   @Nullable
   private String load(@Nullable Path path, Map<Path, ConfigFileReader.Contents> preparedFileLoads) {
      if (path != null && Files.exists(path)) {
         try {
            ConfigFileReader.Contents contents = preparedFileLoads.get(path);
            if (contents == null) {
               return ConfigSerializer.loadWithoutNotifyingAndGetFingerprint(path, this.definition.categories, this.definition.mode.serializationSettings());
            }

            ConfigSerializer.applyContentsWithoutNotifying(path, this.definition.categories, this.definition.mode.serializationSettings(), contents);
            return contents.fingerprint();
         } catch (IOException e) {
            this.handleFileError("load", path, e);
            return null;
         }
      } else {
         return null;
      }
   }

   private static List<ConfigSchema.InitialSave> getInitialSaves(
      @Nullable Path defaultPath,
      @Nullable Path path,
      boolean activePathChanged,
      boolean createActiveFileOnActivation,
      boolean allowActiveInitialSave,
      @Nullable String loadedFingerprint
   ) {
      List<ConfigSchema.InitialSave> initialSaves = new ArrayList<>(2);
      if (defaultPath != null && !Files.exists(defaultPath)) {
         initialSaves.add(new ConfigSchema.InitialSave(defaultPath, true, null));
      }

      if (allowActiveInitialSave
         && path != null
         && !path.equals(defaultPath)
         && activePathChanged
         && (createActiveFileOnActivation || defaultPath == null || Files.exists(path))) {
         initialSaves.add(new ConfigSchema.InitialSave(path, false, loadedFingerprint));
      }

      return List.copyOf(initialSaves);
   }

   private Map<ConfigValue<?>, Object> getEffectiveValues() {
      Map<ConfigValue<?>, Object> values = new IdentityHashMap<>();
      this.getConfigValues().forEach(configValue -> values.put((ConfigValue<?>)configValue, configValue.getEffectiveValueWithoutLoading()));
      return values;
   }

   private Map<ConfigValue<?>, Object> getPendingValues() {
      Map<ConfigValue<?>, Object> values = new IdentityHashMap<>();
      this.getConfigValues().forEach(configValue -> values.put((ConfigValue<?>)configValue, configValue.getPendingValueWithoutLoading()));
      return values;
   }

   private List<AppliedConfigValueChange<?>> getEffectiveChanges(Map<ConfigValue<?>, Object> previousValues) {
      return this.getChanges(previousValues, false);
   }

   private List<AppliedConfigValueChange<?>> getPendingChanges(Map<ConfigValue<?>, Object> previousValues) {
      return this.getChanges(previousValues, true);
   }

   private List<AppliedConfigValueChange<?>> getChanges(Map<ConfigValue<?>, Object> previousValues, boolean pending) {
      return this.getChanges(previousValues, pending, false);
   }

   private List<AppliedConfigValueChange<?>> getChanges(Map<ConfigValue<?>, Object> previousValues, boolean pending, boolean previouslyUsedDeclaredDefaults) {
      List<AppliedConfigValueChange<?>> changes = new ArrayList<>();

      for (ConfigValue<?> configValue : this.getConfigValues()) {
         Object oldValue = previousValues.get(configValue);
         if (previouslyUsedDeclaredDefaults) {
            oldValue = configValue.getDefaultValue();
         }

         AppliedConfigValueChange<?> change = getChange(configValue, oldValue, pending, this.usesDeclaredDefaults());
         if (change != null) {
            changes.add(change);
         }
      }

      return List.copyOf(changes);
   }

   private Collection<ConfigValue<?>> getConfigValues() {
      return this.definition.categories.stream().flatMap(category -> category.getConfigValues().stream()).toList();
   }

   @Nullable
   private static <T> AppliedConfigValueChange<T> getChange(ConfigValue<T> configValue, Object oldValue, boolean pending, boolean useDeclaredDefault) {
      T currentValue;
      if (useDeclaredDefault) {
         currentValue = configValue.getDefaultValue();
      } else if (pending) {
         currentValue = configValue.getPendingValueWithoutLoading();
      } else {
         currentValue = configValue.getEffectiveValueWithoutLoading();
      }

      return !Objects.equals(oldValue, currentValue) ? new AppliedConfigValueChange<>(configValue, (T)oldValue, currentValue) : null;
   }

   private void resetValuesToDefaults() {
      this.getConfigValues().forEach(ConfigValue::resetToDefaultWithoutNotifying);
   }

   private void resetAllValuesToDefaults() {
      this.getConfigValues().forEach(ConfigValue::resetAllToDefaultWithoutNotifying);
   }

   private void restoreValues(Map<ConfigValue<?>, Object> effectiveValues, Map<ConfigValue<?>, Object> pendingValues) {
      for (ConfigValue<?> configValue : this.getConfigValues()) {
         restoreValue(configValue, effectiveValues.get(configValue), pendingValues.get(configValue));
      }
   }

   private static <T> void restoreValue(ConfigValue<T> configValue, Object effectiveValue, Object pendingValue) {
      T typedEffectiveValue = (T)effectiveValue;
      T typedPendingValue = (T)pendingValue;
      configValue.setSynchronizedValuesWithoutNotifying(typedEffectiveValue, typedPendingValue);
   }

   public void promotePendingValuesAfterWorldRestart() {
      this.withLock(() -> {
         this.loadIfNeeded();
         if (this.activeFiles.path() != null) {
            ConfigValueRestartRequirement boundary = ConfigValueRestartRequirement.WORLD_RESTART;
            if (!this.restartValuesInitialized) {
               boundary = ConfigValueRestartRequirement.GAME_RESTART;
            }

            List<AppliedConfigValueChange<?>> changes = this.promotePendingValuesWithoutNotifying(boundary);
            this.restartValuesInitialized = true;
            this.notifyChanges(changes, List.of());
         }
      });
   }

   private List<AppliedConfigValueChange<?>> promotePendingValuesWithoutNotifying(ConfigValueRestartRequirement boundary) {
      List<AppliedConfigValueChange<?>> changes = new ArrayList<>();

      for (ConfigValue<?> configValue : this.getConfigValues()) {
         ConfigValueRestartRequirement requirement = configValue.getRestartRequirement();
         if (requirement != ConfigValueRestartRequirement.NONE && (boundary != ConfigValueRestartRequirement.WORLD_RESTART || requirement == boundary)) {
            AppliedConfigValueChange<?> change = configValue.promotePendingValueWithoutNotifying();
            if (change != null) {
               changes.add(change);
            }
         }
      }

      return List.copyOf(changes);
   }

   private void setActivePaths(@Nullable Path defaultPath, @Nullable Path path) {
      if (!Objects.equals(this.activeFiles.defaultPath(), defaultPath) || !Objects.equals(this.activeFiles.path(), path)) {
         this.flushPendingSaveIfNeeded();
         ConfigSchema.ActiveFiles nextFiles = this.watchFiles(defaultPath, path);

         try {
            this.activeFiles.close();
         } catch (RuntimeException | Error e) {
            nextFiles.closeAfterFailure(e);
            throw e;
         }

         this.pendingFileChanges.clear();
         this.activeFiles = nextFiles;
      }
   }

   private ConfigSchema.ActiveFiles watchFiles(@Nullable Path defaultPath, @Nullable Path path) {
      Runnable removeDefaultCallback = null;
      if (this.fileWatcher != null && defaultPath != null) {
         removeDefaultCallback = this.fileWatcher.addCallback(defaultPath, () -> this.onFileChanged(defaultPath));
      }

      try {
         Runnable removeCallback = null;
         if (this.fileWatcher != null && path != null && !path.equals(defaultPath)) {
            removeCallback = this.fileWatcher.addCallback(path, () -> this.onFileChanged(path));
         }

         return new ConfigSchema.ActiveFiles(defaultPath, path, removeDefaultCallback, removeCallback);
      } catch (RuntimeException | Error e) {
         if (removeDefaultCallback != null) {
            try {
               removeDefaultCallback.run();
            } catch (RuntimeException | Error cleanupFailure) {
               e.addSuppressed(cleanupFailure);
            }
         }

         throw e;
      }
   }

   private void updatePathReservations(@Nullable Path defaultPath, @Nullable Path path) {
      this.updatePathReservations(defaultPath, path, null, null);
   }

   private void updatePathReservations(@Nullable Path defaultPath, @Nullable Path path, @Nullable Path previousDefaultPath, @Nullable Path previousPath) {
      List<Path> paths = new ArrayList<>(this.pathResolver.getPersistentReservationPaths());
      addPathIfPresent(paths, defaultPath);
      addPathIfPresent(paths, path);
      addPathIfPresent(paths, previousDefaultPath);
      addPathIfPresent(paths, previousPath);
      this.pathReservation.accept(paths);
   }

   private static void addPathIfPresent(List<Path> paths, @Nullable Path path) {
      if (path != null) {
         paths.add(path);
      }
   }

   private void transitionActivePaths(@Nullable Path defaultPath, @Nullable Path path, @Nullable Path previousDefaultPath, @Nullable Path previousPath) {
      this.updatePathReservations(defaultPath, path, previousDefaultPath, previousPath);

      try {
         this.setActivePaths(defaultPath, path);
      } catch (RuntimeException | Error e) {
         try {
            this.updatePathReservations(previousDefaultPath, previousPath);
         } catch (RuntimeException | Error reservationFailure) {
            e.addSuppressed(reservationFailure);
         }

         throw e;
      }

      this.updatePathReservations(defaultPath, path);
   }

   private void flushPendingSaveIfNeeded() {
      Path pendingPath = this.pendingSavePath;
      if (pendingPath != null && Objects.equals(this.activeFiles.path(), pendingPath)) {
         this.save(pendingPath);
      }
   }

   private void onFileChanged(Path changedPath) {
      this.withLock(() -> {
         if (Objects.equals(changedPath, this.activeFiles.defaultPath()) || Objects.equals(changedPath, this.activeFiles.path())) {
            this.pendingFileChanges.add(changedPath);
            this.pendingLoad.add(ConfigSchema.PendingLoad.RELOAD_VALUES);
            if (this.serverSynchronization != null) {
               this.queueNotification(this.serverSynchronization.snapshotNotifications());
            }
         }
      });
   }

   private void closeFailedInitialization(Throwable failure) {
      ConfigSchema.ActiveFiles files = this.activeFiles;
      this.activeFiles = ConfigSchema.ActiveFiles.NONE;
      files.closeAfterFailure(failure);

      try {
         this.pathReservation.accept(List.of());
      } catch (RuntimeException | Error rollbackFailure) {
         failure.addSuppressed(rollbackFailure);
      }

      this.pendingSavePath = null;
   }

   private void saveAfterLocalizationLoads(Path path, int attempt) {
      this.withLock(() -> {
         if (Objects.equals(path, this.activeFiles.path()) || Objects.equals(path, this.pendingSavePath)) {
            if (this.definition.mode.waitForLocalization() && !ConfigSerializer.canLocalizeComments()) {
               if (attempt == 0) {
                  LOGGER.debug("Localization has not loaded yet, waiting to save the config file: {}", path);
               }

               if (attempt >= 30) {
                  LOGGER.debug("Localization did not load before the config save retry limit, saving with translation keys: {}", path);
                  this.save(path);
               } else {
                  this.delayedSave.run(() -> this.saveAfterLocalizationLoads(path, attempt + 1));
               }
            } else {
               this.save(path);
            }
         }
      });
   }

   private void saveInitialFileAfterLocalizationLoads(ConfigSchema.InitialSave initialSave, int attempt) {
      this.withLock(() -> {
         Path path = initialSave.path();
         if (initialSave.defaults()) {
            if (!Objects.equals(path, this.activeFiles.defaultPath()) || Files.exists(path)) {
               return;
            }
         } else if (!Objects.equals(path, this.activeFiles.path())) {
            return;
         }

         if (this.definition.mode.waitForLocalization() && !ConfigSerializer.canLocalizeComments()) {
            if (attempt == 0) {
               LOGGER.debug("Localization has not loaded yet, waiting to save the config file: {}", path);
            }

            if (attempt >= 30) {
               LOGGER.debug("Localization did not load before the config save retry limit, saving with translation keys: {}", path);
               this.saveInitialFile(initialSave);
            } else {
               this.delayedSave.run(() -> this.saveInitialFileAfterLocalizationLoads(initialSave, attempt + 1));
            }
         } else {
            this.saveInitialFile(initialSave);
         }
      });
   }

   private void saveInitialFile(ConfigSchema.InitialSave initialSave) {
      this.withLock(() -> {
         try {
            if (initialSave.defaults()) {
               this.saveDefaultIfMissing(initialSave.path());
            } else {
               this.write(initialSave.path(), initialSave.loadedFingerprint());
            }
         } catch (IOException e) {
            this.handleFileError("save", initialSave.path(), e);
         }
      });
   }

   private void save(Path path) {
      this.withLock(() -> {
         try {
            this.write(path);
         } catch (IOException e) {
            this.handleFileError("save", path, e);
         } finally {
            if (Objects.equals(this.pendingSavePath, path)) {
               this.pendingSavePath = null;
            }
         }
      });
   }

   private void write(Path path) throws IOException {
      this.write(path, null);
   }

   private void write(Path path, @Nullable String loadedFingerprint) throws IOException {
      Path defaultPath = this.activeFiles.defaultPath();
      if (defaultPath != null) {
         this.saveDefaultIfMissing(defaultPath);
      }

      if (this.definition.mode.serializationSettings().localizeComments()) {
         this.logUntranslatedKeysIfNeeded(path);
      }

      try {
         ConfigSerializer.save(path, this.definition.categories, this.definition.mode.serializationSettings(), loadedFingerprint);
      } catch (IOException e) {
         if (this.definition.type != ConfigSchemaType.CLIENT || loadedFingerprint == null) {
            throw e;
         }

         LOGGER.warn(
            "Failed to refresh loaded client config file '{}'; continuing with the loaded settings. The refreshed config could not be saved. Check file permissions, read-only attributes, and other programs accessing the file.",
            path,
            e
         );
      }
   }

   private void handleFileError(String action, Path path, IOException error) {
      if (this.definition.mode.synchronousFileAccess()) {
         throw new UncheckedIOException("Failed to %s config schema: %s".formatted(action, path), error);
      }

      LOGGER.error("Failed to {} config file: '{}'", action, path, error);
   }

   private void saveDefaultIfMissing(Path path) throws IOException {
      if (!Files.exists(path)) {
         ConfigSerializer.saveDefaults(path, this.definition.categories, this.definition.mode.serializationSettings());
      }
   }

   private void logUntranslatedKeysIfNeeded(Path path) {
      if (this.logUntranslatedKeys && !this.translationKeysChecked && ConfigSerializer.canLocalizeComments()) {
         this.translationKeysChecked = true;
         ConfigTranslationChecker.logUntranslatedKeys(path, this.definition.editorCategories, this.definition.categories);
      }
   }

   public void logUntranslatedKeysIfReady() {
      this.withLock(() -> {
         Path path = this.activeFiles.path();
         if (path == null) {
            path = this.activeFiles.defaultPath();
         }

         if (path != null) {
            this.logUntranslatedKeysIfNeeded(path);
         }
      });
   }

   @Override
   public void markDirty() {
      this.withLock(() -> {
         Path path = this.activeFiles.path();
         if (path != null) {
            this.pendingSavePath = path;
            this.delayedSave.run(() -> this.saveAfterLocalizationLoads(path, 0));
         }
      });
   }

   @Override
   public <T> boolean setValue(ConfigValue<T> value, T newValue) {
      return !this.batchUpdate(updater -> updater.set(value, newValue)).isEmpty();
   }

   @Override
   public List<? extends IAppliedConfigValueChange<?>> batchUpdate(Consumer<IConfigBatchUpdater> updateBatch) {
      ConfigBatchUpdater updater = createBatchUpdater(updateBatch);
      return this.applyBatchUpdates(updater.getUpdates());
   }

   private static ConfigBatchUpdater createBatchUpdater(Consumer<IConfigBatchUpdater> updateBatch) {
      ErrorUtil.checkNotNull(updateBatch, "updateBatch");
      ConfigBatchUpdater updater = new ConfigBatchUpdater();

      try {
         updateBatch.accept(updater);
      } finally {
         updater.close();
      }

      return updater;
   }

   List<AppliedConfigValueChange<?>> applyBatchUpdates(List<? extends ConfigValueUpdate<?>> updates) {
      return this.withLock(() -> {
         ErrorUtil.checkNotNull(updates, "updates");
         if (updates.isEmpty()) {
            return List.of();
         }

         this.validateUpdates(updates);
         this.loadIfNeeded();
         if (this.activeFiles.path() == null) {
            throw new IllegalStateException("Config schema has no active backing file.");
         }

         Map<ConfigValue<?>, Object> updatedValues = getUpdatedValues(updates);
         ConfigSerializer.validatePendingSave(this.definition.categories, this.definition.mode.serializationSettings(), updatedValues);
         this.validateProspectiveServerSnapshot(updatedValues);
         Map<ConfigValue<?>, Object> previousEffectiveValues = this.getEffectiveValues();
         List<AppliedConfigValueChange<?>> pendingChanges = applyUpdatesAtomically(updates);
         if (pendingChanges.isEmpty()) {
            return List.of();
         }

         this.markDirty();
         List<AppliedConfigValueChange<?>> effectiveChanges = this.getEffectiveChanges(previousEffectiveValues);
         this.notifyChanges(effectiveChanges, pendingChanges);
         return List.copyOf(pendingChanges);
      });
   }

   private static List<AppliedConfigValueChange<?>> applyUpdatesAtomically(List<? extends ConfigValueUpdate<?>> updates) {
      List<ConfigValueUpdate<?>> rollbacks = new ArrayList<>();

      for (ConfigValueUpdate<?> update : updates) {
         rollbacks.add(createRollbackUpdate(update));
      }

      List<AppliedConfigValueChange<?>> changes = new ArrayList<>();

      try {
         for (ConfigValueUpdate<?> update : updates) {
            AppliedConfigValueChange<?> change = update.apply();
            if (change != null) {
               changes.add(change);
            }
         }

         return List.copyOf(changes);
      } catch (RuntimeException | Error var7) {
         Throwable e = var7;

         for (int i = rollbacks.size() - 1; i >= 0; i--) {
            try {
               rollbacks.get(i).apply();
            } catch (RuntimeException | Error rollbackFailure) {
               e.addSuppressed(rollbackFailure);
            }
         }

         throw e;
      }
   }

   private static <T> ConfigValueUpdate<T> createRollbackUpdate(ConfigValueUpdate<T> update) {
      ConfigValue<T> configValue = update.configValue();
      return new ConfigValueUpdate<>(configValue, configValue.getPendingValueWithoutLoading());
   }

   private void validateUpdates(List<? extends ConfigValueUpdate<?>> updates) {
      Set<ConfigValue<?>> updatedValues = new HashSet<>();

      for (ConfigValueUpdate<?> update : updates) {
         ConfigValue<?> configValue = update.configValue();
         if (!this.containsConfigValue(configValue)) {
            throw new IllegalArgumentException("Config value does not belong to this schema: " + configValue.getName());
         }

         if (!updatedValues.add(configValue)) {
            throw new IllegalArgumentException("Config value cannot be updated more than once in one batch: " + configValue.getName());
         }
      }
   }

   boolean containsConfigValue(ConfigValue<?> configValue) {
      return this.definition.categories.stream().flatMap(category -> category.getConfigValues().stream()).anyMatch(value -> value == configValue);
   }

   private static Map<ConfigValue<?>, Object> getUpdatedValues(List<? extends ConfigValueUpdate<?>> updates) {
      Map<ConfigValue<?>, Object> updatedValues = new IdentityHashMap<>();
      updates.forEach(update -> updatedValues.put(update.configValue(), update.newValue()));
      return updatedValues;
   }

   @Override
   public Runnable addBatchListener(IConfigValueBatchChangeListener listener) {
      return this.definition.addBatchListener(listener);
   }

   @Override
   public Runnable addPendingBatchListener(IConfigValueBatchChangeListener listener) {
      return this.definition.addPendingBatchListener(listener);
   }

   private void notifyChanges(List<? extends AppliedConfigValueChange<?>> effectiveChanges, List<? extends AppliedConfigValueChange<?>> pendingChanges) {
      if (!effectiveChanges.isEmpty() || !pendingChanges.isEmpty()) {
         this.changeVersion.incrementAndGet();
         List<AppliedConfigValueChange<?>> immutablePendingChanges = List.copyOf(pendingChanges);
         List<AppliedConfigValueChange<?>> immutableEffectiveChanges = List.copyOf(effectiveChanges);
         Runnable pendingNotifications = ConfigValue.snapshotChangedValueNotifications(immutablePendingChanges, true);
         Runnable effectiveNotifications = ConfigValue.snapshotChangedValueNotifications(immutableEffectiveChanges, false);
         List<IConfigValueBatchChangeListener> pendingSchemaListeners = this.definition.pendingBatchListeners.snapshot();
         List<IConfigValueBatchChangeListener> effectiveSchemaListeners = this.definition.batchListeners.snapshot();
         Runnable synchronizationNotifications;
         if (this.serverSynchronization == null) {
            synchronizationNotifications = () -> {};
         } else {
            synchronizationNotifications = this.serverSynchronization.snapshotNotifications();
         }

         Path path = this.activeFiles.path();
         this.queueNotification(() -> {
            if (!immutablePendingChanges.isEmpty()) {
               pendingNotifications.run();
               notifyListeners(immutablePendingChanges, pendingSchemaListeners, "pending config schema", path);
            }

            if (!immutableEffectiveChanges.isEmpty()) {
               effectiveNotifications.run();
               notifyListeners(immutableEffectiveChanges, effectiveSchemaListeners, "config schema", path);
               synchronizationNotifications.run();
            }
         });
      }
   }

   private static void notifyListeners(
      List<? extends IAppliedConfigValueChange<?>> changes, List<IConfigValueBatchChangeListener> registeredListeners, String description, @Nullable Path path
   ) {
      for (IConfigValueBatchChangeListener listener : registeredListeners) {
         try {
            listener.onConfigValuesChanged(changes);
         } catch (RuntimeException e) {
            LOGGER.error("{} listener failed for '{}'.", description, path, e);
         }
      }
   }

   @Override
   public List<ConfigCategory> getCategories() {
      return this.definition.categories;
   }

   @Override
   public List<ConfigEditorCategory> getEditorCategories() {
      return this.definition.editorCategories;
   }

   @Override
   public String getId() {
      return this.definition.id;
   }

   @Override
   public String getModId() {
      return this.definition.modId;
   }

   @Override
   public ConfigSchemaType getType() {
      return this.definition.type;
   }

   private boolean isSynchronizedServerSchema() {
      return this.definition.type == ConfigSchemaType.SERVER;
   }

   @Override
   public boolean isActive() {
      this.loadIfNeeded();
      return this.withLock(() -> this.activeFiles.path() != null || this.isSynchronizedServerSchema() && this.remotelyActive);
   }

   @Override
   public Optional<Path> getPath() {
      this.loadIfNeeded();
      return this.withLock(() -> Optional.ofNullable(this.activeFiles.path()));
   }

   public long getChangeVersion() {
      return this.changeVersion.get();
   }

   @Override
   public <T> T getEffectiveValue(ConfigValue<T> configValue) {
      this.loadIfNeeded();
      return this.withLock(() -> this.usesDeclaredDefaults() ? configValue.getDefaultValue() : configValue.getEffectiveValueWithoutLoading());
   }

   @Override
   public <T> T getPendingValue(ConfigValue<T> configValue) {
      this.loadIfNeeded();
      return this.withLock(() -> this.usesDeclaredDefaults() ? configValue.getDefaultValue() : configValue.getPendingValueWithoutLoading());
   }

   private boolean usesDeclaredDefaults() {
      return this.definition.type != ConfigSchemaType.CLIENT && this.activeFiles.path() == null && !this.remotelyActive;
   }

   public List<ServerConfigValueData> serializeValues() {
      this.loadIfNeeded();
      return this.withLock(this::serializeCurrentValues);
   }

   private List<ServerConfigValueData> serializeCurrentValues() {
      List<ServerConfigValueData> values = new ArrayList<>();

      for (ConfigCategory category : this.definition.categories) {
         for (ConfigValue<?> value : category.getConfigValues()) {
            values.add(serializeValue(category.getName(), value));
         }
      }

      return List.copyOf(values);
   }

   private void validateCurrentServerSnapshot() {
      this.validateServerSnapshots(Map.of());
   }

   private void validateProspectiveServerSnapshot(Map<ConfigValue<?>, Object> updatedValues) {
      if (this.isSynchronizedServerSchema()) {
         this.validateServerSnapshots(updatedValues);
      }
   }

   private void validateServerSnapshots(Map<ConfigValue<?>, Object> updatedValues) {
      ServerConfigRuntime.validateSnapshot(
         this.definition.getServerKey(), this.serializeProspectiveValues(updatedValues, ConfigSchema.ServerSnapshotState.CURRENT)
      );
      boolean hasWorldRestartValue = this.getConfigValues()
         .stream()
         .anyMatch(value -> value.getRestartRequirement() == ConfigValueRestartRequirement.WORLD_RESTART);
      boolean hasGameRestartValue = this.getConfigValues()
         .stream()
         .anyMatch(value -> value.getRestartRequirement() == ConfigValueRestartRequirement.GAME_RESTART);
      if (hasWorldRestartValue) {
         ServerConfigRuntime.validateSnapshot(
            this.definition.getServerKey(), this.serializeProspectiveValues(updatedValues, ConfigSchema.ServerSnapshotState.AFTER_WORLD_RESTART)
         );
      }

      if (hasGameRestartValue) {
         ServerConfigRuntime.validateSnapshot(
            this.definition.getServerKey(), this.serializeProspectiveValues(updatedValues, ConfigSchema.ServerSnapshotState.AFTER_GAME_RESTART)
         );
      }
   }

   private List<ServerConfigValueData> serializeProspectiveValues(Map<ConfigValue<?>, Object> updatedValues, ConfigSchema.ServerSnapshotState state) {
      List<ServerConfigValueData> values = new ArrayList<>();

      for (ConfigCategory category : this.definition.categories) {
         for (ConfigValue<?> value : category.getConfigValues()) {
            values.add(serializeProspectiveValue(category.getName(), value, updatedValues, state));
         }
      }

      return List.copyOf(values);
   }

   private static <T> ServerConfigValueData serializeProspectiveValue(
      String categoryName, ConfigValue<T> value, Map<ConfigValue<?>, Object> updatedValues, ConfigSchema.ServerSnapshotState state
   ) {
      Object rawPendingValue = updatedValues.getOrDefault(value, value.getPendingValueWithoutLoading());
      T pendingValue = (T)rawPendingValue;
      T effectiveValue = value.getEffectiveValueWithoutLoading();
      ConfigValueRestartRequirement restartRequirement = value.getRestartRequirement();
      boolean updatedImmediately = updatedValues.containsKey(value) && restartRequirement == ConfigValueRestartRequirement.NONE;
      boolean promotedAfterWorldRestart = state != ConfigSchema.ServerSnapshotState.CURRENT
         && restartRequirement == ConfigValueRestartRequirement.WORLD_RESTART;
      boolean promotedAfterGameRestart = state == ConfigSchema.ServerSnapshotState.AFTER_GAME_RESTART
         && restartRequirement == ConfigValueRestartRequirement.GAME_RESTART;
      if (updatedImmediately || promotedAfterWorldRestart || promotedAfterGameRestart) {
         effectiveValue = pendingValue;
      }

      return new ServerConfigValueData(categoryName, value.getName(), ConfigFileValueAdapter.serialize(value.getSerializer(), effectiveValue));
   }

   private static <T> ServerConfigValueData serializeValue(String categoryName, ConfigValue<T> value) {
      return new ServerConfigValueData(
         categoryName, value.getName(), ConfigFileValueAdapter.serialize(value.getSerializer(), value.getEffectiveValueWithoutLoading())
      );
   }

   private List<ConfigSchema.ResolvedServerConfigValue> resolveServerValues(List<ServerConfigValueData> values, boolean allowSchemaDifferences) {
      ErrorUtil.checkNotNull(values, "values");
      Set<ConfigValue<?>> resolvedValues = new HashSet<>();
      List<ConfigSchema.ResolvedServerConfigValue> results = new ArrayList<>();

      for (ServerConfigValueData data : values) {
         Optional<ConfigCategory> optionalCategory = this.definition
            .categories
            .stream()
            .filter(candidate -> candidate.getName().equals(data.categoryName()))
            .findFirst();
         if (optionalCategory.isEmpty()) {
            if (!allowSchemaDifferences) {
               throw new IllegalArgumentException("Unknown config category: " + data.categoryName());
            }
         } else {
            Optional<ConfigValue<?>> optionalConfigValue = optionalCategory.orElseThrow().getConfigValue(data.valueName());
            if (optionalConfigValue.isEmpty()) {
               if (!allowSchemaDifferences) {
                  throw new IllegalArgumentException("Unknown config value: " + data.categoryName() + "." + data.valueName());
               }
            } else {
               ConfigValue<?> configValue = optionalConfigValue.orElseThrow();
               if (!resolvedValues.add(configValue)) {
                  throw new IllegalArgumentException("Config value was provided more than once: " + data.categoryName() + "." + data.valueName());
               }

               results.add(new ConfigSchema.ResolvedServerConfigValue(configValue, data));
            }
         }
      }

      return List.copyOf(results);
   }

   private static <T> T deserializeValue(ConfigValue<T> configValue, String serializedValue) {
      IDeserializeResult<JsonElement> decodedValue = ConfigFileValueCodec.deserialize(serializedValue);
      if (decodedValue.getDiagnostics().isEmpty() && !decodedValue.getResult().isEmpty()) {
         IDeserializeResult<T> result = ConfigFileValueAdapter.deserialize(configValue.getSerializer(), decodedValue.getResult().orElseThrow());
         if (result.getDiagnostics().isEmpty() && !result.getResult().isEmpty()) {
            return result.getResult().orElseThrow();
         }

         String diagnostics = String.join("; ", result.getDiagnostics());
         throw new IllegalArgumentException("Invalid value for '%s': %s".formatted(configValue.getName(), diagnostics));
      } else {
         String diagnostics = String.join("; ", decodedValue.getDiagnostics());
         throw new IllegalArgumentException("Invalid value for '%s': %s".formatted(configValue.getName(), diagnostics));
      }
   }

   private void applyRemoteSnapshot(List<ServerConfigValueData> values) {
      this.withLock(() -> {
         List<ConfigSchema.SynchronizedConfigValue<?>> synchronizedValues = new ArrayList<>();

         for (ConfigSchema.ResolvedServerConfigValue value : this.resolveServerValues(values, true)) {
            synchronizedValues.add(deserializeSynchronizedValue(value));
         }

         this.loadIfNeeded();
         if (this.activeFiles.path() == null) {
            Map<ConfigValue<?>, Object> previousEffectiveValues = this.getEffectiveValues();
            Map<ConfigValue<?>, Object> previousPendingValues = this.getPendingValues();
            boolean previouslyUsedDeclaredDefaults = this.usesDeclaredDefaults();
            this.resetAllValuesToDefaults();
            synchronizedValues.forEach(ConfigSchema.SynchronizedConfigValue::apply);
            this.remotelyActive = true;
            this.pendingLoad.remove(ConfigSchema.PendingLoad.RELOAD_VALUES);
            List<AppliedConfigValueChange<?>> effectiveChanges = this.getChanges(previousEffectiveValues, false, previouslyUsedDeclaredDefaults);
            List<AppliedConfigValueChange<?>> pendingChanges = this.getChanges(previousPendingValues, true, previouslyUsedDeclaredDefaults);
            this.notifyChanges(effectiveChanges, pendingChanges);
         }
      });
   }

   private static <T> ConfigSchema.SynchronizedConfigValue<T> deserializeSynchronizedValue(ConfigSchema.ResolvedServerConfigValue value) {
      ConfigValue<T> configValue = (ConfigValue<T>)value.configValue();
      T synchronizedValue = deserializeValue(configValue, value.data().serializedValue());
      return new ConfigSchema.SynchronizedConfigValue<>(configValue, synchronizedValue);
   }

   private void clearRemoteSnapshot() {
      this.withLock(() -> {
         if (this.remotelyActive) {
            Map<ConfigValue<?>, Object> previousEffectiveValues = this.getEffectiveValues();
            Map<ConfigValue<?>, Object> previousPendingValues = this.getPendingValues();
            this.remotelyActive = false;
            this.resetAllValuesToDefaults();
            this.pendingLoad.add(ConfigSchema.PendingLoad.RELOAD_VALUES);
            List<AppliedConfigValueChange<?>> effectiveChanges = this.getEffectiveChanges(previousEffectiveValues);
            List<AppliedConfigValueChange<?>> pendingChanges = this.getPendingChanges(previousPendingValues);
            this.notifyChanges(effectiveChanges, pendingChanges);
         }
      });
   }

   public Optional<ConfigSchema.ServerSynchronization> getServerSynchronization() {
      return Optional.ofNullable(this.serverSynchronization);
   }

   private record ActiveFiles(@Nullable Path defaultPath, @Nullable Path path, @Nullable Runnable removeDefaultCallback, @Nullable Runnable removeCallback) {
      private static final ConfigSchema.ActiveFiles NONE = new ConfigSchema.ActiveFiles(null, null, null, null);

      private void close() {
         if (this.removeDefaultCallback == null) {
            if (this.removeCallback != null) {
               this.removeCallback.run();
            }
         } else {
            try {
               this.removeDefaultCallback.run();
            } catch (RuntimeException | Error e) {
               if (this.removeCallback != null) {
                  try {
                     this.removeCallback.run();
                  } catch (RuntimeException | Error secondFailure) {
                     e.addSuppressed(secondFailure);
                  }
               }

               throw e;
            }

            if (this.removeCallback != null) {
               this.removeCallback.run();
            }
         }
      }

      private void closeAfterFailure(Throwable failure) {
         try {
            this.close();
         } catch (RuntimeException | Error cleanupFailure) {
            failure.addSuppressed(cleanupFailure);
         }
      }
   }

   private record FileLoadResult(ConfigSchema.LoadState previousState, List<ConfigSchema.InitialSave> initialSaves) {
   }

   private record InitialSave(Path path, boolean defaults, @Nullable String loadedFingerprint) {
   }

   private record LoadResult(
      List<AppliedConfigValueChange<?>> effectiveChanges, List<AppliedConfigValueChange<?>> pendingChanges, List<ConfigSchema.InitialSave> initialSaves
   ) {
   }

   private record LoadState(
      Map<ConfigValue<?>, Object> effectiveValues,
      Map<ConfigValue<?>, Object> pendingValues,
      boolean restartValuesInitialized,
      boolean remotelyActive,
      boolean usesDeclaredDefaults
   ) {
   }

   private enum MigrationAttempt {
      NOT_ATTEMPTED,
      SKIPPED,
      MIGRATED,
      FAILED;
   }

   private enum PendingLoad {
      CHECK_PATHS,
      RELOAD_VALUES;
   }

   private record ResolvedServerConfigValue(ConfigValue<?> configValue, ServerConfigValueData data) {
   }

   private enum ServerSnapshotState {
      CURRENT,
      AFTER_WORLD_RESTART,
      AFTER_GAME_RESTART;
   }

   public final class ServerSynchronization {
      private final ServerConfigKey key;
      private final ListenerList<Runnable> changeListeners = new ListenerList<>();

      private ServerSynchronization(ServerConfigKey key) {
         this.key = key;
      }

      public ConfigSchema getSchema() {
         return ConfigSchema.this;
      }

      public ServerConfigKey getKey() {
         return this.key;
      }

      public Runnable addChangeListener(Runnable listener) {
         return this.changeListeners.add(listener);
      }

      private Runnable snapshotNotifications() {
         List<Runnable> listeners = this.changeListeners.snapshot();
         return () -> listeners.forEach(Runnable::run);
      }

      public List<ServerConfigValueData> serializeValues() {
         return ConfigSchema.this.serializeValues();
      }

      public void applyRemoteSnapshot(List<ServerConfigValueData> values) {
         ConfigSchema.this.applyRemoteSnapshot(values);
      }

      public void clearRemoteSnapshot() {
         ConfigSchema.this.clearRemoteSnapshot();
      }
   }

   private record SynchronizedConfigValue<T>(ConfigValue<T> configValue, T value) {
      private void apply() {
         this.configValue.setSynchronizedValuesWithoutNotifying(this.value, this.value);
      }
   }
}
