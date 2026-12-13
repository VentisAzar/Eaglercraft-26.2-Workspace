package net.caffeinemc.mods.sodium.client.util;

import org.joml.Math;
import org.joml.Vector3dc;
import org.joml.Vector3fc;

public class MathUtil {
   public static boolean isPowerOfTwo(int n) {
      return (n & n - 1) == 0;
   }

   public static long toMib(long bytes) {
      return bytes / 1048576L;
   }

   public static long fromMib(long mib) {
      return mib * 1048576L;
   }

   public static int align(int num, int alignment) {
      int additive = alignment - 1;
      int mask = ~additive;
      return num + additive & mask;
   }

   public static int floatToComparableInt(float f) {
      int bits = Float.floatToRawIntBits(f);
      return bits ^ bits >> 31 & 2147483647;
   }

   public static float comparableIntToFloat(int i) {
      return Float.intBitsToFloat(i ^ i >> 31 & 2147483647);
   }

   public static double exponentialMovingAverage(double oldValue, double newValue, double newValueContribution) {
      return newValueContribution * newValue + (1.0 - newValueContribution) * oldValue;
   }

   public static long exponentialMovingAverage(long oldValue, long newValue, float newValueContribution) {
      return (long)(newValueContribution * (float)newValue) + (long)((1.0F - newValueContribution) * (float)oldValue);
   }

   public static double floatDoubleDot(Vector3fc a, Vector3dc b) {
      return Math.fma(a.x(), b.x(), Math.fma(a.y(), b.y(), a.z() * b.z()));
   }

   public static double floatDoubleDot(Vector3fc a, double bx, double by, double bz) {
      return Math.fma(a.x(), bx, Math.fma(a.y(), by, a.z() * bz));
   }
}
