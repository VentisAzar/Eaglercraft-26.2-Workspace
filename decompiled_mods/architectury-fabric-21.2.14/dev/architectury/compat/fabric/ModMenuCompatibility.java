package dev.architectury.compat.fabric;

import com.google.common.collect.Maps;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.architectury.platform.client.ConfigurationScreenRegistry;
import dev.architectury.platform.client.fabric.ConfigurationScreenRegistryImpl;
import java.util.Map;
import java.util.Map.Entry;

public class ModMenuCompatibility implements ModMenuApi {
   private static final Map<String, ConfigScreenFactory<?>> FACTORIES = Maps.newHashMap();

   public Map<String, ConfigScreenFactory<?>> getProvidedConfigScreenFactories() {
      this.validateMap();
      return FACTORIES;
   }

   private void validateMap() {
      for (Entry<String, ConfigurationScreenRegistry.ConfigurationScreenProvider> entry : ConfigurationScreenRegistryImpl.CONFIG_SCREENS.entrySet()) {
         if (!FACTORIES.containsKey(entry.getKey())) {
            FACTORIES.put(entry.getKey(), entry.getValue()::provide);
         }
      }
   }
}
