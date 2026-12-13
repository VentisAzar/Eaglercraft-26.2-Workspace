package net.mezzdev.config.schema;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.mezzdev.config.api.schema.update.IConfigBatchUpdater;
import net.mezzdev.config.api.value.IConfigValue;
import net.mezzdev.config.util.ErrorUtil;
import net.mezzdev.config.value.ConfigValue;
import net.mezzdev.config.value.ConfigValueUpdate;

public final class ConfigBatchUpdater implements IConfigBatchUpdater {
   private final Map<ConfigValue<?>, ConfigValueUpdate<?>> updates = new LinkedHashMap<>();
   private boolean closed;

   public <T> ConfigBatchUpdater set(IConfigValue<T> configValue, T value) {
      this.checkOpen();
      ErrorUtil.checkNotNull(configValue, "configValue");
      ErrorUtil.checkNotNull(value, "value");
      if (configValue instanceof ConfigValue<?> valueImpl) {
         ConfigValue<T> typedValue = (ConfigValue<T>)valueImpl;
         this.updates.put(typedValue, new ConfigValueUpdate<>(typedValue, value));
         return this;
      } else {
         throw new IllegalArgumentException("Config value was not created by MezzConfig.");
      }
   }

   List<ConfigValueUpdate<?>> getUpdates() {
      return this.updates.values().stream().toList();
   }

   void close() {
      this.closed = true;
   }

   private void checkOpen() {
      if (this.closed) {
         throw new IllegalStateException("Config batch updater has already closed.");
      }
   }
}
