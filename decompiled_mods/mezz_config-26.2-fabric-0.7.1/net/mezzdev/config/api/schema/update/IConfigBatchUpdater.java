package net.mezzdev.config.api.schema.update;

import net.mezzdev.config.api.value.IConfigValue;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface IConfigBatchUpdater {
   <T> IConfigBatchUpdater set(IConfigValue<T> var1, T var2);
}
