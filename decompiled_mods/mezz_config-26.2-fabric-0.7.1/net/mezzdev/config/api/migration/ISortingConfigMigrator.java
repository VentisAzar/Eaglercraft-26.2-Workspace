package net.mezzdev.config.api.migration;

import java.nio.file.Path;

@FunctionalInterface
public interface ISortingConfigMigrator<T> {
   void migrate(Path var1, ISortingConfigMigrationContext<T> var2) throws Exception;

   default void onMigrationComplete(IConfigMigrationResult result) {
   }
}
