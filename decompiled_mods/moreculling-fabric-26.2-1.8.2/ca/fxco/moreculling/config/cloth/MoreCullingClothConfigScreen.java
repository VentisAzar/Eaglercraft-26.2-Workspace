package ca.fxco.moreculling.config.cloth;

import ca.fxco.moreculling.utils.CacheUtils;
import ca.fxco.moreculling.utils.CompatUtils;
import java.util.Map;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.gui.ClothConfigScreen;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class MoreCullingClothConfigScreen extends ClothConfigScreen {
   private AbstractWidget resetCacheButton;

   public MoreCullingClothConfigScreen(Screen parent, Component title, Map<String, ConfigCategory> categoryMap, Identifier backgroundLocation) {
      super(parent, title, categoryMap, backgroundLocation);
   }

   protected void init() {
      super.init();
      if (!CompatUtils.IS_MODERNFIX_LOADED) {
         int buttonWidths = Math.min(200, (this.width - 50 - 12) / 4);
         this.addRenderableWidget(this.resetCacheButton = Button.builder(Component.translatable("moreculling.config.resetCache"), widget -> {
            CacheUtils.resetAllCache();
            this.resetCacheButton.active = false;
         }).bounds(10, 5, buttonWidths, 20).build());
      }
   }

   public boolean isTransparentBackground() {
      return true;
   }
}
