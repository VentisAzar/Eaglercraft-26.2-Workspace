package net.mezzdev.config.sorting;

import java.util.Collection;
import java.util.List;
import net.mezzdev.config.api.migration.ISortingConfigMigrationContext;

final class SortingConfigMigrationContext<T> implements ISortingConfigMigrationContext<T> {
   private final SortingConfig<T> sortingConfig;
   private SortingConfig.MigrationUpdate<T> update;
   private boolean closed;

   SortingConfigMigrationContext(SortingConfig<T> sortingConfig) {
      this.sortingConfig = sortingConfig;
   }

   public SortingConfigMigrationContext<T> setSortedValues(Collection<T> allValues, List<T> sortedValues) {
      this.checkOpen();
      this.update = this.sortingConfig.prepareMigrationUpdate(allValues, sortedValues);
      return this;
   }

   SortingConfig.MigrationUpdate<T> getUpdate() {
      if (this.update == null) {
         throw new IllegalStateException("Sorting migration did not supply a saved order.");
      } else {
         return this.update;
      }
   }

   void close() {
      this.closed = true;
   }

   private void checkOpen() {
      if (this.closed) {
         throw new IllegalStateException("Sorting config migration context has already closed.");
      }
   }
}
