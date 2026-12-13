package net.stardustlabs.terralith.compat;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.stardustlabs.terralith.gui.TerralithConfigScreen;

public class TerralithModMenu implements ModMenuApi {
   public ConfigScreenFactory<?> getModConfigScreenFactory() {
      return TerralithConfigScreen::new;
   }
}
