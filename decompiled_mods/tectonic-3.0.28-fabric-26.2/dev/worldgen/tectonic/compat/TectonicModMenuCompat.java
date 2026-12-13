package dev.worldgen.tectonic.compat;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.worldgen.tectonic.client.ConfigScreenBuilder;

public class TectonicModMenuCompat implements ModMenuApi {
   public ConfigScreenFactory<?> getModConfigScreenFactory() {
      return ConfigScreenBuilder::build;
   }
}
