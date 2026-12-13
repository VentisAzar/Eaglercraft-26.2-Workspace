package dev.isxander.controlify.utils;

import net.minecraft.util.Mth;

public final class ColorUtils {
   public static int grey(float brightness, float alpha) {
      int component = Mth.floor(brightness * 255.0F);
      int color = Mth.floor(alpha * 255.0F);
      color = color << 8 | component;
      color = color << 8 | component;
      return color << 8 | component;
   }
}
