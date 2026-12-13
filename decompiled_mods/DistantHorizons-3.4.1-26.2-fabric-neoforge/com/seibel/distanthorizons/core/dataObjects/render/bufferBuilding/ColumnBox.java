package com.seibel.distanthorizons.core.dataObjects.render.bufferBuilding;

import com.seibel.distanthorizons.api.enums.rendering.EDhApiBlockMaterial;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.dataObjects.render.columnViews.ColumnRenderView;
import com.seibel.distanthorizons.core.dataObjects.render.textures.BlockRenderSet;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.enums.EDhDirection;
import com.seibel.distanthorizons.core.util.RenderDataPointUtil;
import com.seibel.distanthorizons.core.util.objects.pooling.PhantomArrayList.PhantomArrayListCheckout;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftRenderWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IClientLevelWrapper;
import com.seibel.distanthorizons.coreapi.util.ColorUtil;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ColumnBox {
   private static final IMinecraftRenderWrapper MC_RENDER = SingletonInjector.INSTANCE.get(IMinecraftRenderWrapper.class);
   private static final byte SKYLIGHT_COVERED = -1;

   public static void addBoxQuadsToBuilder(
      LodQuadBuilder builder,
      PhantomArrayListCheckout phantomArrayCheckout,
      IClientLevelWrapper clientLevelWrapper,
      short blockWidth,
      short yHeight,
      short minX,
      short minY,
      short minZ,
      int color,
      int rawDataPointColor,
      byte irisBlockMaterialId,
      byte skyLight,
      byte blockLight,
      long topData,
      long bottomData,
      ColumnRenderView[] adjData,
      boolean[] isAdjDataSameDetailLevel,
      @Nullable BlockRenderSet topSet,
      @Nullable BlockRenderSet bottomSet,
      AdjacentColumnSets adjColumnSets,
      short @Nullable [] faceTileIdsByDirectionOrdinal,
      int @Nullable [] faceColors,
      short topDrops,
      @Nullable BlockRenderSet waterloggedModelSet
   ) {
      short maxX = (short)(minX + blockWidth);
      short maxY = (short)(minY + yHeight);
      short maxZ = (short)(minZ + blockWidth);
      byte skyLightTop = skyLight;
      byte skyLightBottom = RenderDataPointUtil.doesDataPointExist(bottomData) ? RenderDataPointUtil.getLightSky(bottomData) : 0;
      boolean transparencyEnabled = builder.doesTransparency();
      boolean isTransparent = ColorUtil.getAlpha(color) < 255 && transparencyEnabled;
      boolean overVoid = !RenderDataPointUtil.doesDataPointExist(bottomData);
      boolean isTopTransparent = RenderDataPointUtil.getAlpha(topData) < 255 && transparencyEnabled;
      boolean isBottomTransparent = RenderDataPointUtil.getAlpha(bottomData) < 255 && transparencyEnabled;
      int caveCullingMaxY = Integer.MIN_VALUE;
      if (Config.Client.Advanced.Graphics.Culling.enableCaveCulling.get()) {
         caveCullingMaxY = Config.Client.Advanced.Graphics.Culling.caveCullingHeight.get() - clientLevelWrapper.getMinHeight();
      }

      if (!RenderDataPointUtil.doesDataPointExist(bottomData)) {
         color = ColorUtil.setAlpha(color, 255);
      }

      if (irisBlockMaterialId != EDhApiBlockMaterial.AIR.index) {
         boolean skipTop = RenderDataPointUtil.doesDataPointExist(topData)
            && RenderDataPointUtil.getYMin(topData) == maxY
            && (!isTopTransparent || isTransparent && isSameTransparentBlock(topData, rawDataPointColor, irisBlockMaterialId))
            && topDrops == 0
            && ColumnModel.hasFullFace(topSet, EDhDirection.DOWN);
         if (!skipTop) {
            int topColor = getFaceColor(color, faceColors, EDhDirection.UP);
            builder.addQuadUp(
               minX,
               maxY,
               minZ,
               blockWidth,
               ColorUtil.applyShade(topColor, builder.getShade(EDhDirection.UP)),
               tryGetTextureId(faceTileIdsByDirectionOrdinal, EDhDirection.UP),
               irisBlockMaterialId,
               skyLightTop,
               blockLight,
               topDrops
            );
         }

         skipTop = RenderDataPointUtil.doesDataPointExist(bottomData)
            && RenderDataPointUtil.getYMax(bottomData) == minY
            && (!isBottomTransparent || isTransparent && isSameTransparentBlock(bottomData, rawDataPointColor, irisBlockMaterialId))
            && (!RenderDataPointUtil.isFluid(bottomData) || RenderDataPointUtil.getBlockMaterialId(bottomData) == irisBlockMaterialId)
            && ColumnModel.hasFullFace(bottomSet, EDhDirection.UP);
         if (!skipTop) {
            int bottomColor = getFaceColor(color, faceColors, EDhDirection.DOWN);
            builder.addQuadDown(
               minX,
               minY,
               minZ,
               blockWidth,
               ColorUtil.applyShade(bottomColor, builder.getShade(EDhDirection.DOWN)),
               tryGetTextureId(faceTileIdsByDirectionOrdinal, EDhDirection.DOWN),
               irisBlockMaterialId,
               skyLightBottom,
               blockLight
            );
         }

         skipTop = (boolean)getFaceColor(color, faceColors, EDhDirection.NORTH);
         ColumnRenderView adjCol = adjData[EDhDirection.NORTH.compassIndex];
         boolean adjSameDetailLevel = isAdjDataSameDetailLevel[EDhDirection.NORTH.compassIndex];
         if (adjCol == null) {
            if (!isTransparent || overVoid) {
               builder.addQuadAdj(
                  EDhDirection.NORTH,
                  minX,
                  minY,
                  minZ,
                  blockWidth,
                  yHeight,
                  skipTop,
                  tryGetTextureId(faceTileIdsByDirectionOrdinal, EDhDirection.NORTH),
                  irisBlockMaterialId,
                  (byte)15,
                  blockLight,
                  topDrops,
                  waterloggedModelSet,
                  false
               );
            }
         } else {
            makeAdjVerticalQuad(
               builder,
               phantomArrayCheckout,
               clientLevelWrapper,
               adjCol,
               faceTileIdsByDirectionOrdinal,
               adjColumnSets,
               adjSameDetailLevel,
               caveCullingMaxY,
               EDhDirection.NORTH,
               minX,
               minY,
               minZ,
               blockWidth,
               yHeight,
               skipTop,
               rawDataPointColor,
               irisBlockMaterialId,
               blockLight,
               topDrops,
               waterloggedModelSet
            );
         }

         skipTop = (boolean)getFaceColor(color, faceColors, EDhDirection.SOUTH);
         adjCol = adjData[EDhDirection.SOUTH.compassIndex];
         adjSameDetailLevel = isAdjDataSameDetailLevel[EDhDirection.SOUTH.compassIndex];
         if (adjCol == null) {
            if (!isTransparent || overVoid) {
               builder.addQuadAdj(
                  EDhDirection.SOUTH,
                  minX,
                  minY,
                  maxZ,
                  blockWidth,
                  yHeight,
                  skipTop,
                  tryGetTextureId(faceTileIdsByDirectionOrdinal, EDhDirection.SOUTH),
                  irisBlockMaterialId,
                  (byte)15,
                  blockLight,
                  topDrops,
                  waterloggedModelSet,
                  false
               );
            }
         } else {
            makeAdjVerticalQuad(
               builder,
               phantomArrayCheckout,
               clientLevelWrapper,
               adjCol,
               faceTileIdsByDirectionOrdinal,
               adjColumnSets,
               adjSameDetailLevel,
               caveCullingMaxY,
               EDhDirection.SOUTH,
               minX,
               minY,
               maxZ,
               blockWidth,
               yHeight,
               skipTop,
               rawDataPointColor,
               irisBlockMaterialId,
               blockLight,
               topDrops,
               waterloggedModelSet
            );
         }

         skipTop = (boolean)getFaceColor(color, faceColors, EDhDirection.WEST);
         adjCol = adjData[EDhDirection.WEST.compassIndex];
         adjSameDetailLevel = isAdjDataSameDetailLevel[EDhDirection.WEST.compassIndex];
         if (adjCol == null) {
            if (!isTransparent || overVoid) {
               builder.addQuadAdj(
                  EDhDirection.WEST,
                  minX,
                  minY,
                  minZ,
                  blockWidth,
                  yHeight,
                  skipTop,
                  tryGetTextureId(faceTileIdsByDirectionOrdinal, EDhDirection.WEST),
                  irisBlockMaterialId,
                  (byte)15,
                  blockLight,
                  topDrops,
                  waterloggedModelSet,
                  false
               );
            }
         } else {
            makeAdjVerticalQuad(
               builder,
               phantomArrayCheckout,
               clientLevelWrapper,
               adjCol,
               faceTileIdsByDirectionOrdinal,
               adjColumnSets,
               adjSameDetailLevel,
               caveCullingMaxY,
               EDhDirection.WEST,
               minX,
               minY,
               minZ,
               blockWidth,
               yHeight,
               skipTop,
               rawDataPointColor,
               irisBlockMaterialId,
               blockLight,
               topDrops,
               waterloggedModelSet
            );
         }

         skipTop = (boolean)getFaceColor(color, faceColors, EDhDirection.EAST);
         adjCol = adjData[EDhDirection.EAST.compassIndex];
         adjSameDetailLevel = isAdjDataSameDetailLevel[EDhDirection.EAST.compassIndex];
         if (adjCol == null) {
            if (!isTransparent || overVoid) {
               builder.addQuadAdj(
                  EDhDirection.EAST,
                  maxX,
                  minY,
                  minZ,
                  blockWidth,
                  yHeight,
                  skipTop,
                  tryGetTextureId(faceTileIdsByDirectionOrdinal, EDhDirection.EAST),
                  irisBlockMaterialId,
                  (byte)15,
                  blockLight,
                  topDrops,
                  waterloggedModelSet,
                  false
               );
            }
         } else {
            makeAdjVerticalQuad(
               builder,
               phantomArrayCheckout,
               clientLevelWrapper,
               adjCol,
               faceTileIdsByDirectionOrdinal,
               adjColumnSets,
               adjSameDetailLevel,
               caveCullingMaxY,
               EDhDirection.EAST,
               maxX,
               minY,
               minZ,
               blockWidth,
               yHeight,
               skipTop,
               rawDataPointColor,
               irisBlockMaterialId,
               blockLight,
               topDrops,
               waterloggedModelSet
            );
         }
      }
   }

   private static int getFirstIndexBelowY(ColumnRenderView columnView, short y) {
      int low = 0;
      int high = columnView.size;

      while (low < high) {
         int middle = low + high >>> 1;
         if (RenderDataPointUtil.getYMin(columnView.get(middle)) >= y) {
            low = middle + 1;
         } else {
            high = middle;
         }
      }

      return low;
   }

   private static short addRangeSegments(
      LongArrayList segments, short yMin, short unsplitTopY, short rangeStart, short rangeEnd, byte newLight, boolean coversRange
   ) {
      if (unsplitTopY > rangeStart && yMin < rangeEnd) {
         if (unsplitTopY > rangeEnd) {
            segments.add(ColumnBox.YSegmentUtil.encode(rangeEnd, unsplitTopY, (byte)15, false));
         }

         short overlapStart = (short)Math.max(yMin, rangeStart);
         short overlapEnd = (short)Math.min(unsplitTopY, rangeEnd);
         byte minLight = (byte)Math.min(newLight, 15);
         segments.add(ColumnBox.YSegmentUtil.encode(overlapStart, overlapEnd, minLight, coversRange));
         return overlapStart;
      } else {
         return unsplitTopY;
      }
   }

   private static short addAdjPointSegments(
      LongArrayList segments,
      short yMin,
      short unsplitTopY,
      long adjPoint,
      long adjAbovePoint,
      long adjBelowPoint,
      @Nullable BlockRenderSet adjSet,
      EDhDirection direction,
      boolean onBorder,
      int caveCullingMaxY,
      boolean transparencyEnabled,
      boolean inputTransparent,
      int dataPointColor,
      byte irisBlockMaterialId
   ) {
      short adjMinY = RenderDataPointUtil.getYMin(adjPoint);
      short adjMaxY = RenderDataPointUtil.getYMax(adjPoint);
      boolean adjOverVoid = !RenderDataPointUtil.doesDataPointExist(adjBelowPoint);
      boolean adjTransparent = !adjOverVoid && RenderDataPointUtil.getAlpha(adjPoint) < 255 && transparencyEnabled;
      boolean adjSeeThrough = adjTransparent || !ColumnModel.hasFullFace(adjSet, direction.opposite());
      byte adjSkyLight = RenderDataPointUtil.getLightSky(adjPoint);
      boolean adjCoversRange = true;
      boolean isSameFluid = RenderDataPointUtil.isFluid(adjPoint) && RenderDataPointUtil.getBlockMaterialId(adjPoint) == irisBlockMaterialId;
      if (!adjTransparent && !isSameFluid && RenderDataPointUtil.isSurfaceLowered(adjPoint, adjAbovePoint)) {
         adjMaxY--;
      }

      byte lightToApply;
      if (!adjSeeThrough) {
         boolean isLit = RenderDataPointUtil.getLightSky(adjPoint) != 0 || RenderDataPointUtil.getLightBlock(adjPoint) != 0;
         boolean useAdjLighting = onBorder && isLit && RenderDataPointUtil.getYMax(adjPoint) >= caveCullingMaxY && !isSameFluid;
         lightToApply = useAdjLighting ? adjSkyLight : -1;
      } else if (inputTransparent && isSameTransparentBlock(adjPoint, dataPointColor, irisBlockMaterialId)) {
         lightToApply = -1;
      } else {
         lightToApply = adjTransparent ? RenderDataPointUtil.getLightSky(adjBelowPoint) : adjSkyLight;
         adjCoversRange = false;
      }

      short adjAboveMinY = RenderDataPointUtil.getYMin(adjAbovePoint);
      if (adjMaxY < adjAboveMinY) {
         unsplitTopY = addRangeSegments(segments, yMin, unsplitTopY, adjMaxY, adjAboveMinY, adjSkyLight, false);
      }

      return addRangeSegments(segments, yMin, unsplitTopY, adjMinY, adjMaxY, lightToApply, adjCoversRange);
   }

   private static void makeAdjVerticalQuad(
      LodQuadBuilder builder,
      PhantomArrayListCheckout phantomArrayCheckout,
      IClientLevelWrapper clientLevelWrapper,
      @NotNull ColumnRenderView adjColumnView,
      short @Nullable [] faceTileIdsByDirectionOrdinal,
      AdjacentColumnSets adjColumnSets,
      boolean adjacentIsSameDetailLevel,
      int caveCullingMaxY,
      EDhDirection direction,
      short x,
      short yMin,
      short z,
      short horizontalBlockWidth,
      short ySize,
      int color,
      int dataPointColor,
      byte irisBlockMaterialId,
      byte blockLight,
      short topDrops,
      @Nullable BlockRenderSet waterloggedModelSet
   ) {
      LongArrayList segments = phantomArrayCheckout.getLongArray(0, 0);
      color = ColorUtil.applyShade(color, builder.getShade(direction));
      if (adjColumnView.size != 0 && !RenderDataPointUtil.hasZeroHeight(adjColumnView.get(0))) {
         boolean transparencyEnabled = builder.doesTransparency();
         boolean inputTransparent = ColorUtil.getAlpha(color) < 255 && transparencyEnabled;
         short yMax = (short)(yMin + ySize);
         boolean onBorder = direction == EDhDirection.WEST && x == 0
            || direction == EDhDirection.NORTH && z == 0
            || direction == EDhDirection.EAST && x == horizontalBlockWidth * 64
            || direction == EDhDirection.SOUTH && z == horizontalBlockWidth * 64;
         int adjCount = adjColumnView.size;
         short unsplitTopY = yMax;

         for (int adjIndex = getFirstIndexBelowY(adjColumnView, yMax); adjIndex < adjCount; adjIndex++) {
            long adjPoint = adjColumnView.get(adjIndex);
            if (!RenderDataPointUtil.doesDataPointExist(adjPoint)) {
               break;
            }

            short adjMinY = RenderDataPointUtil.getYMin(adjPoint);
            if (!RenderDataPointUtil.hasZeroHeight(adjPoint)) {
               long adjAbovePoint = adjIndex > 0 ? adjColumnView.get(adjIndex - 1) : 0L;
               long adjBelowPoint = adjIndex + 1 < adjCount ? adjColumnView.get(adjIndex + 1) : adjColumnView.getVoid();
               if (adjBelowPoint == 0L) {
                  adjBelowPoint = adjColumnView.getVoid();
               }

               BlockRenderSet adjSet = adjColumnSets.getDataPointRenderSet(direction, adjIndex);
               unsplitTopY = addAdjPointSegments(
                  segments,
                  yMin,
                  unsplitTopY,
                  adjPoint,
                  adjAbovePoint,
                  adjBelowPoint,
                  adjSet,
                  direction,
                  onBorder,
                  caveCullingMaxY,
                  transparencyEnabled,
                  inputTransparent,
                  dataPointColor,
                  irisBlockMaterialId
               );
               if (adjMinY <= yMin) {
                  break;
               }
            }
         }

         long voidPoint = adjColumnView.getVoid();
         if (unsplitTopY > yMin && RenderDataPointUtil.doesDataPointExist(voidPoint) && !RenderDataPointUtil.hasZeroHeight(voidPoint)) {
            unsplitTopY = addAdjPointSegments(
               segments,
               yMin,
               unsplitTopY,
               voidPoint,
               0L,
               voidPoint,
               null,
               direction,
               onBorder,
               caveCullingMaxY,
               transparencyEnabled,
               inputTransparent,
               dataPointColor,
               irisBlockMaterialId
            );
         }

         if (unsplitTopY > yMin) {
            segments.add(ColumnBox.YSegmentUtil.encode(yMin, unsplitTopY, (byte)15, false));
         }

         short grassSideTileId = 0;
         short grassOverlayTileId = 0;
         int grassOverlayColor = color;
         if ((irisBlockMaterialId == EDhApiBlockMaterial.GRASS.index || irisBlockMaterialId == EDhApiBlockMaterial.NETHER_STONE.index)
            && faceTileIdsByDirectionOrdinal != null
            && faceTileIdsByDirectionOrdinal.length > 7
            && faceTileIdsByDirectionOrdinal[6] != 0
            && horizontalBlockWidth == 1
            && builder.drawsGrassTopBlock()) {
            grassSideTileId = faceTileIdsByDirectionOrdinal[6];
            grassOverlayTileId = faceTileIdsByDirectionOrdinal[7];
            if (irisBlockMaterialId == EDhApiBlockMaterial.GRASS.index) {
               color = ColorUtil.applyShade(clientLevelWrapper.getDirtBlockColor(), builder.getShade(direction));
               irisBlockMaterialId = EDhApiBlockMaterial.DIRT.index;
            }
         }

         boolean hasGrassOverlay = grassOverlayTileId != 0;
         int grassSideColor = hasGrassOverlay ? color : ColorUtil.applyShade(ColorUtil.WHITE, builder.getShade(direction));

         for (int i = 0; i < segments.size(); i++) {
            long segment = segments.getLong(i);
            int quadTopY = ColumnBox.YSegmentUtil.getEndY(segment);
            if (grassSideTileId != 0 && quadTopY == yMax) {
               tryAddVerticalFaceWithSkyLightToBuilder(
                  builder,
                  direction,
                  x,
                  z,
                  horizontalBlockWidth,
                  grassSideColor,
                  grassSideTileId,
                  irisBlockMaterialId,
                  blockLight,
                  ColumnBox.YSegmentUtil.getSkyLight(segment),
                  ColumnBox.YSegmentUtil.isCovered(segment),
                  inputTransparent,
                  yMax,
                  yMax - 1,
                  (short)0,
                  waterloggedModelSet,
                  hasGrassOverlay
               );
               if (hasGrassOverlay) {
                  tryAddVerticalFaceWithSkyLightToBuilder(
                     builder,
                     direction,
                     x,
                     z,
                     horizontalBlockWidth,
                     grassOverlayColor,
                     grassOverlayTileId,
                     irisBlockMaterialId,
                     blockLight,
                     ColumnBox.YSegmentUtil.getSkyLight(segment),
                     ColumnBox.YSegmentUtil.isCovered(segment),
                     inputTransparent,
                     yMax,
                     yMax - 1,
                     (short)0,
                     waterloggedModelSet,
                     true
                  );
               }

               quadTopY--;
            }

            tryAddVerticalFaceWithSkyLightToBuilder(
               builder,
               direction,
               x,
               z,
               horizontalBlockWidth,
               color,
               tryGetTextureId(faceTileIdsByDirectionOrdinal, direction),
               irisBlockMaterialId,
               blockLight,
               ColumnBox.YSegmentUtil.getSkyLight(segment),
               ColumnBox.YSegmentUtil.isCovered(segment),
               inputTransparent,
               quadTopY,
               ColumnBox.YSegmentUtil.getStartY(segment),
               ColumnBox.YSegmentUtil.getEndY(segment) == yMax ? topDrops : 0,
               waterloggedModelSet,
               false
            );
         }
      } else {
         builder.addQuadAdj(
            direction,
            x,
            yMin,
            z,
            horizontalBlockWidth,
            ySize,
            color,
            tryGetTextureId(faceTileIdsByDirectionOrdinal, direction),
            irisBlockMaterialId,
            (byte)15,
            blockLight,
            topDrops,
            waterloggedModelSet,
            false
         );
      }
   }

   private static void tryAddVerticalFaceWithSkyLightToBuilder(
      LodQuadBuilder builder,
      EDhDirection direction,
      short x,
      short z,
      short horizontalWidth,
      int color,
      short faceTextureId,
      byte irisBlockMaterialId,
      byte blockLight,
      byte lastSkyLight,
      boolean covered,
      boolean inputTransparent,
      int quadTopY,
      int quadBottomY,
      short topDrops,
      @Nullable BlockRenderSet waterloggedModelSet,
      boolean cutOut
   ) {
      if (lastSkyLight >= 0) {
         if (!inputTransparent || !covered) {
            short height = (short)(quadTopY - quadBottomY);
            if (height > 0) {
               builder.addQuadAdj(
                  direction,
                  x,
                  (short)quadBottomY,
                  z,
                  horizontalWidth,
                  height,
                  color,
                  faceTextureId,
                  irisBlockMaterialId,
                  lastSkyLight,
                  blockLight,
                  topDrops,
                  waterloggedModelSet,
                  cutOut
               );
            }
         }
      }
   }

   private static short tryGetTextureId(short @Nullable [] faceTileIdsByDirectionOrdinal, EDhDirection direction) {
      return faceTileIdsByDirectionOrdinal == null ? 0 : faceTileIdsByDirectionOrdinal[direction.faceIndex];
   }

   private static int getFaceColor(int lodColor, int @Nullable [] faceColors, EDhDirection direction) {
      return faceColors != null && faceColors[direction.faceIndex] != 0
         ? ColorUtil.setAlpha(faceColors[direction.faceIndex], ColorUtil.getAlpha(lodColor))
         : lodColor;
   }

   private static boolean isSameTransparentBlock(long adjData, int dataPointColor, byte irisBlockMaterialId) {
      return RenderDataPointUtil.getBlockMaterialId(adjData) == irisBlockMaterialId
         && (irisBlockMaterialId == EDhApiBlockMaterial.WATER.index || RenderDataPointUtil.getColor(adjData) == dataPointColor);
   }

   private static class YSegmentUtil {
      private static final int HEIGHT_WIDTH = 16;
      private static final int SKY_LIGHT_WIDTH = 8;
      private static final int START_Y_MASK = (int)Math.pow(2.0, 16.0) - 1;
      private static final int END_Y_MASK = (int)Math.pow(2.0, 16.0) - 1;
      private static final int SKY_LIGHT_MASK = (int)Math.pow(2.0, 8.0) - 1;
      private static final int START_Y_OFFSET = 0;
      private static final int END_Y_OFFSET = 16;
      private static final int SKY_LIGHT_OFFSET = 32;
      private static final int COVERED_OFFSET = 40;

      public static long encode(short startY, short endY, byte skyLight, boolean covered) {
         long data = 0L;
         data |= (long)(startY & START_Y_MASK) << 0;
         data |= (long)(endY & END_Y_MASK) << 16;
         data |= (long)(skyLight & SKY_LIGHT_MASK) << 32;
         return data | (covered ? 1L : 0L) << 40;
      }

      public static short getStartY(long data) {
         return (short)(data >> 0 & START_Y_MASK);
      }

      public static short getEndY(long data) {
         return (short)(data >> 16 & END_Y_MASK);
      }

      public static byte getSkyLight(long data) {
         return (byte)(data >> 32 & SKY_LIGHT_MASK);
      }

      public static boolean isCovered(long data) {
         return (data >> 40 & 1L) != 0L;
      }
   }
}
