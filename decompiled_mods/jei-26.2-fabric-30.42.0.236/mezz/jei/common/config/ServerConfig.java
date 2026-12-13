package mezz.jei.common.config;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import mezz.jei.common.config.legacy.LegacyServerConfigMigration;
import net.mezzdev.config.api.Configs;
import net.mezzdev.config.api.schema.IConfigSchema;
import net.mezzdev.config.api.schema.builder.IConfigCategoryBuilder;
import net.mezzdev.config.api.schema.builder.IConfigSchemaBuilder;
import net.mezzdev.config.api.value.IConfigValue;

public final class ServerConfig implements IServerConfig {
   private static final String FILE_NAME = "jei-server.ini";
   private final IConfigValue<Boolean> enableCheatModeForOp;
   private final IConfigValue<Boolean> enableCheatModeForCreative;
   private final IConfigValue<Boolean> enableCheatModeForGive;
   private final IConfigSchema schema;
   private Optional<LegacyServerConfigMigration> pendingMigration = Optional.empty();

   public static ServerConfig register() {
      IConfigSchemaBuilder builder = Configs.forMod("jei").createServerSchemaBuilder("jei-server.ini", "jei.config.server");
      return new ServerConfig(builder);
   }

   private ServerConfig(IConfigSchemaBuilder builder) {
      IConfigCategoryBuilder permissions = builder.addCategory("permissions");
      this.enableCheatModeForOp = permissions.addBoolean("enableCheatModeForOp", true).build();
      this.enableCheatModeForCreative = permissions.addBoolean("enableCheatModeForCreative", true).build();
      this.enableCheatModeForGive = permissions.addBoolean("enableCheatModeForGive", false).build();
      this.schema = builder.build();
   }

   public void prepareLegacyMigration(Path worldConfigDirectory, List<Path> legacyPaths) {
      Path destination = worldConfigDirectory.resolve("jei").resolve("jei-server.ini");
      this.pendingMigration = LegacyServerConfigMigration.prepare(destination, legacyPaths);
   }

   public void migrateLegacyConfig() {
      this.pendingMigration
         .ifPresent(migration -> migration.apply(this.schema, List.of(this.enableCheatModeForOp, this.enableCheatModeForCreative, this.enableCheatModeForGive)));
      this.pendingMigration = Optional.empty();
   }

   @Override
   public boolean isCheatModeEnabledForOp() {
      return (Boolean)this.enableCheatModeForOp.get();
   }

   @Override
   public boolean isCheatModeEnabledForCreative() {
      return (Boolean)this.enableCheatModeForCreative.get();
   }

   @Override
   public boolean isCheatModeEnabledForGive() {
      return (Boolean)this.enableCheatModeForGive.get();
   }
}
