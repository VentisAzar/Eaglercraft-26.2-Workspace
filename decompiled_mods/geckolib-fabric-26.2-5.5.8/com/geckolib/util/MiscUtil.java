package com.geckolib.util;

import it.unimi.dsi.fastutil.ints.Int2ObjectFunction;
import java.util.Collection;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

public final class MiscUtil {
   public static float getDirectionAngle(Direction direction) {
      return switch (direction) {
         case SOUTH -> 90.0F;
         case NORTH -> 270.0F;
         case EAST -> 180.0F;
         default -> 0.0F;
      };
   }

   public static boolean areFloatsEqual(double a, double b) {
      return Math.abs(a - b) < 1.0E-5F;
   }

   public static double lerpYaw(double delta, double start, double end) {
      start = Mth.wrapDegrees(start);
      end = Mth.wrapDegrees(end);
      double diff = start - end;
      end = !(diff > 180.0) && !(diff < -180.0) ? end : start + Math.copySign(360.0 - Math.abs(diff), diff);
      return Mth.lerp(delta, start, end);
   }

   @SafeVarargs
   public static <E, C extends Collection<E>> C mergeCollections(Int2ObjectFunction<C> factory, C... collections) {
      return (C)(switch (collections.length) {
         case 0 -> (Collection)factory.apply(0);
         case 1 -> collections[0];
         default -> {
            int size = 0;

            for (C collection : collections) {
               size += collection.size();
            }

            C merged = (C)factory.apply(size);

            for (C collection : collections) {
               merged.addAll(collection);
            }

            yield merged;
         }
      });
   }

   private MiscUtil() {
   }
}
