package mezz.jei.api.gui.drawable;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public interface IDrawable {
   int getWidth();

   int getHeight();

   default void draw(GuiGraphicsExtractor guiGraphics) {
      this.draw(guiGraphics, 0, 0);
   }

   void draw(GuiGraphicsExtractor var1, int var2, int var3);
}
