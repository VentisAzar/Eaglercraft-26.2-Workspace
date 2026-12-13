package com.ishland.c2me.notickvd.mixin;

import com.google.common.collect.ImmutableList;
import com.ishland.c2me.base.common.threadstate.ThreadInstrumentation;
import com.ishland.c2me.base.common.threadstate.ThreadState.WorkClosable;
import com.ishland.c2me.base.mixin.access.IThreadedAnvilChunkStorage;
import com.ishland.c2me.rewrites.chunksystem.common.ChunkLoadingContext;
import com.ishland.c2me.rewrites.chunksystem.common.ChunkState;
import com.ishland.c2me.rewrites.chunksystem.common.Config;
import com.ishland.c2me.rewrites.chunksystem.common.NewChunkHolderVanillaInterface;
import com.ishland.c2me.rewrites.chunksystem.common.NewChunkStatus;
import com.ishland.c2me.rewrites.chunksystem.common.statuses.ServerAccessibleChunkSending;
import com.ishland.c2me.rewrites.chunksystem.common.threadstate.ChunkTaskWork;
import com.ishland.flowsched.scheduler.Cancellable;
import com.ishland.flowsched.scheduler.ItemHolder;
import com.ishland.flowsched.scheduler.KeyStatusPair;
import com.ishland.flowsched.util.Assertions;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import it.unimi.dsi.fastutil.shorts.ShortList;
import it.unimi.dsi.fastutil.shorts.ShortListIterator;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.status.ChunkPyramid;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerAccessibleChunkSending.class)
public class MixinServerAccessibleChunkSending {
   @Mutable
   @Shadow(remap = false)
   @Final
   private static KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>[] deps;

   @Inject(method = "<clinit>", at = @At("RETURN"))
   private static void onCLInit(CallbackInfo ci) {
      NewChunkStatus depStatus = NewChunkStatus.fromVanillaStatus(ChunkStatus.LIGHT);
      deps = new KeyStatusPair[]{
         new KeyStatusPair(new ChunkPos(-1, -1), depStatus),
         new KeyStatusPair(new ChunkPos(-1, 0), depStatus),
         new KeyStatusPair(new ChunkPos(-1, 1), depStatus),
         new KeyStatusPair(new ChunkPos(0, -1), depStatus),
         new KeyStatusPair(new ChunkPos(0, 1), depStatus),
         new KeyStatusPair(new ChunkPos(1, -1), depStatus),
         new KeyStatusPair(new ChunkPos(1, 0), depStatus),
         new KeyStatusPair(new ChunkPos(1, 1), depStatus)
      };
   }

   @Overwrite(remap = false)
   public Completable upgradeToThis(ChunkLoadingContext context, Cancellable cancellable) {
      ArrayList<BlockPos> blocksToRemove = new ArrayList<>();
      if (Config.suppressGhostMushrooms) {
         ServerLevel serverWorld = ((IThreadedAnvilChunkStorage)context.tacs()).getWorld();
         ChunkState state = (ChunkState)context.holder().getItem().get();
         ChunkPos chunkPos = (ChunkPos)context.holder().getKey();
         StaticCache2D<GenerationChunkHolder> boundedRegionArray = StaticCache2D.create(
            chunkPos.x(), chunkPos.z(), 1, (x, z) -> (GenerationChunkHolder)context.theChunkSystem().getHolder(new ChunkPos(x, z)).getUserData().get()
         );
         WorldGenRegion chunkRegion = new WorldGenRegion(
            serverWorld, boundedRegionArray, ChunkPyramid.GENERATION_PYRAMID.getStepTo(ChunkStatus.FULL), state.protoChunk()
         );
         ChunkAccess chunk = state.chunk();
         ShortList[] postProcessingLists = chunk.getPostProcessing();

         for (int i = 0; i < postProcessingLists.length; i++) {
            if (postProcessingLists[i] != null) {
               ShortListIterator iterator = postProcessingLists[i].iterator();

               while (iterator.hasNext()) {
                  short short_ = iterator.nextShort();
                  BlockPos blockPos = ProtoChunk.unpackOffsetCoordinates(short_, chunk.getSectionYFromSectionIndex(i), chunkPos);
                  BlockState blockState = chunk.getBlockState(blockPos);
                  if ((blockState.getBlock() == Blocks.BROWN_MUSHROOM || blockState.getBlock() == Blocks.RED_MUSHROOM)
                     && !blockState.canSurvive(chunkRegion, blockPos)) {
                     blocksToRemove.add(blockPos);
                  }
               }
            }
         }
      }

      return Completable.fromRunnable(() -> {
         Assertions.assertTrue(((IThreadedAnvilChunkStorage)context.tacs()).getMainThreadExecutor().isSameThread());
         WorkClosable ignored = ThreadInstrumentation.getCurrent().begin(new ChunkTaskWork(context, (ServerAccessibleChunkSending)this, true));

         try {
            if (Config.suppressGhostMushrooms) {
               ServerLevel serverWorldx = ((IThreadedAnvilChunkStorage)context.tacs()).getWorld();
               ChunkState statex = (ChunkState)context.holder().getItem().get();
               ChunkAccess chunkx = statex.chunk();

               for (BlockPos blockPosx : blocksToRemove) {
                  serverWorldx.setBlock(blockPosx, Blocks.AIR.defaultBlockState(), 20);
               }

               Iterator i$ = ImmutableList.copyOf(chunkx.getBlockEntitiesPos()).iterator();

               while (i$.hasNext()) {
                  BlockPos blockPos2 = (BlockPos)i$.next();
                  chunkx.getBlockEntity(blockPos2);
               }
            }

            sendChunkToPlayer(context.tacs(), context.holder());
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

   @Unique
   private static void sendChunkToPlayer(ChunkMap tacs, ItemHolder<ChunkPos, ChunkState, ChunkLoadingContext, NewChunkHolderVanillaInterface> holder) {
      LevelChunk worldChunk = (LevelChunk)((ChunkState)holder.getItem().get()).chunk();
      NewChunkHolderVanillaInterface holderVanillaInterface = (NewChunkHolderVanillaInterface)holder.getUserData().get();
      CompletableFuture<?> completableFuturexx = holderVanillaInterface.getSendSyncFuture();
      if (completableFuturexx.isDone()) {
         ((IThreadedAnvilChunkStorage)tacs).invokeSendToPlayers(holderVanillaInterface, worldChunk);
      } else {
         completableFuturexx.thenAcceptAsync(
            v -> ((IThreadedAnvilChunkStorage)tacs).invokeSendToPlayers(holderVanillaInterface, worldChunk),
            ((IThreadedAnvilChunkStorage)tacs).getMainThreadExecutor()
         );
      }
   }
}
