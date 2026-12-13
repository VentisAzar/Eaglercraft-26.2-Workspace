package dev.isxander.controlify.utils;

import java.util.function.UnaryOperator;
import net.minecraft.util.Mth;

public class Easings {
   public static double easeInSine(double t) {
      return 1.0F - Mth.cos((float)(t * Math.PI / 2.0));
   }

   public static double easeInQuad(double t) {
      return t * t;
   }

   public static double easeOutQuad(double t) {
      return 1.0 - (1.0 - t) * (1.0 - t);
   }

   public static double easeOutExpo(double t) {
      return t == 1.0 ? 1.0 : 1.0F - (float)Math.pow(2.0, -10.0 * t);
   }

   public static UnaryOperator<Float> toFloat(UnaryOperator<Double> easing) {
      return f -> easing.apply(f.doubleValue()).floatValue();
   }
}
