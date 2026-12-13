package com.seibel.distanthorizons.core.dataObjects.render.bufferBuilding;

import com.seibel.distanthorizons.api.enums.rendering.EDhApiBlockMaterial;
import com.seibel.distanthorizons.core.dataObjects.render.ColumnRenderSource;
import com.seibel.distanthorizons.core.dataObjects.render.columnViews.ColumnRenderView;
import com.seibel.distanthorizons.core.enums.EDhDirection;
import com.seibel.distanthorizons.core.util.RenderDataPointUtil;
import org.jetbrains.annotations.Nullable;

public class FluidSurfaceUtil {
   public static final int DROP_UNITS_PER_BLOCK = 16;
   private static final float FLUID_HEIGHT_DIVISOR = 9.0F;
   private static final int NORTH_WEST_SHIFT = 0;
   private static final int NORTH_EAST_SHIFT = 4;
   private static final int SOUTH_WEST_SHIFT = 8;
   private static final int SOUTH_EAST_SHIFT = 12;
   private static final int CORNER_DROP_MASK = 15;

   public static short createNoDrop() {
      return 0;
   }

   public static short createCornerDrop(
      ColumnRenderView column,
      int dataIndex,
      ColumnRenderSource renderSource,
      ColumnRenderSource[] adjRenderSources,
      ColumnRenderSource[][] diagonalRenderSources,
      int relX,
      int relZ,
      ColumnRenderView neighborView
   ) {
      long data = column.get(dataIndex);
      byte materialId = RenderDataPointUtil.getBlockMaterialId(data);
      int y = RenderDataPointUtil.getYMax(data) - 1;
      if (renderSource.isDataPointWaterlogged(relX, relZ, dataIndex)) {
         return 0;
      }

      float height = getHeight(column, renderSource, relX, relZ, materialId, y);
      if (height >= 1.0F) {
         return 0;
      }

      float north = getNeighborHeight(renderSource, adjRenderSources, diagonalRenderSources, neighborView, relX, relZ - 1, materialId, y);
      float south = getNeighborHeight(renderSource, adjRenderSources, diagonalRenderSources, neighborView, relX, relZ + 1, materialId, y);
      float west = getNeighborHeight(renderSource, adjRenderSources, diagonalRenderSources, neighborView, relX - 1, relZ, materialId, y);
      float east = getNeighborHeight(renderSource, adjRenderSources, diagonalRenderSources, neighborView, relX + 1, relZ, materialId, y);
      float northWest = getCornerHeight(
         height, west, north, getNeighborHeight(renderSource, adjRenderSources, diagonalRenderSources, neighborView, relX - 1, relZ - 1, materialId, y)
      );
      float northEast = getCornerHeight(
         height, east, north, getNeighborHeight(renderSource, adjRenderSources, diagonalRenderSources, neighborView, relX + 1, relZ - 1, materialId, y)
      );
      float southWest = getCornerHeight(
         height, west, south, getNeighborHeight(renderSource, adjRenderSources, diagonalRenderSources, neighborView, relX - 1, relZ + 1, materialId, y)
      );
      float southEast = getCornerHeight(
         height, east, south, getNeighborHeight(renderSource, adjRenderSources, diagonalRenderSources, neighborView, relX + 1, relZ + 1, materialId, y)
      );
      int cornerDrops = 0;
      cornerDrops |= toDrop(northWest) << 0;
      cornerDrops |= toDrop(northEast) << 4;
      cornerDrops |= toDrop(southWest) << 8;
      cornerDrops |= toDrop(southEast) << 12;
      return (short)cornerDrops;
   }

   public static int getCornerDrop(short cornerDrops, boolean isMaxX, boolean isMaxZ) {
      int shift;
      if (isMaxZ) {
         shift = isMaxX ? 12 : 8;
      } else {
         shift = isMaxX ? 4 : 0;
      }

      return cornerDrops >> shift & 15;
   }

   public static float getDropAt(short cornerDrops, float x, float z) {
      int northWest = getCornerDrop(cornerDrops, false, false);
      int northEast = getCornerDrop(cornerDrops, true, false);
      int southWest = getCornerDrop(cornerDrops, false, true);
      int southEast = getCornerDrop(cornerDrops, true, true);
      float north = northWest + (northEast - northWest) * x;
      float south = southWest + (southEast - southWest) * x;
      return (north + (south - north) * z) / 16.0F;
   }

   public static boolean isFlat(short cornerDrops) {
      int northWest = getCornerDrop(cornerDrops, false, false);
      return getCornerDrop(cornerDrops, true, false) == northWest
         && getCornerDrop(cornerDrops, false, true) == northWest
         && getCornerDrop(cornerDrops, true, true) == northWest;
   }

   @Nullable
   public static EDhDirection getFlowDirection(short cornerDrops) {
      int northWest = getCornerDrop(cornerDrops, false, false);
      int northEast = getCornerDrop(cornerDrops, true, false);
      int southWest = getCornerDrop(cornerDrops, false, true);
      int southEast = getCornerDrop(cornerDrops, true, true);
      int eastSlope = northEast + southEast - (northWest + southWest);
      int southSlope = southWest + southEast - (northWest + northEast);
      if (eastSlope == 0 && southSlope == 0) {
         return null;
      } else if (Math.abs(eastSlope) > Math.abs(southSlope)) {
         return eastSlope > 0 ? EDhDirection.EAST : EDhDirection.WEST;
      } else {
         return southSlope > 0 ? EDhDirection.SOUTH : EDhDirection.NORTH;
      }
   }

   private static float getHeight(ColumnRenderView column, ColumnRenderSource source, int posX, int posZ, byte materialId, int y) {
      if (column.size == 0) {
         return -1.0F;
      }

      for (int i = 0; i < column.size; i++) {
         long data = column.get(i);
         if (!RenderDataPointUtil.doesDataPointExist(data) || RenderDataPointUtil.hasZeroHeight(data)) {
            break;
         }

         if (RenderDataPointUtil.getYMin(data) <= y) {
            if (RenderDataPointUtil.getYMax(data) <= y) {
               return 0.0F;
            }

            byte dataMaterialId = RenderDataPointUtil.getBlockMaterialId(data);
            if (dataMaterialId != materialId) {
               return dataMaterialId == EDhApiBlockMaterial.AIR.index ? 0.0F : -1.0F;
            }

            if (hasSameFluidAbove(column, i, y)) {
               return 1.0F;
            }

            return source.getDataPointFluidAmount(posX, posZ, i) / 9.0F;
         }
      }

      return 0.0F;
   }

   private static boolean hasSameFluidAbove(ColumnRenderView column, int index, int y) {
      long data = column.get(index);
      if (RenderDataPointUtil.getYMax(data) > y + 1) {
         return true;
      } else {
         return index == 0 ? false : RenderDataPointUtil.isSameFluidOnTop(data, column.get(index - 1));
      }
   }

   private static float getCornerHeight(float height, float sideX, float sideZ, float diagonal) {
      if (!(sideX >= 1.0F) && !(sideZ >= 1.0F)) {
         float weightedSum = 0.0F;
         float totalWeight = 0.0F;
         if (sideX > 0.0F || sideZ > 0.0F) {
            if (diagonal >= 1.0F) {
               return 1.0F;
            }

            weightedSum += getWeight(diagonal) * diagonal;
            totalWeight += getWeight(diagonal);
         }

         weightedSum += getWeight(height) * height + getWeight(sideX) * sideX + getWeight(sideZ) * sideZ;
         totalWeight += getWeight(height) + getWeight(sideX) + getWeight(sideZ);
         return weightedSum / totalWeight;
      } else {
         return 1.0F;
      }
   }

   private static float getWeight(float height) {
      return height >= 0.8F ? 10.0F : (height >= 0.0F ? 1.0F : 0.0F);
   }

   private static float getNeighborHeight(
      ColumnRenderSource renderSource,
      ColumnRenderSource[] adjRenderSources,
      ColumnRenderSource[][] diagonalRenderSources,
      ColumnRenderView neighborView,
      int relX,
      int relZ,
      byte materialId,
      int y
   ) {
      boolean isOutsideX = relX < 0 || relX >= 64;
      boolean isOutsideZ = relZ < 0 || relZ >= 64;
      ColumnRenderSource source = renderSource;
      if (isOutsideX && isOutsideZ) {
         source = diagonalRenderSources[relX < 0 ? 0 : 1][relZ < 0 ? 0 : 1];
      } else if (isOutsideX) {
         source = adjRenderSources[relX < 0 ? EDhDirection.WEST.compassIndex : EDhDirection.EAST.compassIndex];
      } else if (isOutsideZ) {
         source = adjRenderSources[relZ < 0 ? EDhDirection.NORTH.compassIndex : EDhDirection.SOUTH.compassIndex];
      }

      if (source != null && source.getDataDetailLevel() == renderSource.getDataDetailLevel()) {
         int sourceX = Math.floorMod(relX, 64);
         int sourceZ = Math.floorMod(relZ, 64);
         source.populateColumnView(neighborView, sourceX, sourceZ);
         return getHeight(neighborView, source, sourceX, sourceZ, materialId, y);
      } else {
         return -1.0F;
      }
   }

   private static int toDrop(float height) {
      return Math.min(Math.round((1.0F - height) * 16.0F), 15);
   }
}
