package com.ishland.c2me.rewrites.chunksystem.common.statuses;

import com.ishland.c2me.base.common.config.ModStatuses;
import com.ishland.c2me.base.common.threadstate.ThreadInstrumentation;
import com.ishland.c2me.base.common.threadstate.ThreadState.WorkClosable;
import com.ishland.c2me.base.mixin.access.IThreadedAnvilChunkStorage;
import com.ishland.c2me.rewrites.chunksystem.common.ChunkLoadingContext;
import com.ishland.c2me.rewrites.chunksystem.common.ChunkState;
import com.ishland.c2me.rewrites.chunksystem.common.NewChunkStatus;
import com.ishland.c2me.rewrites.chunksystem.common.fapi.LifecycleEventInvoker;
import com.ishland.c2me.rewrites.chunksystem.common.threadstate.ChunkTaskWork;
import com.ishland.flowsched.scheduler.Cancellable;
import com.ishland.flowsched.scheduler.ItemHolder;
import com.ishland.flowsched.scheduler.KeyStatusPair;
import com.ishland.flowsched.util.Assertions;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public class ServerEntityTicking extends NewChunkStatus {
   private static final KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>[] deps = new KeyStatusPair[]{
      new KeyStatusPair(new ChunkPos(-1, -1), NewChunkStatus.BLOCK_TICKING),
      new KeyStatusPair(new ChunkPos(-1, 0), NewChunkStatus.BLOCK_TICKING),
      new KeyStatusPair(new ChunkPos(-1, 1), NewChunkStatus.BLOCK_TICKING),
      new KeyStatusPair(new ChunkPos(0, -1), NewChunkStatus.BLOCK_TICKING),
      new KeyStatusPair(new ChunkPos(0, 1), NewChunkStatus.BLOCK_TICKING),
      new KeyStatusPair(new ChunkPos(1, -1), NewChunkStatus.BLOCK_TICKING),
      new KeyStatusPair(new ChunkPos(1, 0), NewChunkStatus.BLOCK_TICKING),
      new KeyStatusPair(new ChunkPos(1, 1), NewChunkStatus.BLOCK_TICKING)
   };

   public ServerEntityTicking(int ordinal) {
      super(ordinal, ChunkStatus.FULL);
   }

   public Completable upgradeToThis(ChunkLoadingContext context, Cancellable cancellable) {
      return ModStatuses.fabric_lifecycle_events_v1 && LifecycleEventInvoker.needsInvokeChunkLevelTypeChange() ? Completable.fromRunnable(() -> {
         Assertions.assertTrue(((IThreadedAnvilChunkStorage)context.tacs()).getMainThreadExecutor().isSameThread());
         WorkClosable ignored = ThreadInstrumentation.getCurrent().begin(new ChunkTaskWork(context, this, true));

         try {
            ServerLevel serverWorld = ((IThreadedAnvilChunkStorage)context.tacs()).getWorld();
            LevelChunk chunk = (LevelChunk)((ChunkState)context.holder().getItem().get()).chunk();
            LifecycleEventInvoker.invokeChunkLevelTypeChange(serverWorld, chunk, FullChunkStatus.BLOCK_TICKING, FullChunkStatus.ENTITY_TICKING);
         } catch (Throwable t$) {
            if (ignored != null) {
               try {
                  ignored.close();
               } catch (Throwable x2) {
                  t$.addSuppressed(x2);
               }
            }

            throw t$;
         }

         if (ignored != null) {
            ignored.close();
         }
      }).subscribeOn(Schedulers.from(((IThreadedAnvilChunkStorage)context.tacs()).getMainThreadExecutor())) : Completable.complete();
   }

   public Completable postUpgradeToThis(ChunkLoadingContext context) {
      return Completable.complete();
   }

   public Completable preDowngradeFromThis(ChunkLoadingContext context, Cancellable cancellable) {
      return Completable.complete();
   }

   public Completable downgradeFromThis(ChunkLoadingContext context, Cancellable cancellable) {
      return ModStatuses.fabric_lifecycle_events_v1 && LifecycleEventInvoker.needsInvokeChunkLevelTypeChange() ? Completable.fromRunnable(() -> {
         Assertions.assertTrue(((IThreadedAnvilChunkStorage)context.tacs()).getMainThreadExecutor().isSameThread());
         WorkClosable ignored = ThreadInstrumentation.getCurrent().begin(new ChunkTaskWork(context, this, false));

         try {
            ServerLevel serverWorld = ((IThreadedAnvilChunkStorage)context.tacs()).getWorld();
            LevelChunk chunk = (LevelChunk)((ChunkState)context.holder().getItem().get()).chunk();
            LifecycleEventInvoker.invokeChunkLevelTypeChange(serverWorld, chunk, FullChunkStatus.ENTITY_TICKING, FullChunkStatus.BLOCK_TICKING);
         } catch (Throwable t$) {
            if (ignored != null) {
               try {
                  ignored.close();
               } catch (Throwable x2) {
                  t$.addSuppressed(x2);
               }
            }

            throw t$;
         }

         if (ignored != null) {
            ignored.close();
         }
      }).subscribeOn(Schedulers.from(((IThreadedAnvilChunkStorage)context.tacs()).getMainThreadExecutor())) : Completable.complete();
   }

   @Override
   public KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>[] getDependencies(ItemHolder<ChunkPos, ChunkState, ChunkLoadingContext, ?> holder) {
      return relativeToAbsoluteDependencies(holder, deps);
   }

   public KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>[] getDependenciesToRemove(ItemHolder<ChunkPos, ChunkState, ChunkLoadingContext, ?> holder) {
      return EMPTY_DEPENDENCIES;
   }

   public KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>[] getDependenciesToAdd(ItemHolder<ChunkPos, ChunkState, ChunkLoadingContext, ?> holder) {
      return EMPTY_DEPENDENCIES;
   }

   @Override
   public String toString() {
      return "Entity Ticking";
   }
}
