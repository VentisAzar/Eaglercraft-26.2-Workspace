package mezz.jei.common.gui.elements;

import java.util.function.Supplier;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.common.platform.IPlatformRenderHelper;
import mezz.jei.common.platform.Services;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;

public class DrawableSprite implements IDrawableStatic {
   private final Supplier<TextureAtlasSprite> spriteSupplier;
   private final int width;
   private final int height;

   public DrawableSprite(TextureAtlas textureAtlas, Identifier spriteId) {
      this(() -> textureAtlas.getSprite(spriteId));
   }

   public DrawableSprite(TextureAtlas textureAtlas, Identifier spriteId, int width, int height) {
      this(() -> textureAtlas.getSprite(spriteId), width, height);
   }

   DrawableSprite(Supplier<TextureAtlasSprite> spriteSupplier) {
      this(spriteSupplier, 0, 0);
   }

   DrawableSprite(Supplier<TextureAtlasSprite> spriteSupplier, int width, int height) {
      if (width >= 0 && height >= 0 && width == 0 == (height == 0)) {
         this.spriteSupplier = spriteSupplier;
         this.width = width;
         this.height = height;
      } else {
         throw new IllegalArgumentException("DrawableSprite size must be positive, or both dimensions must be 0 to use the sprite size");
      }
   }

   @Override
   public int getWidth() {
      if (this.width > 0) {
         return this.width;
      }

      TextureAtlasSprite sprite = this.spriteSupplier.get();
      return this.getWidth(sprite);
   }

   @Override
   public int getHeight() {
      if (this.height > 0) {
         return this.height;
      }

      TextureAtlasSprite sprite = this.spriteSupplier.get();
      return this.getHeight(sprite);
   }

   @Override
   public void draw(GuiGraphicsExtractor guiGraphics, int xOffset, int yOffset) {
      this.draw(guiGraphics, xOffset, yOffset, 0, 0, 0, 0);
   }

   @Override
   public void draw(GuiGraphicsExtractor guiGraphics, int xOffset, int yOffset, int maskTop, int maskBottom, int maskLeft, int maskRight) {
      TextureAtlasSprite sprite = this.spriteSupplier.get();
      int width = this.getWidth(sprite);
      int height = this.getHeight(sprite);
      int uWidth = width - (maskRight + maskLeft);
      int vHeight = height - (maskBottom + maskTop);
      IPlatformRenderHelper renderHelper = Services.PLATFORM.getRenderHelper();
      renderHelper.blitSprite(
         guiGraphics, RenderPipelines.GUI_TEXTURED, sprite, width, height, maskLeft, maskTop, xOffset + maskLeft, yOffset + maskTop, uWidth, vHeight
      );
   }

   private int getWidth(TextureAtlasSprite sprite) {
      return this.width > 0 ? this.width : sprite.contents().width();
   }

   private int getHeight(TextureAtlasSprite sprite) {
      return this.height > 0 ? this.height : sprite.contents().height();
   }
}
