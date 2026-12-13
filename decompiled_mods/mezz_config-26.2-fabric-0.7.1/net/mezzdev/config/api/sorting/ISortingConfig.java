package net.mezzdev.config.api.sorting;

import java.nio.file.Path;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import net.mezzdev.config.api.migration.ISortingConfigMigrator;
import org.jetbrains.annotations.Unmodifiable;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface ISortingConfig<T> {
   @Unmodifiable List<T> getSortedValues(Collection<T> var1);

   ISortingSnapshot<T> getSnapshot(Collection<T> var1);

   @Unmodifiable List<T> getDefaultSortedValues(Collection<T> var1);

   boolean setSortedValues(Collection<T> var1, List<T> var2);

   Comparator<T> getComparator(Collection<T> var1);

   boolean isVisible(Collection<T> var1, T var2);

   boolean allowsRemovingValues();

   Runnable addChangeListener(Runnable var1);

   ISortingConfig<T> setLegacyMigration(List<Path> var1, ISortingConfigMigrator<T> var2);
}
