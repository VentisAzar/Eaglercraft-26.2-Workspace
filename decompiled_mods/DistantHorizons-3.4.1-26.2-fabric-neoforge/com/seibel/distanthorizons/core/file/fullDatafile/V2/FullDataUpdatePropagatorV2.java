package com.seibel.distanthorizons.core.file.fullDatafile.V2;

import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiDebugWireframeRenderer;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.dataObjects.fullData.sources.FullDataSourceV2;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.file.fullDatafile.GeneratedFullDataSourceProvider;
import com.seibel.distanthorizons.core.generation.queues.IFullDataSourceRetrievalQueue;
import com.seibel.distanthorizons.core.generation.tasks.DataSourceRetrievalResult;
import com.seibel.distanthorizons.core.level.IDhClientLevel;
import com.seibel.distanthorizons.core.level.IDhLevel;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.pos.DhSectionPos;
import com.seibel.distanthorizons.core.pos.blockPos.DhBlockPos;
import com.seibel.distanthorizons.core.render.renderer.DebugWireframeHandler;
import com.seibel.distanthorizons.core.render.renderer.IDebugRenderable;
import com.seibel.distanthorizons.core.sql.DbConnectionClosedException;
import com.seibel.distanthorizons.core.util.ExceptionUtil;
import com.seibel.distanthorizons.core.util.ThreadUtil;
import com.seibel.distanthorizons.core.util.WorldGenUtil;
import com.seibel.distanthorizons.core.util.threading.PriorityTaskPicker;
import com.seibel.distanthorizons.core.util.threading.ThreadPoolUtil;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftClientWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftSharedWrapper;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongListIterator;
import java.awt.Color;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.locks.ReentrantLock;

public class FullDataUpdatePropagatorV2 implements IDebugRenderable, AutoCloseable {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final IMinecraftClientWrapper MC_CLIENT = SingletonInjector.INSTANCE.get(IMinecraftClientWrapper.class);
   private static final IMinecraftSharedWrapper MC_SHARED = SingletonInjector.INSTANCE.get(IMinecraftSharedWrapper.class);
   protected static final int PROPAGATE_QUEUE_THREAD_DELAY_IN_MS = 250;
   public static final int NUMBER_OF_PARENT_UPDATE_TASKS_PER_THREAD = 10;
   public static final byte HIGHEST_DOWNSAMPLE_DETAIL_LEVEL = 12;
   private final ExecutorService regenQueueingThread;
   private boolean generationQueueRunning = false;
   private final Set<Long> updatingPosSet = ConcurrentHashMap.newKeySet();
   private final Set<Long> generatingPosSet = ConcurrentHashMap.newKeySet();
   public final ThreadPoolExecutor updateQueueProcessor;
   private final IDhLevel dhLevel;
   private final FullDataSourceProviderV2 provider;
   private final FullDataUpdaterV2 dataUpdater;

   public static int getMaxPropagateTaskCount() {
      return 10 * Config.Common.MultiThreading.numberOfThreads.get();
   }

   public FullDataUpdatePropagatorV2(FullDataSourceProviderV2 provider, FullDataUpdaterV2 dataUpdater, IDhLevel dhLevel) {
      this.provider = provider;
      this.dataUpdater = dataUpdater;
      this.dhLevel = dhLevel;
      this.updateQueueProcessor = ThreadUtil.makeSingleThreadPool("Update Propagate Queue [" + dhLevel.getLevelWrapper().getDhIdentifier() + "]");
      this.updateQueueProcessor.execute(this::runUpdateQueue);
      this.regenQueueingThread = ThreadUtil.makeSingleThreadPool("Regen Queue [" + dhLevel.getLevelWrapper().getDhIdentifier() + "]");
   }

   private void runUpdateQueue() {
      while (!Thread.interrupted()) {
         try {
            Thread.sleep(250L);
            PriorityTaskPicker.Executor executor = ThreadPoolUtil.getUpdatePropagatorExecutor();
            if (executor != null && !executor.isTerminated()) {
               DhBlockPos targetBlockPos = DhBlockPos.ZERO;
               if (MC_CLIENT != null && MC_CLIENT.playerExists()) {
                  targetBlockPos = MC_CLIENT.getPlayerBlockPos();
               }

               this.runParentUpdates(executor, targetBlockPos);
               this.runChildUpdates(executor, targetBlockPos);
               this.tryQueueRegeneration(targetBlockPos);
            }
         } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
         } catch (Exception e) {
            if (!ExceptionUtil.isInterruptOrReject(e) && !DbConnectionClosedException.isClosedException(e)) {
               LOGGER.error("Unexpected error in the parent update queue thread. Error: " + e.getMessage(), e);
            }
         }
      }
   }

   private void runParentUpdates(PriorityTaskPicker.Executor executor, DhBlockPos targetBlockPos) {
      int maxUpdateTaskCount = getMaxPropagateTaskCount();
      if (executor.getQueueSize() <= maxUpdateTaskCount && this.updatingPosSet.size() <= maxUpdateTaskCount) {
         LongArrayList outputChildPosList = this.provider.repo.getParentPositionsToUpdate(targetBlockPos.getX(), targetBlockPos.getZ(), maxUpdateTaskCount);
         HashMap<Long, HashSet<Long>> outputChildPosByInputParentPos = new HashMap<>();
         LongListIterator var6 = outputChildPosList.iterator();

         while (var6.hasNext()) {
            Long outputChildPos = (Long)var6.next();
            outputChildPosByInputParentPos.compute(DhSectionPos.getParentPos(outputChildPos), (parentPos, outputChildPosSet) -> {
               if (outputChildPosSet == null) {
                  outputChildPosSet = new HashSet<>();
               }

               outputChildPosSet.add(outputChildPos);
               return outputChildPosSet;
            });
         }

         for (Long parentInputPos : outputChildPosByInputParentPos.keySet()) {
            if (this.updatingPosSet.size() > maxUpdateTaskCount || executor.getQueueSize() > maxUpdateTaskCount) {
               break;
            }

            if (this.updatingPosSet.add(parentInputPos)) {
               try {
                  executor.execute(
                     () -> {
                        ReentrantLock parentWriteLock = this.dataUpdater.updateLockProvider.getLock(parentInputPos);
                        boolean parentLocked = false;

                        try {
                           if (parentWriteLock.tryLock()) {
                              parentLocked = true;
                              this.dataUpdater.lockedPosSet.add(parentInputPos);
                              FullDataSourceV2 parentInputDataSource = this.provider.get(parentInputPos);

                              label306: {
                                 try {
                                    if (parentInputDataSource == null) {
                                       break label306;
                                    }

                                    boolean parentUpdated = false;

                                    for (Long childOutputPos : outputChildPosByInputParentPos.get(parentInputPos)) {
                                       ReentrantLock childReadLock = this.dataUpdater.updateLockProvider.getLock(childOutputPos);

                                       try {
                                          childReadLock.lock();
                                          this.dataUpdater.lockedPosSet.add(childOutputPos);
                                          FullDataSourceV2 childOutputDataSource = this.provider.get(childOutputPos);

                                          try {
                                             if (childOutputDataSource != null) {
                                                parentUpdated |= parentInputDataSource.updateFromDataSource(childOutputDataSource);
                                             }
                                          } catch (Throwable t$) {
                                             if (childOutputDataSource != null) {
                                                try {
                                                   childOutputDataSource.close();
                                                } catch (Throwable x2) {
                                                   t$.addSuppressed(x2);
                                                }
                                             }

                                             throw t$;
                                          }

                                          if (childOutputDataSource != null) {
                                             childOutputDataSource.close();
                                          }
                                       } catch (Exception e) {
                                          if (!ExceptionUtil.isInterruptOrReject(e) && !DbConnectionClosedException.isClosedException(e)) {
                                             LOGGER.error(
                                                "Unexpected in parent update propagation for parent pos: ["
                                                   + DhSectionPos.toString(parentInputPos)
                                                   + "], child pos: ["
                                                   + DhSectionPos.toString(parentInputPos)
                                                   + "], Error: ["
                                                   + e.getMessage()
                                                   + "].",
                                                e
                                             );
                                          }
                                       } finally {
                                          this.provider.repo.setApplyToParent(childOutputPos, false);
                                          childReadLock.unlock();
                                          this.dataUpdater.lockedPosSet.remove(childOutputPos);
                                       }
                                    }

                                    if (parentUpdated) {
                                       parentInputDataSource.applyToParent = DhSectionPos.getDetailLevel(parentInputDataSource.getPos()) < 14;
                                       parentInputDataSource.regenerateLeaf = false;
                                       parentInputDataSource.applyToChildren = null;
                                       this.dataUpdater.updateDataSource(parentInputDataSource);
                                    }
                                 } catch (Throwable t$) {
                                    if (parentInputDataSource != null) {
                                       try {
                                          parentInputDataSource.close();
                                       } catch (Throwable x2) {
                                          t$.addSuppressed(x2);
                                       }
                                    }

                                    throw t$;
                                 }

                                 if (parentInputDataSource != null) {
                                    parentInputDataSource.close();
                                 }

                                 return;
                              }

                              if (parentInputDataSource != null) {
                                 parentInputDataSource.close();
                              }
                           }
                        } finally {
                           if (parentLocked) {
                              parentWriteLock.unlock();
                              this.dataUpdater.lockedPosSet.remove(parentInputPos);
                           }

                           this.updatingPosSet.remove(parentInputPos);
                        }
                     }
                  );
               } catch (RejectedExecutionException var9) {
               } catch (Exception e) {
                  this.updatingPosSet.remove(parentInputPos);
                  throw e;
               }
            }
         }
      }
   }

   private void runChildUpdates(PriorityTaskPicker.Executor executor, DhBlockPos targetBlockPos) {
      int maxUpdateTaskCount = getMaxPropagateTaskCount();
      if (executor.getQueueSize() < maxUpdateTaskCount && this.updatingPosSet.size() < maxUpdateTaskCount) {
         LongArrayList outputParentPosList = this.provider.repo.getChildPositionsToUpdate(targetBlockPos.getX(), targetBlockPos.getZ(), maxUpdateTaskCount);
         LongListIterator var5 = outputParentPosList.iterator();

         while (var5.hasNext()) {
            long parentOutputPos = (Long)var5.next();
            if (this.updatingPosSet.size() > maxUpdateTaskCount || executor.getQueueSize() > maxUpdateTaskCount) {
               break;
            }

            if (this.updatingPosSet.add(parentOutputPos)) {
               try {
                  executor.execute(
                     () -> {
                        if (DhSectionPos.getDetailLevel(parentOutputPos) >= 12) {
                           this.provider.repo.setApplyToChild(parentOutputPos, false);
                           this.updatingPosSet.remove(parentOutputPos);
                        } else {
                           ReentrantLock parentReadLock = this.dataUpdater.updateLockProvider.getLock(parentOutputPos);
                           boolean parentLocked = false;

                           try {
                              if (parentReadLock.tryLock()) {
                                 parentLocked = true;
                                 this.dataUpdater.lockedPosSet.add(parentOutputPos);
                                 FullDataSourceV2 parentOutputDataSource = this.provider.get(parentOutputPos);

                                 label348: {
                                    try {
                                       if (parentOutputDataSource == null) {
                                          break label348;
                                       }

                                       for (int i = 0; i < 4; i++) {
                                          long childInputPos = DhSectionPos.getChildByIndex(parentOutputPos, i);
                                          ReentrantLock childWriteLock = this.dataUpdater.updateLockProvider.getLock(childInputPos);

                                          try {
                                             childWriteLock.lock();
                                             this.dataUpdater.lockedPosSet.add(childInputPos);
                                             FullDataSourceV2 childInputDataSource = this.provider.get(childInputPos);

                                             label306: {
                                                try {
                                                   if (childInputDataSource != null) {
                                                      boolean childUpdated = childInputDataSource.updateFromDataSource(parentOutputDataSource);
                                                      if (!childUpdated) {
                                                         break label306;
                                                      }

                                                      if (DhSectionPos.getDetailLevel(childInputPos) > 6) {
                                                         childInputDataSource.applyToChildren = true;
                                                         childInputDataSource.regenerateLeaf = false;
                                                      } else {
                                                         childInputDataSource.applyToChildren = false;
                                                         childInputDataSource.regenerateLeaf = true;
                                                      }

                                                      childInputDataSource.applyToParent = null;
                                                      this.dataUpdater.updateDataSource(childInputDataSource);
                                                      break label306;
                                                   }
                                                } catch (Throwable t$) {
                                                   if (childInputDataSource != null) {
                                                      try {
                                                         childInputDataSource.close();
                                                      } catch (Throwable x2) {
                                                         t$.addSuppressed(x2);
                                                      }
                                                   }

                                                   throw t$;
                                                }

                                                if (childInputDataSource != null) {
                                                   childInputDataSource.close();
                                                }
                                                continue;
                                             }

                                             if (childInputDataSource != null) {
                                                childInputDataSource.close();
                                             }
                                          } catch (Exception e) {
                                             if (!ExceptionUtil.isInterruptOrReject(e) && !DbConnectionClosedException.isClosedException(e)) {
                                                LOGGER.error(
                                                   "Unexpected in child update propagation for parent pos: ["
                                                      + DhSectionPos.toString(parentOutputPos)
                                                      + "], child pos: ["
                                                      + DhSectionPos.toString(childInputPos)
                                                      + "], Error: ["
                                                      + e.getMessage()
                                                      + "].",
                                                   e
                                                );
                                             }
                                          } finally {
                                             this.provider.repo.setApplyToChild(parentOutputPos, false);
                                             childWriteLock.unlock();
                                             this.dataUpdater.lockedPosSet.remove(childInputPos);
                                          }
                                       }
                                    } catch (Throwable t$) {
                                       if (parentOutputDataSource != null) {
                                          try {
                                             parentOutputDataSource.close();
                                          } catch (Throwable x2) {
                                             t$.addSuppressed(x2);
                                          }
                                       }

                                       throw t$;
                                    }

                                    if (parentOutputDataSource != null) {
                                       parentOutputDataSource.close();
                                    }

                                    return;
                                 }

                                 if (parentOutputDataSource != null) {
                                    parentOutputDataSource.close();
                                 }
                              }
                           } finally {
                              if (parentLocked) {
                                 parentReadLock.unlock();
                                 this.dataUpdater.lockedPosSet.remove(parentOutputPos);
                              }

                              this.updatingPosSet.remove(parentOutputPos);
                           }
                        }
                     }
                  );
               } catch (RejectedExecutionException var9) {
               } catch (Exception e) {
                  this.updatingPosSet.remove(parentOutputPos);
                  throw e;
               }
            }
         }
      }
   }

   private void tryQueueRegeneration(DhBlockPos targetBlockPos) {
      boolean canQueueRegen = false;
      if (MC_SHARED.isDedicatedServer()) {
         canQueueRegen = true;
      } else if (this.dhLevel instanceof IDhClientLevel) {
         canQueueRegen = ((IDhClientLevel)this.dhLevel).isRendering();
      }

      if (canQueueRegen) {
         if (WorldGenUtil.regenAllowed(this.provider)) {
            if (!this.generationQueueRunning) {
               this.generationQueueRunning = true;
               this.regenQueueingThread.execute(() -> {
                  try {
                     GeneratedFullDataSourceProvider genProvider = (GeneratedFullDataSourceProvider)this.provider;
                     boolean taskStarted = true;

                     while (genProvider.canQueueRetrievalNow() && taskStarted) {
                        taskStarted = this.queueRegeneration(genProvider, targetBlockPos);
                     }
                  } catch (Exception e) {
                     if (!ExceptionUtil.isInterruptOrReject(e) && !DbConnectionClosedException.isClosedException(e)) {
                        LOGGER.error("Regen queueing exception: " + e.getMessage(), e);
                     }
                  } finally {
                     this.generationQueueRunning = false;
                  }
               });
            }
         }
      }
   }

   private boolean queueRegeneration(GeneratedFullDataSourceProvider genProvider, DhBlockPos targetBlockPos) {
      IFullDataSourceRetrievalQueue retrievalQueue = genProvider.worldGenQueueRef.get();
      if (retrievalQueue == null) {
         return false;
      }

      if (!retrievalQueue.getCanRegenerate()) {
         return false;
      }

      boolean lowDetailPosQueued = retrievalQueue.requestPosExistsWhere(queuedPos -> DhSectionPos.getDetailLevel(queuedPos) > 6);
      if (lowDetailPosQueued) {
         return false;
      }

      int maxRegenBlockDistance = WorldGenUtil.getMaxRegenDistanceInBlocks();
      if (MC_CLIENT == null || !MC_CLIENT.playerExists()) {
         maxRegenBlockDistance = -1;
      }

      int maxRegenTaskCount = GeneratedFullDataSourceProvider.getMaxRetrievalQueueCount();
      LongArrayList updatePosList = this.provider
         .repo
         .getChildPositionsToRegen(targetBlockPos.getX(), targetBlockPos.getZ(), maxRegenBlockDistance, maxRegenTaskCount);
      if (updatePosList.size() == 0) {
         return false;
      }

      for (int i = 0; i < updatePosList.size(); i++) {
         long updatePos = updatePosList.getLong(i);
         boolean tasksCanBeQueued = this.tryQueueWorldGenTask(genProvider, updatePos);
         if (!tasksCanBeQueued) {
            return false;
         }
      }

      return true;
   }

   private boolean tryQueueWorldGenTask(GeneratedFullDataSourceProvider genProvider, long updatePos) {
      if (!this.provider.canQueueRetrievalNow()) {
         return false;
      }

      if (this.generatingPosSet.contains(updatePos)) {
         return true;
      }

      LongArrayList posToGen = genProvider.getPositionsToRetrieve(updatePos, (byte)6);
      if (posToGen == null) {
         return true;
      }

      if (posToGen.size() == 0) {
         this.provider.repo.setRegenerate(updatePos, false);
         return true;
      }

      if (!this.generatingPosSet.add(updatePos)) {
         return true;
      }

      CompletableFuture<DataSourceRetrievalResult>[] futureArray = new CompletableFuture[posToGen.size()];

      for (int i = 0; i < posToGen.size(); i++) {
         long genPos = posToGen.getLong(i);
         futureArray[i] = genProvider.queuePositionForRetrieval(genPos);
      }

      CompletableFuture.allOf(futureArray).handle((voidObj, throwable) -> {
         this.generatingPosSet.remove(updatePos);
         if (throwable != null && !ExceptionUtil.isShutdownException(throwable) && !DbConnectionClosedException.isClosedException(throwable)) {
            LOGGER.error("Unexpected error on Update gen future: [" + throwable.getMessage() + "].", throwable);
         }

         boolean finishedGenerating = true;

         for (int ix = 0; ix < futureArray.length; ix++) {
            try {
               DataSourceRetrievalResult result = futureArray[ix].getNow(null);
               if (result == null || result.dataSource == null) {
                  finishedGenerating = false;
                  break;
               }
            } catch (Exception e) {
               finishedGenerating = false;
               break;
            }
         }

         if (finishedGenerating) {
            this.provider.repo.setRegenerate(updatePos, false);
         }

         return null;
      });
      return true;
   }

   @Override
   public void debugRender(IDhApiDebugWireframeRenderer renderer) {
      this.updatingPosSet.forEach(pos -> renderer.renderBox(new DebugWireframeHandler.Box(pos, -32.0F, 80.0F, 0.2F, Color.MAGENTA)));
      this.generatingPosSet.forEach(pos -> renderer.renderBox(new DebugWireframeHandler.Box(pos, -32.0F, 80.0F, 0.2F, Color.CYAN)));
   }

   @Override
   public void close() {
      if (this.updateQueueProcessor != null) {
         this.updateQueueProcessor.shutdownNow();
      }

      if (this.regenQueueingThread != null) {
         this.regenQueueingThread.shutdownNow();
      }
   }
}
