package team.creative.creativecore.common.gui.style.display;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import team.creative.creativecore.client.render.gui.CreativeGuiGraphics;

public class DisplayTextureRepeat extends DisplayTexture {
   public int w;
   public int h;

   public DisplayTextureRepeat() {
   }

   public DisplayTextureRepeat(Identifier identifier, int u, int v, int width, int height) {
      super(identifier, u, v);
      this.w = width;
      this.h = height;
   }

   @Override
   public void render(GuiGraphicsExtractor graphics, double x, double y, double width, double height) {
      int renderedX = 0;

      while (renderedX < (int)width) {
         int renderedY = 0;
         int renderedWidth = Math.min(this.w, (int)width - renderedX);

         while (renderedY < (int)height) {
            int renderedHeight = Math.min(this.h, (int)height - renderedY);
            ((CreativeGuiGraphics)graphics)
               .textureRect(
                  this.identifier,
                  (int)x + renderedX,
                  renderedY,
                  (int)y + renderedWidth,
                  renderedHeight,
                  this.u,
                  this.v,
                  this.u + renderedWidth,
                  this.v + renderedHeight
               );
            renderedY += renderedHeight;
         }

         renderedX += renderedWidth;
      }
   }
}
