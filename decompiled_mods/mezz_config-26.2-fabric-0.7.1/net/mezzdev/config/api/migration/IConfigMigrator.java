package net.mezzdev.config.api.migration;

import java.nio.file.Path;

@FunctionalInterface
public interface IConfigMigrator {
   void migrate(Path var1, IConfigMigrationContext var2) throws Exception;

   default void onMigrationComplete(IConfigMigrationResult result) {
   }
}
