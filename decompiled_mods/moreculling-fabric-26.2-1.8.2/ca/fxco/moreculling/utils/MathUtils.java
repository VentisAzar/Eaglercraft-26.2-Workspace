package ca.fxco.moreculling.utils;

import net.minecraft.world.phys.Vec3;

public class MathUtils {
   public static final double ONE_SIGN_ROTATION = 0.3926991;
   public static final double PI2 = Math.PI * 2;

   public static boolean isBehindLine(double angle, Vec3 linePos, Vec3 pos) {
      double rad = Math.atan2(pos.z() - linePos.z(), pos.x() - linePos.x());
      rad += Math.ceil(-rad / (Math.PI * 2)) * (Math.PI * 2);
      return rad - angle > Math.PI;
   }

   public static boolean isAngleBetween(double angle, double start, double end) {
      end -= start;
      angle -= start;
      return (angle + (Math.PI * 2)) % (Math.PI * 2) > (end + (Math.PI * 2)) % (Math.PI * 2);
   }

   public static int clamp(int value, int min, int max) {
      return Math.max(min, Math.min(max, value));
   }

   public static float clamp(float value, float min, float max) {
      return Math.max(min, Math.min(max, value));
   }
}
