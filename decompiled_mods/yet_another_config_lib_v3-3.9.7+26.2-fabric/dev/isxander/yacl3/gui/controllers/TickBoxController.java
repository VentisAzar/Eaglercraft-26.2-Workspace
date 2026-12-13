package dev.isxander.yacl3.gui.controllers;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import dev.isxander.yacl3.api.Controller;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.utils.Dimension;
import dev.isxander.yacl3.gui.AbstractWidget;
import dev.isxander.yacl3.gui.YACLScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

public record TickBoxController(Option<Boolean> option) implements Controller<Boolean> {
   @Override
   public Component formatValue() {
      return Component.empty();
   }

   @Override
   public AbstractWidget provideWidget(YACLScreen screen, Dimension<Integer> widgetDimension) {
      return new TickBoxController.TickBoxControllerElement(this, screen, widgetDimension);
   }

   public static class TickBoxControllerElement extends ControllerWidget<TickBoxController> {
      public TickBoxControllerElement(TickBoxController control, YACLScreen screen, Dimension<Integer> dim) {
         super(control, screen, dim);
      }

      @Override
      protected void extractValueText(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
         int outlineSize = 10;
         int outlineX1 = this.getDimension().xLimit() - this.getXPadding() - outlineSize;
         int outlineY1 = this.getDimension().centerY() - outlineSize / 2;
         int outlineX2 = this.getDimension().xLimit() - this.getXPadding();
         int outlineY2 = this.getDimension().centerY() + outlineSize / 2;
         int color = this.getValueColor();
         int shadowColor = this.multiplyColor(color, 0.25F);
         graphics.outline(outlineX1 + 1, outlineY1 + 1, outlineX2 + 1 - (outlineX1 + 1), outlineY2 + 1 - (outlineY1 + 1), shadowColor);
         graphics.outline(outlineX1, outlineY1, outlineX2 - outlineX1, outlineY2 - outlineY1, color);
         if (this.control.option().pendingValue()) {
            graphics.fill(outlineX1 + 3, outlineY1 + 3, outlineX2 - 1, outlineY2 - 1, shadowColor);
            graphics.fill(outlineX1 + 2, outlineY1 + 2, outlineX2 - 2, outlineY2 - 2, color);
         }

         if (this.hovered) {
            graphics.requestCursor(this.isAvailable() ? CursorTypes.POINTING_HAND : CursorTypes.NOT_ALLOWED);
         }
      }

      public boolean mouseClicked(@NonNull MouseButtonEvent event, boolean doubleClick) {
         if (this.isMouseOver(event.x(), event.y()) && this.isAvailable()) {
            this.toggleSetting();
            return true;
         } else {
            return false;
         }
      }

      @Override
      protected int getHoveredControlWidth() {
         return 10;
      }

      @Override
      protected int getUnhoveredControlWidth() {
         return 10;
      }

      public void toggleSetting() {
         this.control.option().requestSet(!this.control.option().pendingValue());
         this.playDownSound();
      }

      public boolean keyPressed(@NonNull KeyEvent event) {
         if (!this.focused) {
            return false;
         }

         if (event.key() != 257 && event.key() != 32 && event.key() != 335) {
            return false;
         }

         this.toggleSetting();
         return true;
      }
   }
}
