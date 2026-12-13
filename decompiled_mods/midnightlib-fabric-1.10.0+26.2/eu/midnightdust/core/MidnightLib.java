package eu.midnightdust.core;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import eu.midnightdust.core.config.MidnightLibConfig;
import eu.midnightdust.lib.config.MidnightConfig;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MidnightLib implements ClientModInitializer {
   public static List<String> hiddenMods = new ArrayList<>();
   public static final String MOD_ID = "midnightlib";
   public static final Logger LOGGER = LoggerFactory.getLogger("midnightlib");

   public void onInitializeClient() {
      MidnightLibConfig.register("midnightlib", MidnightLibConfig.class);
   }

   public static class ModMenuInit implements ModMenuApi {
      public ConfigScreenFactory<?> getModConfigScreenFactory() {
         return parent -> MidnightLibConfig.getScreen(parent, "midnightlib");
      }

      public Map<String, ConfigScreenFactory<?>> getProvidedConfigScreenFactories() {
         HashMap<String, ConfigScreenFactory<?>> map = new HashMap<>();
         MidnightConfig.configInstances.forEach((modid, cClass) -> {
            if (!MidnightLib.hiddenMods.contains(modid)) {
               map.put(modid, parent -> MidnightConfig.getScreen(parent, modid));
            }
         });
         return map;
      }
   }
}
