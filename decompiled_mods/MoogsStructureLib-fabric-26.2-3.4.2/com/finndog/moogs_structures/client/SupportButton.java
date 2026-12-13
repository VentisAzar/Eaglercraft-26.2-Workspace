package com.finndog.moogs_structures.client;

import com.finndog.moogs_structures.config.MslConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class SupportButton extends AbstractWidget {
   private static final int CLOSE = 9;
   private final Identifier icon;
   private final String url;
   private final String configId;

   public SupportButton(int x, int y, int w, int h, Identifier icon, String url, Component tooltip, String configId) {
      super(x, y, w, h, tooltip);
      this.icon = icon;
      this.url = url;
      this.configId = configId;
      this.setTooltip(Tooltip.create(tooltip));
   }

   private boolean inClose(double mouseX, double mouseY) {
      int cx = this.getX() + this.width - 9;
      int cy = this.getY();
      return mouseX >= cx && mouseX < cx + 9 && mouseY >= cy && mouseY < cy + 9;
   }

   public void onClick(MouseButtonEvent event, boolean doubleClick) {
      if (this.inClose(event.x(), event.y())) {
         MslConfig.get().setButtonHiddenAndSave(this.configId, true);
         this.visible = false;
         this.active = false;
      } else {
         ConfigButtons.openLink(this.url);
      }
   }

   protected void extractWidgetRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float delta) {
      extractor.blitSprite(RenderPipelines.GUI_TEXTURED, this.icon, this.getX(), this.getY(), this.width, this.height);
      if (this.isHoveredOrFocused()) {
         extractor.fill(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height, 872415231);
      }

      int cx = this.getX() + this.width - 9;
      int cy = this.getY();
      boolean closeHover = this.inClose(mouseX, mouseY);
      extractor.fill(cx, cy, cx + 9, cy + 9, closeHover ? -805306368 : Integer.MIN_VALUE);
      extractor.centeredText(Minecraft.getInstance().font, "×", cx + 4, cy + 1, closeHover ? -43691 : -1);
   }

   protected void updateWidgetNarration(NarrationElementOutput output) {
      this.defaultButtonNarrationText(output);
   }
}
