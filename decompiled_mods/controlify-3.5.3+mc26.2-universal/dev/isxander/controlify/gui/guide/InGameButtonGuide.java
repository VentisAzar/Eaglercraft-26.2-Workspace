package dev.isxander.controlify.gui.guide;

import dev.isxander.controlify.api.contextual.GuideInstance;
import dev.isxander.controlify.api.contextual.InGameContext;
import dev.isxander.controlify.config.settings.profile.GenericControllerSettings;
import dev.isxander.controlify.contextual.ContextualDomains;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.utils.MinecraftUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class InGameButtonGuide {
   private final ControllerEntity controller;
   private final Minecraft minecraft;
   private final GuideInstance<InGameContext> guideInstance;

   public InGameButtonGuide(ControllerEntity controller, Minecraft minecraft) {
      this.controller = controller;
      this.minecraft = minecraft;
      this.guideInstance = ContextualDomains.INSTANCE.inGame().createGuideInstance(minecraft.font);
   }

   public void extractRenderState(GuiGraphicsExtractor graphics, float tickDelta) {
      boolean debugOpen = this.minecraft.getDebugOverlay().showDebugScreen();
      boolean hideGui = this.minecraft.gui.hud.isHidden();
      boolean screenOpen = MinecraftUtil.getScreen() != null;
      GenericControllerSettings.GuideSettings settings = this.controller.settings().generic.guide;
      if (!debugOpen && !hideGui && !screenOpen && settings.showIngameGuide) {
         this.guideInstance.extractRenderState(graphics, settings.ingameGuideBottom, true, settings.ingameGuiScale);
      }
   }

   public void tick() {
      GenericControllerSettings.GuideSettings settings = this.controller.settings().generic.guide;
      if (settings.showIngameGuide) {
         this.guideInstance.update(InGameContext.create(this.minecraft, this.controller));
      }
   }
}
