package com.seibel.distanthorizons.api.objects.render;

import com.seibel.distanthorizons.api.enums.rendering.EDhApiDirection;
import com.seibel.distanthorizons.coreapi.util.TextureUtil;

public class DhApiModelQuad {
   private static final float MAX_DISTANCE_FROM_PLANE = 0.00390625F;
   public final float[] xByCorner;
   public final float[] yByCorner;
   public final float[] zByCorner;
   public final float[] uByCorner;
   public final float[] vByCorner;
   public final int[] argbPixels;
   public final EDhApiDirection cullDirection;

   public DhApiModelQuad(
      float[] xByCorner, float[] yByCorner, float[] zByCorner, float[] uByCorner, float[] vByCorner, int[] argbPixels, EDhApiDirection cullDirection
   ) throws IllegalArgumentException {
      throwIfNotFourCorners("xByCorner", xByCorner);
      throwIfNotFourCorners("yByCorner", yByCorner);
      throwIfNotFourCorners("zByCorner", zByCorner);
      throwIfNotFourCorners("uByCorner", uByCorner);
      throwIfNotFourCorners("vByCorner", vByCorner);
      throwIfCornersNotOnSamePlane(xByCorner, yByCorner, zByCorner);
      int pixelCount = TextureUtil.TEXTURE_WIDTH_AND_HEIGHT * TextureUtil.TEXTURE_WIDTH_AND_HEIGHT;
      if (argbPixels != null && argbPixels.length == pixelCount) {
         this.xByCorner = xByCorner;
         this.yByCorner = yByCorner;
         this.zByCorner = zByCorner;
         this.uByCorner = uByCorner;
         this.vByCorner = vByCorner;
         this.argbPixels = argbPixels;
         this.cullDirection = cullDirection;
      } else {
         throw new IllegalArgumentException("[argbPixels] must have [" + pixelCount + "] values, one per pixel.");
      }
   }

   private static void throwIfNotFourCorners(String name, float[] values) throws IllegalArgumentException {
      if (values == null || values.length != 4) {
         throw new IllegalArgumentException("[" + name + "] must have 4 values, one per corner.");
      }
   }

   private static void throwIfCornersNotOnSamePlane(float[] xByCorner, float[] yByCorner, float[] zByCorner) throws IllegalArgumentException {
      float firstDiagonalX = xByCorner[2] - xByCorner[0];
      float firstDiagonalY = yByCorner[2] - yByCorner[0];
      float firstDiagonalZ = zByCorner[2] - zByCorner[0];
      float secondDiagonalX = xByCorner[3] - xByCorner[1];
      float secondDiagonalY = yByCorner[3] - yByCorner[1];
      float secondDiagonalZ = zByCorner[3] - zByCorner[1];
      float normalX = firstDiagonalY * secondDiagonalZ - firstDiagonalZ * secondDiagonalY;
      float normalY = firstDiagonalZ * secondDiagonalX - firstDiagonalX * secondDiagonalZ;
      float normalZ = firstDiagonalX * secondDiagonalY - firstDiagonalY * secondDiagonalX;
      float normalLength = (float)Math.sqrt(normalX * normalX + normalY * normalY + normalZ * normalZ);
      if (normalLength != 0.0F) {
         float distanceFromPlane = ((xByCorner[1] - xByCorner[0]) * normalX + (yByCorner[1] - yByCorner[0]) * normalY + (zByCorner[1] - zByCorner[0]) * normalZ)
            / normalLength;
         if (Math.abs(distanceFromPlane) > 0.00390625F) {
            throw new IllegalArgumentException("All 4 corners must be on the same plane, corners [1] and [3] are [" + distanceFromPlane + "] blocks off it.");
         }
      }
   }
}
