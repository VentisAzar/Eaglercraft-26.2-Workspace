package net.mezzdev.config.file;

import com.google.gson.JsonElement;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.mezzdev.config.api.value.editor.ConfigValueRestartRequirement;
import net.mezzdev.config.api.value.serializer.IConfigListValueSerializer;
import net.mezzdev.config.api.value.serializer.IConfigValueSerializer;
import net.mezzdev.config.api.value.serializer.IDeserializeResult;
import net.mezzdev.config.registration.ConfigPhysicalSideProvider;
import net.mezzdev.config.registration.ConfigProvider;
import net.mezzdev.config.schema.ConfigCategory;
import net.mezzdev.config.value.AppliedConfigValueChange;
import net.mezzdev.config.value.ConfigValue;
import net.mezzdev.config.value.ConfigValueMigration;
import net.mezzdev.config.value.ConfigValueReference;
import net.mezzdev.config.value.ConfigValueUpdate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Nullable;

public final class ConfigSerializer {
   private static final Logger LOGGER = LogManager.getLogger();
   private static final String CONFIG_NAME_KEY = "mezz_config.config.name";
   private static final String CONFIG_DESCRIPTION_KEY = "mezz_config.config.description";
   private static final String CONFIG_VALUE_VALUES_KEY = "mezz_config.config.valueValues";
   private static final String CONFIG_DEFAULT_VALUE_KEY = "mezz_config.config.defaultValue";
   private static final String CONFIG_REQUIRES_WORLD_RESTART_KEY = "mezz_config.config.requiresWorldRestart";
   private static final String CONFIG_REQUIRES_GAME_RESTART_KEY = "mezz_config.config.requiresGameRestart";
   private static final Pattern commentRegex = Pattern.compile("\\s*#.*");
   private static final Pattern categoryRegex = Pattern.compile("\\[(?<category>\\w+)]\\s*");
   private static final Pattern keyValueRegex = Pattern.compile("\\s*(?<key>\\w+)\\s*=\\s*(?<value>.*)");
   static final int MAX_CONFIG_FILE_BYTES = 4194304;
   static final int MAX_CONFIG_FILE_LINES = 100000;
   private static final int MAX_LOGGED_PROBLEMS = 100;
   private static final int MAX_LOGGED_LINE_CHARACTERS = 512;
   private static final int MAX_LOGGED_MESSAGE_CHARACTERS = 4096;
   private static final int MAX_TRACKED_RECOVERY_ATTEMPTS = 256;
   private static final Map<Path, String> savedFileFingerprints = new ConcurrentHashMap<>();
   private static final Map<Path, ConfigSerializer.FailureFingerprint> recoveryAttempts = Collections.synchronizedMap(
      new LinkedHashMap<Path, ConfigSerializer.FailureFingerprint>() {
         @Override
         protected boolean removeEldestEntry(Entry<Path, ConfigSerializer.FailureFingerprint> eldest) {
            return this.size() > 256;
         }
      }
   );
   public static final ConfigSerializer.Settings DEFAULT_SETTINGS = new ConfigSerializer.Settings(true, List.of());
   public static final ConfigSerializer.Settings INSTALLATION_SETTINGS = ConfigSerializer.Settings.withLiteralComments(
      List.of("Config for this game installation.")
   );

   private ConfigSerializer() {
   }

   private static String getLineErrorString(Path path, int lineNumber, String line, String errorMessage) {
      return "%s\nConfig file: %s\nLine #%s: \"%s\"".formatted(summarizeForLog(errorMessage, 4096), path, lineNumber, summarizeForLog(line, 512));
   }

   public static List<AppliedConfigValueChange<?>> load(Path path, List<ConfigCategory> categories) throws IOException {
      Map<ConfigValue<?>, Object> previousEffectiveValues = new IdentityHashMap<>();
      categories.stream()
         .flatMap(category -> category.getConfigValues().stream())
         .forEach(value -> previousEffectiveValues.put((ConfigValue<?>)value, value.getEffectiveValueWithoutLoading()));
      List<AppliedConfigValueChange<?>> pendingChanges = loadIfChangedWithoutNotifying(path, categories);
      Runnable pendingNotifications = ConfigValue.snapshotChangedValueNotifications(pendingChanges, true);
      Runnable effectiveNotifications = ConfigValue.snapshotChangedValueNotifications(getEffectiveChanges(pendingChanges, previousEffectiveValues), false);
      pendingNotifications.run();
      effectiveNotifications.run();
      return List.copyOf(pendingChanges);
   }

   private static List<AppliedConfigValueChange<?>> getEffectiveChanges(
      List<? extends AppliedConfigValueChange<?>> pendingChanges, Map<ConfigValue<?>, Object> previousValues
   ) {
      List<AppliedConfigValueChange<?>> changes = new ArrayList<>();

      for (AppliedConfigValueChange<?> pendingChange : pendingChanges) {
         ConfigValue<?> configValue = pendingChange.configValue();
         addEffectiveChange(changes, configValue, previousValues.get(configValue));
      }

      return List.copyOf(changes);
   }

   private static <T> void addEffectiveChange(List<AppliedConfigValueChange<?>> changes, ConfigValue<T> configValue, Object oldValue) {
      T currentValue = configValue.getEffectiveValueWithoutLoading();
      if (!Objects.equals(oldValue, currentValue)) {
         changes.add(new AppliedConfigValueChange<>(configValue, (T)oldValue, currentValue));
      }
   }

   public static List<AppliedConfigValueChange<?>> loadIfChangedWithoutNotifying(Path path, List<ConfigCategory> categories) throws IOException {
      return loadFileWithoutNotifying(path, categories, true, DEFAULT_SETTINGS).changes();
   }

   public static List<AppliedConfigValueChange<?>> loadWithoutNotifyingUnconditionally(Path path, List<ConfigCategory> categories) throws IOException {
      return loadWithoutNotifyingUnconditionally(path, categories, DEFAULT_SETTINGS);
   }

   public static List<AppliedConfigValueChange<?>> loadWithoutNotifyingUnconditionally(
      Path path, List<ConfigCategory> categories, ConfigSerializer.Settings settings
   ) throws IOException {
      return loadFileWithoutNotifying(path, categories, false, settings).changes();
   }

   public static String loadWithoutNotifyingAndGetFingerprint(Path path, List<ConfigCategory> categories, ConfigSerializer.Settings settings) throws IOException {
      return loadFileWithoutNotifying(path, categories, false, settings).fingerprint();
   }

   public static List<AppliedConfigValueChange<?>> applyContentsWithoutNotifying(
      Path path, List<ConfigCategory> categories, ConfigSerializer.Settings settings, ConfigFileReader.Contents contents
   ) {
      LOGGER.debug("Loading config file: {}", path);
      ConfigSerializer.ParsedConfigFile parsedFile = parse(path, categories, contents.lines(), false);
      List<AppliedConfigValueChange<?>> changes = new ArrayList<>();
      parsedFile.values().forEach(value -> value.apply(changes));
      if (parsedFile.problemCount() > 0) {
         recoverMalformedFile(path, categories, new ConfigSerializer.FailureFingerprint(contents.fingerprint()), parsedFile.problemCount(), settings);
      } else {
         recoveryAttempts.remove(path.toAbsolutePath().normalize());
      }

      return List.copyOf(changes);
   }

   private static ConfigSerializer.LoadedFile loadFileWithoutNotifying(
      Path path, List<ConfigCategory> categories, boolean skipFilesJustSaved, ConfigSerializer.Settings settings
   ) throws IOException {
      ConfigFileReader.Contents contents;
      try {
         contents = ConfigFileReader.read(path);
      } catch (ConfigFileReader.MalformedFileException e) {
         LOGGER.error("Malformed config file '{}': {}", path, e.getMessage());
         recoverMalformedFile(path, categories, new ConfigSerializer.FailureFingerprint(e.fingerprint()), 1, settings);
         return new ConfigSerializer.LoadedFile(List.of(), e.fingerprint());
      }

      if (skipFilesJustSaved && isFileUnchangedSinceLastSave(path, contents.fingerprint())) {
         LOGGER.debug("Skipping loading config file, it was just saved by us: {}", path);
         return new ConfigSerializer.LoadedFile(List.of(), contents.fingerprint());
      } else {
         List<AppliedConfigValueChange<?>> changes = applyContentsWithoutNotifying(path, categories, settings, contents);
         return new ConfigSerializer.LoadedFile(changes, contents.fingerprint());
      }
   }

   public static ConfigSerializer.MigrationParseResult parseMigrationUpdates(Path path, List<ConfigCategory> categories) throws IOException, ConfigFileReader.MalformedFileException {
      LOGGER.debug("Loading legacy MezzConfig source: {}", path);
      ConfigFileReader.Contents contents = ConfigFileReader.read(path);
      ConfigSerializer.ParsedConfigFile parsedFile = parse(path, categories, contents.lines(), true);
      Map<ConfigValue<?>, ConfigValueUpdate<?>> updates = new LinkedHashMap<>();

      for (ConfigSerializer.ParsedConfigValue<?> value : parsedFile.values()) {
         value.createUpdate().ifPresent(update -> updates.put(update.configValue(), (ConfigValueUpdate<?>)update));
      }

      if (parsedFile.problemCount() > 0) {
         LOGGER.warn(
            "Legacy MezzConfig source '{}' had {} problem(s); usable values will be imported and the source will remain unchanged.",
            path,
            parsedFile.problemCount()
         );
      }

      return new ConfigSerializer.MigrationParseResult(List.copyOf(updates.values()), parsedFile.rejectedValueCount(), parsedFile.diagnostics());
   }

   private static ConfigSerializer.ParsedConfigFile parse(Path path, List<ConfigCategory> categories, List<String> lines, boolean migrateLegacyValues) {
      Map<String, ConfigCategory> categoriesMap = new LinkedHashMap<>();

      for (ConfigCategory category : categories) {
         categoriesMap.put(category.getName(), category);
      }

      List<ConfigSerializer.ParsedConfigValue<?>> parsedValues = new ArrayList<>();
      Set<ConfigValue<?>> currentStorageValues;
      List<ConfigSerializer.ConfigValueEntry> migrationEntries;
      if (migrateLegacyValues) {
         migrationEntries = new ArrayList<>();
         currentStorageValues = Collections.newSetFromMap(new IdentityHashMap<>());
      } else {
         migrationEntries = List.of();
         currentStorageValues = Set.of();
      }

      Set<ConfigValue<?>> encounteredCurrentValues = Collections.newSetFromMap(new IdentityHashMap<>());
      ConfigSerializer.ProblemTracker problems = new ConfigSerializer.ProblemTracker(path);
      String categoryName = "";
      ConfigCategory category = null;

      for (int i = 0; i < lines.size(); i++) {
         int lineNumber = i + 1;
         String line = lines.get(i);
         if (!line.isBlank() && !commentRegex.matcher(line).matches()) {
            Matcher categoryMatcher = categoryRegex.matcher(line);
            if (categoryMatcher.matches()) {
               categoryName = categoryMatcher.group("category");
               category = categoriesMap.get(categoryName);
               if (category == null && (!migrateLegacyValues || !hasMovedValues(categoryName, categories))) {
                  problems.log(
                     lineNumber,
                     line,
                     "'[%s]' is not a valid category name.\nValid names are: [%s]\nSkipping all values until the first valid category is declared."
                        .formatted(categoryName, String.join(", ", categoriesMap.keySet()))
                  );
               }
            } else if (line.stripLeading().startsWith("[")) {
               categoryName = "";
               category = null;
               problems.log(lineNumber, line, "Encountered an invalid category declaration; following values are ignored until a valid category is declared.");
            } else if (categoryName.isEmpty()) {
               problems.log(
                  lineNumber,
                  line,
                  "Expected a '[category]' here.\nConfigs must start with a category before defining values.\nSkipping all lines until the first valid category is declared."
               );
            } else {
               Matcher keyValueMatcher = keyValueRegex.matcher(line);
               if (keyValueMatcher.matches()) {
                  String key = keyValueMatcher.group("key").trim();
                  String encodedValue = keyValueMatcher.group("value").trim();
                  Optional<ConfigValue<?>> configValue = getConfigValue(category, key);
                  if (migrateLegacyValues) {
                     configValue.ifPresent(currentStorageValues::add);
                  }

                  IDeserializeResult<JsonElement> decodeResult = ConfigFileValueCodec.deserialize(encodedValue);
                  JsonElement value = decodeResult.getResult().orElse(null);
                  if (value == null) {
                     problems.rejectValue(lineNumber, line, "Invalid encoded config value: " + String.join("\n", decodeResult.getDiagnostics()));
                  } else if (configValue.isEmpty()) {
                     ConfigValueReference legacyValueReference = new ConfigValueReference(categoryName, key);
                     List<ConfigValueMigration<?>> migrations = List.of();
                     if (migrateLegacyValues) {
                        migrations = getMovedValueMigrations(categories, legacyValueReference);
                     }

                     if (migrations.isEmpty()) {
                        problems.rejectValue(lineNumber, line, getUnknownConfigValueError(category, categoryName, key));
                     } else {
                        migrationEntries.add(new ConfigSerializer.DeferredConfigValueMigration(lineNumber, line, value, migrations));
                     }
                  } else {
                     ConfigValue<?> knownValue = configValue.orElseThrow();
                     if (!encounteredCurrentValues.add(knownValue)) {
                        problems.log(
                           lineNumber, line, "Config value '%s.%s' was declared more than once; the last usable value wins.".formatted(categoryName, key)
                        );
                     }

                     ConfigSerializer.ParsedConfigValue<?> parsedValue = parseConfigValue(knownValue, value);
                     if (migrateLegacyValues) {
                        migrationEntries.add(parsedValue);
                     } else {
                        parsedValues.add(parsedValue);
                     }

                     List<String> diagnostics = parsedValue.result().getDiagnostics();
                     if (!diagnostics.isEmpty()) {
                        String message = getDeserializeDiagnostics(ConfigFileValueCodec.serialize(value), diagnostics);
                        if (parsedValue.result().getResult().isEmpty()) {
                           problems.rejectValue(lineNumber, line, message);
                        } else {
                           problems.log(lineNumber, line, message);
                        }
                     }
                  }
               } else {
                  problems.log(
                     lineNumber,
                     line,
                     "Encountered an invalid line.\nEvery line in the config must be either:\n * a '[category]'\n * a 'key = value' pair\n * a '#'-prefixed comment"
                  );
               }
            }
         }
      }

      if (migrateLegacyValues) {
         parsedValues = resolveConfigValues(migrationEntries, currentStorageValues, problems);
      }

      return new ConfigSerializer.ParsedConfigFile(parsedValues, problems.count(), problems.rejectedValueCount(), problems.diagnostics());
   }

   private static List<ConfigSerializer.ParsedConfigValue<?>> resolveConfigValues(
      List<ConfigSerializer.ConfigValueEntry> valueEntries, Set<ConfigValue<?>> currentStorageValues, ConfigSerializer.ProblemTracker problems
   ) {
      List<ConfigSerializer.ParsedConfigValue<?>> parsedValues = new ArrayList<>();

      for (ConfigSerializer.ConfigValueEntry valueEntry : valueEntries) {
         if (valueEntry instanceof ConfigSerializer.ParsedConfigValue<?> parsedValue) {
            parsedValues.add(parsedValue);
         } else {
            ConfigSerializer.DeferredConfigValueMigration deferredMigration = (ConfigSerializer.DeferredConfigValueMigration)valueEntry;
            List<String> diagnostics = new ArrayList<>();

            for (ConfigValueMigration<?> migration : deferredMigration.migrations()) {
               if (!currentStorageValues.contains(migration.configValue())) {
                  ConfigSerializer.ParsedConfigValue<?> parsedValue = parseMigration(migration, deferredMigration.value());
                  parsedValues.add(parsedValue);
                  diagnostics.addAll(parsedValue.result().getDiagnostics());
                  if (parsedValue.result().getResult().isEmpty()) {
                     problems.rejectValue();
                  }
               }
            }

            if (!diagnostics.isEmpty()) {
               problems.log(
                  deferredMigration.lineNumber(),
                  deferredMigration.line(),
                  getDeserializeDiagnostics(ConfigFileValueCodec.serialize(deferredMigration.value()), diagnostics)
               );
            }
         }
      }

      return parsedValues;
   }

   private static <T> ConfigSerializer.ParsedConfigValue<T> parseConfigValue(ConfigValue<T> configValue, JsonElement value) {
      IDeserializeResult<T> result = ConfigFileValueAdapter.deserialize(configValue.getSerializer(), value);
      return new ConfigSerializer.ParsedConfigValue<>(configValue, result, null);
   }

   private static <T> ConfigSerializer.ParsedConfigValue<T> parseMigration(ConfigValueMigration<T> migration, JsonElement value) {
      return new ConfigSerializer.ParsedConfigValue<>(migration.configValue(), migration.deserialize(value), migration);
   }

   private static void recoverMalformedFile(
      Path path, List<ConfigCategory> categories, ConfigSerializer.FailureFingerprint fingerprint, int problemCount, ConfigSerializer.Settings settings
   ) {
      Path normalizedPath = path.toAbsolutePath().normalize();
      synchronized (recoveryAttempts) {
         if (fingerprint.equals(recoveryAttempts.get(normalizedPath))) {
            LOGGER.warn("Skipping a repeated correction attempt for unchanged malformed config file '{}'.", path);
            return;
         }

         recoveryAttempts.put(normalizedPath, fingerprint);
      }

      try {
         Path backup = ConfigFileUtil.backUpFile(path);
         LOGGER.warn("Correcting malformed config file '{}' after {} problem(s); the original is preserved at '{}'.", path, problemCount, backup);
         save(path, categories, settings);
         recoveryAttempts.remove(normalizedPath, fingerprint);
      } catch (IOException | RuntimeException e) {
         LOGGER.error("Could not safely back up and correct malformed config file '{}'; leaving it unchanged.", path, e);
      }
   }

   private static Optional<ConfigValue<?>> getConfigValue(@Nullable ConfigCategory category, String key) {
      return category == null ? Optional.empty() : category.getConfigValue(key);
   }

   private static List<ConfigValueMigration<?>> getMovedValueMigrations(List<ConfigCategory> categories, ConfigValueReference reference) {
      return categories.stream().flatMap(category -> category.getMovedValueMigrations(reference).stream()).toList();
   }

   private static boolean hasMovedValues(String categoryName, List<ConfigCategory> categories) {
      return categories.stream().anyMatch(category -> category.hasMovedValuesFromCategory(categoryName));
   }

   private static String getUnknownConfigValueError(@Nullable ConfigCategory category, String categoryName, String key) {
      return category == null
         ? "'%s' is not a valid config category.\nSkipping this key.".formatted(categoryName)
         : "'%s' is not a valid config key for config category '%s'.\nValid keys: [%s]\nSkipping this key."
            .formatted(key, category.getName(), String.join(", ", category.getValueNames()));
   }

   private static String getDeserializeDiagnostics(String value, List<String> diagnostics) {
      StringBuilder diagnosticSummary = new StringBuilder();

      for (String diagnostic : diagnostics) {
         if (!diagnosticSummary.isEmpty()) {
            diagnosticSummary.append('\n');
         }

         int remainingCharacters = 4096 - diagnosticSummary.length();
         if (remainingCharacters <= 0) {
            break;
         }

         diagnosticSummary.append(summarizeForLog(diagnostic, remainingCharacters));
      }

      return "Encountered diagnostics when deserializing value '%s':\n%s".formatted(summarizeForLog(value, 512), diagnosticSummary);
   }

   private static String summarizeForLog(String value, int maxCharacters) {
      if (value.length() <= maxCharacters) {
         return value;
      } else {
         return maxCharacters <= 1 ? "…" : value.substring(0, maxCharacters - 1) + "…";
      }
   }

   public static void save(Path path, List<ConfigCategory> categories) throws IOException {
      save(path, categories, false, DEFAULT_SETTINGS, null);
   }

   public static void saveDefaults(Path path, List<ConfigCategory> categories) throws IOException {
      saveDefaults(path, categories, DEFAULT_SETTINGS);
   }

   public static void saveDefaults(Path path, List<ConfigCategory> categories, ConfigSerializer.Settings settings) throws IOException {
      save(path, categories, true, settings, null);
   }

   public static void save(Path path, List<ConfigCategory> categories, ConfigSerializer.Settings settings) throws IOException {
      save(path, categories, false, settings, null);
   }

   public static void save(Path path, List<ConfigCategory> categories, ConfigSerializer.Settings settings, @Nullable String loadedFingerprint) throws IOException {
      save(path, categories, false, settings, loadedFingerprint);
   }

   private static void save(
      Path path, List<ConfigCategory> categories, boolean saveDefaults, ConfigSerializer.Settings settings, @Nullable String loadedFingerprint
   ) throws IOException {
      List<String> serialized = serialize(categories, saveDefaults, settings, Map.of());
      LOGGER.debug("Saving config file: {}", path);
      String fingerprint = ConfigFileUtil.writeUsingTempFileAndGetFingerprint(path, serialized, loadedFingerprint);
      savedFileFingerprints.put(normalize(path), fingerprint);
   }

   public static boolean isFileUnchangedSinceLastSave(Path path, String currentFingerprint) {
      Path normalizedPath = normalize(path);
      String savedFingerprint = savedFileFingerprints.get(normalizedPath);
      return savedFingerprint == null ? false : isFileUnchangedSinceLastSave(normalizedPath, savedFingerprint, currentFingerprint);
   }

   private static boolean isFileUnchangedSinceLastSave(Path normalizedPath, String savedFingerprint, String currentFingerprint) {
      if (savedFingerprint.equals(currentFingerprint)) {
         return true;
      }

      savedFileFingerprints.remove(normalizedPath, savedFingerprint);
      return false;
   }

   private static Path normalize(Path path) {
      return path.toAbsolutePath().normalize();
   }

   public static void clearLastSavedFileFingerprint(Path path) {
      savedFileFingerprints.remove(normalize(path));
   }

   public static void validatePendingSave(List<ConfigCategory> categories, ConfigSerializer.Settings settings, Map<ConfigValue<?>, Object> updatedValues) {
      serializePendingSave(categories, settings, updatedValues);
   }

   public static List<String> serializePendingSave(
      List<ConfigCategory> categories, ConfigSerializer.Settings settings, Map<ConfigValue<?>, Object> updatedValues
   ) {
      List<String> serialized = serialize(categories, false, settings, updatedValues);
      ConfigFileUtil.validateReadableContents(serialized);
      return serialized;
   }

   private static List<String> serialize(
      List<ConfigCategory> categories, boolean saveDefaults, ConfigSerializer.Settings settings, Map<ConfigValue<?>, Object> updatedValues
   ) {
      List<String> serialized = new ArrayList<>();

      for (String headerComment : settings.headerComments()) {
         serialized.add("# " + headerComment);
      }

      if (!settings.headerComments().isEmpty()) {
         serialized.add("");
      }

      categories.forEach(category -> {
         serializeCategory(serialized, category, saveDefaults, settings, updatedValues);
         serialized.add("");
      });
      return List.copyOf(serialized);
   }

   public static boolean canLocalizeComments() {
      ConfigPhysicalSideProvider language = ConfigProvider.getEnvironment();
      return language.hasTranslation("mezz_config.config.name")
         && language.hasTranslation("mezz_config.config.description")
         && language.hasTranslation("mezz_config.config.valueValues")
         && language.hasTranslation("mezz_config.config.defaultValue")
         && language.hasTranslation("mezz_config.config.requiresWorldRestart")
         && language.hasTranslation("mezz_config.config.requiresGameRestart");
   }

   private static void serializeCategory(
      List<String> serialized, ConfigCategory category, boolean saveDefaults, ConfigSerializer.Settings settings, Map<ConfigValue<?>, Object> updatedValues
   ) {
      addNameAndDescription(serialized, category.getLocalizationKey(), category.getDescriptionLocalizationKey(), "", settings);
      serialized.add("[%s]".formatted(category.getName()));

      for (ConfigValue<?> value : category.getConfigValues()) {
         serializeConfigValue(serialized, value, saveDefaults, settings, updatedValues);
         serialized.add("");
      }
   }

   private static <T> void serializeConfigValue(
      List<String> serialized, ConfigValue<T> configValue, boolean saveDefaults, ConfigSerializer.Settings settings, Map<ConfigValue<?>, Object> updatedValues
   ) {
      String name = configValue.getName();
      IConfigValueSerializer<T> serializer = configValue.getSerializer();
      addNameAndDescription(serialized, configValue.getLocalizationKey(), configValue.getDescriptionLocalizationKey(), "\t", settings);
      String validValues = getComment("mezz_config.config.valueValues", "Valid Values: %s", getConfigFileValidValuesDescription(serializer), settings);
      addCommentedStrings(serialized, validValues);
      T defaultValue = configValue.getDefaultValue();
      String defaultValueSerialized = ConfigFileValueAdapter.serialize(serializer, defaultValue);
      String defaultValueString = getComment("mezz_config.config.defaultValue", "Default Value: %s", defaultValueSerialized, settings);
      addCommentedStrings(serialized, defaultValueString);
      addRestartRequirementComment(serialized, configValue, settings);
      T value = defaultValue;
      if (!saveDefaults) {
         value = getPendingValue(configValue, updatedValues);
      }

      String valueString = ConfigFileValueAdapter.serialize(serializer, value);
      serialized.add("\t%s = %s".formatted(name, valueString));
   }

   private static <T> T getPendingValue(ConfigValue<T> configValue, Map<ConfigValue<?>, Object> updatedValues) {
      return (T)(!updatedValues.containsKey(configValue) ? configValue.getPendingValueWithoutLoading() : updatedValues.get(configValue));
   }

   private static String getConfigFileValidValuesDescription(IConfigValueSerializer<?> serializer) {
      return serializer instanceof IConfigListValueSerializer<?> listSerializer
         ? "A bracketed list containing values of:\n%s\nList requirements:\n%s"
            .formatted(getConfigFileValidValuesDescription(listSerializer.getElementSerializer()), serializer.getValidValuesDescription())
         : serializer.getValidValuesDescription();
   }

   private static void addNameAndDescription(
      List<String> serialized, String localizationKey, String descriptionLocalizationKey, String indentation, ConfigSerializer.Settings settings
   ) {
      if (!settings.localizeComments()) {
         addCommentedStrings(serialized, "Name: " + localizationKey, indentation);
         addCommentedStrings(serialized, "Description: " + descriptionLocalizationKey, indentation);
      } else {
         String nameComponent = ConfigProvider.getEnvironment().translate(localizationKey);
         String localizedName = getLocalizedComment("mezz_config.config.name", "Name: %s", nameComponent);
         addCommentedStrings(serialized, localizedName, indentation);
         String descriptionComponent = ConfigProvider.getEnvironment().translate(descriptionLocalizationKey);
         String description = getLocalizedComment("mezz_config.config.description", "Description: %s", descriptionComponent);
         addCommentedStrings(serialized, description, indentation);
      }
   }

   private static void addRestartRequirementComment(List<String> serialized, ConfigValue<?> configValue, ConfigSerializer.Settings settings) {
      ConfigValueRestartRequirement restartRequirement = configValue.getRestartRequirement();
      switch (restartRequirement) {
         case NONE:
         default:
            break;
         case WORLD_RESTART: {
            String requiresRestart = getComment("mezz_config.config.requiresWorldRestart", "Requires a world restart to take effect.", settings);
            addCommentedStrings(serialized, requiresRestart);
            break;
         }
         case GAME_RESTART: {
            String requiresRestart = getComment("mezz_config.config.requiresGameRestart", "Requires a game restart to take effect.", settings);
            addCommentedStrings(serialized, requiresRestart);
         }
      }
   }

   private static String getComment(String translationKey, String fallback, ConfigSerializer.Settings settings) {
      return settings.localizeComments() ? getLocalizedComment(translationKey, fallback) : fallback;
   }

   private static String getComment(String translationKey, String fallbackFormat, String value, ConfigSerializer.Settings settings) {
      return settings.localizeComments() ? getLocalizedComment(translationKey, fallbackFormat, value) : fallbackFormat.formatted(value);
   }

   private static String getLocalizedComment(String translationKey, String fallback) {
      return ConfigProvider.getEnvironment().hasTranslation(translationKey) ? ConfigProvider.getEnvironment().translate(translationKey) : fallback;
   }

   private static String getLocalizedComment(String translationKey, String fallbackFormat, String value) {
      return ConfigProvider.getEnvironment().hasTranslation(translationKey)
         ? ConfigProvider.getEnvironment().translate(translationKey, value)
         : fallbackFormat.formatted(value);
   }

   private static void addCommentedStrings(List<String> serialized, String comment) {
      addCommentedStrings(serialized, comment, "\t");
   }

   private static void addCommentedStrings(List<String> serialized, String comment, String indentation) {
      String[] lines = comment.split("\n");
      if (lines.length != 0) {
         serialized.add("%s# %s".formatted(indentation, lines[0]));
         if (lines.length > 1) {
            for (int i = 1; i < lines.length; i++) {
               serialized.add("%s# %s".formatted(indentation, lines[i]));
            }
         }
      }
   }

   private sealed interface ConfigValueEntry permits ConfigSerializer.ParsedConfigValue, ConfigSerializer.DeferredConfigValueMigration {
   }

   private record DeferredConfigValueMigration(int lineNumber, String line, JsonElement value, List<ConfigValueMigration<?>> migrations)
      implements ConfigSerializer.ConfigValueEntry {
      private DeferredConfigValueMigration {
         migrations = List.copyOf(migrations);
      }
   }

   private record FailureFingerprint(String value) {
   }

   private record LoadedFile(List<AppliedConfigValueChange<?>> changes, String fingerprint) {
   }

   public record MigrationParseResult(List<ConfigValueUpdate<?>> updates, int rejectedValueCount, List<String> diagnostics) {
      public MigrationParseResult {
         updates = List.copyOf(updates);
         if (rejectedValueCount < 0) {
            throw new IllegalArgumentException("rejectedValueCount must not be negative.");
         }

         diagnostics = List.copyOf(diagnostics);
      }
   }

   private record ParsedConfigFile(List<ConfigSerializer.ParsedConfigValue<?>> values, int problemCount, int rejectedValueCount, List<String> diagnostics) {
      private ParsedConfigFile {
         values = List.copyOf(values);
         diagnostics = List.copyOf(diagnostics);
      }
   }

   private record ParsedConfigValue<T>(ConfigValue<T> configValue, IDeserializeResult<T> result, @Nullable ConfigValueMigration<T> migration)
      implements ConfigSerializer.ConfigValueEntry {
      private void apply(List<AppliedConfigValueChange<?>> changes) {
         if (this.migration == null) {
            this.configValue.setFromDeserializedValue(this.result, changes);
         } else {
            this.migration.apply(this.result, changes);
         }
      }

      private Optional<ConfigValueUpdate<?>> createUpdate() {
         return this.result.getResult().map(value -> new ConfigValueUpdate<>(this.configValue, (T)value));
      }
   }

   private static final class ProblemTracker {
      private final Path path;
      private final List<String> diagnostics = new ArrayList<>();
      private int count;
      private int rejectedValueCount;

      private ProblemTracker(Path path) {
         this.path = path;
      }

      private void log(int lineNumber, String line, String message) {
         this.count++;
         String diagnostic = ConfigSerializer.getLineErrorString(this.path, lineNumber, line, message);
         if (this.count <= 100) {
            this.diagnostics.add(diagnostic);
            ConfigSerializer.LOGGER.error(diagnostic);
         } else if (this.count == 101) {
            String suppressed = "Config file '%s' has more than %s problems; suppressing further per-line diagnostics.".formatted(this.path, 100);
            this.diagnostics.add(suppressed);
            ConfigSerializer.LOGGER.error(suppressed);
         }
      }

      private void rejectValue(int lineNumber, String line, String message) {
         this.rejectValue();
         this.log(lineNumber, line, message);
      }

      private void rejectValue() {
         this.rejectedValueCount++;
      }

      private int count() {
         return this.count;
      }

      private int rejectedValueCount() {
         return this.rejectedValueCount;
      }

      private List<String> diagnostics() {
         return List.copyOf(this.diagnostics);
      }
   }

   public record Settings(boolean localizeComments, List<String> headerComments) {
      public Settings {
         headerComments = List.copyOf(headerComments);
      }

      public static ConfigSerializer.Settings withLiteralComments(List<String> headerComments) {
         return new ConfigSerializer.Settings(false, headerComments);
      }
   }
}
