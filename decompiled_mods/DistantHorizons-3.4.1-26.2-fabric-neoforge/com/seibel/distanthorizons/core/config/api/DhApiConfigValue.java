package com.seibel.distanthorizons.core.config.api;

import com.seibel.distanthorizons.api.interfaces.config.IDhApiConfigValue;
import com.seibel.distanthorizons.core.config.api.converters.DefaultConverter;
import com.seibel.distanthorizons.core.config.types.ConfigEntry;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.coreapi.interfaces.config.IConverter;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class DhApiConfigValue<coreType, apiType> implements IDhApiConfigValue<apiType> {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final Set<String> CONFIG_NAME_CALLED_DEPRECATED_API = Collections.newSetFromMap(new ConcurrentHashMap<>());
   private final ConfigEntry<coreType> configBase;
   private final IConverter<coreType, apiType> configConverter;

   public DhApiConfigValue(ConfigEntry<coreType> configBase) {
      this.configBase = configBase;
      this.configConverter = new DefaultConverter<>();
   }

   public DhApiConfigValue(ConfigEntry<coreType> configBase, IConverter<coreType, apiType> newConverter) {
      this.configBase = configBase;
      this.configConverter = newConverter;
   }

   @Override
   public apiType getValue() {
      return this.configConverter.convertToApiType(this.configBase.get());
   }

   @Override
   public apiType getTrueValue() {
      return this.configConverter.convertToApiType(this.configBase.getTrueValue());
   }

   @Override
   public apiType getApiValue() {
      return this.configBase.getApiValue() == null ? null : this.configConverter.convertToApiType(this.configBase.getApiValue());
   }

   @Deprecated
   @Override
   public boolean setValue(apiType newValue) {
      if (CONFIG_NAME_CALLED_DEPRECATED_API.add(this.configBase.name)) {
         String callerClass = this.getCallerClassName();
         LOGGER.warn(
            "Config ["
               + this.configBase.name
               + "] was set by ["
               + callerClass
               + "] via the deprecated API method that doesn't define the API caller. \nIf you are a player this can be ignored. \nIf you are a developer please make sure your mod passes in a display name so users can know what your mod controls."
         );
      }

      return this.setValue(newValue, "UNKNOWN");
   }

   private String getCallerClassName() {
      StackTraceElement[] stack = new Throwable().getStackTrace();
      String thisClass = this.getClass().getName();

      for (StackTraceElement element : stack) {
         if (!element.getClassName().equals(thisClass)) {
            return element.getClassName();
         }
      }

      return "UNKNOWN";
   }

   @Override
   public boolean setValue(apiType newValue, String apiUserDisplayName) {
      if (this.configBase.getAllowApiOverride()) {
         this.configBase.setApiValue(this.configConverter.convertToCoreType(newValue), apiUserDisplayName);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean clearValue() {
      if (this.configBase.getAllowApiOverride()) {
         this.configBase.setApiValue(null, null);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean getCanBeOverrodeByApi() {
      return this.configBase.getAllowApiOverride();
   }

   @Override
   public apiType getDefaultValue() {
      return this.configConverter.convertToApiType(this.configBase.getDefaultValue());
   }

   @Override
   public apiType getMaxValue() {
      return this.configConverter.convertToApiType(this.configBase.getMax());
   }

   @Override
   public apiType getMinValue() {
      return this.configConverter.convertToApiType(this.configBase.getMin());
   }

   @Override
   public void addChangeListener(Consumer<apiType> onValueChangeFunc) {
      this.configBase.addValueChangeListener(config -> {
         apiType apiValue = this.configConverter.convertToApiType(config.get());
         onValueChangeFunc.accept(apiValue);
      });
   }
}
