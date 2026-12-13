package com.seibel.distanthorizons.core.dataObjects.render.textures;

import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiBlockTextureOverrideEvent;
import com.seibel.distanthorizons.coreapi.util.ColorUtil;
import com.seibel.distanthorizons.coreapi.util.TextureUtil;

public class BlockFaceTexture {
   public final int width;
   public final int height;
   public final int[] argbPixels;
   public final boolean uploadAsColorRatio;

   public static BlockFaceTexture createSolidColor(int argbColor) {
      return new BlockFaceTexture(1, 1, new int[]{argbColor}, false);
   }

   public static BlockFaceTexture createErrorGridTexture() {
      int[] argbPixels = new int[]{ColorUtil.HOT_PINK, ColorUtil.BLACK, ColorUtil.BLACK, ColorUtil.HOT_PINK};
      return new BlockFaceTexture(2, 2, argbPixels, false);
   }

   public static BlockFaceTexture createTexture(int width, int height, int[] argbPixels) {
      return new BlockFaceTexture(width, height, argbPixels, true);
   }

   public BlockFaceTexture createWithQuarterTurns(int quarterTurns) {
      int turns = Math.floorMod(quarterTurns, 4);
      if (turns != 0 && this.width == this.height) {
         int size = this.width;
         int[] turnedPixels = new int[this.argbPixels.length];

         for (int v = 0; v < size; v++) {
            for (int u = 0; u < size; u++) {
               int sourceU;
               int sourceV;
               if (turns == 1) {
                  sourceU = size - 1 - v;
                  sourceV = u;
               } else if (turns == 2) {
                  sourceU = size - 1 - u;
                  sourceV = size - 1 - v;
               } else {
                  sourceU = v;
                  sourceV = size - 1 - u;
               }

               turnedPixels[v * size + u] = this.argbPixels[sourceV * size + sourceU];
            }
         }

         return new BlockFaceTexture(this.width, this.height, turnedPixels, this.uploadAsColorRatio);
      } else {
         return this;
      }
   }

   public BlockFaceTexture createWithDarkClearPixels() {
      int darkestColor = 0;
      int darkestBrightness = Integer.MAX_VALUE;

      for (int argbPixel : this.argbPixels) {
         int brightness = ColorUtil.getRed(argbPixel) + ColorUtil.getGreen(argbPixel) + ColorUtil.getBlue(argbPixel);
         if (ColorUtil.getAlpha(argbPixel) != 0 && brightness < darkestBrightness) {
            darkestColor = argbPixel;
            darkestBrightness = brightness;
         }
      }

      int darkColor = ColorUtil.argbToInt(
         255, ColorUtil.getRed(darkestColor) * 3 / 4, ColorUtil.getGreen(darkestColor) * 3 / 4, ColorUtil.getBlue(darkestColor) * 3 / 4
      );
      int[] filledPixels = (int[])this.argbPixels.clone();

      for (int i = 0; i < filledPixels.length; i++) {
         if (ColorUtil.getAlpha(filledPixels[i]) == 0) {
            filledPixels[i] = darkColor;
         }
      }

      return new BlockFaceTexture(this.width, this.height, filledPixels, this.uploadAsColorRatio);
   }

   private BlockFaceTexture(int width, int height, int[] argbPixels, boolean uploadAsColorRatio) {
      this.width = width;
      this.height = height;
      this.argbPixels = argbPixels;
      this.uploadAsColorRatio = uploadAsColorRatio;
   }

   public boolean hasClearPixels() {
      for (int argbPixel : this.argbPixels) {
         if (ColorUtil.getAlpha(argbPixel) == 0) {
            return true;
         }
      }

      return false;
   }

   public void updateFromApiEvent(DhApiBlockTextureOverrideEvent.EventParam eventParam) {
      for (int u = 0; u < TextureUtil.TEXTURE_WIDTH_AND_HEIGHT; u++) {
         for (int v = 0; v < TextureUtil.TEXTURE_WIDTH_AND_HEIGHT; v++) {
            int newColor = eventParam.getColorAsInt(u, v);
            this.argbPixels[TextureUtil.getPixelIndex(u, v)] = newColor;
         }
      }
   }
}
