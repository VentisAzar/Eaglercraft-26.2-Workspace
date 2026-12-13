package mezz.jei.gui.config.sorting;

import mezz.jei.api.gui.drawable.IDrawable;
import net.mezzdev.config.gui.api.IConfigValueIcon;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.Rect2i;

record DrawableConfigValueIcon(IDrawable drawable) implements IConfigValueIcon {
   public void draw(GuiGraphicsExtractor guiGraphics, Rect2i area) {
      int x = area.getX() + Math.round((area.getWidth() - this.drawable.getWidth()) / 2.0F);
      int y = area.getY() + Math.round((area.getHeight() - this.drawable.getHeight()) / 2.0F);
      this.drawable.draw(guiGraphics, x, y);
   }
}
