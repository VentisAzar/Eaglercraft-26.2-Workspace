package squeek.appleskin.gui;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.autoconfig.AutoConfigClient;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.Screen;

@Environment(EnvType.CLIENT)
public class ModMenuIntegration implements ModMenuApi {
   public ConfigScreenFactory<?> getModConfigScreenFactory() {
      if (FabricLoader.getInstance().isModLoaded("cloth-config")) {
         return parent -> (Screen)AutoConfigClient.getConfigScreen(AutoConfigIntegration.class, parent).get();
      } else {
         throw new RuntimeException("cloth-config not loaded");
      }
   }
}
