package dev.isxander.yacl3.gui.controllers.cycling;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import dev.isxander.yacl3.api.utils.Dimension;
import dev.isxander.yacl3.gui.YACLScreen;
import dev.isxander.yacl3.gui.controllers.ControllerWidget;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.jspecify.annotations.NonNull;

public class CyclingControllerElement extends ControllerWidget<ICyclingController<?>> {
   public CyclingControllerElement(ICyclingController<?> control, YACLScreen screen, Dimension<Integer> dim) {
      super(control, screen, dim);
   }

   @Override
   protected void extractValueText(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
      super.extractValueText(graphics, mouseX, mouseY, a);
      if (this.hovered) {
         graphics.requestCursor(this.isAvailable() ? CursorTypes.POINTING_HAND : CursorTypes.NOT_ALLOWED);
      }
   }

   public void cycleValue(int increment) {
      int targetIdx = this.control.getPendingValue() + increment;
      if (targetIdx >= this.control.getCycleLength()) {
         targetIdx -= this.control.getCycleLength();
      } else if (targetIdx < 0) {
         targetIdx += this.control.getCycleLength();
      }

      this.control.setPendingValue(targetIdx);
   }

   public boolean mouseClicked(@NonNull MouseButtonEvent event, boolean doubleClick) {
      if (this.isMouseOver(event.x(), event.y()) && (event.button() == 0 || event.button() == 1) && this.isAvailable()) {
         this.playDownSound();
         this.cycleValue(event.button() != 1 && !event.hasShiftDown() && !event.hasControlDown() ? 1 : -1);
         return true;
      } else {
         return false;
      }
   }

   public boolean keyPressed(@NonNull KeyEvent event) {
      if (!this.focused) {
         return false;
      }

      switch (event.key()) {
         case 32:
         case 257:
         case 335:
            this.cycleValue(!event.hasControlDown() && !event.hasShiftDown() ? 1 : -1);
            break;
         case 262:
            this.cycleValue(1);
            break;
         case 263:
            this.cycleValue(-1);
            break;
         default:
            return false;
      }

      return true;
   }

   @Override
   protected int getHoveredControlWidth() {
      return this.getUnhoveredControlWidth();
   }
}
