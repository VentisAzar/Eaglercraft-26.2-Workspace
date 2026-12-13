package com.seibel.distanthorizons.core.util;

import com.seibel.distanthorizons.api.enums.rendering.EDhApiBlockMaterial;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.coreapi.ModInfo;
import com.seibel.distanthorizons.coreapi.util.ColorUtil;

public class RenderDataPointUtil {
   public static final boolean RUN_VALIDATION = ModInfo.IS_DEV_BUILD;
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   public static final int EMPTY_DATA = 0;
   public static final int MAX_WORLD_Y_SIZE = 6095;
   public static final int ALPHA_DOWNSIZE_SHIFT = 4;
   public static final int IRIS_BLOCK_MATERIAL_ID_SHIFT = 60;
   public static final int COLOR_SHIFT = 32;
   public static final int BLUE_SHIFT = 32;
   public static final int GREEN_SHIFT = 40;
   public static final int RED_SHIFT = 48;
   public static final int ALPHA_SHIFT = 56;
   public static final int MAX_Y_SHIFT = 20;
   public static final int MIN_Y_SHIFT = 8;
   public static final int BLOCK_LIGHT_SHIFT = 4;
   public static final int SKY_LIGHT_SHIFT = 0;
   public static final long ALPHA_MASK = 15L;
   public static final long RED_MASK = 255L;
   public static final long GREEN_MASK = 255L;
   public static final long BLUE_MASK = 255L;
   public static final long COLOR_MASK = 16777215L;
   public static final long MAX_Y_MASK = 4095L;
   public static final long MIN_Y_MASK = 4095L;
   public static final long MIN_MAX_Y_MASK = 16777215L;
   public static final long BLOCK_LIGHT_MASK = 15L;
   public static final long SKY_LIGHT_MASK = 15L;
   public static final long IRIS_BLOCK_MATERIAL_ID_MASK = 15L;
   public static final long COMPARE_SHIFT = 7L;
   public static final long MAX_Y_SHIFTED_MASK = 4293918720L;
   public static final long MIN_Y_SHIFTED_MASK = 1048320L;
   public static final long VOID_SETTER = 4294967040L;

   public static long createDataPoint(int maxY, int minY, int color, int lightSky, int lightBlock, int irisBlockMaterialId) {
      return createDataPoint(
         ColorUtil.getAlpha(color),
         ColorUtil.getRed(color),
         ColorUtil.getGreen(color),
         ColorUtil.getBlue(color),
         maxY,
         minY,
         lightSky,
         lightBlock,
         irisBlockMaterialId
      );
   }

   public static long createDataPoint(int alpha, int red, int green, int blue, int maxY, int minY, int lightSky, int lightBlock, int irisBlockMaterialId) {
      if (RUN_VALIDATION) {
         if (maxY < 0 || maxY >= 6095) {
            LodUtil.assertNotReach("Trying to create datapoint with max Y [" + maxY + "] out of range!");
         }

         if (minY < 0 || minY >= 6095) {
            LodUtil.assertNotReach("Trying to create datapoint with min Y [" + minY + "] out of range!");
         }

         if (lightSky < 0 || lightSky >= 16) {
            LodUtil.assertNotReach("Trying to create datapoint with lightSky [" + lightSky + "] out of range!");
         }

         if (lightBlock < 0 || lightBlock >= 16) {
            LodUtil.assertNotReach("Trying to create datapoint with lightBlock [" + lightBlock + "] out of range!");
         }

         if (irisBlockMaterialId < 0 || irisBlockMaterialId >= 256) {
            LodUtil.assertNotReach("Trying to create datapoint with irisBlockMaterialId [" + irisBlockMaterialId + "] out of range!");
         }

         if (alpha < 0 || alpha >= 256) {
            LodUtil.assertNotReach("Trying to create datapoint with alpha [" + alpha + "] out of range!");
         }

         if (red < 0 || red >= 256) {
            LodUtil.assertNotReach("Trying to create datapoint with red[ " + red + "] out of range!");
         }

         if (green < 0 || green >= 256) {
            LodUtil.assertNotReach("Trying to create datapoint with green [" + green + "] out of range!");
         }

         if (blue < 0 || blue >= 256) {
            LodUtil.assertNotReach("Trying to create datapoint with blue [" + blue + "] out of range!");
         }

         if (minY > maxY) {
            LodUtil.assertNotReach("Trying to create datapoint with min Y [" + minY + "] greater than max Y [" + maxY + "]!");
         }
      }

      return (long)(alpha >>> 4) << 56
         | (red & 255L) << 48
         | (green & 255L) << 40
         | (blue & 255L) << 32
         | (maxY & 4095L) << 20
         | (minY & 4095L) << 8
         | (lightBlock & 15L) << 4
         | (lightSky & 15L) << 0
         | (irisBlockMaterialId & 15L) << 60;
   }

   public static short getYMax(long dataPoint) {
      return (short)(dataPoint >>> 20 & 4095L);
   }

   public static short getYMin(long dataPoint) {
      return (short)(dataPoint >>> 8 & 4095L);
   }

   public static long setYMin(long dataPoint, int minY) {
      return dataPoint & -1048321L | (minY & 4095L) << 8;
   }

   public static short getAlpha(long dataPoint) {
      return (short)((dataPoint >>> 56 & 15L) << 4 | 15L);
   }

   public static short getRed(long dataPoint) {
      return (short)(dataPoint >>> 48 & 255L);
   }

   public static short getGreen(long dataPoint) {
      return (short)(dataPoint >>> 40 & 255L);
   }

   public static short getBlue(long dataPoint) {
      return (short)(dataPoint >>> 32 & 255L);
   }

   public static byte getLightSky(long dataPoint) {
      return (byte)(dataPoint >>> 0 & 15L);
   }

   public static byte getLightBlock(long dataPoint) {
      return (byte)(dataPoint >>> 4 & 15L);
   }

   public static byte getBlockMaterialId(long dataPoint) {
      return (byte)(dataPoint >>> 60 & 15L);
   }

   public static boolean hasZeroHeight(long dataPoint) {
      return (dataPoint >>> 8 & 16777215L) == 0L;
   }

   public static boolean doesDataPointExist(long dataPoint) {
      return dataPoint != 0L;
   }

   public static int getColor(long dataPoint) {
      long alpha = getAlpha(dataPoint);
      return (int)(dataPoint >>> 32 & 16777215L | alpha << 24);
   }

   public static boolean isFluid(long data) {
      byte materialId = getBlockMaterialId(data);
      return materialId == EDhApiBlockMaterial.WATER.index || materialId == EDhApiBlockMaterial.LAVA.index;
   }

   public static boolean isSurfaceLowered(long data, long aboveData) {
      return isFluid(data) && !isSameFluidOnTop(data, aboveData);
   }

   public static boolean isSameFluidOnTop(long data, long aboveData) {
      return doesDataPointExist(aboveData) && getYMin(aboveData) == getYMax(data) && getBlockMaterialId(aboveData) == getBlockMaterialId(data);
   }

   public static String toString(long dataPoint) {
      if (!doesDataPointExist(dataPoint)) {
         return "null";
      } else {
         return hasZeroHeight(dataPoint)
            ? "void"
            : "Y+:"
               + getYMax(dataPoint)
               + " Y-:"
               + getYMin(dataPoint)
               + " argb:"
               + getAlpha(dataPoint)
               + ","
               + getRed(dataPoint)
               + ","
               + getGreen(dataPoint)
               + ","
               + getBlue(dataPoint)
               + " BL:"
               + getLightBlock(dataPoint)
               + " SL:"
               + getLightSky(dataPoint)
               + " MAT:"
               + getBlockMaterialId(dataPoint)
               + "["
               + EDhApiBlockMaterial.getFromIndex(getBlockMaterialId(dataPoint))
               + "]";
      }
   }
}
