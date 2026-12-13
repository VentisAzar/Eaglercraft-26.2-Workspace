package net.caffeinemc.mods.sodium.client.gui;

import net.caffeinemc.mods.sodium.api.util.ColorARGB;
import net.minecraft.util.Mth;

public class Colors {
   public static final int THEME = -7019309;
   public static final int THEME_LIGHTER = -3342866;
   public static final int THEME_DARKER = -8741218;
   public static final int FOREGROUND = -1;
   public static final int FOREGROUND_DISABLED = -5592406;
   public static final int BACKGROUND_LIGHT = 1073741824;
   public static final int BACKGROUND_MEDIUM = 1610612736;
   public static final int BACKGROUND_HOVER = -536870912;
   public static final int BACKGROUND_OVERLAY = -369098752;
   public static final int BACKGROUND_DEFAULT = -1879048192;
   public static final int BACKGROUND_DARKER = -1342177280;
   public static final int BACKGROUND_HIGHLIGHT = 150994943;
   public static final int BUTTON_BORDER = -2147418130;
   private static final float LIGHTEN_FACTOR = 0.3F;
   private static final float DARKEN_FACTOR = -0.23F;

   public static int darken(int color) {
      return adjust(color, -0.23F);
   }

   public static int lighten(int color) {
      return adjust(color, 0.3F);
   }

   public static int adjust(int color, float factor) {
      float[] hsv = ColorARGB.toHSV(color);
      float s = Mth.clamp(hsv[1] * (1.0F - Math.abs(factor)), 0.0F, 1.0F);
      float b = Mth.clamp(hsv[2] * (1.0F + factor), 0.0F, 1.0F);
      return ColorARGB.transferAlpha(ColorARGB.fromHSV(hsv[0], s, b), color);
   }

   public static int constrainColorHSV(int color, float minSaturation, float minBrightness) {
      float[] hsv = ColorARGB.toHSV(color);
      hsv[1] = Math.max(hsv[1], minSaturation);
      hsv[2] = Math.max(hsv[2], minBrightness);
      return ColorARGB.fromHSV(hsv);
   }
}
