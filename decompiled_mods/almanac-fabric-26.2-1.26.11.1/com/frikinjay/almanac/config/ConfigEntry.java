package com.frikinjay.almanac.config;

import com.frikinjay.almanac.Constants;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ConfigEntry<T> {
   public T config;
   public final Class<T> configClass;
   public final Supplier<T> defaults;
   public final File configFile;
   private final List<Consumer<T>> listeners = new ArrayList<>();

   public ConfigEntry(T config, Class<T> configClass, Supplier<T> defaults, File configFile) {
      this.config = config;
      this.configClass = configClass;
      this.defaults = defaults;
      this.configFile = configFile;
   }

   public void updateConfig(T newConfig) {
      this.config = newConfig;
   }

   public void addListener(Consumer<T> listener) {
      this.listeners.add(listener);
   }

   public void notifyListeners(T newConfig) {
      for (Consumer<T> listener : this.listeners) {
         try {
            listener.accept(newConfig);
         } catch (Exception e) {
            Constants.LOG.error("Error in config change listener", e);
         }
      }
   }
}
