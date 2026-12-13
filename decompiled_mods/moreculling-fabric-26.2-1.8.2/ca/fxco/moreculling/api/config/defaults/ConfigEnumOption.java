package ca.fxco.moreculling.api.config.defaults;

import ca.fxco.moreculling.api.config.ConfigOption;
import ca.fxco.moreculling.api.config.ConfigOptionFlag;
import ca.fxco.moreculling.api.config.ConfigOptionImpact;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;

public class ConfigEnumOption<T extends Enum<?>> implements ConfigOption<T> {
   private final String translationKey;
   private final Consumer<T> setter;
   private final Supplier<T> getter;
   private final Consumer<T> changed;
   private final T defaultValue;
   private final ConfigOptionImpact impact;
   private final ConfigOptionFlag flag;
   private final Class<T> typeClass;
   private final Component[] localizedNames;

   public ConfigEnumOption(
      String translationKey,
      Consumer<T> setter,
      Supplier<T> getter,
      Consumer<T> changed,
      T defaultValue,
      ConfigOptionImpact impact,
      ConfigOptionFlag flag,
      Class<T> typeClass,
      Component[] localizedNames
   ) {
      this.translationKey = translationKey;
      this.setter = setter;
      this.getter = getter;
      this.changed = changed;
      this.defaultValue = defaultValue;
      this.impact = impact;
      this.flag = flag;
      this.typeClass = typeClass;
      this.localizedNames = localizedNames;
   }

   @Override
   public String getTranslationKey() {
      return this.translationKey;
   }

   @Override
   public Consumer<T> getSetter() {
      return this.setter;
   }

   @Override
   public Supplier<T> getGetter() {
      return this.getter;
   }

   @Override
   public Consumer<T> getChanged() {
      return this.changed;
   }

   public T getDefaultValue() {
      return this.defaultValue;
   }

   @Override
   public ConfigOptionImpact getImpact() {
      return this.impact;
   }

   @Override
   public ConfigOptionFlag getFlag() {
      return this.flag;
   }

   public Class<T> getTypeClass() {
      return this.typeClass;
   }

   public Component[] getLocalizedNames() {
      return this.localizedNames;
   }
}
