package com.seibel.distanthorizons.core.config.listeners;

import com.seibel.distanthorizons.core.config.types.ConfigEntry;
import java.io.Closeable;
import java.util.Objects;

public class ConfigChangeListener<T> implements IConfigListener, Closeable {
   private final ConfigEntry<T> configEntry;
   private final ConfigChangeListener.OnChangeFunc<T> onChangeFunc;
   private T previousTrueValue;
   private T previousApiValue;

   public ConfigChangeListener(ConfigEntry<T> configEntry, ConfigChangeListener.OnChangeFunc<T> onChangeFunc) {
      this.configEntry = configEntry;
      this.onChangeFunc = onChangeFunc;
      this.configEntry.addListener(this);
      this.previousTrueValue = this.configEntry.get();
   }

   @Override
   public void onConfigValueSet() {
      T newTrueValue = this.configEntry.getTrueValue();
      T newApiValue = this.configEntry.getApiValue();
      if (!Objects.equals(this.previousTrueValue, newTrueValue) || !Objects.equals(this.previousApiValue, newApiValue)) {
         this.previousTrueValue = newTrueValue;
         this.previousApiValue = newApiValue;
         this.onChangeFunc.OnConfigValueChanged(this.configEntry);
      }
   }

   @Override
   public void onUiModify() {
   }

   @Override
   public void close() {
      this.configEntry.removeListener(this);
   }

   @FunctionalInterface
   public interface OnChangeFunc<T> {
      void OnConfigValueChanged(ConfigEntry<T> var1);
   }
}
