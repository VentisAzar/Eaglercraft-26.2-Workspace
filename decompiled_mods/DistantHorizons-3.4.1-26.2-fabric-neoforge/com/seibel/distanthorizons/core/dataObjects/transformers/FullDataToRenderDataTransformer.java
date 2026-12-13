package com.seibel.distanthorizons.core.dataObjects.transformers;

import com.seibel.distanthorizons.api.enums.config.EDhApiBlocksToAvoid;
import com.seibel.distanthorizons.api.enums.rendering.EDhApiBlockMaterial;
import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiWorldGenerationStep;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.AbstractDhApiRenderDefinition;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.dataObjects.fullData.FullDataPointIdMap;
import com.seibel.distanthorizons.core.dataObjects.fullData.sources.FullDataSourceV2;
import com.seibel.distanthorizons.core.dataObjects.render.ColumnRenderSource;
import com.seibel.distanthorizons.core.dataObjects.render.columnViews.ColumnRenderView;
import com.seibel.distanthorizons.core.dataObjects.render.textures.BlockRenderRegistry;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.enums.EDhDirection;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.pos.DhSectionPos;
import com.seibel.distanthorizons.core.pos.blockPos.DhBlockPosMutable;
import com.seibel.distanthorizons.core.util.FullDataPointUtil;
import com.seibel.distanthorizons.core.util.RenderDataPointReducingList;
import com.seibel.distanthorizons.core.util.RenderDataPointUtil;
import com.seibel.distanthorizons.core.util.objects.pooling.PhantomArrayList.PhantomArrayListCheckout;
import com.seibel.distanthorizons.core.util.objects.pooling.PhantomArrayList.PhantomArrayListPool;
import com.seibel.distanthorizons.core.wrapperInterfaces.IWrapperFactory;
import com.seibel.distanthorizons.core.wrapperInterfaces.block.IBlockStateWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IBiomeWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IClientLevelWrapper;
import com.seibel.distanthorizons.coreapi.util.BitShiftUtil;
import com.seibel.distanthorizons.coreapi.util.ColorUtil;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.HashSet;
import java.util.function.LongPredicate;
import org.jetbrains.annotations.Nullable;

public class FullDataToRenderDataTransformer {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final IWrapperFactory WRAPPER_FACTORY = SingletonInjector.INSTANCE.get(IWrapperFactory.class);
   private static final LongOpenHashSet BROKEN_POS_SET = new LongOpenHashSet();
   private static final PhantomArrayListPool ARRAY_LIST_POOL = new PhantomArrayListPool("Data Transformer");
   private static HashSet<IBlockStateWrapper> snowLayerBlockStates = null;

   @Nullable
   public static ColumnRenderSource transformFullDataToRenderSource(
      @Nullable FullDataSourceV2 fullDataSource,
      @Nullable IClientLevelWrapper levelWrapper,
      AbstractDhApiRenderDefinition renderDefinition,
      @Nullable EDhDirection adjDirection
   ) {
      if (fullDataSource == null) {
         return null;
      }

      if (levelWrapper == null) {
         return null;
      }

      try {
         return transformCompleteFullDataToColumnData(levelWrapper, renderDefinition, fullDataSource, adjDirection);
      } catch (InterruptedException e) {
         return null;
      }
   }

   private static ColumnRenderSource transformCompleteFullDataToColumnData(
      IClientLevelWrapper levelWrapper, AbstractDhApiRenderDefinition renderDefinition, FullDataSourceV2 fullDataSource, @Nullable EDhDirection adjDirection
   ) throws InterruptedException {
      long pos = fullDataSource.getPos();
      byte dataDetail = fullDataSource.getDataDetailLevel();
      int maxVertSliceCount = Config.Client.Advanced.Graphics.Quality.verticalQuality
         .get()
         .calculateMaxNumberOfVerticalSlicesAtDetailLevel(fullDataSource.getDataDetailLevel());
      ColumnRenderSource columnSource = ColumnRenderSource.createEmpty(pos, maxVertSliceCount, levelWrapper.getMinHeight(), renderDefinition, adjDirection);
      if (fullDataSource.isEmpty) {
         return columnSource;
      }

      columnSource.markNotEmpty();
      int baseX = DhSectionPos.getMinCornerBlockX(pos);
      int baseZ = DhSectionPos.getMinCornerBlockZ(pos);
      ColumnRenderView columnArrayView = ColumnRenderView.getPooled();

      try {
         PhantomArrayListCheckout phantomCheckout = ARRAY_LIST_POOL.checkoutLongArrays(2);

         try {
            ColumnRenderView tempExpandingColumnView = ColumnRenderView.getPooled();

            try {
               RenderDataPointReducingList reducingList = new RenderDataPointReducingList();

               try {
                  DhBlockPosMutable mutableBlockPos = new DhBlockPosMutable();

                  for (int x = columnSource.minX; x < columnSource.maxX; x++) {
                     for (int z = columnSource.minZ; z < columnSource.maxZ; z++) {
                        columnSource.populateColumnView(columnArrayView, x, z);
                        LongArrayList dataColumn = fullDataSource.getColumnAtRelPos(x, z);
                        if (fullDataSource.columnGenerationSteps.getByte(FullDataSourceV2.relativePosToIndex(x, z)) < EDhApiWorldGenerationStep.FEATURES.value) {
                           columnSource.disableModelsInColumn(x, z);
                        }

                        updateOrReplaceRenderDataViewColumnWithFullDataColumn(
                           levelWrapper,
                           renderDefinition,
                           fullDataSource,
                           baseX + BitShiftUtil.pow(x, dataDetail),
                           baseZ + BitShiftUtil.pow(z, dataDetail),
                           columnArrayView,
                           dataColumn,
                           columnSource,
                           x,
                           z,
                           phantomCheckout,
                           tempExpandingColumnView,
                           reducingList,
                           mutableBlockPos
                        );
                     }
                  }
               } catch (Throwable var23) {
                  try {
                     reducingList.close();
                  } catch (Throwable var22) {
                     var23.addSuppressed(var22);
                  }

                  throw var23;
               }

               reducingList.close();
            } catch (Throwable var24) {
               if (tempExpandingColumnView != null) {
                  try {
                     tempExpandingColumnView.close();
                  } catch (Throwable var21) {
                     var24.addSuppressed(var21);
                  }
               }

               throw var24;
            }

            if (tempExpandingColumnView != null) {
               tempExpandingColumnView.close();
            }
         } catch (Throwable var25) {
            if (phantomCheckout != null) {
               try {
                  phantomCheckout.close();
               } catch (Throwable var20) {
                  var25.addSuppressed(var20);
               }
            }

            throw var25;
         }

         if (phantomCheckout != null) {
            phantomCheckout.close();
         }
      } catch (Throwable var26) {
         if (columnArrayView != null) {
            try {
               columnArrayView.close();
            } catch (Throwable var19) {
               var26.addSuppressed(var19);
            }
         }

         throw var26;
      }

      if (columnArrayView != null) {
         columnArrayView.close();
      }

      return columnSource;
   }

   @Nullable
   private static IBlockStateWrapper getBlockAtY(FullDataSourceV2 fullDataSource, LongArrayList fullDataColumn, int blockY) {
      int low = 0;
      int high = fullDataColumn.size() - 1;

      while (low <= high) {
         int middle = low + high >>> 1;
         long fullData = fullDataColumn.getLong(middle);
         int bottomY = FullDataPointUtil.getBottomY(fullData);
         if (blockY < bottomY) {
            low = middle + 1;
         } else {
            if (blockY < bottomY + FullDataPointUtil.getHeight(fullData)) {
               try {
                  return fullDataSource.mapping.getBlockStateWrapper(FullDataPointUtil.getId(fullData));
               } catch (IndexOutOfBoundsException ignore) {
                  return null;
               }
            }

            high = middle - 1;
         }
      }

      return null;
   }

   private static int getSideSkyLight(FullDataSourceV2 fullDataSource, IBlockStateWrapper block, int blockX, int blockZ, int blockY) {
      int relX = blockX & 63;
      int relZ = blockZ & 63;
      int brightestLight = 0;

      for (EDhDirection direction : EDhDirection.CARDINAL_COMPASS) {
         if (!block.isFaceFull(direction)) {
            LongArrayList adjColumn = fullDataSource.tryGetColumnAtRelPos(relX + direction.normal.x, relZ + direction.normal.z);
            IBlockStateWrapper adjBlock = adjColumn != null ? getBlockAtY(fullDataSource, adjColumn, blockY) : null;
            if (adjBlock != null && adjBlock.getOpacity() == 0) {
               for (int i = 0; i < adjColumn.size(); i++) {
                  long adjData = adjColumn.getLong(i);
                  if (FullDataPointUtil.getBottomY(adjData) <= blockY) {
                     brightestLight = Math.max(brightestLight, FullDataPointUtil.getSkyLight(adjData) - 1);
                     break;
                  }
               }
            }
         }
      }

      return brightestLight;
   }

   private static void updateOrReplaceRenderDataViewColumnWithFullDataColumn(
      IClientLevelWrapper levelWrapper,
      AbstractDhApiRenderDefinition renderDefinition,
      FullDataSourceV2 fullDataSource,
      int blockX,
      int blockZ,
      ColumnRenderView columnArrayView,
      LongArrayList fullDataColumn,
      ColumnRenderSource columnSource,
      int sourceRelX,
      int sourceRelZ,
      PhantomArrayListCheckout phantomCheckout,
      ColumnRenderView tempExpandingColumnView,
      RenderDataPointReducingList reducingList,
      DhBlockPosMutable mutableBlockPos
   ) {
      if (fullDataColumn != null && fullDataColumn.size() != 0) {
         boolean modelsInThisColumn = BlockRenderRegistry.modelsDrawnAtDetailLevel(fullDataSource.getDataDetailLevel(), renderDefinition)
            && columnSource.columnDrawsModels(sourceRelX, sourceRelZ);
         int fullDataLength = fullDataColumn.size();
         if (fullDataLength <= columnArrayView.maxVerticalSliceCount) {
            setRenderColumnView(levelWrapper, modelsInThisColumn, fullDataSource, blockX, blockZ, columnArrayView, fullDataColumn, mutableBlockPos);
         } else {
            LongArrayList dataArrayList = phantomCheckout.getLongArray(0, fullDataLength);
            LongArrayList voidDataArrayList = phantomCheckout.getLongArray(1, fullDataLength);
            tempExpandingColumnView.populate(dataArrayList, voidDataArrayList, fullDataLength, 0, 0, fullDataLength);
            setRenderColumnView(levelWrapper, modelsInThisColumn, fullDataSource, blockX, blockZ, tempExpandingColumnView, fullDataColumn, mutableBlockPos);
            LongPredicate pointIsModel = renderData -> false;
            if (modelsInThisColumn) {
               pointIsModel = renderData -> {
                  IBlockStateWrapper block = getBlockAtY(fullDataSource, fullDataColumn, RenderDataPointUtil.getYMax(renderData) - 1);
                  return block != null && BlockRenderRegistry.usesModel(block);
               };
            }

            columnArrayView.changeVerticalSizeFrom(tempExpandingColumnView, reducingList, pointIsModel);
         }

         applyTopBlockData(levelWrapper, modelsInThisColumn, fullDataSource, columnArrayView, fullDataColumn, columnSource, sourceRelX, sourceRelZ);
      }
   }

   private static void applyTopBlockData(
      IClientLevelWrapper levelWrapper,
      boolean modelsInThisColumn,
      FullDataSourceV2 fullDataSource,
      ColumnRenderView renderColumnData,
      LongArrayList fullDataColumn,
      ColumnRenderSource columnSource,
      int sourceRelX,
      int sourceRelZ
   ) {
      for (int renderIndex = 0; renderIndex < renderColumnData.size; renderIndex++) {
         long renderData = renderColumnData.get(renderIndex);
         if (!RenderDataPointUtil.doesDataPointExist(renderData) || RenderDataPointUtil.hasZeroHeight(renderData)) {
            break;
         }

         int topBlockY = RenderDataPointUtil.getYMax(renderData) - 1;
         byte materialId = RenderDataPointUtil.getBlockMaterialId(renderData);
         short setId = 0;
         int fluidAmount = RenderDataPointUtil.isFluid(renderData) ? 8 : 0;
         boolean waterlogged = false;
         int fullIndex = 0;

         while (true) {
            if (fullIndex < fullDataColumn.size()) {
               long fullData = fullDataColumn.getLong(fullIndex);
               int bottomY = FullDataPointUtil.getBottomY(fullData);
               if (bottomY > topBlockY) {
                  fullIndex++;
                  continue;
               }

               if (topBlockY < bottomY + FullDataPointUtil.getHeight(fullData)) {
                  try {
                     IBlockStateWrapper block = fullDataSource.mapping.getBlockStateWrapper(FullDataPointUtil.getId(fullData));
                     if (materialId == EDhApiBlockMaterial.SNOW.index && block.getMaterialId() != materialId && fullIndex > 0) {
                        fullData = fullDataColumn.getLong(fullIndex - 1);
                        IBlockStateWrapper newBlock = fullDataSource.mapping.getBlockStateWrapper(FullDataPointUtil.getId(fullData));
                        if (!newBlock.isAir()) {
                           block = newBlock;
                        }
                     }

                     if (isReplacedWithWater(levelWrapper, modelsInThisColumn, fullDataSource, fullDataColumn, fullIndex)) {
                        block = WRAPPER_FACTORY.getWaterBlockStateWrapper(levelWrapper);
                     }

                     if (columnSource.hasSetIds()) {
                        setId = BlockRenderRegistry.INSTANCE.getOrRegisterBlockStateSetId(block, levelWrapper);
                     }

                     if (block.getFluidAmount() != 0) {
                        fluidAmount = block.getFluidAmount();
                     }

                     waterlogged = block.isWaterlogged() && !isDrawnAsModel(block, modelsInThisColumn);
                  } catch (IndexOutOfBoundsException var22) {
                  }
               }
            }

            columnSource.setDataPointAttributes(sourceRelX, sourceRelZ, renderIndex, setId, fluidAmount, waterlogged);
            break;
         }
      }
   }

   private static boolean isReplacedWithWater(
      IClientLevelWrapper levelWrapper, boolean modelsInThisColumn, FullDataSourceV2 fullDataSource, LongArrayList fullDataColumn, int fullDataIndex
   ) {
      try {
         IBlockStateWrapper block = fullDataSource.mapping.getBlockStateWrapper(FullDataPointUtil.getId(fullDataColumn.getLong(fullDataIndex)));
         if (isDrawnAsModel(block, modelsInThisColumn)) {
            return false;
         }

         if (!WRAPPER_FACTORY.getWaterSubsurfaceReplacementBlocks(levelWrapper).contains(block)) {
            return false;
         }

         if (fullDataIndex == 0) {
            return true;
         }

         IBlockStateWrapper blockAbove = fullDataSource.mapping.getBlockStateWrapper(FullDataPointUtil.getId(fullDataColumn.getLong(fullDataIndex - 1)));
         return blockAbove.isAir() || WRAPPER_FACTORY.getWaterSurfaceReplacementBlocks(levelWrapper).contains(blockAbove);
      } catch (IndexOutOfBoundsException ignore) {
         return false;
      }
   }

   private static boolean isDrawnAsModel(IBlockStateWrapper block, boolean modelsInThisColumn) {
      return modelsInThisColumn && BlockRenderRegistry.usesModel(block);
   }

   private static boolean canSeeBlockBelow(IBlockStateWrapper block, boolean modelsInThisColumn) {
      return isDrawnAsModel(block, modelsInThisColumn) && !block.isFaceFull(EDhDirection.DOWN);
   }

   private static boolean canMergeBlocks(IBlockStateWrapper block, IBlockStateWrapper lastBlock, boolean modelsInThisColumn) {
      return block == lastBlock ? true : !isDrawnAsModel(block, modelsInThisColumn) && !isDrawnAsModel(lastBlock, modelsInThisColumn);
   }

   private static void setRenderColumnView(
      IClientLevelWrapper levelWrapper,
      boolean modelsInThisColumn,
      FullDataSourceV2 fullDataSource,
      int blockX,
      int blockZ,
      ColumnRenderView renderColumnData,
      LongArrayList fullColumnData,
      DhBlockPosMutable mutableBlockPos
   ) {
      boolean ignoreNonCollidingBlocks = Config.Client.Advanced.Graphics.Culling.blocksToIgnore.get() == EDhApiBlocksToAvoid.NON_COLLIDING;
      boolean colorBelowWithAvoidedBlocks = Config.Client.Advanced.Graphics.Culling.tintWithAvoidedBlocks.get();
      ObjectOpenHashSet<IBlockStateWrapper> blockStatesToIgnore = WRAPPER_FACTORY.getRendererIgnoredBlocks(levelWrapper);
      ObjectOpenHashSet<IBlockStateWrapper> caveBlockStatesToIgnore = WRAPPER_FACTORY.getRendererIgnoredCaveBlocks(levelWrapper);
      ObjectOpenHashSet<IBlockStateWrapper> waterSurfaceReplacementBlocks = WRAPPER_FACTORY.getWaterSurfaceReplacementBlocks(levelWrapper);
      IBlockStateWrapper water = WRAPPER_FACTORY.getWaterBlockStateWrapper(levelWrapper);
      if (snowLayerBlockStates == null) {
         snowLayerBlockStates = new HashSet<>();
         String[] blockNames = new String[]{"minecraft:snow", "minecraft:snow_layer"};

         for (String blockName : blockNames) {
            for (int layers = 1; layers <= 3; layers++) {
               IBlockStateWrapper wrapper = WRAPPER_FACTORY.deserializeBlockStateWrapperOrGetDefault(blockName + "_STATE_{layers:" + layers + "}", levelWrapper);
               if (wrapper.getSerialString().contains("layers")) {
                  snowLayerBlockStates.add(wrapper);
               }
            }
         }
      }

      int caveCullingMaxY = Config.Client.Advanced.Graphics.Culling.caveCullingHeight.get() - levelWrapper.getMinHeight();
      boolean caveCullingEnabled = Config.Client.Advanced.Graphics.Culling.enableCaveCulling.get()
         && !levelWrapper.hasCeiling()
         && !levelWrapper.getDimensionType().isTheEnd();
      boolean isColumnVoid = true;
      int lastColor = 0;
      int lastBottom = -10000;
      IBlockStateWrapper lastBlock = null;
      boolean airAfterLastBlock = false;
      int colorToApplyToNextBlock = -1;
      int skylightToApplyToNextBlock = -1;
      int blocklightToApplyToNextBlock = -1;
      int renderDataIndex = 0;
      FullDataPointIdMap fullDataMapping = fullDataSource.mapping;
      mutableBlockPos.setX(blockX);
      mutableBlockPos.setZ(blockZ);

      for (int fullDataIndex = 0; fullDataIndex < fullColumnData.size(); fullDataIndex++) {
         long fullData = fullColumnData.getLong(fullDataIndex);
         int bottomY = FullDataPointUtil.getBottomY(fullData);
         int blockHeight = FullDataPointUtil.getHeight(fullData);
         int topY = bottomY + blockHeight;
         int id = FullDataPointUtil.getId(fullData);
         int blockLight = FullDataPointUtil.getBlockLight(fullData);
         int skyLight = FullDataPointUtil.getSkyLight(fullData);
         mutableBlockPos.setY(topY - 1 + levelWrapper.getMinHeight());

         IBiomeWrapper biome;
         IBlockStateWrapper block;
         try {
            biome = fullDataMapping.getBiomeWrapper(id);
            block = fullDataMapping.getBlockStateWrapper(id);
         } catch (IndexOutOfBoundsException e) {
            if (!BROKEN_POS_SET.contains(fullDataMapping.getPos())) {
               BROKEN_POS_SET.add(fullDataMapping.getPos());
               String levelId = levelWrapper.getDhIdentifier();
               LOGGER.warn(
                  "Unable to get data point with id ["
                     + id
                     + "] (Max possible ID: ["
                     + fullDataMapping.getMaxValidId()
                     + "]) for pos ["
                     + fullDataMapping.getPos()
                     + "] in level ["
                     + levelId
                     + "]. Error: ["
                     + e.getMessage()
                     + "]. Further errors for this position won't be logged."
               );
            }
            continue;
         }

         if (block.isAir()) {
            colorToApplyToNextBlock = -1;
            skylightToApplyToNextBlock = -1;
            blocklightToApplyToNextBlock = -1;
            airAfterLastBlock = true;
         }

         if (block.getMaterialId() == EDhApiBlockMaterial.WATER.index && lastBlock != null && lastBlock.isIceBlock() && !airAfterLastBlock) {
            block = lastBlock;
         }

         int replacedBlockColor = 0;
         if (isReplacedWithWater(levelWrapper, modelsInThisColumn, fullDataSource, fullColumnData, fullDataIndex)) {
            replacedBlockColor = levelWrapper.getBlockColor(mutableBlockPos, biome, fullDataSource, block);
            block = water;
         }

         boolean ignoreBlock = blockStatesToIgnore.contains(block);
         boolean caveBlock = caveBlockStatesToIgnore.contains(block);
         if (!caveBlock && block.isSolid() && !block.isLiquid() && block.getOpacity() >= 16 && !isDrawnAsModel(block, modelsInThisColumn)) {
            if (ignoreBlock) {
               skylightToApplyToNextBlock = skyLight;
               continue;
            }
         } else {
            if (caveCullingEnabled
               && skyLight == 0
               && topY < caveCullingMaxY
               && renderDataIndex != 0
               && fullDataIndex != 0
               && fullDataIndex + 1 < fullColumnData.size()) {
               long nextFullData = fullColumnData.getLong(fullDataIndex + 1);
               int nextSkyLight = FullDataPointUtil.getSkyLight(nextFullData);
               if (nextSkyLight == 0 && ColorUtil.getAlpha(lastColor) == 255 && !isDrawnAsModel(lastBlock, modelsInThisColumn)) {
                  long columnData = renderColumnData.get(renderDataIndex - 1);
                  columnData = RenderDataPointUtil.setYMin(columnData, bottomY);
                  renderColumnData.set(renderDataIndex - 1, columnData);
               }
               continue;
            }

            if (ignoreBlock) {
               if (fullDataIndex == fullColumnData.size() - 1) {
                  setVoidAir(renderColumnData, renderDataIndex, bottomY, blockHeight, skyLight, blockLight);
               }
               continue;
            }
         }

         boolean drawnAsModel = isDrawnAsModel(block, modelsInThisColumn);
         boolean ignoreNonSolidBlock = ignoreNonCollidingBlocks && !block.isSolid() && !block.isLiquid() && block.getOpacity() != 16 && !drawnAsModel;
         boolean isSnowLayer = snowLayerBlockStates.contains(block) && !drawnAsModel;
         boolean isWaterSurfaceReplacement = waterSurfaceReplacementBlocks.contains(block) && !drawnAsModel;
         if (isSnowLayer || isWaterSurfaceReplacement) {
            int surfaceBlockColor = 0;
            if (isWaterSurfaceReplacement) {
               surfaceBlockColor = levelWrapper.getBlockColor(mutableBlockPos, biome, fullDataSource, block);
               block = WRAPPER_FACTORY.getWaterBlockStateWrapper(levelWrapper);
            }

            if (--blockHeight == 0) {
               ignoreNonSolidBlock = true;
               if (isSnowLayer) {
                  int snowColor = levelWrapper.getBlockColor(mutableBlockPos, biome, fullDataSource, block);
                  colorToApplyToNextBlock = ColorUtil.setAlpha(snowColor, 255);
               } else {
                  int waterColor = levelWrapper.getBlockColor(mutableBlockPos, biome, fullDataSource, block);
                  colorToApplyToNextBlock = tintWaterColor(waterColor, surfaceBlockColor);
               }
            }
         }

         if (ignoreNonSolidBlock) {
            int ignoredColor = levelWrapper.getBlockColor(mutableBlockPos, biome, fullDataSource, block);
            int ignoredAlpha = ColorUtil.getAlpha(ignoredColor);
            if (colorBelowWithAvoidedBlocks && !isWaterSurfaceReplacement && ignoredAlpha != 0) {
               colorToApplyToNextBlock = ColorUtil.setAlpha(ignoredColor, 255);
            }

            if (ignoredAlpha != 0) {
               skylightToApplyToNextBlock = skyLight;
               blocklightToApplyToNextBlock = blockLight;
            }

            if (fullDataIndex == fullColumnData.size() - 1) {
               setVoidAir(renderColumnData, renderDataIndex, bottomY, blockHeight, skyLight, blockLight);
            }
         } else {
            int color;
            if (colorToApplyToNextBlock != -1) {
               color = colorToApplyToNextBlock;
               colorToApplyToNextBlock = -1;
               if (skylightToApplyToNextBlock != -1) {
                  skyLight = skylightToApplyToNextBlock;
                  skylightToApplyToNextBlock = -1;
               }

               if (blocklightToApplyToNextBlock != -1) {
                  blockLight = blocklightToApplyToNextBlock;
                  blocklightToApplyToNextBlock = -1;
               }
            } else {
               IBlockStateWrapper colorBlock = drawnAsModel && block.isWaterlogged() ? water : block;
               color = levelWrapper.getBlockColor(mutableBlockPos, biome, fullDataSource, colorBlock);
               if (replacedBlockColor != 0) {
                  color = tintWaterColor(color, replacedBlockColor);
               }

               if (skylightToApplyToNextBlock != -1) {
                  skyLight = skylightToApplyToNextBlock;
                  skylightToApplyToNextBlock = -1;
               }

               if (blocklightToApplyToNextBlock != -1) {
                  blockLight = blocklightToApplyToNextBlock;
                  blocklightToApplyToNextBlock = -1;
               }
            }

            if (skyLight == 0 && isDrawnAsModel(block, modelsInThisColumn)) {
               skyLight = getSideSkyLight(fullDataSource, block, blockX, blockZ, topY - 1);
            }

            if (color == lastColor && bottomY + blockHeight == lastBottom && renderDataIndex > 0 && canMergeBlocks(block, lastBlock, modelsInThisColumn)) {
               long columnData = renderColumnData.get(renderDataIndex - 1);
               columnData = RenderDataPointUtil.setYMin(columnData, bottomY);
               renderColumnData.set(renderDataIndex - 1, columnData);
            } else {
               isColumnVoid = false;
               long columnData = RenderDataPointUtil.createDataPoint(bottomY + blockHeight, bottomY, color, skyLight, blockLight, block.getMaterialId());
               renderColumnData.set(renderDataIndex, columnData);
               renderDataIndex++;
            }

            lastBottom = bottomY;
            lastColor = color;
            lastBlock = block;
            airAfterLastBlock = false;
            if (canSeeBlockBelow(block, modelsInThisColumn)) {
               skylightToApplyToNextBlock = skyLight;
               blocklightToApplyToNextBlock = blockLight;
            }
         }
      }

      if (isColumnVoid) {
         renderColumnData.set(0, 0L);
      }
   }

   private static int tintWaterColor(int waterColor, int blockColor) {
      return ColorUtil.getAlpha(blockColor) == 0
         ? waterColor
         : ColorUtil.argbToInt(
            ColorUtil.getAlpha(waterColor),
            (ColorUtil.getRed(blockColor) + ColorUtil.getRed(waterColor)) / 2,
            (ColorUtil.getGreen(blockColor) + ColorUtil.getGreen(waterColor)) / 2,
            (ColorUtil.getBlue(blockColor) + ColorUtil.getBlue(waterColor)) / 2
         );
   }

   private static void setVoidAir(ColumnRenderView renderColumnData, int renderDataIndex, int bottomY, int blockHeight, int skyLight, int blockLight) {
      long lastDatapoint = 0L;
      if (renderDataIndex > 0) {
         lastDatapoint = renderColumnData.get(renderDataIndex - 1);
      }

      int maxY = bottomY + blockHeight;
      if (lastDatapoint != 0L) {
         maxY = RenderDataPointUtil.getYMin(lastDatapoint);
      }

      long columnData = RenderDataPointUtil.createDataPoint(maxY, 0, ColorUtil.INVISIBLE, skyLight, blockLight, EDhApiBlockMaterial.AIR.index);
      renderColumnData.setVoid(columnData);
   }
}
