package com.ishland.c2me.rewrites.chunksystem.common;

import com.ishland.c2me.base.common.scheduler.IVanillaChunkManager;
import com.ishland.c2me.base.common.scheduler.SchedulingManager;
import com.ishland.c2me.base.mixin.access.IThreadedAnvilChunkStorage;
import com.ishland.c2me.base.mixin.access.IVersionedChunkStorage;
import com.ishland.c2me.rewrites.chunksystem.common.structs.ChunkSystemExecutors;
import com.ishland.flowsched.scheduler.ExceptionHandlingAction;
import com.ishland.flowsched.scheduler.ItemHolder;
import com.ishland.flowsched.scheduler.ItemStatus;
import com.ishland.flowsched.scheduler.KeyStatusPair;
import com.ishland.flowsched.scheduler.StatusAdvancingScheduler;
import com.ishland.flowsched.util.Assertions;
import io.reactivex.rxjava3.core.Scheduler;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntMaps;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import java.util.concurrent.Executor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.level.ChunkPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TheChunkSystem extends StatusAdvancingScheduler<ChunkPos, ChunkState, ChunkLoadingContext, NewChunkHolderVanillaInterface> {
   private final Logger LOGGER;
   private final Long2IntMap managedTickets = Long2IntMaps.synchronize(new Long2IntOpenHashMap());
   private final SchedulingManager schedulingManager;
   private final ChunkMap tacs;

   public TheChunkSystem(ChunkMap tacs) {
      super(TheSpeedyObjectFactory.INSTANCE);
      this.tacs = tacs;
      this.schedulingManager = ((IVanillaChunkManager)tacs).c2me$getSchedulingManager();
      this.LOGGER = LoggerFactory.getLogger("Chunk System of %s".formatted(((IThreadedAnvilChunkStorage)tacs).getWorld().dimension().identifier()));
      this.managedTickets.defaultReturnValue(NewChunkStatus.vanillaLevelToStatus.length - 1);
   }

   protected Executor getBackgroundExecutor() {
      return ChunkSystemExecutors.consolidatingBackgroundExecutor;
   }

   protected Scheduler getSchedulerBackedByBackgroundExecutor() {
      return ChunkSystemExecutors.consolidatingBackgroundScheduler;
   }

   protected ItemStatus<ChunkPos, ChunkState, ChunkLoadingContext> getUnloadedStatus() {
      return NewChunkStatus.NEW;
   }

   protected ChunkLoadingContext makeContext(
      ItemHolder<ChunkPos, ChunkState, ChunkLoadingContext, NewChunkHolderVanillaInterface> holder,
      ItemStatus<ChunkPos, ChunkState, ChunkLoadingContext> nextStatus,
      KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>[] dependencies,
      boolean isUpgrade
   ) {
      Assertions.assertTrue(nextStatus instanceof NewChunkStatus);
      assert nextStatus != null;
      NewChunkStatus nextStatus1 = (NewChunkStatus)nextStatus;
      return new ChunkLoadingContext(holder, this.tacs, this.schedulingManager, this, dependencies);
   }

   protected ExceptionHandlingAction handleTransactionException(
      ItemHolder<ChunkPos, ChunkState, ChunkLoadingContext, NewChunkHolderVanillaInterface> holder,
      ItemStatus<ChunkPos, ChunkState, ChunkLoadingContext> nextStatus,
      boolean isUpgrade,
      Throwable throwable
   ) {
      if (isUpgrade) {
         this.LOGGER.error("Error upgrading chunk {} to \"{}\"", new Object[]{holder.getKey(), nextStatus, throwable});
      } else {
         this.LOGGER.error("Error downgrading chunk {} to \"{}\"", new Object[]{holder.getKey(), nextStatus, throwable});
      }

      MinecraftServer server = ((IThreadedAnvilChunkStorage)this.tacs).getWorld().getServer();
      server.execute(() -> server.reportChunkLoadFailure(throwable, ((IVersionedChunkStorage)this.tacs).invokeGetStorageKey(), (ChunkPos)holder.getKey()));
      return ExceptionHandlingAction.MARK_BROKEN;
   }

   protected void onItemConstruct(ItemHolder<ChunkPos, ChunkState, ChunkLoadingContext, NewChunkHolderVanillaInterface> holder) {
      super.onItemConstruct(holder);
      holder.getUserData()
         .setPlain(
            new NewChunkHolderVanillaInterface(
               this, holder, ((IThreadedAnvilChunkStorage)this.tacs).getWorld(), ((IThreadedAnvilChunkStorage)this.tacs).getLightingProvider(), this.tacs
            )
         );
      holder.getItem().setPlain(new ChunkState(null, null, null, true));
   }

   protected void onItemCreation(ItemHolder<ChunkPos, ChunkState, ChunkLoadingContext, NewChunkHolderVanillaInterface> holder) {
      super.onItemCreation(holder);
   }

   protected void onItemRemoval(ItemHolder<ChunkPos, ChunkState, ChunkLoadingContext, NewChunkHolderVanillaInterface> holder) {
      super.onItemRemoval(holder);
   }

   protected void onItemUpgrade(
      ItemHolder<ChunkPos, ChunkState, ChunkLoadingContext, NewChunkHolderVanillaInterface> holder,
      ItemStatus<ChunkPos, ChunkState, ChunkLoadingContext> statusReached
   ) {
      super.onItemUpgrade(holder, statusReached);
      NewChunkStatus statusReached1 = (NewChunkStatus)statusReached;
      NewChunkStatus prevStatus = (NewChunkStatus)statusReached.getPrev();
      if (prevStatus.toChunkLevelType() != statusReached1.toChunkLevelType()) {
         ((IThreadedAnvilChunkStorage)this.tacs)
            .getMainThreadExecutor()
            .execute(() -> ((IThreadedAnvilChunkStorage)this.tacs).invokeOnChunkStatusChange((ChunkPos)holder.getKey(), statusReached1.toChunkLevelType()));
      }
   }

   protected void onItemDowngrade(
      ItemHolder<ChunkPos, ChunkState, ChunkLoadingContext, NewChunkHolderVanillaInterface> holder,
      ItemStatus<ChunkPos, ChunkState, ChunkLoadingContext> statusReached
   ) {
      super.onItemDowngrade(holder, statusReached);
      NewChunkStatus statusReached1 = (NewChunkStatus)statusReached;
      NewChunkStatus prevStatus = (NewChunkStatus)statusReached.getNext();
      if (prevStatus.toChunkLevelType() != statusReached1.toChunkLevelType()) {
         ((IThreadedAnvilChunkStorage)this.tacs)
            .getMainThreadExecutor()
            .execute(() -> ((IThreadedAnvilChunkStorage)this.tacs).invokeOnChunkStatusChange((ChunkPos)holder.getKey(), statusReached1.toChunkLevelType()));
      }
   }

   public ChunkHolder vanillaIf$setLevel(long pos, int level) {
      assert !Thread.holdsLock(this.managedTickets);
      synchronized (this.managedTickets) {
         int oldLevel = this.managedTickets.put(pos, level);
         NewChunkStatus oldStatus = c2me$getDeferredStatusFromVanillaLevel(oldLevel);
         NewChunkStatus newStatus = c2me$getDeferredStatusFromVanillaLevel(level);
         ChunkPos key = ChunkPos.unpack(pos);
         if (oldStatus != newStatus) {
            boolean shouldReturnVanillaHolder;
            ItemHolder<ChunkPos, ChunkState, ChunkLoadingContext, NewChunkHolderVanillaInterface> holder;
            if (newStatus != this.getUnloadedStatus()) {
               holder = this.addTicket(key, TicketTypeExtension.VANILLA_LEVEL, key, newStatus, null);
               shouldReturnVanillaHolder = true;
            } else {
               this.managedTickets.remove(pos);
               holder = this.getHolder(key);
               shouldReturnVanillaHolder = false;
            }

            Assertions.assertTrue(holder != null, "Holder should be managed by the vanilla interface");
            assert holder != null;
            NewChunkHolderVanillaInterface vanillaHolder = (NewChunkHolderVanillaInterface)holder.getUserData().get();
            if (!Config.useLegacyScheduling) {
               vanillaHolder.updateDeferredStatus(NewChunkStatus.fromVanillaLevel(level));
            }

            if (oldStatus != this.getUnloadedStatus()) {
               this.removeTicket(key, TicketTypeExtension.VANILLA_LEVEL, key, oldStatus);
            }

            return shouldReturnVanillaHolder ? vanillaHolder : null;
         } else {
            ItemHolder<ChunkPos, ChunkState, ChunkLoadingContext, NewChunkHolderVanillaInterface> holder = this.getHolder(key);
            NewChunkHolderVanillaInterface vanillaHolder;
            if (holder != null) {
               vanillaHolder = (NewChunkHolderVanillaInterface)holder.getUserData().get();
            } else {
               vanillaHolder = null;
            }

            if (!Config.useLegacyScheduling && vanillaHolder != null) {
               vanillaHolder.updateDeferredStatus(NewChunkStatus.fromVanillaLevel(level));
            }

            return newStatus != this.getUnloadedStatus() && vanillaHolder != null ? vanillaHolder : null;
         }
      }
   }

   private static NewChunkStatus c2me$getDeferredStatusFromVanillaLevel(int level) {
      NewChunkStatus status = NewChunkStatus.fromVanillaLevel(level);
      if (!Config.useLegacyScheduling) {
         if (status == NewChunkStatus.NEW) {
            return status;
         } else {
            return status.ordinal() < NewChunkStatus.SERVER_ACCESSIBLE.ordinal() ? NewChunkStatus.DEFERRED : status;
         }
      } else {
         return status;
      }
   }

   public int vanillaIf$getManagedLevel(long pos) {
      return this.managedTickets.get(pos);
   }
}
