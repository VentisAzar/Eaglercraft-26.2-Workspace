package dev.isxander.yacl3.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiGraphicsExtractor.HoveredTextEffects;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.client.gui.components.Button.Plain;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

public class LowProfileButtonWidget extends Plain {
   public LowProfileButtonWidget(int x, int y, int width, int height, Component message, OnPress onPress) {
      super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
   }

   public LowProfileButtonWidget(int x, int y, int width, int height, Component message, OnPress onPress, Tooltip tooltip) {
      this(x, y, width, height, message, onPress);
      this.setTooltip(tooltip);
   }

   protected void extractContents(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
      if (this.isHoveredOrFocused() && this.isActive()) {
         this.extractDefaultSprite(graphics);
      }

      this.extractDefaultLabel(graphics.textRendererForWidget(this, HoveredTextEffects.NONE));
   }
}
