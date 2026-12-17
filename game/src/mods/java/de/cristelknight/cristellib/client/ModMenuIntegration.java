package de.cristelknight.cristellib.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import de.cristelknight.cristellib.config.client.ScreenBuilder;
import de.cristelknight.cristellib.util.Util;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ModMenuIntegration implements ModMenuApi {
   public ConfigScreenFactory<?> getModConfigScreenFactory() {
      return Util.isClothConfigLoaded() ? screenFactory -> new ScreenBuilder("cristellib").create(screenFactory) : ModMenuApi.super.getModConfigScreenFactory();
   }

   public Map<String, ConfigScreenFactory<?>> getProvidedConfigScreenFactories() {
      if (!Util.isClothConfigLoaded()) {
         return ModMenuApi.super.getProvidedConfigScreenFactories();
      }

      Map<String, ConfigScreenFactory<?>> screens = new HashMap<>();

      for (String modId : ScreenBuilder.allModsWithScreenFiltered()) {
         screens.put(modId, providedConfigScreenFactories -> new ScreenBuilder(modId).create(providedConfigScreenFactories));
      }

      return screens;
   }
}
