package me.flashyreese.mods.reeses_sodium_options.client.gui.frame.option.action;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import me.flashyreese.mods.reeses_sodium_options.client.gui.layout.LayoutBounds;
import me.flashyreese.mods.reeses_sodium_options.client.gui.widget.BaseWidget;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

final class OptionActionButtonRenderer {
   private static final int ICON_SIZE = 10;
   private static final int BACKGROUND = 1711276032;
   private static final int BACKGROUND_HOVERED = -1610612736;
   private static final int BACKGROUND_DISABLED = 855638016;
   private static final int BORDER_FOCUSED = -1;
   private static final int ICON_COLOR = -1;
   private static final int ICON_COLOR_DISABLED = 1728053247;

   static LayoutBounds buttonBounds(LayoutBounds rowBounds, int buttonsFromRight) {
      int size = rowBounds.height();
      int x = rowBounds.getLimitX() - size * buttonsFromRight;
      return new LayoutBounds(x, rowBounds.y(), size, size);
   }

   static void render(GuiGraphicsExtractor guiGraphics, Identifier icon, LayoutBounds buttonBounds, int mouseX, int mouseY, boolean focused, boolean active) {
      boolean hovered = active && buttonBounds.contains(mouseX, mouseY);
      guiGraphics.fill(
         buttonBounds.x(), buttonBounds.y(), buttonBounds.getLimitX(), buttonBounds.getLimitY(), active ? (hovered ? -1610612736 : 1711276032) : 855638016
      );
      if (focused && BaseWidget.isKeyboardFocusVisible()) {
         BaseWidget.border(guiGraphics, buttonBounds.x(), buttonBounds.y(), buttonBounds.getLimitX(), buttonBounds.getLimitY(), -1);
      }

      int iconX = buttonBounds.getCenterX() - 5;
      int iconY = buttonBounds.getCenterY() - 5;
      guiGraphics.blit(RenderPipelines.GUI_TEXTURED, icon, iconX, iconY, 0.0F, 0.0F, 10, 10, 10, 10, active ? -1 : 1728053247);
      if (hovered) {
         guiGraphics.requestCursor(CursorTypes.POINTING_HAND);
      }
   }
}
