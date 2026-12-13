package mezz.jei.gui.elements;

import mezz.jei.common.util.ImmutableSize2i;

public record ResizeDrag(ResizeHandle handle, double mouseX, double mouseY, ImmutableSize2i size) {
   public ImmutableSize2i resize(double x, double y, boolean centeredX, boolean centeredY, ImmutableSize2i minimum, ImmutableSize2i maximum) {
      int width = this.size.width();
      int height = this.size.height();
      if (this.handle.horizontal()) {
         double delta = delta(x - this.mouseX, this.handle.left(), centeredX);
         width = (int)Math.round(width + delta);
         width = Math.clamp(width, Math.min(minimum.width(), maximum.width()), maximum.width());
      }

      if (this.handle.vertical()) {
         double delta = delta(y - this.mouseY, this.handle.top(), centeredY);
         height = (int)Math.round(height + delta);
         height = Math.clamp(height, Math.min(minimum.height(), maximum.height()), maximum.height());
      }

      return new ImmutableSize2i(width, height);
   }

   private static double delta(double delta, boolean reversed, boolean centered) {
      if (reversed) {
         delta = -delta;
      }

      if (centered) {
         delta *= 2.0;
      }

      return delta;
   }
}
