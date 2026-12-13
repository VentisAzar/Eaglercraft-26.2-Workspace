package dev.architectury.platform.client.fabric;

import dev.architectury.platform.Mod;
import dev.architectury.platform.client.ConfigurationScreenRegistry;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ConfigurationScreenRegistryImpl {
   public static final Map<String, ConfigurationScreenRegistry.ConfigurationScreenProvider> CONFIG_SCREENS = new ConcurrentHashMap<>();

   public static void register(Mod mod, ConfigurationScreenRegistry.ConfigurationScreenProvider provider) {
      if (CONFIG_SCREENS.containsKey(mod.getModId())) {
         throw new IllegalStateException("Can not register configuration screen for mod '" + mod.getModId() + "' because it was already registered!");
      }

      CONFIG_SCREENS.put(mod.getModId(), provider);
   }
}
