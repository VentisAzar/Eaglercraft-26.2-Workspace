package ca.fxco.moreculling.api.config.defaults;

import ca.fxco.moreculling.api.config.ConfigOption;
import ca.fxco.moreculling.api.config.ConfigOptionFlag;
import ca.fxco.moreculling.api.config.ConfigOptionImpact;
import ca.fxco.moreculling.api.config.ConfigSliderOption;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ConfigFloatOption implements ConfigOption<Float>, ConfigSliderOption<Float> {
   private final String translationKey;
   private final Consumer<Float> setter;
   private final Supplier<Float> getter;
   private final Consumer<Float> changed;
   private final Float defaultValue;
   private final ConfigOptionImpact impact;
   private final ConfigOptionFlag flag;
   private final float min;
   private final float max;
   private final float interval;
   private final String stringFormat;

   public ConfigFloatOption(
      String translationKey,
      Consumer<Float> setter,
      Supplier<Float> getter,
      Consumer<Float> changed,
      Float defaultValue,
      ConfigOptionImpact impact,
      ConfigOptionFlag flag,
      float min,
      float max,
      float interval,
      String stringFormat
   ) {
      this.translationKey = translationKey;
      this.setter = setter;
      this.getter = getter;
      this.changed = changed;
      this.defaultValue = defaultValue;
      this.impact = impact;
      this.flag = flag;
      this.min = min;
      this.max = max;
      this.interval = interval;
      this.stringFormat = stringFormat;
   }

   @Override
   public String getTranslationKey() {
      return this.translationKey;
   }

   @Override
   public Consumer<Float> getSetter() {
      return this.setter;
   }

   @Override
   public Supplier<Float> getGetter() {
      return this.getter;
   }

   @Override
   public Consumer<Float> getChanged() {
      return this.changed;
   }

   public Float getDefaultValue() {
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

   public Float getMin() {
      return this.min;
   }

   public Float getMax() {
      return this.max;
   }

   public Float getInterval() {
      return this.interval;
   }

   @Override
   public String getStringFormat() {
      return this.stringFormat;
   }
}
