package com.ishland.c2me.rewrites.chunksystem.common;

import com.ishland.c2me.base.common.theinterface.IFastChunkHolder;
import com.ishland.c2me.base.common.util.SneakyThrow;
import com.ishland.flowsched.scheduler.ItemHolder;
import com.ishland.flowsched.scheduler.ItemTicket;
import com.ishland.flowsched.util.Assertions;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ChunkGenerationTask;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkLevel;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ChunkResult;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.GeneratingChunkMap;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.server.level.ChunkHolder.PlayerProvider;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.status.ChunkStep;
import net.minecraft.world.level.lighting.LevelLightEngine;
import org.jetbrains.annotations.Nullable;

public class NewChunkHolderVanillaInterface extends ChunkHolder implements IFastChunkHolder {
   private static final List<ChunkStatus> CHUNK_STATUSES = ChunkStatus.getStatusList();
   private static final CompletableFuture<Void> COMPLETED_VOID_FUTURE = CompletableFuture.completedFuture(null);
   private final TheChunkSystem chunkSystem;
   private final ItemHolder<ChunkPos, ChunkState, ChunkLoadingContext, NewChunkHolderVanillaInterface> newHolder;
   private NewChunkStatus deferredStatus = null;
   private NewChunkStatus loadedDeferredStatus = null;

   public NewChunkHolderVanillaInterface(
      TheChunkSystem chunkSystem,
      ItemHolder<ChunkPos, ChunkState, ChunkLoadingContext, NewChunkHolderVanillaInterface> newHolder,
      LevelHeightAccessor world,
      LevelLightEngine lightingProvider,
      PlayerProvider playersWatchingChunkProvider
   ) {
      super(
         (ChunkPos)newHolder.getKey(),
         ChunkLevel.MAX_LEVEL,
         world,
         lightingProvider,
         (pos1, levelGetter, targetLevel, levelSetter) -> {},
         playersWatchingChunkProvider
      );
      this.chunkSystem = chunkSystem;
      this.newHolder = newHolder;
   }

   private CompletableFuture<ChunkResult<ChunkAccess>> wrapOptionalChunkFuture(CompletableFuture<?> future) {
      if (!future.isDone()) {
         return future.handle((unused, throwablex) -> {
            while (throwablex instanceof CompletionException) {
               throwablex = throwablex.getCause();
            }

            if (throwablex == ItemHolder.UNLOADED_EXCEPTION) {
               return ChunkHolder.UNLOADED_CHUNK;
            } else if (throwablex != null) {
               SneakyThrow.sneaky(throwablex);
               return null;
            } else {
               return ChunkResult.of(((ChunkState)this.newHolder.getItem().get()).chunk());
            }
         });
      }

      if (!future.isCompletedExceptionally()) {
         return CompletableFuture.completedFuture(ChunkResult.of(((ChunkState)this.newHolder.getItem().get()).chunk()));
      }

      Throwable throwable = future.exceptionNow();

      while (throwable instanceof CompletionException) {
         throwable = throwable.getCause();
      }

      return throwable == ItemHolder.UNLOADED_EXCEPTION ? ChunkHolder.UNLOADED_CHUNK_FUTURE : future;
   }

   private CompletableFuture<ChunkResult<ChunkAccess>> wrapOptionalChunkProtoFuture(CompletableFuture<?> future) {
      if (!future.isDone()) {
         return future.handle((unused, throwablex) -> {
            while (throwablex instanceof CompletionException) {
               throwablex = throwablex.getCause();
            }

            if (throwablex == ItemHolder.UNLOADED_EXCEPTION) {
               return ChunkHolder.UNLOADED_CHUNK;
            } else if (throwablex != null) {
               SneakyThrow.sneaky(throwablex);
               return null;
            } else {
               return ChunkResult.of(((ChunkState)this.newHolder.getItem().get()).protoChunk());
            }
         });
      }

      if (!future.isCompletedExceptionally()) {
         return CompletableFuture.completedFuture(ChunkResult.of(((ChunkState)this.newHolder.getItem().get()).protoChunk()));
      }

      Throwable throwable = future.exceptionNow();

      while (throwable instanceof CompletionException) {
         throwable = throwable.getCause();
      }

      return throwable == ItemHolder.UNLOADED_EXCEPTION ? ChunkHolder.UNLOADED_CHUNK_FUTURE : future;
   }

   private CompletableFuture<ChunkResult<LevelChunk>> wrapOptionalWorldChunkFuture(CompletableFuture<?> future) {
      if (!future.isDone()) {
         return future.handle(
            (unused, throwable) -> {
               while (throwable instanceof CompletionException) {
                  throwable = throwable.getCause();
               }

               if (throwable == ItemHolder.UNLOADED_EXCEPTION) {
                  return ChunkHolder.UNLOADED_LEVEL_CHUNK;
               } else if (throwable != null) {
                  SneakyThrow.sneaky(throwable);
                  return null;
               } else {
                  return ((ChunkState)this.newHolder.getItem().get()).chunk() instanceof LevelChunk worldChunkx
                     ? ChunkResult.of(worldChunkx)
                     : ChunkHolder.UNLOADED_LEVEL_CHUNK;
               }
            }
         );
      }

      if (!future.isCompletedExceptionally()) {
         return ((ChunkState)this.newHolder.getItem().get()).chunk() instanceof LevelChunk worldChunk
            ? CompletableFuture.completedFuture(ChunkResult.of(worldChunk))
            : ChunkHolder.UNLOADED_LEVEL_CHUNK_FUTURE;
      }

      Throwable throwable = future.exceptionNow();

      while (throwable instanceof CompletionException) {
         throwable = throwable.getCause();
      }

      return throwable == ItemHolder.UNLOADED_EXCEPTION ? ChunkHolder.UNLOADED_LEVEL_CHUNK_FUTURE : future;
   }

   public void updateDeferredStatus(NewChunkStatus status) {
      synchronized (this) {
         if (this.deferredStatus != status) {
            if (this.deferredStatus == null) {
               Assertions.assertTrue(this.loadedDeferredStatus == null);
               this.deferredStatus = status;
            } else {
               if (status == null) {
                  if (this.loadedDeferredStatus != null) {
                     ChunkPos pos1 = this.getPos();
                     this.chunkSystem.removeTicket(pos1, TicketTypeExtension.VANILLA_DEFERRED_LOAD, pos1, this.loadedDeferredStatus);
                     this.loadedDeferredStatus = null;
                  }

                  this.deferredStatus = status;
               }

               if (this.loadedDeferredStatus != null && this.loadedDeferredStatus.ordinal() > status.ordinal()) {
                  ChunkPos pos1 = this.getPos();
                  if (status.getPrev() != null) {
                     ItemTicket ticket = new ItemTicket(TicketTypeExtension.VANILLA_DEFERRED_LOAD, pos1, null);
                     this.chunkSystem.addTicket0(pos1, status, ticket);
                     this.chunkSystem.removeTicket0(pos1, this.loadedDeferredStatus, ticket);
                     this.loadedDeferredStatus = status;
                  } else {
                     this.chunkSystem.removeTicket(pos1, TicketTypeExtension.VANILLA_DEFERRED_LOAD, pos1, this.loadedDeferredStatus);
                     this.loadedDeferredStatus = null;
                  }
               }

               this.deferredStatus = status;
            }
         }
      }
   }

   public void triggerDeferredLoad(NewChunkStatus requestedStatus) {
      if (!Config.useLegacyScheduling) {
         synchronized (this) {
            if (this.loadedDeferredStatus == null || this.loadedDeferredStatus.ordinal() < requestedStatus.ordinal()) {
               if (this.deferredStatus != null && this.deferredStatus.ordinal() >= requestedStatus.ordinal()) {
                  NewChunkStatus ticketToDiscard = this.loadedDeferredStatus;
                  ChunkPos pos1 = this.getPos();
                  if (ticketToDiscard != null) {
                     ItemTicket ticket = new ItemTicket(TicketTypeExtension.VANILLA_DEFERRED_LOAD, pos1, null);
                     this.chunkSystem.addTicket0(pos1, requestedStatus, ticket);
                     this.chunkSystem.removeTicket0(pos1, ticketToDiscard, ticket);
                  } else {
                     ItemHolder<ChunkPos, ChunkState, ChunkLoadingContext, NewChunkHolderVanillaInterface> holder1 = this.chunkSystem
                        .addTicket(pos1, TicketTypeExtension.VANILLA_DEFERRED_LOAD, pos1, requestedStatus, null);
                     Assertions.assertTrue(holder1 == this.newHolder);
                  }

                  this.loadedDeferredStatus = requestedStatus;
               }
            }
         }
      }
   }

   public CompletableFuture<ChunkResult<ChunkAccess>> scheduleChunkGenerationTask(ChunkStatus requestedStatus, ChunkMap chunkLoadingManager) {
      NewChunkStatus status = NewChunkStatus.fromVanillaStatus(requestedStatus);
      this.triggerDeferredLoad(status);
      CompletableFuture<Void> futureForStatus = this.newHolder.getFutureForStatus0(status);
      return requestedStatus == ChunkStatus.FULL ? this.wrapOptionalChunkFuture(futureForStatus) : this.wrapOptionalChunkProtoFuture(futureForStatus);
   }

   public CompletableFuture<ChunkResult<LevelChunk>> getTickingChunkFuture() {
      synchronized (this.newHolder) {
         return this.wrapOptionalWorldChunkFuture(this.newHolder.getFutureForStatus0(NewChunkStatus.BLOCK_TICKING));
      }
   }

   public CompletableFuture<ChunkResult<LevelChunk>> getEntityTickingChunkFuture() {
      synchronized (this.newHolder) {
         return this.wrapOptionalWorldChunkFuture(this.newHolder.getFutureForStatus0(NewChunkStatus.ENTITY_TICKING));
      }
   }

   public CompletableFuture<ChunkResult<LevelChunk>> getFullChunkFuture() {
      synchronized (this.newHolder) {
         return this.wrapOptionalWorldChunkFuture(this.newHolder.getFutureForStatus0(NewChunkStatus.SERVER_ACCESSIBLE));
      }
   }

   @Nullable
   public LevelChunk getTickingChunk() {
      return (LevelChunk)this.getTickingChunkFuture().getNow(UNLOADED_LEVEL_CHUNK).orElse(null);
   }

   public CompletableFuture<?> getSendSyncFuture() {
      return super.getSendSyncFuture();
   }

   @Nullable
   public LevelChunk getChunkToSend() {
      return super.getChunkToSend();
   }

   public CompletableFuture<?> getSaveSyncFuture() {
      synchronized (this.newHolder) {
         return this.newHolder.isOpen() ? this.newHolder.getOpFuture() : COMPLETED_VOID_FUTURE;
      }
   }

   public boolean blockChanged(BlockPos pos) {
      return super.blockChanged(pos);
   }

   public boolean sectionLightChanged(LightLayer lightType, int y) {
      return super.sectionLightChanged(lightType, y);
   }

   public void broadcastChanges(LevelChunk chunk) {
      super.broadcastChanges(chunk);
   }

   public boolean hasChangesToBroadcast() {
      return super.hasChangesToBroadcast();
   }

   public void addSendDependency(CompletableFuture<?> postProcessingFuture) {
      super.addSendDependency(postProcessingFuture);
   }

   public FullChunkStatus getFullStatus() {
      return ChunkLevel.fullStatus(this.getTicketLevel());
   }

   public ChunkPos getPos() {
      return (ChunkPos)this.newHolder.getKey();
   }

   public int getTicketLevel() {
      return ((NewChunkStatus)this.newHolder.getTargetStatus()).toVanillaLevel();
   }

   public int getQueueLevel() {
      return ((NewChunkStatus)this.newHolder.getStatus()).toVanillaLevel();
   }

   public void setTicketLevel(int level) {
      throw new UnsupportedOperationException();
   }

   protected void updateFutures(ChunkMap chunkStorage, Executor executor) {
   }

   public boolean wasAccessibleSinceLastSave() {
      return this.newHolder.getStatus().ordinal() >= NewChunkStatus.SERVER_ACCESSIBLE.ordinal();
   }

   public boolean isReadyForSaving() {
      return this.getSaveSyncFuture().isDone();
   }

   public void refreshAccessibility() {
   }

   protected void updateHighestAllowedStatus(ChunkMap chunkLoadingManager) {
   }

   public void replaceProtoChunk(ImposterProtoChunk chunk) {
   }

   public List<Pair<ChunkStatus, CompletableFuture<ChunkResult<ChunkAccess>>>> getAllFutures() {
      List<Pair<ChunkStatus, CompletableFuture<ChunkResult<ChunkAccess>>>> list = new ArrayList<>();

      for (ChunkStatus status : CHUNK_STATUSES) {
         CompletableFuture<Void> futureForStatus = this.newHolder.getFutureForStatus0(NewChunkStatus.fromVanillaStatus(status));
         list.add(
            Pair.of(status, status == ChunkStatus.FULL ? this.wrapOptionalChunkFuture(futureForStatus) : this.wrapOptionalChunkProtoFuture(futureForStatus))
         );
      }

      return list;
   }

   public void increaseGenerationRefCount() {
      super.increaseGenerationRefCount();
   }

   public void decreaseGenerationRefCount() {
      super.decreaseGenerationRefCount();
   }

   @Nullable
   public ChunkAccess getChunkIfPresentUnchecked(ChunkStatus requestedStatus) {
      return this.newHolder.getStatus().ordinal() >= NewChunkStatus.fromVanillaStatus(requestedStatus).ordinal()
         ? ((ChunkState)this.newHolder.getItem().get()).chunk()
         : null;
   }

   @Nullable
   public ChunkAccess getChunkIfPresent(ChunkStatus requestedStatus) {
      return this.newHolder.getTargetStatus().ordinal() >= NewChunkStatus.fromVanillaStatus(requestedStatus).ordinal()
         ? this.getChunkIfPresentUnchecked(requestedStatus)
         : null;
   }

   @Nullable
   public ChunkAccess getLatestChunk() {
      return ((ChunkState)this.newHolder.getItem().get()).chunk();
   }

   @Nullable
   public ChunkStatus getPersistedStatus() {
      ChunkAccess chunk = this.getLatestChunk();
      return chunk != null ? chunk.getPersistedStatus() : null;
   }

   @Nullable
   public ChunkStatus getLatestStatus() {
      return ((NewChunkStatus)this.newHolder.getStatus()).getEffectiveVanillaStatus();
   }

   protected void addSaveDependency(CompletableFuture<?> completableFuture) {
      this.newHolder.submitOp(completableFuture.thenAccept(o -> {}));
   }

   protected void setQueueLevel(int level) {
      throw new UnsupportedOperationException();
   }

   protected CompletableFuture<ChunkResult<ChunkAccess>> applyStep(
      ChunkStep step, GeneratingChunkMap chunkLoadingManager, StaticCache2D<GenerationChunkHolder> chunks
   ) {
      throw new UnsupportedOperationException();
   }

   protected void removeTask(ChunkGenerationTask loader) {
      throw new UnsupportedOperationException();
   }

   protected void rescheduleChunkTask(ChunkMap chunkLoadingManager, @Nullable ChunkStatus requestedStatus) {
      throw new UnsupportedOperationException();
   }

   protected CompletableFuture<ChunkResult<ChunkAccess>> getOrCreateFuture(ChunkStatus status) {
      NewChunkStatus status1 = NewChunkStatus.fromVanillaStatus(status);
      this.triggerDeferredLoad(status1);
      CompletableFuture<Void> futureForStatus = this.newHolder.getFutureForStatus0(status1);
      return status == ChunkStatus.FULL ? this.wrapOptionalChunkFuture(futureForStatus) : this.wrapOptionalChunkProtoFuture(futureForStatus);
   }

   protected void failAndClearPendingFuturesBetween(@Nullable ChunkStatus from, ChunkStatus to) {
      throw new UnsupportedOperationException();
   }

   protected void failAndClearPendingFuture(int statusIndex, CompletableFuture<ChunkResult<ChunkAccess>> previousFuture) {
      throw new UnsupportedOperationException();
   }

   protected void completeFuture(ChunkStatus status, ChunkAccess chunk) {
      throw new UnsupportedOperationException();
   }

   @Nullable
   protected ChunkStatus findHighestStatusWithPendingFuture(@Nullable ChunkStatus checkUpperBound) {
      throw new UnsupportedOperationException();
   }

   protected boolean acquireStatusBump(ChunkStatus nextStatus) {
      throw new UnsupportedOperationException();
   }

   protected boolean isStatusDisallowed(ChunkStatus status) {
      ChunkStatus chunkStatus = ((NewChunkStatus)this.newHolder.getTargetStatus()).getEffectiveVanillaStatus();
      return chunkStatus == null || status.isAfter(chunkStatus);
   }

   public LevelChunk c2me$immediateWorldChunk() {
      return ((ChunkState)this.newHolder.getItem().get()).chunk() instanceof LevelChunk worldChunk ? worldChunk : null;
   }

   public ItemHolder<ChunkPos, ChunkState, ChunkLoadingContext, NewChunkHolderVanillaInterface> getBackingHolder() {
      return this.newHolder;
   }
}
