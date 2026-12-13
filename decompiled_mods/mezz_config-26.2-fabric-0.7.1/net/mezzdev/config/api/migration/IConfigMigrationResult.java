package net.mezzdev.config.api.migration;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface IConfigMigrationResult {
   ConfigMigrationStatus getStatus();

   Optional<Path> getDestinationPath();

   Optional<Path> getLegacyPath();

   Optional<Path> getBackupPath();

   int getImportedValueCount();

   int getRejectedValueCount();

   List<String> getDiagnostics();

   Optional<Exception> getFailure();
}
