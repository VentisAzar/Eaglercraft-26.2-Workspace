package dev.isxander.controlify.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.DataResult.Error;
import dev.isxander.controlify.config.dto.SharedConfig;
import dev.isxander.controlify.config.dto.dfu.ControlifyDataFixer;
import dev.isxander.controlify.config.dto.dfu.ControlifyTypeReferences;
import dev.isxander.controlify.config.dto.profile.ProfileConfig;
import dev.isxander.controlify.config.dto.profile.defaults.DefaultConfigManager;
import dev.isxander.controlify.config.settings.ControlifySettings;
import dev.isxander.controlify.config.settings.profile.ProfileSettings;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class ConfigMigrator {
   private static final int LAST_LEGACY_SCHEMA_VERSION = 2;
   private final ProfileConfig defaultProfile;
   private final DataFixer dataFixer;

   public ConfigMigrator(ProfileConfig defaultProfile) {
      this(defaultProfile, ControlifyDataFixer.createFixer(ProfileSettings.fromDTO(defaultProfile)));
   }

   ConfigMigrator(ProfileConfig defaultProfile, DataFixer dataFixer) {
      this.defaultProfile = defaultProfile;
      this.dataFixer = dataFixer;
   }

   public ConfigMigrator.MigrationResult<SharedConfig> migrateShared(JsonObject source) throws IOException {
      int schemaVersion = schemaVersion(source);
      validateSplitSchemaVersion(schemaVersion);
      return this.migrate(source, ControlifyTypeReferences.SHARED_CONFIG, schemaVersion, SharedConfig.CODEC, this::completeShared, "shared config");
   }

   public ConfigMigrator.MigrationResult<ProfileConfig> migrateProfile(JsonObject source) throws IOException {
      int schemaVersion = schemaVersion(source);
      validateSplitSchemaVersion(schemaVersion);
      return this.migrate(source, ControlifyTypeReferences.PROFILE_CONFIG, schemaVersion, ProfileConfig.CODEC, this::completeProfile, "profile config");
   }

   public ConfigMigrator.LegacyMigrationResult migrateLegacy(JsonObject source) throws IOException {
      int schemaVersion = schemaVersion(source);
      if (schemaVersion > 2) {
         throw new IOException("Unsupported legacy Controlify config schema " + schemaVersion);
      }

      JsonObject fixedLegacy = this.fix(source, ControlifyTypeReferences.USER_STATE, schemaVersion);
      ConfigMigrator.MigrationResult<SharedConfig> shared = this.migrateFixed(
         this.fix(fixedLegacy.deepCopy(), ControlifyTypeReferences.SHARED_CONFIG, schemaVersion),
         SharedConfig.CODEC,
         this::completeShared,
         "legacy shared config",
         true
      );
      JsonElement profilesElement = fixedLegacy.get("profiles");
      if (profilesElement != null && !profilesElement.isJsonArray()) {
         throw new IOException("Failed to decode legacy config: profiles is not a list");
      }

      JsonArray profiles = profilesElement == null ? new JsonArray() : profilesElement.getAsJsonArray();
      List<ConfigMigrator.MigrationResult<ProfileConfig>> migratedProfiles = new ArrayList<>(profiles.size());

      for (int index = 0; index < profiles.size(); index++) {
         JsonElement profile = profiles.get(index);
         if (!profile.isJsonObject()) {
            throw new IOException("Failed to decode legacy config: profile " + index + " is not an object");
         }

         migratedProfiles.add(
            this.migrateFixed(
               this.fix(profile.getAsJsonObject(), ControlifyTypeReferences.PROFILE_CONFIG, schemaVersion),
               ProfileConfig.CODEC,
               this::completeProfile,
               "legacy profile " + index,
               true
            )
         );
      }

      return new ConfigMigrator.LegacyMigrationResult(shared, List.copyOf(migratedProfiles));
   }

   private <T> ConfigMigrator.MigrationResult<T> migrate(
      JsonObject source, TypeReference type, int schemaVersion, Codec<T> codec, ConfigMigrator.JsonCompleter completer, String description
   ) throws IOException {
      JsonObject fixed = this.fix(source, type, schemaVersion);
      return this.migrateFixed(fixed, codec, completer, description, schemaVersion != 8);
   }

   private <T> ConfigMigrator.MigrationResult<T> migrateFixed(
      JsonObject fixed, Codec<T> codec, ConfigMigrator.JsonCompleter completer, String description, boolean requiresSaving
   ) throws IOException {
      DataResult<T> initialResult = codec.parse(JsonOps.INSTANCE, fixed);
      T config;
      if (initialResult.isError()) {
         config = decode(codec, completer.complete(fixed), description);
         requiresSaving = true;
      } else {
         config = (T)initialResult.result().orElseThrow();
      }

      return new ConfigMigrator.MigrationResult<>(encodeCurrent(codec, config, description), config, requiresSaving);
   }

   private JsonObject completeProfile(JsonObject source) {
      JsonObject completed = encode(ProfileConfig.CODEC, this.defaultProfile).getAsJsonObject();
      DefaultConfigManager.mergeJsonObjects(completed, source);
      return completed;
   }

   private JsonObject completeShared(JsonObject source) {
      JsonObject completed = encode(SharedConfig.CODEC, ControlifySettings.defaults().toSharedDTO()).getAsJsonObject();
      DefaultConfigManager.mergeJsonObjects(completed, source);
      return completed;
   }

   private JsonObject fix(JsonObject source, TypeReference type, int schemaVersion) {
      Dynamic<?> fixed = this.dataFixer.update(type, new Dynamic(JsonOps.INSTANCE, source.deepCopy()), schemaVersion, 8);
      return (JsonObject)fixed.getValue();
   }

   private static <T> JsonObject encodeCurrent(Codec<T> codec, T config, String description) throws IOException {
      JsonObject root = new JsonObject();
      root.addProperty("schema_version", 8);
      JsonElement encoded = (JsonElement)codec.encodeStart(JsonOps.INSTANCE, config)
         .result()
         .orElseThrow(() -> new IOException("Failed to encode migrated " + description));
      encoded.getAsJsonObject().entrySet().forEach(entry -> root.add((String)entry.getKey(), (JsonElement)entry.getValue()));
      return root;
   }

   private static <T> JsonElement encode(Codec<T> codec, T config) {
      return (JsonElement)codec.encodeStart(JsonOps.INSTANCE, config).result().orElseThrow();
   }

   private static <T> T decode(Codec<T> codec, JsonObject json, String description) throws IOException {
      DataResult<T> result = codec.parse(JsonOps.INSTANCE, json);
      return (T)result.result()
         .orElseThrow(() -> new IOException("Failed to decode " + description + ": " + result.error().<String>map(Error::message).orElse("unknown error")));
   }

   private static int schemaVersion(JsonObject root) {
      return root.has("schema_version") ? root.get("schema_version").getAsInt() : 0;
   }

   private static void validateSplitSchemaVersion(int schemaVersion) throws IOException {
      if (schemaVersion <= 2 || schemaVersion > 8) {
         throw new IOException("Unsupported split Controlify schema " + schemaVersion);
      }
   }

   @FunctionalInterface
   private interface JsonCompleter {
      JsonObject complete(JsonObject source);
   }

   public record LegacyMigrationResult(ConfigMigrator.MigrationResult<SharedConfig> shared, List<ConfigMigrator.MigrationResult<ProfileConfig>> profiles) {
   }

   public record MigrationResult<T>(JsonObject json, T config, boolean requiresSaving) {
   }
}
