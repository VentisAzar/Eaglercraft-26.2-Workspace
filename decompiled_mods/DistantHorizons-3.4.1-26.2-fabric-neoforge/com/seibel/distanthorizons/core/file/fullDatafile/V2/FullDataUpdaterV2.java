package com.seibel.distanthorizons.core.file.fullDatafile.V2;

import com.seibel.distanthorizons.api.enums.config.EDhApiDataCompressionMode;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiDebugWireframeRenderer;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.dataObjects.fullData.sources.FullDataSourceV2;
import com.seibel.distanthorizons.core.file.fullDatafile.IDataSourceUpdateListenerFunc;
import com.seibel.distanthorizons.core.generation.DhLightingEngine;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.pos.DhSectionPos;
import com.seibel.distanthorizons.core.render.renderer.DebugWireframeHandler;
import com.seibel.distanthorizons.core.render.renderer.IDebugRenderable;
import com.seibel.distanthorizons.core.sql.dto.FullDataSourceV2DTO;
import com.seibel.distanthorizons.core.util.threading.PositionalLockProvider;
import com.seibel.distanthorizons.core.util.threading.ThreadPoolUtil;
import java.awt.Color;
import java.io.IOException;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.AbstractExecutorService;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;
import org.jetbrains.annotations.NotNull;

public class FullDataUpdaterV2 implements IDebugRenderable, AutoCloseable {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   protected final PositionalLockProvider updateLockProvider = new PositionalLockProvider();
   public final Set<Long> lockedPosSet = ConcurrentHashMap.newKeySet();
   private final ConcurrentHashMap<Long, AtomicInteger> queuedUpdateCountsByPos = new ConcurrentHashMap<>();
   private final Set<IDataSourceUpdateListenerFunc<FullDataSourceV2>> dateSourceUpdateListenerSet = Collections.newSetFromMap(new ConcurrentHashMap<>());
   private final String levelId;
   private final AtomicBoolean isShutdownRef = new AtomicBoolean(false);
   private final FullDataSourceProviderV2 provider;

   public FullDataUpdaterV2(FullDataSourceProviderV2 provider, String levelId) {
      this.provider = provider;
      this.levelId = levelId;
   }

   public CompletableFuture<Void> updateDataSourceAsync(@NotNull FullDataSourceV2 inputDataSource) {
      if (this.isShutdownRef.get()) {
         return CompletableFuture.completedFuture(null);
      }

      AbstractExecutorService executor = ThreadPoolUtil.getChunkToLodBuilderExecutor();
      if (executor != null && !executor.isTerminated()) {
         try {
            this.markUpdateStart(inputDataSource.getPos());
            return CompletableFuture.runAsync(
               () -> {
                  try {
                     this.updateDataSource(inputDataSource);
                  } catch (Exception e) {
                     LOGGER.error(
                        "Unexpected error in async data source update at pos: ["
                           + DhSectionPos.toString(inputDataSource.getPos())
                           + "], error: ["
                           + e.getMessage()
                           + "].",
                        e
                     );
                  } finally {
                     this.markUpdateEnd(inputDataSource.getPos());
                  }
               },
               executor
            );
         } catch (RejectedExecutionException ignore) {
            this.markUpdateEnd(inputDataSource.getPos());
            return CompletableFuture.completedFuture(null);
         }
      } else {
         return CompletableFuture.completedFuture(null);
      }
   }

   public void updateDataSource(@NotNull FullDataSourceV2 inputData) {
      if (!this.isShutdownRef.get()) {
         long updatePos = inputData.getPos();
         ReentrantLock updateLock = this.updateLockProvider.getLock(updatePos);

         try {
            updateLock.lock();
            this.lockedPosSet.add(updatePos);
            FullDataSourceV2 recipientDataSource = this.provider.get(updatePos);

            try {
               if (recipientDataSource != null) {
                  boolean dataModified = recipientDataSource.updateFromDataSource(inputData);
                  if (dataModified) {
                     if (DhSectionPos.getDetailLevel(updatePos) == 6) {
                        DhLightingEngine.INSTANCE.bakeDataSourceSkyLight(recipientDataSource, this.provider.levelWrapper.hasSkyLight() ? 15 : 0);
                     }

                     FullDataSourceV2DTO dto = this.createDtoFromDataSource(recipientDataSource);

                     try {
                        if (dto != null) {
                           this.provider.repo.save(dto);
                        }
                     } catch (Throwable var19) {
                        if (dto != null) {
                           try {
                              dto.close();
                           } catch (Throwable var18) {
                              var19.addSuppressed(var18);
                           }
                        }

                        throw var19;
                     }

                     if (dto != null) {
                        dto.close();
                     }

                     for (IDataSourceUpdateListenerFunc<FullDataSourceV2> listener : this.dateSourceUpdateListenerSet) {
                        if (listener != null) {
                           listener.OnDataSourceUpdated(recipientDataSource);
                        }
                     }
                  }
               }
            } catch (Throwable var20) {
               if (recipientDataSource != null) {
                  try {
                     recipientDataSource.close();
                  } catch (Throwable var17) {
                     var20.addSuppressed(var17);
                  }
               }

               throw var20;
            }

            if (recipientDataSource != null) {
               recipientDataSource.close();
            }
         } catch (Exception e) {
            LOGGER.error("Error updating pos [" + DhSectionPos.toString(updatePos) + "], error: " + e.getMessage(), e);
         } finally {
            updateLock.unlock();
            this.lockedPosSet.remove(updatePos);
         }
      }
   }

   private FullDataSourceV2DTO createDtoFromDataSource(FullDataSourceV2 dataSource) {
      try {
         EDhApiDataCompressionMode compressionModeEnum = Config.Common.LodBuilding.dataCompression.get();
         return FullDataSourceV2DTO.CreateFromDataSource(dataSource, compressionModeEnum);
      } catch (IOException e) {
         LOGGER.warn("Unable to create DTO, error: [" + e.getMessage() + "].", e);
         return null;
      }
   }

   public void addDataSourceUpdateListener(IDataSourceUpdateListenerFunc<FullDataSourceV2> listener) {
      this.dateSourceUpdateListenerSet.add(listener);
   }

   public void removeDataSourceUpdateListener(IDataSourceUpdateListenerFunc<FullDataSourceV2> listener) {
      this.dateSourceUpdateListenerSet.remove(listener);
   }

   private void markUpdateStart(long dataSourcePos) {
      this.queuedUpdateCountsByPos.compute(dataSourcePos, (pos, atomicCount) -> {
         if (atomicCount == null) {
            atomicCount = new AtomicInteger(0);
         }

         atomicCount.incrementAndGet();
         return (AtomicInteger)atomicCount;
      });
   }

   private void markUpdateEnd(long dataSourcePos) {
      this.queuedUpdateCountsByPos.compute(dataSourcePos, (pos, atomicCount) -> {
         if (atomicCount != null && atomicCount.decrementAndGet() <= 0) {
            atomicCount = null;
         }

         return (AtomicInteger)atomicCount;
      });
   }

   @Override
   public void debugRender(IDhApiDebugWireframeRenderer renderer) {
      this.lockedPosSet.forEach(pos -> renderer.renderBox(new DebugWireframeHandler.Box(pos, -32.0F, 74.0F, 0.15F, Color.PINK)));
      this.queuedUpdateCountsByPos
         .forEach(
            (pos, updateCountRef) -> renderer.renderBox(new DebugWireframeHandler.Box(pos, -32.0F, 80.0F + updateCountRef.get() * 16.0F, 0.2F, Color.WHITE))
         );
   }

   @Override
   public void close() {
      this.isShutdownRef.set(true);
   }
}
