package com.seibel.distanthorizons.core.dataObjects.render.bufferBuilding;

import com.seibel.distanthorizons.api.enums.rendering.EDhApiBlockMaterial;
import com.seibel.distanthorizons.api.enums.rendering.EDhApiDebugRendering;
import com.seibel.distanthorizons.api.enums.rendering.EDhApiTerrainVertexFormat;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.AbstractDhApiRenderDefinition;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.dataObjects.render.ColumnRenderSource;
import com.seibel.distanthorizons.core.dataObjects.render.columnViews.ColumnRenderView;
import com.seibel.distanthorizons.core.dataObjects.render.textures.BlockRenderRegistry;
import com.seibel.distanthorizons.core.dataObjects.render.textures.BlockRenderSet;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.enums.EDhDirection;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.pos.DhSectionPos;
import com.seibel.distanthorizons.core.util.LodUtil;
import com.seibel.distanthorizons.core.util.RenderDataPointUtil;
import com.seibel.distanthorizons.core.util.objects.pooling.PhantomArrayList.PhantomArrayListCheckout;
import com.seibel.distanthorizons.core.util.objects.pooling.PhantomArrayList.PhantomArrayListPool;
import com.seibel.distanthorizons.core.wrapperInterfaces.IWrapperFactory;
import com.seibel.distanthorizons.core.wrapperInterfaces.block.IBlockStateWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IClientLevelWrapper;
import com.seibel.distanthorizons.coreapi.util.ColorUtil;
import org.jetbrains.annotations.Nullable;

public class ColumnRenderBufferBuilder {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final IWrapperFactory WRAPPER_FACTORY = SingletonInjector.INSTANCE.get(IWrapperFactory.class);
   public static final PhantomArrayListPool ARRAY_LIST_POOL = new PhantomArrayListPool("Column Buffer Builder");

   @Nullable
   private static BlockRenderSet[] getSetsByPaletteIndex(ColumnRenderSource renderSource) {
      if (!renderSource.hasSetIds()) {
         return null;
      }

      BlockRenderSet[] setsByPaletteIndex = new BlockRenderSet[renderSource.getPaletteSize()];

      for (int paletteIndex = 0; paletteIndex < setsByPaletteIndex.length; paletteIndex++) {
         setsByPaletteIndex[paletteIndex] = BlockRenderRegistry.INSTANCE.getRenderSet(renderSource.getPaletteSetId(paletteIndex));
      }

      return setsByPaletteIndex;
   }

   @Nullable
   static BlockRenderSet getDataPointRenderSet(BlockRenderSet @Nullable [] setsByPaletteIndex, ColumnRenderSource renderSource, int relX, int relZ, int index) {
      if (setsByPaletteIndex == null) {
         return null;
      }

      int paletteIndex = renderSource.getDataPointPaletteIndex(relX, relZ, index);
      return paletteIndex < setsByPaletteIndex.length ? setsByPaletteIndex[paletteIndex] : null;
   }

   public static void makeLodRenderData(
      LodQuadBuilder quadBuilder,
      ColumnRenderSource renderSource,
      IClientLevelWrapper clientLevelWrapper,
      AbstractDhApiRenderDefinition renderDefinition,
      ColumnRenderSource[] adjRegions,
      ColumnRenderSource[][] diagonalRegions,
      boolean[] isSameDetailLevel
   ) {
      boolean columnBuilderDebugEnabled = Config.Client.Advanced.Debugging.ColumnBuilderDebugging.columnBuilderDebugEnable.get();
      if (columnBuilderDebugEnabled) {
         if (DhSectionPos.getDetailLevel(renderSource.pos) != Config.Client.Advanced.Debugging.ColumnBuilderDebugging.columnBuilderDebugDetailLevel.get()
            || DhSectionPos.getX(renderSource.pos) != Config.Client.Advanced.Debugging.ColumnBuilderDebugging.columnBuilderDebugXPos.get()
            || DhSectionPos.getZ(renderSource.pos) != Config.Client.Advanced.Debugging.ColumnBuilderDebugging.columnBuilderDebugZPos.get()) {
            return;
         }

         boolean lowerFluidSurfaces = false;
      }

      boolean lowerFluidSurfaces = quadBuilder.getVertexFormat() == EDhApiTerrainVertexFormat.POS_META_COLOR_MATERIAL_NORMAL_TEXTURE_OFFSET;
      boolean drawModels = BlockRenderRegistry.modelsDrawnAtDetailLevel(renderSource.getDataDetailLevel(), renderDefinition);
      PhantomArrayListCheckout phantomArrayCheckout = ARRAY_LIST_POOL.checkoutLongArrays(1);

      try {
         ColumnRenderView columnRenderData = ColumnRenderView.getPooled();

         try {
            ColumnRenderView northAdjView = ColumnRenderView.getPooled();

            try {
               ColumnRenderView southAdjView = ColumnRenderView.getPooled();

               try {
                  ColumnRenderView eastAdjView = ColumnRenderView.getPooled();

                  try {
                     ColumnRenderView westAdjView = ColumnRenderView.getPooled();

                     try {
                        ColumnRenderView fluidNeighborView = ColumnRenderView.getPooled();

                        try {
                           ColumnRenderView[] adjColumnViews = new ColumnRenderView[EDhDirection.CARDINAL_COMPASS.length];
                           adjColumnViews[EDhDirection.NORTH.compassIndex] = northAdjView;
                           adjColumnViews[EDhDirection.SOUTH.compassIndex] = southAdjView;
                           adjColumnViews[EDhDirection.EAST.compassIndex] = eastAdjView;
                           adjColumnViews[EDhDirection.WEST.compassIndex] = westAdjView;
                           short[] flowingFaceTileIds = new short[EDhDirection.ALL.length];
                           int[] adjustedFaceColors = new int[EDhDirection.ALL.length];
                           boolean[] hiddenModelSides = new boolean[EDhDirection.ALL.length];
                           byte[] modelSideLights = new byte[EDhDirection.ALL.length];
                           BlockRenderSet[] setsByPaletteIndex = getSetsByPaletteIndex(renderSource);
                           IBlockStateWrapper water = WRAPPER_FACTORY.getWaterBlockStateWrapper(clientLevelWrapper);
                           short waterSetId = BlockRenderRegistry.INSTANCE.getOrRegisterBlockStateSetId(water, clientLevelWrapper);
                           BlockRenderSet waterSet = BlockRenderRegistry.INSTANCE.getRenderSet(waterSetId);
                           byte thisDetailLevel = renderSource.getDataDetailLevel();
                           int sectionMinBlockX = DhSectionPos.getMinCornerBlockX(renderSource.pos);
                           int sectionMinBlockZ = DhSectionPos.getMinCornerBlockZ(renderSource.pos);
                           BlockRenderSet[][] adjSectionSets = new BlockRenderSet[EDhDirection.CARDINAL_COMPASS.length][];

                           for (EDhDirection direction : EDhDirection.CARDINAL_COMPASS) {
                              ColumnRenderSource adjRegion = adjRegions[direction.compassIndex];
                              if (drawModels && adjRegion != null && adjRegion.getDataDetailLevel() == thisDetailLevel) {
                                 adjSectionSets[direction.compassIndex] = getSetsByPaletteIndex(adjRegion);
                              }
                           }

                           AdjacentColumnSets adjColumnSets = new AdjacentColumnSets();

                           for (int relX = 0; relX < 64; relX++) {
                              for (int relZ = 0; relZ < 64; relZ++) {
                                 renderSource.populateColumnView(columnRenderData, relX, relZ);
                                 if (columnRenderData.size != 0
                                    && RenderDataPointUtil.doesDataPointExist(columnRenderData.get(0))
                                    && !RenderDataPointUtil.hasZeroHeight(columnRenderData.get(0))) {
                                    if (columnBuilderDebugEnabled) {
                                       int wantedX = Config.Client.Advanced.Debugging.ColumnBuilderDebugging.columnBuilderDebugXRow.get();
                                       if (wantedX >= 0 && relX != wantedX) {
                                          continue;
                                       }

                                       int wantedZ = Config.Client.Advanced.Debugging.ColumnBuilderDebugging.columnBuilderDebugZRow.get();
                                       if (wantedZ >= 0 && relZ != wantedZ) {
                                          continue;
                                       }
                                    }

                                    adjColumnViews[EDhDirection.NORTH.compassIndex].clear();
                                    adjColumnViews[EDhDirection.SOUTH.compassIndex].clear();
                                    adjColumnViews[EDhDirection.EAST.compassIndex].clear();
                                    adjColumnViews[EDhDirection.WEST.compassIndex].clear();

                                    for (EDhDirection direction : EDhDirection.CARDINAL_COMPASS) {
                                       adjColumnSets.clear(direction);

                                       try {
                                          int xAdj = relX + direction.normal.x;
                                          int zAdj = relZ + direction.normal.z;
                                          boolean isCrossRenderSourceBoundary = xAdj < 0 || xAdj >= 64 || zAdj < 0 || zAdj >= 64;
                                          ColumnRenderSource adjRenderSource;
                                          byte adjDetailLevel;
                                          if (!isCrossRenderSourceBoundary) {
                                             adjRenderSource = renderSource;
                                             adjDetailLevel = thisDetailLevel;
                                          } else {
                                             adjRenderSource = adjRegions[direction.compassIndex];
                                             if (adjRenderSource == null) {
                                                continue;
                                             }

                                             adjDetailLevel = adjRenderSource.getDataDetailLevel();
                                             if (adjDetailLevel == thisDetailLevel) {
                                                if (xAdj < 0) {
                                                   xAdj += 64;
                                                }

                                                if (xAdj >= 64) {
                                                   xAdj -= 64;
                                                }

                                                if (zAdj < 0) {
                                                   zAdj += 64;
                                                }

                                                if (zAdj >= 64) {
                                                   zAdj -= 64;
                                                }
                                             }
                                          }

                                          boolean expectedDetailLevels = adjDetailLevel == thisDetailLevel || adjDetailLevel > thisDetailLevel;
                                          if (!expectedDetailLevels) {
                                             LodUtil.assertNotReach(
                                                "Mismatch between adjacent detail level ["
                                                   + adjDetailLevel
                                                   + "] and this render source's detail level ["
                                                   + thisDetailLevel
                                                   + "]. Detail levels should be adj >= this."
                                             );
                                          }

                                          adjRenderSource.populateColumnView(adjColumnViews[direction.compassIndex], xAdj, zAdj);
                                          if (drawModels && adjDetailLevel == thisDetailLevel && adjRenderSource.columnDrawsModels(xAdj, zAdj)) {
                                             BlockRenderSet[] adjSets = isCrossRenderSourceBoundary
                                                ? adjSectionSets[direction.compassIndex]
                                                : setsByPaletteIndex;
                                             adjColumnSets.set(direction, adjRenderSource, adjSets, xAdj, zAdj);
                                          }
                                       } catch (RuntimeException e) {
                                          LOGGER.warn(
                                             "Failed to get adj data for relative pos: ["
                                                + thisDetailLevel
                                                + ":"
                                                + relX
                                                + ","
                                                + relZ
                                                + "] at ["
                                                + direction
                                                + "], Error: ["
                                                + e.getMessage()
                                                + "].",
                                             e
                                          );
                                       }
                                    }

                                    boolean modelsInThisColumn = drawModels && renderSource.columnDrawsModels(relX, relZ);

                                    for (int i = 0; i < columnRenderData.size; i++) {
                                       if (Config.Client.Advanced.Debugging.ColumnBuilderDebugging.columnBuilderDebugEnable.get()) {
                                          int wantedColumnIndex = Config.Client.Advanced.Debugging.ColumnBuilderDebugging.columnBuilderDebugColumnIndex.get();
                                          if (wantedColumnIndex >= 0 && i != wantedColumnIndex) {
                                             continue;
                                          }
                                       }

                                       long data = columnRenderData.get(i);
                                       if (RenderDataPointUtil.hasZeroHeight(data) || !RenderDataPointUtil.doesDataPointExist(data)) {
                                          break;
                                       }

                                       long topDataPoint = i - 1 >= 0 ? columnRenderData.get(i - 1) : 0L;
                                       long bottomDataPoint = i + 1 < columnRenderData.size ? columnRenderData.get(i + 1) : columnRenderData.getVoid();
                                       if (bottomDataPoint == 0L) {
                                          bottomDataPoint = columnRenderData.getVoid();
                                       }

                                       BlockRenderSet renderSet = getDataPointRenderSet(setsByPaletteIndex, renderSource, relX, relZ, i);
                                       BlockRenderSet modelSet = null;
                                       if (modelsInThisColumn && renderSet != null && renderSet.modelQuads.length != 0) {
                                          modelSet = renderSet;
                                       }

                                       BlockRenderSet faceSet = modelSet != null && modelSet.blockState.isWaterlogged() ? waterSet : renderSet;
                                       short[] faceTileIdsByDirectionOrdinal = null;
                                       int[] faceColors = null;
                                       if (faceSet != null && renderSource.usesTextures()) {
                                          faceTileIdsByDirectionOrdinal = faceSet.faceTileIds;
                                          faceColors = faceSet.faceColors;
                                       }

                                       BlockRenderSet topSet = null;
                                       BlockRenderSet bottomSet = null;
                                       if (modelsInThisColumn) {
                                          topSet = i > 0 ? getDataPointRenderSet(setsByPaletteIndex, renderSource, relX, relZ, i - 1) : null;
                                          boolean bottomIsInColumn = i + 1 < columnRenderData.size && columnRenderData.get(i + 1) != 0L;
                                          bottomSet = bottomIsInColumn ? getDataPointRenderSet(setsByPaletteIndex, renderSource, relX, relZ, i + 1) : null;
                                       }

                                       short topDrops = FluidSurfaceUtil.createNoDrop();
                                       if (lowerFluidSurfaces && RenderDataPointUtil.isFluid(data)) {
                                          topDrops = FluidSurfaceUtil.createCornerDrop(
                                             columnRenderData, i, renderSource, adjRegions, diagonalRegions, relX, relZ, fluidNeighborView
                                          );
                                       }

                                       EDhDirection flowDirection = FluidSurfaceUtil.getFlowDirection(topDrops);
                                       if (flowDirection != null && faceTileIdsByDirectionOrdinal != null && faceTileIdsByDirectionOrdinal.length > 6) {
                                          System.arraycopy(faceTileIdsByDirectionOrdinal, 0, flowingFaceTileIds, 0, flowingFaceTileIds.length);
                                          flowingFaceTileIds[EDhDirection.UP.faceIndex] = faceTileIdsByDirectionOrdinal[6 + flowDirection.compassIndex];
                                          faceTileIdsByDirectionOrdinal = flowingFaceTileIds;
                                       }

                                       addRenderDataPointToBuilder(
                                          clientLevelWrapper,
                                          phantomArrayCheckout,
                                          data,
                                          topDataPoint,
                                          bottomDataPoint,
                                          adjColumnViews,
                                          isSameDetailLevel,
                                          faceTileIdsByDirectionOrdinal,
                                          faceColors,
                                          adjustedFaceColors,
                                          hiddenModelSides,
                                          modelSideLights,
                                          thisDetailLevel,
                                          relX,
                                          relZ,
                                          sectionMinBlockX,
                                          sectionMinBlockZ,
                                          quadBuilder,
                                          topDrops,
                                          modelSet,
                                          renderSource.usesTextures(),
                                          topSet,
                                          bottomSet,
                                          adjColumnSets
                                       );
                                    }
                                 }
                              }
                           }
                        } catch (Throwable var58) {
                           if (fluidNeighborView != null) {
                              try {
                                 fluidNeighborView.close();
                              } catch (Throwable var56) {
                                 var58.addSuppressed(var56);
                              }
                           }

                           throw var58;
                        }

                        if (fluidNeighborView != null) {
                           fluidNeighborView.close();
                        }
                     } catch (Throwable var59) {
                        if (westAdjView != null) {
                           try {
                              westAdjView.close();
                           } catch (Throwable var55) {
                              var59.addSuppressed(var55);
                           }
                        }

                        throw var59;
                     }

                     if (westAdjView != null) {
                        westAdjView.close();
                     }
                  } catch (Throwable var60) {
                     if (eastAdjView != null) {
                        try {
                           eastAdjView.close();
                        } catch (Throwable var54) {
                           var60.addSuppressed(var54);
                        }
                     }

                     throw var60;
                  }

                  if (eastAdjView != null) {
                     eastAdjView.close();
                  }
               } catch (Throwable var61) {
                  if (southAdjView != null) {
                     try {
                        southAdjView.close();
                     } catch (Throwable var53) {
                        var61.addSuppressed(var53);
                     }
                  }

                  throw var61;
               }

               if (southAdjView != null) {
                  southAdjView.close();
               }
            } catch (Throwable var62) {
               if (northAdjView != null) {
                  try {
                     northAdjView.close();
                  } catch (Throwable var52) {
                     var62.addSuppressed(var52);
                  }
               }

               throw var62;
            }

            if (northAdjView != null) {
               northAdjView.close();
            }
         } catch (Throwable var63) {
            if (columnRenderData != null) {
               try {
                  columnRenderData.close();
               } catch (Throwable var51) {
                  var63.addSuppressed(var51);
               }
            }

            throw var63;
         }

         if (columnRenderData != null) {
            columnRenderData.close();
         }
      } catch (Throwable var64) {
         if (phantomArrayCheckout != null) {
            try {
               phantomArrayCheckout.close();
            } catch (Throwable var50) {
               var64.addSuppressed(var50);
            }
         }

         throw var64;
      }

      if (phantomArrayCheckout != null) {
         phantomArrayCheckout.close();
      }

      quadBuilder.mergeQuads();
   }

   private static void addRenderDataPointToBuilder(
      IClientLevelWrapper clientLevelWrapper,
      PhantomArrayListCheckout phantomArrayCheckout,
      long renderData,
      long topRenderData,
      long bottomRenderData,
      ColumnRenderView[] adjColumnViews,
      boolean[] isSameDetailLevel,
      short @Nullable [] faceTileIdsByDirectionOrdinal,
      int @Nullable [] faceColors,
      int[] adjustedFaceColors,
      boolean[] hiddenModelSides,
      byte[] modelSideLights,
      byte detailLevel,
      int renderSourceOffsetPosX,
      int renderSourceOffsetPosZ,
      int sectionMinBlockX,
      int sectionMinBlockZ,
      LodQuadBuilder quadBuilder,
      short topDrops,
      @Nullable BlockRenderSet modelSet,
      boolean useTextures,
      @Nullable BlockRenderSet topSet,
      @Nullable BlockRenderSet bottomSet,
      AdjacentColumnSets adjColumnSets
   ) {
      long sectionPos = DhSectionPos.encode(detailLevel, renderSourceOffsetPosX, renderSourceOffsetPosZ);
      short blockWidth = (short)DhSectionPos.getDetailLevelWidthInBlocks(detailLevel);
      short blockMinX = (short)DhSectionPos.getMinCornerBlockX(sectionPos);
      short blockMinY = RenderDataPointUtil.getYMin(renderData);
      short blockMinZ = (short)DhSectionPos.getMinCornerBlockZ(sectionPos);
      short blockMaxY = (short)(RenderDataPointUtil.getYMax(renderData) - blockMinY);
      if (blockMaxY != 0) {
         if (blockMaxY < 0) {
            throw new IllegalArgumentException("Negative y size for the renderDataPoint! Data: [" + RenderDataPointUtil.toString(renderData) + "].");
         }

         byte blockMaterialId = RenderDataPointUtil.getBlockMaterialId(renderData);
         int[] finalFaceColors = null;
         boolean fullBright = false;
         EDhApiDebugRendering debugging = Config.Client.Advanced.Debugging.debugRenderingColors.get();
         int color;
         switch (debugging) {
            case OFF:
               float saturationMultiplier = Config.Client.Advanced.Graphics.Quality.saturationMultiplier.get();
               float brightnessMultiplier = Config.Client.Advanced.Graphics.Quality.brightnessMultiplier.get();
               color = applyColorSettings(RenderDataPointUtil.getColor(renderData), saturationMultiplier, brightnessMultiplier);
               if (faceColors != null && blockMaterialId != EDhApiBlockMaterial.GRASS.index) {
                  for (int faceIndex = 0; faceIndex < faceColors.length; faceIndex++) {
                     adjustedFaceColors[faceIndex] = faceColors[faceIndex] == 0
                        ? 0
                        : applyColorSettings(faceColors[faceIndex], saturationMultiplier, brightnessMultiplier);
                  }

                  finalFaceColors = adjustedFaceColors;
               }
               break;
            case SHOW_DETAIL:
               color = LodUtil.DEBUG_DETAIL_LEVEL_COLORS[detailLevel];
               fullBright = true;
               break;
            case SHOW_BLOCK_MATERIAL:
               switch (EDhApiBlockMaterial.getFromIndex(blockMaterialId)) {
                  case UNKNOWN:
                  case AIR:
                     color = ColorUtil.HOT_PINK;
                     break;
                  case LEAVES:
                     color = ColorUtil.DARK_GREEN;
                     break;
                  case STONE:
                     color = ColorUtil.GRAY;
                     break;
                  case WOOD:
                     color = ColorUtil.BROWN;
                     break;
                  case METAL:
                     color = ColorUtil.DARK_GRAY;
                     break;
                  case DIRT:
                     color = ColorUtil.LIGHT_BROWN;
                     break;
                  case LAVA:
                     color = ColorUtil.ORANGE;
                     break;
                  case DEEPSLATE:
                     color = ColorUtil.BLACK;
                     break;
                  case SNOW:
                     color = ColorUtil.WHITE;
                     break;
                  case SAND:
                     color = ColorUtil.TAN;
                     break;
                  case TERRACOTTA:
                     color = ColorUtil.DARK_ORANGE;
                     break;
                  case NETHER_STONE:
                     color = ColorUtil.DARK_RED;
                     break;
                  case WATER:
                     color = ColorUtil.BLUE;
                     break;
                  case GRASS:
                     color = ColorUtil.GREEN;
                     break;
                  case ILLUMINATED:
                     color = ColorUtil.YELLOW;
                     break;
                  default:
                     color = ColorUtil.CYAN;
               }

               fullBright = true;
               break;
            case SHOW_OVERLAPPING_QUADS:
               color = ColorUtil.WHITE;
               fullBright = true;
               break;
            default:
               throw new IllegalArgumentException("Unknown debug mode: " + debugging);
         }

         if (modelSet != null) {
            boolean waterlogged = modelSet.blockState.isWaterlogged();
            int modelColor = waterlogged ? ColorUtil.setAlpha(color, 255) : color;
            ColumnModel.addModelQuadsToBuilder(
               quadBuilder,
               clientLevelWrapper,
               modelSet,
               useTextures,
               debugging == EDhApiDebugRendering.OFF,
               blockMinX,
               blockMinY,
               blockMinZ,
               blockMaxY,
               sectionMinBlockX + blockMinX,
               sectionMinBlockZ + blockMinZ,
               modelColor,
               blockMaterialId,
               RenderDataPointUtil.getLightSky(renderData),
               fullBright ? 15 : RenderDataPointUtil.getLightBlock(renderData),
               topRenderData,
               bottomRenderData,
               topSet,
               bottomSet,
               adjColumnViews,
               adjColumnSets,
               hiddenModelSides,
               modelSideLights
            );
            if (!waterlogged) {
               return;
            }
         }

         ColumnBox.addBoxQuadsToBuilder(
            quadBuilder,
            phantomArrayCheckout,
            clientLevelWrapper,
            blockWidth,
            blockMaxY,
            blockMinX,
            blockMinY,
            blockMinZ,
            color,
            RenderDataPointUtil.getColor(renderData),
            blockMaterialId,
            RenderDataPointUtil.getLightSky(renderData),
            fullBright ? 15 : RenderDataPointUtil.getLightBlock(renderData),
            topRenderData,
            bottomRenderData,
            adjColumnViews,
            isSameDetailLevel,
            topSet,
            bottomSet,
            adjColumnSets,
            faceTileIdsByDirectionOrdinal,
            finalFaceColors,
            topDrops,
            modelSet
         );
      }
   }

   static int applyColorSettings(int color, float saturationMultiplier, float brightnessMultiplier) {
      if (saturationMultiplier == 1.0 && brightnessMultiplier == 1.0) {
         return color;
      }

      float[] ahsv = ColorUtil.argbToAhsv(color);
      return ColorUtil.ahsvToArgb(ahsv[0], ahsv[1], ahsv[2] * saturationMultiplier, ahsv[3] * brightnessMultiplier);
   }
}
