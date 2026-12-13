package com.ishland.c2me.rewrites.chunksystem.common.statuses;

import com.google.common.base.Suppliers;
import com.ishland.c2me.base.common.config.ModStatuses;
import com.ishland.c2me.base.common.threadstate.ThreadInstrumentation;
import com.ishland.c2me.base.common.threadstate.ThreadState.WorkClosable;
import com.ishland.c2me.base.mixin.access.IThreadedAnvilChunkStorage;
import com.ishland.c2me.rewrites.chunksystem.common.ChunkLoadingContext;
import com.ishland.c2me.rewrites.chunksystem.common.ChunkState;
import com.ishland.c2me.rewrites.chunksystem.common.Config;
import com.ishland.c2me.rewrites.chunksystem.common.NewChunkHolderVanillaInterface;
import com.ishland.c2me.rewrites.chunksystem.common.NewChunkStatus;
import com.ishland.c2me.rewrites.chunksystem.common.ducks.WorldChunkExtension;
import com.ishland.c2me.rewrites.chunksystem.common.fapi.LifecycleEventInvoker;
import com.ishland.c2me.rewrites.chunksystem.common.quirks.FlowableFluidUtils;
import com.ishland.c2me.rewrites.chunksystem.common.threadstate.ChunkTaskWork;
import com.ishland.flowsched.scheduler.Cancellable;
import com.ishland.flowsched.scheduler.ItemHolder;
import com.ishland.flowsched.scheduler.KeyStatusPair;
import com.ishland.flowsched.util.Assertions;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import it.unimi.dsi.fastutil.shorts.ShortList;
import it.unimi.dsi.fastutil.shorts.ShortListIterator;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.status.ChunkPyramid;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;

public class ServerBlockTicking extends NewChunkStatus {
   private static final KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>[] deps = new KeyStatusPair[]{
      new KeyStatusPair(new ChunkPos(-1, -1), NewChunkStatus.SERVER_ACCESSIBLE),
      new KeyStatusPair(new ChunkPos(-1, 0), NewChunkStatus.SERVER_ACCESSIBLE),
      new KeyStatusPair(new ChunkPos(-1, 1), NewChunkStatus.SERVER_ACCESSIBLE),
      new KeyStatusPair(new ChunkPos(0, -1), NewChunkStatus.SERVER_ACCESSIBLE),
      new KeyStatusPair(new ChunkPos(0, 1), NewChunkStatus.SERVER_ACCESSIBLE),
      new KeyStatusPair(new ChunkPos(1, -1), NewChunkStatus.SERVER_ACCESSIBLE),
      new KeyStatusPair(new ChunkPos(1, 0), NewChunkStatus.SERVER_ACCESSIBLE),
      new KeyStatusPair(new ChunkPos(1, 1), NewChunkStatus.SERVER_ACCESSIBLE)
   };

   public ServerBlockTicking(int ordinal) {
      super(ordinal, ChunkStatus.FULL);
   }

   public Completable upgradeToThis(ChunkLoadingContext context, Cancellable cancellable) {
      if (Config.filterFluidPostProcessing) {
         try {
            filterFluidTicks(context);
         } catch (Throwable t) {
            t.printStackTrace();
         }
      }

      return Completable.fromRunnable(() -> {
         Assertions.assertTrue(((IThreadedAnvilChunkStorage)context.tacs()).getMainThreadExecutor().isSameThread());
         WorkClosable ignored = ThreadInstrumentation.getCurrent().begin(new ChunkTaskWork(context, this, true));

         try {
            LevelChunk chunk = (LevelChunk)((ChunkState)context.holder().getItem().get()).chunk();
            ServerLevel serverWorld = ((IThreadedAnvilChunkStorage)context.tacs()).getWorld();
            chunk.postProcessGeneration(serverWorld);
            serverWorld.startTickingChunk(chunk);
            sendChunkToPlayer(context);
            ((WorldChunkExtension)chunk).c2me$setBlockTicking(true);
            if (ModStatuses.fabric_lifecycle_events_v1) {
               LifecycleEventInvoker.invokeChunkLevelTypeChange(serverWorld, chunk, FullChunkStatus.FULL, FullChunkStatus.BLOCK_TICKING);
            }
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
      }).subscribeOn(Schedulers.from(((IThreadedAnvilChunkStorage)context.tacs()).getMainThreadExecutor()));
   }

   private static void filterFluidTicks(ChunkLoadingContext context) {
      LevelChunk chunk = (LevelChunk)((ChunkState)context.holder().getItem().get()).chunk();
      ChunkPos pos = (ChunkPos)context.holder().getKey();
      StaticCache2D<GenerationChunkHolder> boundedRegionArray = StaticCache2D.create(
         pos.x(), pos.z(), 1, (x, z) -> (GenerationChunkHolder)context.theChunkSystem().getHolder(new ChunkPos(x, z)).getUserData().get()
      );
      Supplier<WorldGenRegion> chunkRegionSupplier = Suppliers.memoize(
         () -> new WorldGenRegion(
            ((IThreadedAnvilChunkStorage)context.tacs()).getWorld(), boundedRegionArray, ChunkPyramid.GENERATION_PYRAMID.getStepTo(ChunkStatus.FEATURES), chunk
         )
      );
      int total = 0;
      int eliminated = 0;
      ShortList[] postProcessingLists = chunk.getPostProcessing();

      for (int i = 0; i < postProcessingLists.length; i++) {
         if (postProcessingLists[i] != null) {
            ShortListIterator iterator = postProcessingLists[i].iterator();

            while (iterator.hasNext()) {
               Short short_ = iterator.next();
               BlockPos blockPos = ProtoChunk.unpackOffsetCoordinates(short_, chunk.getSectionYFromSectionIndex(i), chunk.getPos());
               BlockState blockState = chunk.getBlockState(blockPos);
               FluidState fluidState = blockState.getFluidState();
               if (!fluidState.isEmpty() && fluidState.getType() instanceof FlowingFluid) {
                  total++;
                  if (!FlowableFluidUtils.needsPostProcessing((LevelReader)chunkRegionSupplier.get(), blockPos, blockState, fluidState)) {
                     iterator.remove();
                     eliminated++;
                  }
               }
            }
         }
      }
   }

   private static void sendChunkToPlayer(ChunkLoadingContext context) {
      LevelChunk chunk = (LevelChunk)((ChunkState)context.holder().getItem().get()).chunk();
      NewChunkHolderVanillaInterface holderVanillaInterface = (NewChunkHolderVanillaInterface)context.holder().getUserData().get();
      CompletableFuture<?> completableFuturexx = holderVanillaInterface.getSendSyncFuture();
      if (completableFuturexx.isDone()) {
         ((IThreadedAnvilChunkStorage)context.tacs()).invokeSendToPlayers(holderVanillaInterface, chunk);
      } else {
         completableFuturexx.thenAcceptAsync(
            v -> ((IThreadedAnvilChunkStorage)context.tacs()).invokeSendToPlayers(holderVanillaInterface, chunk),
            ((IThreadedAnvilChunkStorage)context.tacs()).getMainThreadExecutor()
         );
      }
   }

   public Completable postUpgradeToThis(ChunkLoadingContext context) {
      return Completable.complete();
   }

   public Completable preDowngradeFromThis(ChunkLoadingContext context, Cancellable cancellable) {
      return Completable.complete();
   }

   public Completable downgradeFromThis(ChunkLoadingContext context, Cancellable cancellable) {
      ServerLevel serverWorld = ((IThreadedAnvilChunkStorage)context.tacs()).getWorld();
      LevelChunk chunk = (LevelChunk)((ChunkState)context.holder().getItem().get()).chunk();
      ((WorldChunkExtension)chunk).c2me$setBlockTicking(false);
      return ModStatuses.fabric_lifecycle_events_v1 && LifecycleEventInvoker.needsInvokeChunkLevelTypeChange() ? Completable.fromRunnable(() -> {
         Assertions.assertTrue(((IThreadedAnvilChunkStorage)context.tacs()).getMainThreadExecutor().isSameThread());
         WorkClosable ignored = ThreadInstrumentation.getCurrent().begin(new ChunkTaskWork(context, this, false));

         try {
            LifecycleEventInvoker.invokeChunkLevelTypeChange(serverWorld, chunk, FullChunkStatus.BLOCK_TICKING, FullChunkStatus.FULL);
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
      return "Block Ticking";
   }
}
