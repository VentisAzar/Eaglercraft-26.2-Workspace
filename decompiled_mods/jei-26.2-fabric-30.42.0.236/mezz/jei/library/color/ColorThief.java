package mezz.jei.library.color;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.NativeImage.Format;
import java.util.Arrays;
import net.minecraft.util.ARGB;
import org.jspecify.annotations.Nullable;

public class ColorThief {
   private static final int MIN_QUALITY = 1;

   public static int[][] getPalette(NativeImage sourceImage, int colorCount, int quality, boolean ignoreWhite) {
      MMCQ.CMap cmap = getColorMap(sourceImage, colorCount, quality, ignoreWhite);
      return cmap == null ? new int[0][0] : cmap.palette();
   }

   public static MMCQ.@Nullable CMap getColorMap(NativeImage sourceImage, int colorCount, int quality, boolean ignoreWhite) {
      validateQuality(quality);
      if (sourceImage.format() == Format.RGBA) {
         int[][] pixelArray = getPixels(sourceImage, quality, ignoreWhite);
         return MMCQ.quantize(pixelArray, colorCount);
      } else {
         return null;
      }
   }

   private static int[][] getPixels(NativeImage sourceImage, int quality, boolean ignoreWhite) {
      int width = sourceImage.getWidth();
      int height = sourceImage.getHeight();
      int pixelCount = width * height;
      int numRegardedPixels = (pixelCount + quality - 1) / quality;
      int numUsedPixels = 0;
      int[][] pixelArray = new int[numRegardedPixels][];
      int i = 0;

      while (i < pixelCount) {
         int x = i % width;
         int y = i / width;
         int pixel = sourceImage.getPixel(x, y);
         int a = ARGB.alpha(pixel);
         int b = ARGB.blue(pixel);
         int g = ARGB.green(pixel);
         int r = ARGB.red(pixel);
         if (a < 125 || ignoreWhite && r > 250 && g > 250 && b > 250) {
            i++;
         } else {
            pixelArray[numUsedPixels] = new int[]{r, g, b};
            numUsedPixels++;
            i += quality;
         }
      }

      return Arrays.copyOfRange(pixelArray, 0, numUsedPixels);
   }

   private static void validateQuality(int quality) {
      if (quality < 1) {
         throw new IllegalArgumentException("quality must be at least 1");
      }
   }
}
