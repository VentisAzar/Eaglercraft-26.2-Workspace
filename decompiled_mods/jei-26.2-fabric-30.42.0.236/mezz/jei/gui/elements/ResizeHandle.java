package mezz.jei.gui.elements;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import mezz.jei.common.util.ImmutableRect2i;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public record ResizeHandle(boolean left, boolean right, boolean top, boolean bottom) {
   public static final ResizeHandle NONE = new ResizeHandle(false, false, false, false);
   public static final int SIZE = 5;

   public static ResizeHandle at(ImmutableRect2i area, double mouseX, double mouseY) {
      return !area.isEmpty() && area.contains(mouseX, mouseY)
         ? new ResizeHandle(mouseX < area.x() + 5, mouseX >= area.x() + area.width() - 5, mouseY < area.y() + 5, mouseY >= area.y() + area.height() - 5)
         : NONE;
   }

   public boolean horizontal() {
      return this.left || this.right;
   }

   public boolean vertical() {
      return this.top || this.bottom;
   }

   public void requestCursor(GuiGraphicsExtractor graphics) {
      if (this.horizontal() && this.vertical()) {
         graphics.requestCursor(CursorTypes.RESIZE_ALL);
      } else if (this.horizontal()) {
         graphics.requestCursor(CursorTypes.RESIZE_EW);
      } else if (this.vertical()) {
         graphics.requestCursor(CursorTypes.RESIZE_NS);
      }
   }

   public boolean isPresent() {
      return this.horizontal() || this.vertical();
   }
}
