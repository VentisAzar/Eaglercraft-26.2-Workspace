package eu.midnightdust.core.screen;

import eu.midnightdust.core.MidnightLib;
import eu.midnightdust.lib.config.MidnightConfig;
import eu.midnightdust.lib.config.MidnightConfigListWidget;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class MidnightConfigOverviewScreen extends Screen {
   private final Screen parent;
   private MidnightConfigListWidget list;

   public MidnightConfigOverviewScreen(Screen parent) {
      super(Component.translatable("midnightlib.overview.title"));
      this.parent = parent;
   }

   protected void init() {
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_DONE, button -> this.minecraft.gui.setScreen(this.parent))
            .bounds(this.width / 2 - 100, this.height - 26, 200, 20)
            .build()
      );
      this.addWidget(this.list = new MidnightConfigListWidget(this.minecraft, this.width, this.height - 57, 24, 25));
      List<String> sortedMods = new ArrayList<>(MidnightConfig.configInstances.keySet());
      Collections.sort(sortedMods);
      sortedMods.forEach(
         modid -> {
            if (!MidnightLib.hiddenMods.contains(modid)) {
               this.list
                  .addButton(
                     List.of(
                        Button.builder(
                              Component.translatable(modid + ".midnightconfig.title"),
                              button -> this.minecraft.gui.setScreen(MidnightConfig.getScreen(this, modid))
                           )
                           .bounds(this.width / 2 - 125, this.height - 28, 250, 20)
                           .build()
                     ),
                     null,
                     null
                  );
            }
         }
      );
      super.init();
   }

   public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
      super.extractRenderState(context, mouseX, mouseY, delta);
      this.list.extractRenderState(context, mouseX, mouseY, delta);
      context.centeredText(this.font, this.title, this.width / 2, 10, -1);
   }
}
