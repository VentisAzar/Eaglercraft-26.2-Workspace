package net.mezzdev.config.api.migration;

import java.util.Collection;
import java.util.List;
import net.mezzdev.config.api.sorting.ISortingConfig;
import net.mezzdev.config.api.value.IConfigValue;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface IConfigMigrationContext {
   <T> IConfigMigrationContext set(IConfigValue<T> var1, T var2);

   IConfigMigrationContext rejectValue(String var1);

   <T> IConfigMigrationContext setSortedValues(ISortingConfig<T> var1, Collection<T> var2, List<T> var3);
}
