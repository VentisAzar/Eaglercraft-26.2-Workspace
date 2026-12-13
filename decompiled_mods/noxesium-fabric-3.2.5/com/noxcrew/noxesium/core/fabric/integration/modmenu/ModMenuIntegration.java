package com.noxcrew.noxesium.core.fabric.integration.modmenu;

import com.noxcrew.noxesium.core.fabric.config.NoxesiumSettingsScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public class ModMenuIntegration implements ModMenuApi {
   public ConfigScreenFactory<?> getModConfigScreenFactory() {
      return NoxesiumSettingsScreen::new;
   }
}
