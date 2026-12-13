package net.mezzdev.config.schema;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.mezzdev.config.api.migration.IConfigMigrationContext;
import net.mezzdev.config.api.sorting.ISortingConfig;
import net.mezzdev.config.api.value.IConfigValue;
import net.mezzdev.config.file.ConfigSerializer;
import net.mezzdev.config.sorting.SortingConfig;
import net.mezzdev.config.util.ErrorUtil;
import net.mezzdev.config.value.ConfigValue;
import net.mezzdev.config.value.ConfigValueUpdate;

final class ConfigMigrationContext implements IConfigMigrationContext {
   private static final int MAX_DIAGNOSTICS = 100;
   private static final int MAX_DIAGNOSTIC_CHARACTERS = 4096;
   private final ConfigSchema schema;
   private final Map<ConfigValue<?>, ConfigValueUpdate<?>> valueUpdates = new LinkedHashMap<>();
   private final Map<SortingConfig<?>, SortingConfig.MigrationUpdate<?>> sortingUpdates = new LinkedHashMap<>();
   private final List<String> diagnostics = new ArrayList<>();
   private int rejectedValueCount;
   private boolean closed;

   ConfigMigrationContext(ConfigSchema schema) {
      this.schema = schema;
   }

   public <T> ConfigMigrationContext set(IConfigValue<T> configValue, T value) {
      this.checkOpen();
      ErrorUtil.checkNotNull(configValue, "configValue");
      ErrorUtil.checkNotNull(value, "value");
      if (configValue instanceof ConfigValue<?> valueImpl) {
         ConfigValue typedValue = valueImpl;
         if (!this.schema.containsConfigValue(typedValue)) {
            throw new IllegalArgumentException("Config value does not belong to the schema being migrated: " + typedValue.getName());
         }

         this.valueUpdates.put(typedValue, new ConfigValueUpdate(typedValue, value));
         return this;
      } else {
         throw new IllegalArgumentException("Config value was not created by MezzConfig.");
      }
   }

   public ConfigMigrationContext rejectValue(String diagnostic) {
      this.checkOpen();
      diagnostic = ErrorUtil.checkNotBlank(diagnostic, "diagnostic");
      this.rejectedValueCount++;
      this.addDiagnostic(diagnostic);
      return this;
   }

   public <T> ConfigMigrationContext setSortedValues(ISortingConfig<T> sortingConfig, Collection<T> allValues, List<T> sortedValues) {
      this.checkOpen();
      ErrorUtil.checkNotNull(sortingConfig, "sortingConfig");
      if (sortingConfig instanceof SortingConfig<?> sortingConfigImpl) {
         SortingConfig<T> typedSortingConfig = (SortingConfig<T>)sortingConfigImpl;
         SortingConfig.MigrationUpdate update = typedSortingConfig.prepareMigrationUpdate(allValues, sortedValues);
         this.sortingUpdates.put(typedSortingConfig, update);
         return this;
      } else {
         throw new IllegalArgumentException("Sorting config was not created by MezzConfig.");
      }
   }

   List<ConfigValueUpdate<?>> getValueUpdates() {
      return List.copyOf(this.valueUpdates.values());
   }

   void addValueUpdates(List<ConfigValueUpdate<?>> updates) {
      this.checkOpen();

      for (ConfigValueUpdate<?> update : updates) {
         if (!this.schema.containsConfigValue(update.configValue())) {
            throw new IllegalArgumentException("Config value does not belong to the schema being migrated: " + update.configValue().getName());
         }

         this.valueUpdates.put(update.configValue(), update);
      }
   }

   void addParseResult(ConfigSerializer.MigrationParseResult parseResult) {
      this.addValueUpdates(parseResult.updates());
      this.rejectedValueCount = this.rejectedValueCount + parseResult.rejectedValueCount();
      parseResult.diagnostics().forEach(this::addDiagnostic);
   }

   private void addDiagnostic(String diagnostic) {
      if (this.diagnostics.size() < 100) {
         if (diagnostic.length() > 4096) {
            diagnostic = diagnostic.substring(0, 4095) + "…";
         }

         this.diagnostics.add(diagnostic);
      } else if (this.diagnostics.size() == 100) {
         this.diagnostics.add("Further migration diagnostics were suppressed.");
      }
   }

   int getRejectedValueCount() {
      return this.rejectedValueCount;
   }

   List<String> getDiagnostics() {
      return List.copyOf(this.diagnostics);
   }

   boolean hasUpdates() {
      return !this.valueUpdates.isEmpty() || !this.sortingUpdates.isEmpty();
   }

   List<SortingConfig.MigrationUpdate<?>> getSortingUpdates() {
      return List.copyOf(this.sortingUpdates.values());
   }

   void close() {
      this.closed = true;
   }

   private void checkOpen() {
      if (this.closed) {
         throw new IllegalStateException("Config migration context has already closed.");
      }
   }
}
