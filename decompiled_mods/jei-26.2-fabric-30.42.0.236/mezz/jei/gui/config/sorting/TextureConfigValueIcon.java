package mezz.jei.gui.config.sorting;

import net.mezzdev.config.gui.api.IConfigValueIcon;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

record TextureConfigValueIcon(Identifier textureLocation, int textureWidth, int textureHeight) implements IConfigValueIcon {
   public void draw(GuiGraphicsExtractor guiGraphics, Rect2i area) {
      int size = Math.min(area.getWidth(), area.getHeight());
      int x = area.getX() + Math.round((area.getWidth() - size) / 2.0F);
      int y = area.getY() + Math.round((area.getHeight() - size) / 2.0F);
      guiGraphics.blit(
         RenderPipelines.GUI_TEXTURED,
         this.textureLocation,
         x,
         y,
         0.0F,
         0.0F,
         size,
         size,
         this.textureWidth,
         this.textureHeight,
         this.textureWidth,
         this.textureHeight
      );
   }
}
