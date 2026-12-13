package net.mezzdev.config.schema;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.mezzdev.config.api.schema.builder.IConfigCategoryBuilder;
import net.mezzdev.config.api.value.color.PackedColor;
import net.mezzdev.config.api.value.serializer.ConfigListOrdering;
import net.mezzdev.config.api.value.serializer.IConfigValueSerializer;
import net.mezzdev.config.serializers.BooleanSerializer;
import net.mezzdev.config.serializers.ColorSerializer;
import net.mezzdev.config.serializers.DoubleSerializer;
import net.mezzdev.config.serializers.EnumSerializer;
import net.mezzdev.config.serializers.IntegerSerializer;
import net.mezzdev.config.serializers.ListSerializer;
import net.mezzdev.config.serializers.LongSerializer;
import net.mezzdev.config.serializers.StringSerializer;
import net.mezzdev.config.util.ErrorUtil;
import net.mezzdev.config.value.ConfigValue;
import net.mezzdev.config.value.ConfigValueBuilder;
import net.mezzdev.config.value.ConfigValueMigration;
import net.mezzdev.config.value.ConfigValueReference;
import org.jetbrains.annotations.Nullable;

public class ConfigCategoryBuilder extends ConfigEditorCategoryBuilder implements IConfigCategoryBuilder {
   private final List<ConfigValueBuilder<?>> valueBuilders = new ArrayList<>();
   private final List<ConfigValue<?>> values = new ArrayList<>();
   private final Set<String> valueNames = new LinkedHashSet<>();
   private final Map<ConfigValueReference, List<ConfigValueMigration<?>>> movedValueMigrations = new LinkedHashMap<>();
   private boolean built;

   public ConfigCategoryBuilder(String localizationPath, String name) {
      super(localizationPath, name);
   }

   ConfigCategoryBuilder(@Nullable ConfigSchemaBuilder schemaBuilder, String localizationPath, String name) {
      super(schemaBuilder, localizationPath, name);
   }

   public <T> ConfigValue<T> addValue(
      ConfigValue<T> value, Set<ConfigValueReference> legacyValueReferences, Map<ConfigValueReference, ConfigValueMigration<T>> legacyValueMigrations
   ) {
      this.checkNotBuilt();
      this.values.add(value);

      for (ConfigValueReference reference : legacyValueReferences) {
         this.addMovedValueMigration(reference, ConfigValueMigration.deserialize(value));
      }

      for (Entry<ConfigValueReference, ConfigValueMigration<T>> entry : legacyValueMigrations.entrySet()) {
         this.addMovedValueMigration(entry.getKey(), entry.getValue());
      }

      return value;
   }

   private void addMovedValueMigration(ConfigValueReference reference, ConfigValueMigration<?> migration) {
      this.movedValueMigrations.computeIfAbsent(reference, key -> new ArrayList<>()).add(migration);
   }

   public <T> ConfigValueBuilder<T> addValue(String name, T defaultValue, IConfigValueSerializer<T> serializer) {
      return this.addValueBuilder(new ConfigValueBuilder<>(this, this.getLocalizationKey(), name, defaultValue, serializer));
   }

   public ConfigValueBuilder<Boolean> addBoolean(String name, boolean defaultValue) {
      return this.addValue(name, defaultValue, BooleanSerializer.INSTANCE);
   }

   public ConfigValueBuilder<List<Boolean>> addBooleanList(String name, List<Boolean> defaultValue) {
      return this.addList(name, defaultValue, BooleanSerializer.INSTANCE);
   }

   public ConfigValueBuilder<String> addString(String name, String defaultValue) {
      return this.addValue(name, defaultValue, StringSerializer.INSTANCE);
   }

   public ConfigValueBuilder<List<String>> addStringList(String name, List<String> defaultValue) {
      return this.addList(name, defaultValue, StringSerializer.INSTANCE);
   }

   public <T extends Enum<T>> ConfigValueBuilder<T> addEnum(String name, T defaultValue) {
      ErrorUtil.checkNotNull(defaultValue, "defaultValue");
      EnumSerializer<T> serializer = new EnumSerializer<>(defaultValue.getDeclaringClass());
      return this.addValue(name, defaultValue, serializer);
   }

   public <T extends Enum<T>> ConfigValueBuilder<T> addEnum(String name, T defaultValue, List<T> validValues) {
      ErrorUtil.checkNotNull(defaultValue, "defaultValue");
      EnumSerializer<T> serializer = new EnumSerializer<>(defaultValue.getDeclaringClass(), validValues);
      return this.addValue(name, defaultValue, serializer);
   }

   public <T extends Enum<T>> ConfigValueBuilder<List<T>> addEnumList(String name, List<T> defaultValue, Class<T> enumClass) {
      EnumSerializer<T> serializer = new EnumSerializer<>(enumClass);
      return this.addList(name, defaultValue, serializer);
   }

   public <T extends Enum<T>> ConfigValueBuilder<List<T>> addEnumList(String name, List<T> defaultValue, List<T> validValues) {
      ErrorUtil.checkNotNull(validValues, "validValues");
      if (validValues.isEmpty()) {
         throw new IllegalArgumentException("validValues must not be empty.");
      }

      T firstValidValue = (T)ErrorUtil.checkNotNull(validValues.get(0), "validValues[0]");
      EnumSerializer<T> serializer = new EnumSerializer<>(firstValidValue.getDeclaringClass(), validValues);
      return this.addList(name, defaultValue, serializer);
   }

   public ConfigValueBuilder<Integer> addInteger(String name, int defaultValue) {
      return this.addInteger(name, defaultValue, Integer.MIN_VALUE, Integer.MAX_VALUE);
   }

   public ConfigValueBuilder<Integer> addInteger(String name, int defaultValue, int minValue, int maxValue) {
      IntegerSerializer serializer = new IntegerSerializer(minValue, maxValue);
      return this.addValue(name, defaultValue, serializer);
   }

   public ConfigValueBuilder<List<Integer>> addIntegerList(String name, List<Integer> defaultValue) {
      return this.addIntegerList(name, defaultValue, Integer.MIN_VALUE, Integer.MAX_VALUE);
   }

   public ConfigValueBuilder<List<Integer>> addIntegerList(String name, List<Integer> defaultValue, int minValue, int maxValue) {
      IntegerSerializer serializer = new IntegerSerializer(minValue, maxValue);
      return this.addList(name, defaultValue, serializer);
   }

   public ConfigValueBuilder<PackedColor> addColor(String name, PackedColor defaultValue) {
      return this.addValue(name, defaultValue, ColorSerializer.INSTANCE);
   }

   public ConfigValueBuilder<List<PackedColor>> addColorList(String name, List<PackedColor> defaultValue) {
      return this.addList(name, defaultValue, ColorSerializer.INSTANCE);
   }

   public ConfigValueBuilder<Long> addLong(String name, long defaultValue) {
      return this.addLong(name, defaultValue, Long.MIN_VALUE, Long.MAX_VALUE);
   }

   public ConfigValueBuilder<Long> addLong(String name, long defaultValue, long minValue, long maxValue) {
      LongSerializer serializer = new LongSerializer(minValue, maxValue);
      return this.addValue(name, defaultValue, serializer);
   }

   public ConfigValueBuilder<List<Long>> addLongList(String name, List<Long> defaultValue) {
      return this.addLongList(name, defaultValue, Long.MIN_VALUE, Long.MAX_VALUE);
   }

   public ConfigValueBuilder<List<Long>> addLongList(String name, List<Long> defaultValue, long minValue, long maxValue) {
      LongSerializer serializer = new LongSerializer(minValue, maxValue);
      return this.addList(name, defaultValue, serializer);
   }

   public ConfigValueBuilder<Double> addDouble(String name, double defaultValue) {
      return this.addDouble(name, defaultValue, -Double.MAX_VALUE, Double.MAX_VALUE);
   }

   public ConfigValueBuilder<Double> addDouble(String name, double defaultValue, double minValue, double maxValue) {
      DoubleSerializer serializer = new DoubleSerializer(minValue, maxValue);
      return this.addValue(name, defaultValue, serializer);
   }

   public ConfigValueBuilder<List<Double>> addDoubleList(String name, List<Double> defaultValue) {
      return this.addDoubleList(name, defaultValue, -Double.MAX_VALUE, Double.MAX_VALUE);
   }

   public ConfigValueBuilder<List<Double>> addDoubleList(String name, List<Double> defaultValue, double minValue, double maxValue) {
      DoubleSerializer serializer = new DoubleSerializer(minValue, maxValue);
      return this.addList(name, defaultValue, serializer);
   }

   public <T> ConfigValueBuilder<List<T>> addList(String name, List<T> defaultValue, IConfigValueSerializer<T> elementSerializer) {
      return this.addList(name, defaultValue, elementSerializer, ConfigListOrdering.ORDERED);
   }

   public <T> ConfigValueBuilder<List<T>> addList(String name, List<T> defaultValue, IConfigValueSerializer<T> elementSerializer, ConfigListOrdering ordering) {
      return this.addValue(name, defaultValue, new ListSerializer<>(elementSerializer, ordering));
   }

   private <T> ConfigValueBuilder<T> addValueBuilder(ConfigValueBuilder<T> builder) {
      this.checkNotBuilt();
      if (!this.valueNames.add(builder.getName())) {
         throw new IllegalArgumentException("There is already a config value named: " + builder.getName());
      }

      this.valueBuilders.add(builder);
      return builder;
   }

   public ConfigCategory build() {
      this.checkNotBuilt();
      if (this.valueBuilders.isEmpty()) {
         throw new IllegalStateException("Config category must have at least one config value: " + this.getName());
      }

      List<String> unbuiltValueNames = this.valueBuilders.stream().filter(valueBuilder -> !valueBuilder.isBuilt()).map(ConfigValueBuilder::getName).toList();
      if (!unbuiltValueNames.isEmpty()) {
         throw new IllegalStateException("Config values have not been built: " + String.join(", ", unbuiltValueNames));
      }

      this.built = true;
      return new ConfigCategory(this.getLocalizationKey(), this.getName(), this.values, this.movedValueMigrations);
   }

   public void resolveEditorCategories(
      List<ConfigEditorCategoryBuilder> categoryBuilders, Map<ConfigEditorCategoryBuilder, ? extends ConfigEditorCategory> categories
   ) {
      for (ConfigValue<?> value : this.values) {
         value.resolveEditorCategories(categoryBuilders, categories);
      }
   }

   private void checkNotBuilt() {
      if (this.built) {
         throw new IllegalStateException("Config category has already been built: " + this.getName());
      }
   }
}
