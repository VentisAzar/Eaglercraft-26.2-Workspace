package net.mezzdev.config.migration;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import net.mezzdev.config.api.migration.ConfigMigrationStatus;
import net.mezzdev.config.api.migration.IConfigMigrationResult;
import org.jetbrains.annotations.Nullable;

public record ConfigMigrationResult(
   ConfigMigrationStatus status,
   @Nullable Path destinationPath,
   @Nullable Path legacyPath,
   @Nullable Path backupPath,
   int importedValueCount,
   int rejectedValueCount,
   List<String> diagnostics,
   @Nullable Exception failure
) implements IConfigMigrationResult {
   public ConfigMigrationResult {
      destinationPath = normalize(destinationPath);
      legacyPath = normalize(legacyPath);
      backupPath = normalize(backupPath);
      if (importedValueCount < 0) {
         throw new IllegalArgumentException("importedValueCount must not be negative.");
      }

      if (rejectedValueCount < 0) {
         throw new IllegalArgumentException("rejectedValueCount must not be negative.");
      }

      diagnostics = List.copyOf(diagnostics);
   }

   public ConfigMigrationResult(
      ConfigMigrationStatus status, @Nullable Path destinationPath, @Nullable Path legacyPath, @Nullable Path backupPath, @Nullable Exception failure
   ) {
      this(status, destinationPath, legacyPath, backupPath, 0, 0, List.of(), failure);
   }

   @Nullable
   private static Path normalize(@Nullable Path path) {
      return path == null ? null : path.toAbsolutePath().normalize();
   }

   @Override
   public ConfigMigrationStatus getStatus() {
      return this.status;
   }

   @Override
   public Optional<Path> getDestinationPath() {
      return Optional.ofNullable(this.destinationPath);
   }

   @Override
   public Optional<Path> getLegacyPath() {
      return Optional.ofNullable(this.legacyPath);
   }

   @Override
   public Optional<Path> getBackupPath() {
      return Optional.ofNullable(this.backupPath);
   }

   @Override
   public int getImportedValueCount() {
      return this.importedValueCount;
   }

   @Override
   public int getRejectedValueCount() {
      return this.rejectedValueCount;
   }

   @Override
   public List<String> getDiagnostics() {
      return this.diagnostics;
   }

   @Override
   public Optional<Exception> getFailure() {
      return Optional.ofNullable(this.failure);
   }
}
