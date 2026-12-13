package team.creative.creativecore.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.screens.Screen;
import team.creative.creativecore.Side;
import team.creative.creativecore.client.gui.integration.GuiScreenIntegration;
import team.creative.creativecore.common.config.gui.ConfigGuiLayer;
import team.creative.creativecore.common.config.holder.CreativeConfigRegistry;
import team.creative.creativecore.common.config.holder.ICreativeConfigHolder;

public class ModMenuImpl implements ModMenuApi {
   public ConfigScreenFactory<Screen> getModConfigScreenFactory() {
      return this.getConfig("creativecore");
   }

   private ConfigScreenFactory<Screen> getConfig(String modid) {
      return screen -> {
         ICreativeConfigHolder holder = CreativeConfigRegistry.ROOT.followPath(modid);
         return holder != null && !holder.isEmpty(Side.CLIENT) ? new GuiScreenIntegration(new ConfigGuiLayer(true, holder, Side.CLIENT)) {
            public void onClose() {
               this.minecraft.gui.setScreen(screen);
            }
         } : null;
      };
   }

   public Map<String, ConfigScreenFactory<?>> getProvidedConfigScreenFactories() {
      Map<String, ConfigScreenFactory<?>> map = new HashMap<>();

      for (String modid : CreativeCoreClient.getModConfigs()) {
         ConfigScreenFactory<Screen> screen = this.getConfig(modid);
         if (screen != null) {
            map.put(modid, screen);
         }
      }

      return map;
   }
}
