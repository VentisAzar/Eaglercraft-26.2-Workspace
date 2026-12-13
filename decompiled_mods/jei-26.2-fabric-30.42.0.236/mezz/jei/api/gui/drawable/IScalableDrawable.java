package mezz.jei.api.gui.drawable;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.Rect2i;

public interface IScalableDrawable {
   void draw(GuiGraphicsExtractor var1, int var2, int var3, int var4, int var5);

   default void draw(GuiGraphicsExtractor guiGraphics, Rect2i area) {
      this.draw(guiGraphics, area.getX(), area.getY(), area.getWidth(), area.getHeight());
   }
}
