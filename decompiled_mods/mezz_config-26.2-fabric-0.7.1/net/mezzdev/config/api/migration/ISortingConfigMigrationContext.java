package net.mezzdev.config.api.migration;

import java.util.Collection;
import java.util.List;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface ISortingConfigMigrationContext<T> {
   ISortingConfigMigrationContext<T> setSortedValues(Collection<T> var1, List<T> var2);
}
