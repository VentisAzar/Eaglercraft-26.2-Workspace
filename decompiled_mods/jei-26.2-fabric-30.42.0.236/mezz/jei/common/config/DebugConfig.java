package mezz.jei.common.config;

import net.mezzdev.config.api.schema.builder.IConfigCategoryBuilder;
import net.mezzdev.config.api.schema.builder.IConfigSchemaBuilder;
import net.mezzdev.config.api.value.IConfigValue;
import org.jspecify.annotations.Nullable;

public final class DebugConfig {
   private static @Nullable DebugConfig instance;
   private final IConfigValue<Boolean> debugIngredientsEnabled;
   private final IConfigValue<Boolean> debugGuisEnabled;
   private final IConfigValue<Boolean> debugInputsEnabled;
   private final IConfigValue<Boolean> debugInfoTooltipsEnabled;
   private final IConfigValue<Boolean> logSuffixTreeStats;

   public static void create(IConfigSchemaBuilder schema) {
      instance = new DebugConfig(schema);
   }

   private DebugConfig(IConfigSchemaBuilder schema) {
      IConfigCategoryBuilder advanced = schema.addCategory("debug");
      this.debugIngredientsEnabled = advanced.addBoolean("debugIngredientsEnabled", false).addLegacyName("debugMode").build();
      this.debugGuisEnabled = advanced.addBoolean("debugGuis", false).build();
      this.debugInputsEnabled = advanced.addBoolean("debugInputs", false).build();
      this.debugInfoTooltipsEnabled = advanced.addBoolean("debugInfoTooltipsEnabled", false).build();
      this.logSuffixTreeStats = advanced.addBoolean("logSuffixTreeStats", false).build();
   }

   public static boolean isDebugIngredientsEnabled() {
      return instance == null ? false : (Boolean)instance.debugIngredientsEnabled.get();
   }

   public static boolean isDebugGuisEnabled() {
      return instance == null ? false : (Boolean)instance.debugGuisEnabled.get();
   }

   public static boolean isDebugInputsEnabled() {
      return instance == null ? false : (Boolean)instance.debugInputsEnabled.get();
   }

   public static boolean isDebugInfoTooltipsEnabled() {
      return instance == null ? false : (Boolean)instance.debugInfoTooltipsEnabled.get();
   }

   public static boolean isLogSuffixTreeStatsEnabled() {
      return instance == null ? false : (Boolean)instance.logSuffixTreeStats.get();
   }
}
