package dev.worldgen.abridged.platform.fabric.compat;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.worldgen.abridged.config.ConfigScreenBuilder;

public class AbridgedModMenuCompat implements ModMenuApi {
   public ConfigScreenFactory<?> getModConfigScreenFactory() {
      return ConfigScreenBuilder::build;
   }
}
