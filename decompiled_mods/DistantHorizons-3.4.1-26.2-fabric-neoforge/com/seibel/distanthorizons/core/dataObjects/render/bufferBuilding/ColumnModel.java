package com.seibel.distanthorizons.core.dataObjects.render.bufferBuilding;

import com.seibel.distanthorizons.api.enums.rendering.EDhApiTransparency;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.dataObjects.render.columnViews.ColumnRenderView;
import com.seibel.distanthorizons.core.dataObjects.render.textures.BlockRenderSet;
import com.seibel.distanthorizons.core.dataObjects.render.textures.DhBlockModelQuad;
import com.seibel.distanthorizons.core.enums.EDhDirection;
import com.seibel.distanthorizons.core.util.RenderDataPointUtil;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IClientLevelWrapper;
import com.seibel.distanthorizons.coreapi.util.ColorUtil;
import com.seibel.distanthorizons.coreapi.util.MathUtil;
import org.jetbrains.annotations.Nullable;

public class ColumnModel {
   private static final int SEED_X_MULTIPLIER = 3129871;
   private static final long SEED_Z_MULTIPLIER = 116129781L;
   private static final long SEED_SQUARED_MULTIPLIER = 42317861L;
   private static final long SEED_LINEAR_MULTIPLIER = 11L;
   private static final int SEED_SHIFT = 16;
   private static final int MODEL_OFFSET_MASK = 15;
   private static final float MODEL_OFFSET_STEPS = 15.0F;
   private static final int MODEL_OFFSET_Y_SHIFT = 4;
   private static final int MODEL_OFFSET_Z_SHIFT = 8;
   private static final float HORIZONTAL_MODEL_OFFSET_RANGE = 0.5F;

   static boolean hasFullFace(@Nullable BlockRenderSet set, EDhDirection side) {
      return set == null || set.modelQuads.length == 0 || set.blockState.isFaceFull(side) || set.blockState.isWaterlogged();
   }

   private static boolean neighborHidesSide(
      long neighbor, @Nullable BlockRenderSet neighborSet, BlockRenderSet modelSet, EDhDirection side, boolean transparencyEnabled
   ) {
      return RenderDataPointUtil.doesDataPointExist(neighbor)
         && (!transparencyEnabled || RenderDataPointUtil.getAlpha(neighbor) >= 255)
         && (hasFullFace(neighborSet, side.opposite()) || modelSet.isSideHiddenBy(neighborSet, side));
   }

   private static byte getSkyLightInFluid(byte topSkyLight, int fluidMaxY, int blockY) {
      int blocksBelowTop = fluidMaxY - 1 - blockY;
      return (byte)Math.max(topSkyLight - blocksBelowTop, 0);
   }

   private static void checkSide(
      EDhDirection side,
      short blockY,
      BlockRenderSet modelSet,
      short pointMinY,
      short pointMaxY,
      byte skyLight,
      long topData,
      long bottomData,
      @Nullable BlockRenderSet topSet,
      @Nullable BlockRenderSet bottomSet,
      ColumnRenderView[] adjColumnViews,
      AdjacentColumnSets adjColumnSets,
      boolean transparencyEnabled,
      boolean[] hiddenSides,
      byte[] sideLights
   ) {
      int faceIndex = side.faceIndex;
      EDhDirection neighborSide = side.opposite();
      if (side == EDhDirection.UP) {
         sideLights[faceIndex] = modelSet.blockState.isWaterlogged() ? getSkyLightInFluid(skyLight, pointMaxY, blockY) : skyLight;
         hiddenSides[faceIndex] = blockY + 1 < pointMaxY
            ? modelSet.blockState.isFaceFull(neighborSide) || modelSet.isSideHiddenBy(modelSet, side)
            : RenderDataPointUtil.getYMin(topData) == pointMaxY && neighborHidesSide(topData, topSet, modelSet, side, transparencyEnabled);
      } else if (side == EDhDirection.DOWN) {
         sideLights[faceIndex] = RenderDataPointUtil.doesDataPointExist(bottomData) ? RenderDataPointUtil.getLightSky(bottomData) : 0;
         hiddenSides[faceIndex] = blockY > pointMinY
            ? modelSet.blockState.isFaceFull(neighborSide) || modelSet.isSideHiddenBy(modelSet, side)
            : RenderDataPointUtil.getYMax(bottomData) == pointMinY && neighborHidesSide(bottomData, bottomSet, modelSet, side, transparencyEnabled);
      } else {
         ColumnRenderView adjColumn = adjColumnViews[side.compassIndex];

         for (int adjIndex = 0; adjIndex < adjColumn.size; adjIndex++) {
            long adjPoint = adjColumn.get(adjIndex);
            if (!RenderDataPointUtil.doesDataPointExist(adjPoint)) {
               break;
            }

            if (RenderDataPointUtil.getYMax(adjPoint) <= blockY) {
               hiddenSides[faceIndex] = false;
               sideLights[faceIndex] = RenderDataPointUtil.getLightSky(adjPoint);
               return;
            }

            if (RenderDataPointUtil.getYMin(adjPoint) <= blockY) {
               hiddenSides[faceIndex] = neighborHidesSide(adjPoint, adjColumnSets.getDataPointRenderSet(side, adjIndex), modelSet, side, transparencyEnabled);
               byte adjSkyLight = RenderDataPointUtil.getLightSky(adjPoint);
               if (RenderDataPointUtil.isFluid(adjPoint)) {
                  adjSkyLight = getSkyLightInFluid(adjSkyLight, RenderDataPointUtil.getYMax(adjPoint), blockY);
               }

               sideLights[faceIndex] = hiddenSides[faceIndex] ? 0 : adjSkyLight;
               return;
            }
         }

         hiddenSides[faceIndex] = false;
         sideLights[faceIndex] = 15;
      }
   }

   private static long getModelOffsetSeed(int blockX, int blockZ) {
      long seed = blockX * 3129871 ^ blockZ * 116129781L;
      seed = seed * seed * 42317861L + seed * 11L;
      return seed >> 16;
   }

   private static float getHorizontalModelOffset(long seed, float maxOffset) {
      float seedFraction = (float)(seed & 15L) / 15.0F;
      float offset = (seedFraction - 0.5F) * 0.5F;
      return MathUtil.clamp(-maxOffset, offset, maxOffset);
   }

   private static float getVerticalModelOffset(long seed, float maxOffset) {
      float seedFraction = (float)(seed >> 4 & 15L) / 15.0F;
      return (seedFraction - 1.0F) * maxOffset;
   }

   public static void addModelQuadsToBuilder(
      LodQuadBuilder quadBuilder,
      IClientLevelWrapper clientLevelWrapper,
      BlockRenderSet modelSet,
      boolean useTextures,
      boolean useQuadColors,
      short blockMinX,
      short blockMinY,
      short blockMinZ,
      short height,
      int worldBlockX,
      int worldBlockZ,
      int color,
      byte irisBlockMaterialId,
      byte skyLight,
      byte blockLight,
      long topData,
      long bottomData,
      @Nullable BlockRenderSet topSet,
      @Nullable BlockRenderSet bottomSet,
      ColumnRenderView[] adjColumnViews,
      AdjacentColumnSets adjColumnSets,
      boolean[] hiddenSides,
      byte[] sideLights
   ) {
      float saturationMultiplier = Config.Client.Advanced.Graphics.Quality.saturationMultiplier.get();
      float brightnessMultiplier = Config.Client.Advanced.Graphics.Quality.brightnessMultiplier.get();
      boolean transparencyEnabled = Config.Client.Advanced.Graphics.Quality.transparency.get() == EDhApiTransparency.COMPLETE;
      short pointMaxY = (short)(blockMinY + height);
      int unitsPerBlock = 256;
      long offsetSeed = getModelOffsetSeed(worldBlockX, worldBlockZ);
      float maxHorizontalOffset = modelSet.blockState.getMaxHorizontalModelOffset();
      float maxVerticalOffset = modelSet.blockState.getMaxVerticalModelOffset();
      int offsetX256 = Math.round(getHorizontalModelOffset(offsetSeed, maxHorizontalOffset) * unitsPerBlock);
      int offsetY256 = Math.round(getVerticalModelOffset(offsetSeed, maxVerticalOffset) * unitsPerBlock);
      int offsetZ256 = Math.round(getHorizontalModelOffset(offsetSeed >> 8, maxHorizontalOffset) * unitsPerBlock);

      for (short blockY = (short)(pointMaxY - 1); blockY >= blockMinY; blockY--) {
         for (EDhDirection side : EDhDirection.ALL) {
            checkSide(
               side,
               blockY,
               modelSet,
               blockMinY,
               pointMaxY,
               skyLight,
               topData,
               bottomData,
               topSet,
               bottomSet,
               adjColumnViews,
               adjColumnSets,
               transparencyEnabled,
               hiddenSides,
               sideLights
            );
         }

         byte brightestLight = 0;

         for (byte sideLight : sideLights) {
            brightestLight = (byte)Math.max(brightestLight, sideLight);
         }

         for (int quadIndex = 0; quadIndex < modelSet.modelQuads.length; quadIndex++) {
            DhBlockModelQuad modelQuad = modelSet.modelQuads[quadIndex];
            if (modelQuad.cullDirection == null || !hiddenSides[modelQuad.cullDirection.faceIndex]) {
               int quadColor = color;
               if (useQuadColors && modelSet.modelQuadColors[quadIndex] != 0) {
                  quadColor = ColumnRenderBufferBuilder.applyColorSettings(modelSet.modelQuadColors[quadIndex], saturationMultiplier, brightnessMultiplier);
                  quadColor = ColorUtil.setAlpha(quadColor, ColorUtil.getAlpha(color));
               }

               quadColor = ColorUtil.applyShade(quadColor, clientLevelWrapper.getShade(modelQuad.shadeDirection));
               short tileId = useTextures ? modelSet.modelQuadTileIds[quadIndex] : 0;
               byte quadSkyLight = modelQuad.cullDirection != null ? sideLights[modelQuad.cullDirection.faceIndex] : brightestLight;
               quadBuilder.addModelQuad(
                  modelQuad,
                  blockMinX,
                  blockY,
                  blockMinZ,
                  offsetX256,
                  offsetY256,
                  offsetZ256,
                  quadColor,
                  tileId,
                  irisBlockMaterialId,
                  quadSkyLight,
                  blockLight,
                  modelSet.isFlatNearSide
               );
            }
         }
      }
   }
}
