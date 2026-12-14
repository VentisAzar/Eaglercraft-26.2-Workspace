package eu.midnightdust.lib.util;

import java.awt.Color;

public class MidnightColorUtil {
   public static Color hex2Rgb(String colorStr) {
      try {
         return Color.decode("#" + colorStr.replace("#", ""));
      } catch (Exception ignored) {
         return Color.BLACK;
      }
   }
}
