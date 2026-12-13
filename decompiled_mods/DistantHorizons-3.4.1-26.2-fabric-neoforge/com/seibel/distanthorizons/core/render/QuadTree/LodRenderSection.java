package com.seibel.distanthorizons.core.render.QuadTree;

import com.seibel.distanthorizons.api.enums.rendering.EDhApiTerrainVertexFormat;
import com.seibel.distanthorizons.api.enums.rendering.EDhApiTransparency;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.AbstractDhApiRenderDefinition;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiDebugWireframeRenderer;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.dataObjects.fullData.sources.FullDataSourceV2;
import com.seibel.distanthorizons.core.dataObjects.render.ColumnRenderSource;
import com.seibel.distanthorizons.core.dataObjects.render.bufferBuilding.ColumnRenderBufferBuilder;
import com.seibel.distanthorizons.core.dataObjects.render.bufferBuilding.LodBufferContainer;
import com.seibel.distanthorizons.core.dataObjects.render.bufferBuilding.LodQuadBuilder;
import com.seibel.distanthorizons.core.dataObjects.render.columnViews.ColumnRenderView;
import com.seibel.distanthorizons.core.dataObjects.transformers.FullDataToRenderDataTransformer;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.enums.EDhDirection;
import com.seibel.distanthorizons.core.file.fullDatafile.V2.FullDataSourceProviderV2;
import com.seibel.distanthorizons.core.level.IDhClientLevel;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.pos.DhSectionPos;
import com.seibel.distanthorizons.core.pos.blockPos.DhBlockPos2D;
import com.seibel.distanthorizons.core.render.renderer.DebugWireframeHandler;
import com.seibel.distanthorizons.core.render.renderer.IDebugRenderable;
import com.seibel.distanthorizons.core.util.ExceptionUtil;
import com.seibel.distanthorizons.core.util.LodUtil;
import com.seibel.distanthorizons.core.util.RenderDataPointUtil;
import com.seibel.distanthorizons.core.util.objects.pooling.PhantomArrayList.PhantomArrayListCheckout;
import com.seibel.distanthorizons.core.util.threading.PriorityTaskPicker;
import com.seibel.distanthorizons.core.util.threading.ThreadPoolUtil;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftClientWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IClientLevelWrapper;
import com.seibel.distanthorizons.coreapi.DependencyInjection.OverrideInjector;
import java.awt.Color;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicReference;
import javax.annotation.WillNotClose;
import org.jetbrains.annotations.Nullable;

public class LodRenderSection implements IDebugRenderable, AutoCloseable {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final IMinecraftClientWrapper MC = SingletonInjector.INSTANCE.get(IMinecraftClientWrapper.class);
   private static final DebugWireframeHandler DEBUG_RENDERER = SingletonInjector.INSTANCE.get(DebugWireframeHandler.class);
   public final long pos;
   private final IDhClientLevel clientLevel;
   private final IClientLevelWrapper clientLevelWrapper;
   @WillNotClose
   private final FullDataSourceProviderV2 fullDataSourceProvider;
   private final LodQuadTree quadTree;
   private boolean renderingEnabled = false;
   public volatile boolean renderDataDirty = false;
   public boolean queuedMissingSectionsForRetrieval = false;
   public volatile LodBufferContainer renderBufferContainer;
   private final AtomicReference<CompletableFuture<Void>> getAndBuildRenderDataFutureRef = new AtomicReference<>(null);
   private Runnable getAndBuildRenderDataRunnable = null;

   public LodRenderSection(long pos, LodQuadTree quadTree, IDhClientLevel clientLevel, FullDataSourceProviderV2 fullDataSourceProvider) {
      this.pos = pos;
      this.quadTree = quadTree;
      this.clientLevel = clientLevel;
      this.clientLevelWrapper = clientLevel.getClientLevelWrapper();
      this.fullDataSourceProvider = fullDataSourceProvider;
      DEBUG_RENDERER.register(this, Config.Client.Advanced.Debugging.DebugWireframe.showRenderSectionStatus);
   }

   public synchronized boolean uploadRenderDataToGpuAsync() {
      if (this.getAndBuildRenderDataFutureRef.get() != null) {
         return false;
      }

      PriorityTaskPicker.Executor executor = ThreadPoolUtil.getRenderLoadingExecutor();
      if (executor != null && !executor.isTerminated()) {
         CompletableFuture<Void> future = new CompletableFuture<>();
         future.handle((voidObj, throwable) -> {
            this.getAndBuildRenderDataFutureRef.compareAndSet(future, null);
            this.getAndBuildRenderDataRunnable = null;
            return null;
         });

         try {
            if (!this.getAndBuildRenderDataFutureRef.compareAndSet(null, future)) {
               CompletableFuture<Void> oldFuture = this.getAndBuildRenderDataFutureRef.get();
               LodUtil.assertTrue(oldFuture != null, "Concurrency error");
               return true;
            } else {
               this.getAndBuildRenderDataRunnable = () -> {
                  try {
                     LodQuadBuilder lodQuadBuilder = this.getAndBuildRenderData();

                     label53: {
                        try {
                           if (lodQuadBuilder == null) {
                              future.complete(null);
                              break label53;
                           }

                           PhantomArrayListCheckout opaqueCheckout = LodQuadBuilder.ARRAY_LIST_POOL.checkoutByteBuffers(3);
                           PhantomArrayListCheckout transparentCheckout = LodQuadBuilder.ARRAY_LIST_POOL.checkoutByteBuffers(3);
                           PhantomArrayListCheckout withoutSsaoCheckout = LodQuadBuilder.ARRAY_LIST_POOL.checkoutByteBuffers(3);
                           ArrayList<ByteBuffer> opaqueBuffers = lodQuadBuilder.makeOpaqueVertexBuffers(opaqueCheckout);
                           ArrayList<ByteBuffer> transparentBuffers = lodQuadBuilder.makeTransparentVertexBuffers(transparentCheckout);
                           ArrayList<ByteBuffer> withoutSsaoBuffers = lodQuadBuilder.makeWithoutSsaoVertexBuffers(withoutSsaoCheckout);
                           this.uploadToGpuAsync(future, opaqueBuffers, transparentBuffers, withoutSsaoBuffers, lodQuadBuilder.getVertexFormat()).join();
                           opaqueCheckout.close();
                           transparentCheckout.close();
                           withoutSsaoCheckout.close();
                           future.complete(null);
                        } catch (Throwable t$) {
                           if (lodQuadBuilder != null) {
                              try {
                                 lodQuadBuilder.close();
                              } catch (Throwable x2) {
                                 t$.addSuppressed(x2);
                              }
                           }

                           throw t$;
                        }

                        if (lodQuadBuilder != null) {
                           lodQuadBuilder.close();
                        }

                        return;
                     }

                     if (lodQuadBuilder != null) {
                        lodQuadBuilder.close();
                     }
                  } catch (Exception e) {
                     LOGGER.error(
                        "Unexpected issue creating render data for pos: [" + DhSectionPos.toString(this.pos) + "], error: [" + e.getMessage() + "].", e
                     );
                     future.completeExceptionally(e);
                  }
               };
               executor.execute(this.getAndBuildRenderDataRunnable);
               return true;
            }
         } catch (RejectedExecutionException ignore) {
            future.complete(null);
            return false;
         }
      } else {
         return false;
      }
   }

   @Nullable
   private synchronized LodQuadBuilder getAndBuildRenderData() {
      AbstractDhApiRenderDefinition renderDefinition = OverrideInjector.INSTANCE.get(AbstractDhApiRenderDefinition.class);

      try {
         ColumnRenderSource thisRenderSource = this.getRenderSourceForPos(this.pos, null, renderDefinition);

         label239: {
            Object var37;
            label240: {
               LodQuadBuilder var16;
               try {
                  if (thisRenderSource == null) {
                     var37 = null;
                     break label240;
                  }

                  boolean enableTransparency = Config.Client.Advanced.Graphics.Quality.transparency.get() == EDhApiTransparency.COMPLETE;
                  LodQuadBuilder lodQuadBuilder = LodQuadBuilder.getBuilder(enableTransparency, this.clientLevelWrapper, renderDefinition);

                  try {
                     ColumnRenderSource northRenderSource = this.getRenderSourceForPos(this.pos, EDhDirection.NORTH, renderDefinition);

                     try {
                        ColumnRenderSource southRenderSource = this.getRenderSourceForPos(this.pos, EDhDirection.SOUTH, renderDefinition);

                        try {
                           ColumnRenderSource eastRenderSource = this.getRenderSourceForPos(this.pos, EDhDirection.EAST, renderDefinition);

                           try {
                              ColumnRenderSource westRenderSource = this.getRenderSourceForPos(this.pos, EDhDirection.WEST, renderDefinition);

                              try {
                                 ColumnRenderSource northWestRenderSource = this.getDiagonalRenderSource(
                                    thisRenderSource, EDhDirection.NORTH, EDhDirection.WEST, renderDefinition
                                 );

                                 try {
                                    ColumnRenderSource northEastRenderSource = this.getDiagonalRenderSource(
                                       thisRenderSource, EDhDirection.NORTH, EDhDirection.EAST, renderDefinition
                                    );

                                    try {
                                       ColumnRenderSource southWestRenderSource = this.getDiagonalRenderSource(
                                          thisRenderSource, EDhDirection.SOUTH, EDhDirection.WEST, renderDefinition
                                       );

                                       try {
                                          ColumnRenderSource southEastRenderSource = this.getDiagonalRenderSource(
                                             thisRenderSource, EDhDirection.SOUTH, EDhDirection.EAST, renderDefinition
                                          );

                                          try {
                                             ColumnRenderSource[] adjacentRenderSections = new ColumnRenderSource[EDhDirection.CARDINAL_COMPASS.length];
                                             adjacentRenderSections[EDhDirection.NORTH.compassIndex] = northRenderSource;
                                             adjacentRenderSections[EDhDirection.SOUTH.compassIndex] = southRenderSource;
                                             adjacentRenderSections[EDhDirection.EAST.compassIndex] = eastRenderSource;
                                             adjacentRenderSections[EDhDirection.WEST.compassIndex] = westRenderSource;
                                             boolean[] adjIsSameDetailLevel = new boolean[EDhDirection.CARDINAL_COMPASS.length];
                                             adjIsSameDetailLevel[EDhDirection.NORTH.compassIndex] = this.isAdjacentPosSameDetailLevel(EDhDirection.NORTH);
                                             adjIsSameDetailLevel[EDhDirection.SOUTH.compassIndex] = this.isAdjacentPosSameDetailLevel(EDhDirection.SOUTH);
                                             adjIsSameDetailLevel[EDhDirection.EAST.compassIndex] = this.isAdjacentPosSameDetailLevel(EDhDirection.EAST);
                                             adjIsSameDetailLevel[EDhDirection.WEST.compassIndex] = this.isAdjacentPosSameDetailLevel(EDhDirection.WEST);
                                             ColumnRenderSource[][] diagonalRenderSections = new ColumnRenderSource[][]{
                                                {northWestRenderSource, southWestRenderSource}, {northEastRenderSource, southEastRenderSource}
                                             };
                                             ColumnRenderBufferBuilder.makeLodRenderData(
                                                lodQuadBuilder,
                                                thisRenderSource,
                                                this.clientLevelWrapper,
                                                renderDefinition,
                                                adjacentRenderSections,
                                                diagonalRenderSections,
                                                adjIsSameDetailLevel
                                             );
                                             var16 = lodQuadBuilder;
                                          } catch (Throwable var26) {
                                             if (southEastRenderSource != null) {
                                                try {
                                                   southEastRenderSource.close();
                                                } catch (Throwable var25) {
                                                   var26.addSuppressed(var25);
                                                }
                                             }

                                             throw var26;
                                          }

                                          if (southEastRenderSource != null) {
                                             southEastRenderSource.close();
                                          }
                                       } catch (Throwable var27) {
                                          if (southWestRenderSource != null) {
                                             try {
                                                southWestRenderSource.close();
                                             } catch (Throwable var24) {
                                                var27.addSuppressed(var24);
                                             }
                                          }

                                          throw var27;
                                       }

                                       if (southWestRenderSource != null) {
                                          southWestRenderSource.close();
                                       }
                                    } catch (Throwable var28) {
                                       if (northEastRenderSource != null) {
                                          try {
                                             northEastRenderSource.close();
                                          } catch (Throwable var23) {
                                             var28.addSuppressed(var23);
                                          }
                                       }

                                       throw var28;
                                    }

                                    if (northEastRenderSource != null) {
                                       northEastRenderSource.close();
                                    }
                                 } catch (Throwable var29) {
                                    if (northWestRenderSource != null) {
                                       try {
                                          northWestRenderSource.close();
                                       } catch (Throwable var22) {
                                          var29.addSuppressed(var22);
                                       }
                                    }

                                    throw var29;
                                 }

                                 if (northWestRenderSource != null) {
                                    northWestRenderSource.close();
                                 }
                              } catch (Throwable var30) {
                                 if (westRenderSource != null) {
                                    try {
                                       westRenderSource.close();
                                    } catch (Throwable var21) {
                                       var30.addSuppressed(var21);
                                    }
                                 }

                                 throw var30;
                              }

                              if (westRenderSource != null) {
                                 westRenderSource.close();
                              }
                           } catch (Throwable var31) {
                              if (eastRenderSource != null) {
                                 try {
                                    eastRenderSource.close();
                                 } catch (Throwable var20) {
                                    var31.addSuppressed(var20);
                                 }
                              }

                              throw var31;
                           }

                           if (eastRenderSource != null) {
                              eastRenderSource.close();
                           }
                        } catch (Throwable var32) {
                           if (southRenderSource != null) {
                              try {
                                 southRenderSource.close();
                              } catch (Throwable var19) {
                                 var32.addSuppressed(var19);
                              }
                           }

                           throw var32;
                        }

                        if (southRenderSource != null) {
                           southRenderSource.close();
                        }
                     } catch (Throwable var33) {
                        if (northRenderSource != null) {
                           try {
                              northRenderSource.close();
                           } catch (Throwable var18) {
                              var33.addSuppressed(var18);
                           }
                        }

                        throw var33;
                     }

                     if (northRenderSource != null) {
                        northRenderSource.close();
                     }
                  } catch (Exception e) {
                     LOGGER.error(
                        "Unexpected error while loading LodRenderSection ["
                           + DhSectionPos.toString(this.pos)
                           + "] adjacent data, Error: ["
                           + e.getMessage()
                           + "].",
                        e
                     );
                     break label239;
                  }
               } catch (Throwable var35) {
                  if (thisRenderSource != null) {
                     try {
                        thisRenderSource.close();
                     } catch (Throwable var17) {
                        var35.addSuppressed(var17);
                     }
                  }

                  throw var35;
               }

               if (thisRenderSource != null) {
                  thisRenderSource.close();
               }

               return var16;
            }

            if (thisRenderSource != null) {
               thisRenderSource.close();
            }

            return (LodQuadBuilder)var37;
         }

         if (thisRenderSource != null) {
            thisRenderSource.close();
         }
      } catch (Exception e) {
         LOGGER.error("Unexpected error while loading LodRenderSection [" + DhSectionPos.toString(this.pos) + "], Error: [" + e.getMessage() + "].", e);
      }

      return null;
   }

   private ColumnRenderSource getRenderSourceForPos(long pos, @Nullable EDhDirection direction, AbstractDhApiRenderDefinition renderDefinition) {
      if (direction != null) {
         pos = DhSectionPos.getAdjacentPos(pos, direction);
      }

      long finalPos = pos;
      EDhDirection adjDirection = direction == null ? null : direction.opposite();

      try {
         FullDataSourceV2 fullDataSource = direction == null
            ? this.fullDataSourceProvider.get(finalPos)
            : this.fullDataSourceProvider.getAdjForDirection(finalPos, adjDirection);

         ColumnRenderSource var10;
         try {
            ColumnRenderSource columnRenderSource = FullDataToRenderDataTransformer.transformFullDataToRenderSource(
               fullDataSource, this.clientLevelWrapper, renderDefinition, adjDirection
            );
            var10 = columnRenderSource;
         } catch (Throwable var12) {
            if (fullDataSource != null) {
               try {
                  fullDataSource.close();
               } catch (Throwable var11) {
                  var12.addSuppressed(var11);
               }
            }

            throw var12;
         }

         if (fullDataSource != null) {
            fullDataSource.close();
         }

         return var10;
      } catch (Exception e) {
         LOGGER.error("Unexpected issue creating render data for pos: [" + DhSectionPos.toString(finalPos) + "], error: [" + e.getMessage() + "].", e);
         return null;
      }
   }

   private ColumnRenderSource getDiagonalRenderSource(
      ColumnRenderSource thisRenderSource, EDhDirection northOrSouth, EDhDirection eastOrWest, AbstractDhApiRenderDefinition renderDefinition
   ) {
      if (DhSectionPos.getDetailLevel(this.pos) != 6) {
         return null;
      }

      int cornerX = eastOrWest == EDhDirection.WEST ? 0 : 63;
      int cornerZ = northOrSouth == EDhDirection.NORTH ? 0 : 63;
      if (!hasFluid(thisRenderSource, cornerX, cornerZ)) {
         return null;
      }

      long northOrSouthPos = DhSectionPos.getAdjacentPos(this.pos, northOrSouth);
      return this.getRenderSourceForPos(northOrSouthPos, eastOrWest, renderDefinition);
   }

   private static boolean hasFluid(ColumnRenderSource renderSource, int relX, int relZ) {
      ColumnRenderView columnView = ColumnRenderView.getPooled();

      boolean var7;
      label55: {
         try {
            renderSource.populateColumnView(columnView, relX, relZ);

            for (int i = 0; i < columnView.size; i++) {
               long dataPoint = columnView.get(i);
               if (!RenderDataPointUtil.doesDataPointExist(dataPoint) || RenderDataPointUtil.hasZeroHeight(dataPoint)) {
                  break;
               }

               if (RenderDataPointUtil.isFluid(dataPoint)) {
                  var7 = true;
                  break label55;
               }
            }
         } catch (Throwable var9) {
            if (columnView != null) {
               try {
                  columnView.close();
               } catch (Throwable var8) {
                  var9.addSuppressed(var8);
               }
            }

            throw var9;
         }

         if (columnView != null) {
            columnView.close();
         }

         return false;
      }

      if (columnView != null) {
         columnView.close();
      }

      return var7;
   }

   private boolean isAdjacentPosSameDetailLevel(EDhDirection direction) {
      long adjPos = DhSectionPos.getAdjacentPos(this.pos, direction);
      byte detailLevel = this.quadTree.calcExpectedDetailLevel(new DhBlockPos2D(MC.getPlayerBlockPos()), adjPos);
      detailLevel = (byte)(detailLevel + 6);
      return detailLevel == DhSectionPos.getDetailLevel(this.pos);
   }

   private synchronized CompletableFuture<LodBufferContainer> uploadToGpuAsync(
      CompletableFuture<Void> parentFuture,
      ArrayList<ByteBuffer> opaqueBuffers,
      ArrayList<ByteBuffer> transparentBuffers,
      ArrayList<ByteBuffer> withoutSsaoBuffers,
      EDhApiTerrainVertexFormat vertexFormat
   ) {
      CompletableFuture<LodBufferContainer> uploadFuture = LodBufferContainer.tryMakeAndUploadBuffersAsync(
         this.pos, this.clientLevelWrapper, opaqueBuffers, transparentBuffers, withoutSsaoBuffers, vertexFormat
      );
      uploadFuture.whenComplete((bufferContainer, e) -> {
         try {
            if (e != null) {
               if (!ExceptionUtil.isShutdownException(e)) {
                  LOGGER.error("Unexpected issue uploading buffers for pos: [" + DhSectionPos.toString(this.pos) + "], error: [" + e.getMessage() + "].", e);
               }

               if (bufferContainer != null) {
                  bufferContainer.close();
               }

               return;
            }

            if (parentFuture.isCancelled() || bufferContainer.isIncompatibleWith(OverrideInjector.INSTANCE.get(AbstractDhApiRenderDefinition.class))) {
               bufferContainer.close();
               this.renderDataDirty = true;
               return;
            }

            LodBufferContainer oldContainer = this.renderBufferContainer;
            this.renderBufferContainer = bufferContainer.buffersUploaded ? bufferContainer : null;
            if (oldContainer != null) {
               oldContainer.close();
            }

            this.renderDataDirty = false;
         } catch (Exception finishEx) {
            LOGGER.error("Unexpected buffer finish exception: [" + finishEx.getMessage() + "]", finishEx);
         }
      });
      return uploadFuture;
   }

   public boolean canRender() {
      return this.renderBufferContainer != null;
   }

   public boolean gpuUploadComplete() {
      return this.renderBufferContainer != null && !this.renderDataDirty;
   }

   public boolean getRenderingEnabled() {
      return this.renderingEnabled;
   }

   public void setRenderingEnabled(boolean enabled) {
      this.renderingEnabled = enabled;
   }

   public boolean gpuUploadInProgress() {
      return this.getAndBuildRenderDataFutureRef.get() != null;
   }

   @Override
   public void debugRender(IDhApiDebugWireframeRenderer renderer) {
      Color color = Color.red;
      if (!this.renderingEnabled) {
         if (this.getAndBuildRenderDataFutureRef.get() != null) {
            color = Color.yellow;
         } else if (this.canRender()) {
            return;
         }

         int levelMinY = this.clientLevelWrapper.getMinHeight();
         int levelMaxY = this.clientLevelWrapper.getMaxHeight();
         int levelHeightRange = levelMaxY - levelMinY;
         int maxY = levelMaxY - levelHeightRange / 2;
         renderer.renderBox(new DebugWireframeHandler.Box(this.pos, levelMinY, maxY, 0.01F, color));
      }
   }

   @Override
   public String toString() {
      return "pos=["
         + DhSectionPos.toString(this.pos)
         + "] enabled=["
         + this.getRenderingEnabled()
         + "] canRender=["
         + this.canRender()
         + "] uploading=["
         + this.gpuUploadInProgress()
         + "] ";
   }

   @Override
   public void close() {
      DEBUG_RENDERER.unregister(this, Config.Client.Advanced.Debugging.DebugWireframe.showRenderSectionStatus);
      if (Config.Client.Advanced.Debugging.DebugWireframe.showRenderSectionStatus.get()) {
         DEBUG_RENDERER.makeParticle(
            new DebugWireframeHandler.BoxParticle(new DebugWireframeHandler.Box(this.pos, 128.0F, 156.0F, 0.09F, Color.RED.darker()), 0.5, 32.0F)
         );
      }

      CompletableFuture<Void> buildFuture = this.getAndBuildRenderDataFutureRef.get();
      if (buildFuture != null) {
         PriorityTaskPicker.Executor renderLoaderExecutor = ThreadPoolUtil.getRenderLoadingExecutor();
         if (renderLoaderExecutor != null && !renderLoaderExecutor.isTerminated()) {
            Runnable runnable = this.getAndBuildRenderDataRunnable;
            if (runnable != null) {
               renderLoaderExecutor.remove(runnable);
            }
         }

         buildFuture.cancel(true);
      }

      this.setRenderingEnabled(false);
      LodBufferContainer oldContainer = this.renderBufferContainer;
      this.renderBufferContainer = null;
      if (oldContainer != null) {
         oldContainer.close();
      }
   }
}
