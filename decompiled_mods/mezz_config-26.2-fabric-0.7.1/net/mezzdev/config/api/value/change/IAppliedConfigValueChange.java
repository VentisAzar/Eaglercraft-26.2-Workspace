package net.mezzdev.config.api.value.change;

import net.mezzdev.config.api.value.IConfigValue;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface IAppliedConfigValueChange<T> {
   IConfigValue<T> configValue();

   T oldValue();

   T newValue();
}
