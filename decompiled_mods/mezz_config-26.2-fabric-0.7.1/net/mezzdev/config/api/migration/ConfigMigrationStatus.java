package net.mezzdev.config.api.migration;

public enum ConfigMigrationStatus {
   MIGRATED,
   SKIPPED_DESTINATION_EXISTS,
   SKIPPED_NO_LEGACY_FILE,
   SKIPPED_INACTIVE,
   FAILED;
}
