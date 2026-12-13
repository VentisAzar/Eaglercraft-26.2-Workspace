package com.seibel.distanthorizons.common.wrappers.gui;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class DhScreen extends Screen {
   protected DhScreen(Component title) {
      super(title);
   }

   protected Button addBtn(Button button) {
      return (Button)this.addRenderableWidget(button);
   }

   protected void DhDrawCenteredString(GuiGraphicsExtractor guiStack, Font font, Component text, int x, int y, int color) {
      guiStack.centeredText(font, text, x, y, color);
   }

   protected void DhDrawString(GuiGraphicsExtractor guiStack, Font font, Component text, int x, int y, int color) {
      guiStack.text(font, text, x, y, color);
   }

   protected void DhRenderComponentTooltip(GuiGraphicsExtractor guiStack, Font font, List<Component> comp, int x, int y) {
      guiStack.setComponentTooltipForNextFrame(font, comp, x, y);
   }

   protected void DhRenderTooltip(GuiGraphicsExtractor guiStack, Font font, Component text, int x, int y) {
      guiStack.setTooltipForNextFrame(font, text, x, y);
   }
}
