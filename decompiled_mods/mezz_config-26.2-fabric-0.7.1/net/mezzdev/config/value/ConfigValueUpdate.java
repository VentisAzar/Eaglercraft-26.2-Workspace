package net.mezzdev.config.value;

import org.jetbrains.annotations.Nullable;

public record ConfigValueUpdate<T>(ConfigValue<T> configValue, T newValue) {
   public ConfigValueUpdate {
      newValue = configValue.snapshotUpdateValue(newValue);
   }

   @Nullable
   public AppliedConfigValueChange<T> apply() {
      return this.configValue.setValidatedValueWithoutNotifying(this.newValue);
   }
}
