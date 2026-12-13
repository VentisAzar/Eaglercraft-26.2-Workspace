package net.caffeinemc.mods.sodium.api.util;

public class ColorARGB implements ColorU8 {
   private static final int ALPHA_COMPONENT_OFFSET = 24;
   private static final int RED_COMPONENT_OFFSET = 16;
   private static final int GREEN_COMPONENT_OFFSET = 8;
   private static final int BLUE_COMPONENT_OFFSET = 0;
   private static final int RED_COMPONENT_MASK = 16711680;
   private static final int GREEN_COMPONENT_MASK = 65280;
   private static final int BLUE_COMPONENT_MASK = 255;
   private static final int ALPHA_COMPONENT_MASK = -16777216;

   public static int pack(int r, int g, int b, int a) {
      return (a & 0xFF) << 24 | (r & 0xFF) << 16 | (g & 0xFF) << 8 | (b & 0xFF) << 0;
   }

   public static int pack(int r, int g, int b) {
      return pack(r, g, b, 255);
   }

   public static int unpackAlpha(int color) {
      return color >> 24 & 0xFF;
   }

   public static int unpackRed(int color) {
      return color >> 16 & 0xFF;
   }

   public static int unpackGreen(int color) {
      return color >> 8 & 0xFF;
   }

   public static int unpackBlue(int color) {
      return color >> 0 & 0xFF;
   }

   public static int toABGR(int color, int alpha) {
      return Integer.reverseBytes(color << 8 | alpha);
   }

   public static int toABGR(int color, float alpha) {
      return toABGR(color, ColorU8.normalizedFloatToByte(alpha));
   }

   public static int toABGR(int color) {
      return Integer.reverseBytes(Integer.rotateLeft(color, 8));
   }

   public static int fromABGR(int color) {
      return Integer.rotateRight(Integer.reverseBytes(color), 8);
   }

   public static int withAlpha(int rgb, int alpha) {
      return alpha << 24 | rgb & 16777215;
   }

   public static int transferAlpha(int color, int alphaColor) {
      return withAlpha(color, unpackAlpha(alphaColor));
   }

   public static int mulRGB(int color, int factor) {
      return ColorMixer.mul(color, factor) & 16777215 | color & 0xFF000000;
   }

   public static int mulRGB(int color, float factor) {
      return mulRGB(color, ColorU8.normalizedFloatToByte(factor));
   }

   public static float[] toHSV(int color) {
      float r = unpackRed(color) / 255.0F;
      float g = unpackGreen(color) / 255.0F;
      float b = unpackBlue(color) / 255.0F;
      float cmax = Math.max(r, Math.max(g, b));
      float cmin = Math.min(r, Math.min(g, b));
      float diff = cmax - cmin;
      float h = -1.0F;
      if (cmax == cmin) {
         h = 0.0F;
      } else if (cmax == r) {
         h = (0.1666F * ((g - b) / diff) + 1.0F) % 1.0F;
      } else if (cmax == g) {
         h = (0.1666F * ((b - r) / diff) + 0.333F) % 1.0F;
      } else if (cmax == b) {
         h = (0.1666F * ((r - g) / diff) + 0.666F) % 1.0F;
      }

      float s;
      if (cmax == 0.0F) {
         s = 0.0F;
      } else {
         s = diff / cmax;
      }

      return new float[]{h, s, cmax};
   }

   private static int pack(float r, float g, float b) {
      return pack(ColorU8.normalizedFloatToByte(r), ColorU8.normalizedFloatToByte(g), ColorU8.normalizedFloatToByte(b));
   }

   public static int fromHSV(float hue, float saturation, float value) {
      int h = (int)(hue * 6.0F) % 6;
      float f = hue * 6.0F - h;
      float p = value * (1.0F - saturation);
      float q = value * (1.0F - f * saturation);
      float t = value * (1.0F - (1.0F - f) * saturation);

      return switch (h) {
         case 0 -> pack(value, t, p);
         case 1 -> pack(q, value, p);
         case 2 -> pack(p, value, t);
         case 3 -> pack(p, q, value);
         case 4 -> pack(t, p, value);
         case 5 -> pack(value, p, q);
         default -> 0;
      };
   }

   public static int fromHSV(float[] hsv) {
      return fromHSV(hsv[0], hsv[1], hsv[2]);
   }
}
