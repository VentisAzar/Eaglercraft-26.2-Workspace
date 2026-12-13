package mezz.jei.common.config;

import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import mezz.jei.api.runtime.config.IJeiConfigCategory;
import mezz.jei.api.runtime.config.IJeiConfigFile;
import mezz.jei.api.runtime.config.IJeiConfigManager;
import mezz.jei.api.runtime.config.IJeiConfigValue;
import mezz.jei.api.runtime.config.IJeiConfigValueSerializer;
import net.mezzdev.config.api.Configs;
import net.mezzdev.config.api.schema.IConfigSchema;
import net.mezzdev.config.api.schema.category.IConfigCategory;
import net.mezzdev.config.api.value.IConfigValue;
import net.mezzdev.config.api.value.editor.IConfigValueEditorInfo;
import net.mezzdev.config.api.value.serializer.IConfigValueSerializer;
import net.mezzdev.config.api.value.serializer.IDeserializeResult;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Unmodifiable;

public final class ConfigManagerAdapter {
   private ConfigManagerAdapter() {
   }

   public static IJeiConfigManager create() {
      return create(listenerRemoval -> {});
   }

   public static IJeiConfigManager create(Consumer<Runnable> listenerRemovalRegistrar) {
      return create(Configs::getSchemas, listenerRemovalRegistrar);
   }

   public static IJeiConfigManager create(Supplier<? extends Collection<? extends IConfigSchema>> schemas) {
      return create(schemas, listenerRemoval -> {});
   }

   public static IJeiConfigManager create(Supplier<? extends Collection<? extends IConfigSchema>> schemas, Consumer<Runnable> listenerRemovalRegistrar) {
      return new ConfigManagerAdapter.ConfigManager(Objects.requireNonNull(schemas), Objects.requireNonNull(listenerRemovalRegistrar));
   }

   private static IJeiConfigValue<?> createConfigValue(IConfigValue<?> configValue, Consumer<Runnable> listenerRemovalRegistrar) {
      return createTypedConfigValue(configValue, listenerRemovalRegistrar);
   }

   private static <T> IJeiConfigValue<T> createTypedConfigValue(IConfigValue<T> configValue, Consumer<Runnable> listenerRemovalRegistrar) {
      return new ConfigManagerAdapter.ConfigValue<>(configValue, listenerRemovalRegistrar);
   }

   private static <T> IJeiConfigValueSerializer<T> createSerializer(IConfigValueSerializer<T> serializer) {
      return new ConfigManagerAdapter.ConfigValueSerializer<>(serializer);
   }

   private static Component getLocalizedName(String localizationKey) {
      return Component.translatable(localizationKey);
   }

   private static Component getLocalizedDescription(String localizationKey) {
      return Component.translatable(localizationKey + ".description");
   }

   private record ConfigCategory(IConfigCategory delegate, Consumer<Runnable> listenerRemovalRegistrar) implements IJeiConfigCategory {
      @Override
      public String getName() {
         return this.delegate.getName();
      }

      @Override
      public @Unmodifiable Collection<? extends IJeiConfigValue<?>> getConfigValues() {
         return this.delegate
            .getConfigValues()
            .stream()
            .map(configValue -> ConfigManagerAdapter.createConfigValue((IConfigValue<?>)configValue, this.listenerRemovalRegistrar))
            .toList();
      }
   }

   private record ConfigFile(IConfigSchema delegate, Consumer<Runnable> listenerRemovalRegistrar) implements IJeiConfigFile {
      @Override
      public Path getPath() {
         return (Path)this.delegate.getPath().orElseThrow(() -> new IllegalStateException("Config schema is inactive: %s".formatted(this.delegate.getModId())));
      }

      @Override
      public @Unmodifiable List<? extends IJeiConfigCategory> getCategories() {
         return this.delegate
            .getCategories()
            .stream()
            .map(category -> new ConfigManagerAdapter.ConfigCategory(category, this.listenerRemovalRegistrar))
            .toList();
      }
   }

   private record ConfigManager(Supplier<? extends Collection<? extends IConfigSchema>> schemas, Consumer<Runnable> listenerRemovalRegistrar)
      implements IJeiConfigManager {
      @Override
      public @Unmodifiable Collection<IJeiConfigFile> getConfigFiles() {
         return this.schemas.get().stream().map(configFile -> new ConfigManagerAdapter.ConfigFile(configFile, this.listenerRemovalRegistrar)).toList();
      }
   }

   private record ConfigValue<T>(IConfigValue<T> delegate, Consumer<Runnable> listenerRemovalRegistrar) implements IJeiConfigValue<T> {
      private IConfigValueEditorInfo<T> getEditorInfo() {
         return this.delegate.getEditorInfo();
      }

      @Override
      public String getName() {
         return this.getEditorInfo().getName();
      }

      @Override
      public Component getLocalizedName() {
         return ConfigManagerAdapter.getLocalizedName(this.getEditorInfo().getLocalizationKey());
      }

      @Override
      public Component getLocalizedDescription() {
         return ConfigManagerAdapter.getLocalizedDescription(this.getEditorInfo().getLocalizationKey());
      }

      @Override
      public T getValue() {
         return (T)this.delegate.get();
      }

      @Override
      public T getDefaultValue() {
         return (T)this.getEditorInfo().getDefaultValue();
      }

      @Override
      public boolean set(T value) {
         return this.delegate.set(value);
      }

      @Override
      public void addListener(Consumer<T> listener) {
         Runnable listenerRemoval = this.delegate.addListener(change -> listener.accept((T)change.newValue()));
         this.listenerRemovalRegistrar.accept(listenerRemoval);
      }

      @Override
      public IJeiConfigValueSerializer<T> getSerializer() {
         return ConfigManagerAdapter.createSerializer(this.getEditorInfo().getSerializer());
      }
   }

   private record ConfigValueSerializer<T>(IConfigValueSerializer<T> delegate) implements IJeiConfigValueSerializer<T> {
      @Override
      public String serialize(T value) {
         return this.delegate.serialize(value);
      }

      @Override
      public IJeiConfigValueSerializer.IDeserializeResult<T> deserialize(String string) {
         return new ConfigManagerAdapter.DeserializeResult<>(this.delegate.deserialize(string));
      }

      @Override
      public boolean isValid(T value) {
         return this.delegate.isValid(value);
      }

      @Override
      public Optional<Collection<T>> getAllValidValues() {
         return this.delegate.getAllValidValues().map(values -> (Collection<T>)values);
      }

      @Override
      public String getValidValuesDescription() {
         return this.delegate.getValidValuesDescription();
      }
   }

   private record DeserializeResult<T>(IDeserializeResult<T> delegate) implements IJeiConfigValueSerializer.IDeserializeResult<T> {
      @Override
      public Optional<T> getResult() {
         return this.delegate.getResult();
      }

      @Override
      public List<String> getErrors() {
         return this.delegate.getDiagnostics();
      }
   }
}
