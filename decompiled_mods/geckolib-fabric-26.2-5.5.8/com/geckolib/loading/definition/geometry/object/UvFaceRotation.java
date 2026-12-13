package com.geckolib.loading.definition.geometry.object;

import com.geckolib.GeckoLibConstants;
import net.minecraft.util.Mth;

public enum UvFaceRotation {
   NONE,
   CLOCKWISE_90,
   CLOCKWISE_180,
   CLOCKWISE_270;

   public static UvFaceRotation fromDegrees(int degrees) {
      degrees = correctNegativeRotation(degrees);

      try {
         return values()[degrees % 360 / 90];
      } catch (Exception e) {
         GeckoLibConstants.LOGGER.error("Invalid Face UV rotation: {}", degrees);
         return fromDegrees(Mth.floor(Math.abs(degrees) / 90.0F) * 90);
      }
   }

   private static int correctNegativeRotation(int degrees) {
      return degrees >= 0 ? degrees : 360 - -degrees % 360;
   }

   public double[] createRotatedUvs(double u, double v, double uWidth, double vHeight) {
      return switch (this) {
         case NONE -> new double[]{u, v, uWidth, v, uWidth, vHeight, u, vHeight};
         case CLOCKWISE_90 -> new double[]{uWidth, v, uWidth, vHeight, u, vHeight, u, v};
         case CLOCKWISE_180 -> new double[]{uWidth, vHeight, u, vHeight, u, v, uWidth, v};
         case CLOCKWISE_270 -> new double[]{u, vHeight, u, v, uWidth, v, uWidth, vHeight};
      };
   }
}
