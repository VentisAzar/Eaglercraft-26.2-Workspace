package net.stardustlabs.terralith.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.stardustlabs.terralith.Terralith;

public class ConfigState {
   public static final ConfigState.Modules DEFAULT_MODULES = new ConfigState.Modules(
      Map.of(
         "custom_structures",
         true,
         "fog_tweaks",
         true,
         "intro_message",
         true,
         "skylands",
         true,
         "terrain_slabs",
         true,
         "vanilla_stone_gen",
         false,
         "recipe_changes",
         false
      )
   );
   public static final ConfigState DEFAULT_CONFIG = new ConfigState(1, DEFAULT_MODULES);
   public static final Codec<ConfigState> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            Codec.INT.fieldOf("config_version").forGetter(state -> state.formatVersion),
            ConfigState.Modules.CODEC.fieldOf("modules").forGetter(state -> state.modules)
         )
         .apply(instance, ConfigState::new)
   );
   public int formatVersion;
   public ConfigState.Modules modules;

   public ConfigState(int formatVersion, ConfigState.Modules modules) {
      this.formatVersion = formatVersion;
      this.modules = modules;
   }

   public boolean test(String key) {
      return this.modules.getModule(key);
   }

   public static final class Modules {
      public static final Codec<ConfigState.Modules> CODEC = Codec.unboundedMap(Codec.STRING, Codec.BOOL)
         .xmap(ConfigState.Modules::validateAndCreate, m -> m.modules);
      public Map<String, Boolean> modules;

      public Modules(Map<String, Boolean> modules) {
         this.modules = new HashMap<>(modules);
      }

      public static ConfigState.Modules validateAndCreate(Map<String, Boolean> modules) {
         HashMap<String, Boolean> filteredModules = new HashMap<>();

         for (Entry<String, Boolean> entry : modules.entrySet()) {
            if (ConfigState.DEFAULT_MODULES.modules.containsKey(entry.getKey())) {
               filteredModules.put(entry.getKey(), entry.getValue());
            }
         }

         return new ConfigState.Modules(filteredModules);
      }

      public void setModule(String key, boolean value) {
         this.modules.put(key, value);
         ConfigHandler.save();
      }

      public boolean getModule(String key) {
         if (!ConfigState.DEFAULT_MODULES.modules.containsKey(key)) {
            Terralith.LOGGER.warn("Unknown module: {}", key);
            return false;
         } else {
            return this.modules.getOrDefault(key, ConfigState.DEFAULT_MODULES.modules.get(key));
         }
      }
   }
}
