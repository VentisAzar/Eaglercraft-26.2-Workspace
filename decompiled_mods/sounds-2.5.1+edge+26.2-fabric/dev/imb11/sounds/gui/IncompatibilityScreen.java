package dev.imb11.sounds.gui;

import dev.imb11.mru.RenderUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class IncompatibilityScreen extends Screen {
   public IncompatibilityScreen() {
      super(Component.translatable("sounds.incompatability.title"));
   }

   public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
      super.extractRenderState(context, mouseX, mouseY, delta);
      context.centeredText(this.font, Component.translatable("sounds.incompatability.title"), this.width / 2, 20, -65523);
      RenderUtils.drawTextWrapped(context, this.font, Component.translatable("sounds.incompatability.message"), 10, 20 + 9 * 2, this.width - 40, -1);
   }

   public void onClose() {
   }
}
