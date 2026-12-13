package com.seibel.distanthorizons.common.wrappers.block;

import com.seibel.distanthorizons.common.wrappers.modAccessor.IGregTechCommonAccessor;
import com.seibel.distanthorizons.core.dependencyInjection.ModAccessorInjector;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.coreapi.util.ColorUtil;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public class TextureAtlasSpriteWrapper {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final IGregTechCommonAccessor GREG_TECH_ACCESSOR = ModAccessorInjector.INSTANCE.get(IGregTechCommonAccessor.class);

   public static int getPixelARGB(TextureAtlasSprite sprite, int frameIndex, int x, int y) {
      SpriteContents content = sprite.contents();
      if (content.animatedTexture != null) {
         x += content.animatedTexture.getFrameX(frameIndex) * content.width();
         y += content.animatedTexture.getFrameY(frameIndex) * content.width();
      }

      return content.originalImage.getPixel(x, y);
   }

   private static int convertRgbaToArgb(int rgba) {
      int r = rgba & 0xFF;
      int g = (rgba & 0xFF00) >>> 8;
      int b = (rgba & 0xFF0000) >>> 16;
      int a = (rgba & 0xFF000000) >>> 24;
      return ColorUtil.argbToInt(a, r, g, b);
   }

   public static int getWidth(TextureAtlasSprite texture) {
      return texture.contents().width();
   }

   public static int getHeight(TextureAtlasSprite texture) {
      return texture.contents().height();
   }

   public static float getMinU(TextureAtlasSprite sprite) {
      return sprite.getU0();
   }

   public static float getMaxU(TextureAtlasSprite sprite) {
      return sprite.getU1();
   }

   public static float getMinV(TextureAtlasSprite sprite) {
      return sprite.getV0();
   }

   public static float getMaxV(TextureAtlasSprite sprite) {
      return sprite.getV1();
   }
}
