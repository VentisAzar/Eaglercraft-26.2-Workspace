package com.anthonyhilyard.iceberg.fabric.config;

import com.electronwill.nightconfig.core.AbstractCommentedConfig;
import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.ConfigFormat;
import com.electronwill.nightconfig.core.UnmodifiableConfig;
import java.util.function.Predicate;

final class MutableSubconfig extends AbstractCommentedConfig {
   private final ConfigFormat<?> configFormat;
   private final Predicate<Object> keyValidator;
   private final Predicate<Object> valueValidator;
   private static ValueSpec<?> defaultValueSpec = null;

   MutableSubconfig(
      UnmodifiableConfig toCopy, ConfigFormat<?> configFormat, boolean concurrent, Predicate<Object> keyValidator, Predicate<Object> valueValidator
   ) {
      super(toCopy, concurrent);
      this.configFormat = configFormat;
      this.keyValidator = keyValidator;
      this.valueValidator = valueValidator;
   }

   public ValueSpec<?> defaultValueSpec() {
      if (defaultValueSpec == null) {
         FabricIcebergConfigSpec.BuilderContext tmp = new FabricIcebergConfigSpec.BuilderContext();
         tmp.setClazz(Object.class);
         defaultValueSpec = new ValueSpec(() -> null, this.valueValidator, tmp, null);
      }

      return defaultValueSpec;
   }

   @Override
   public ConfigFormat<?> configFormat() {
      return this.configFormat;
   }

   public Predicate<Object> keyValidator() {
      return this.keyValidator;
   }

   public Predicate<Object> valueValidator() {
      return this.valueValidator;
   }

   public static MutableSubconfig copy(UnmodifiableConfig config, Predicate<Object> keyValidator, Predicate<Object> valueValidator) {
      return new MutableSubconfig(config, config.configFormat(), false, keyValidator, valueValidator);
   }

   @Override
   public CommentedConfig createSubConfig() {
      throw new UnsupportedOperationException("Can't make a subconfig of a mutable subconfig!");
   }

   @Override
   public AbstractCommentedConfig clone() {
      throw new UnsupportedOperationException("Can't clone a mutable subconfig!");
   }
}
