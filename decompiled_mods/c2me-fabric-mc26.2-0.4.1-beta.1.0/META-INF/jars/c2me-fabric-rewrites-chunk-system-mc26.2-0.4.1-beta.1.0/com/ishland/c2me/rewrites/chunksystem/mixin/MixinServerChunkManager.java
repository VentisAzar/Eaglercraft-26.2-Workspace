package com.ishland.c2me.rewrites.chunksystem.mixin;

import com.ishland.c2me.base.mixin.access.IThreadedAnvilChunkStorage;
import com.ishland.c2me.rewrites.chunksystem.common.ducks.IChunkSystemAccess;
import com.ishland.c2me.rewrites.chunksystem.common.structs.ChunkSystemExecutors;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.ArrayDeque;
import java.util.concurrent.CompletableFuture;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ChunkResult;
import net.minecraft.server.level.DistanceManager;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerChunkCache.class)
public abstract class MixinServerChunkManager {
   @Shadow
   @Final
   private Thread mainThread;
   @Shadow
   @Final
   public ChunkMap chunkMap;
   @Unique
   private long c2me$lastHolderUpdate = System.nanoTime();

   @Shadow
   @Nullable
   protected abstract ChunkHolder getVisibleChunkIfPresent(long var1);

   @Shadow
   public abstract int getLoadedChunksCount();

   @Inject(
      method = "getChunk(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/ChunkAccess;",
      at = @At("HEAD"),
      cancellable = true
   )
   private void shortcutGetChunk(int x, int z, ChunkStatus leastStatus, boolean create, CallbackInfoReturnable<ChunkAccess> cir) {
      if (Thread.currentThread() != this.mainThread) {
         ChunkHolder holder = this.getVisibleChunkIfPresent(ChunkPos.pack(x, z));
         if (holder != null) {
            CompletableFuture<ChunkResult<ChunkAccess>> future = holder.scheduleChunkGenerationTask(leastStatus, this.chunkMap);
            ChunkAccess chunk = (ChunkAccess)future.getNow(ChunkHolder.UNLOADED_CHUNK).orElse(null);
            if (chunk instanceof ImposterProtoChunk readOnlyChunk) {
               chunk = readOnlyChunk.getWrapped();
            }

            if (chunk != null) {
               cir.setReturnValue(chunk);
               return;
            }
         }
      }
   }

   @Inject(
      method = "tick",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerChunkCache;runDistanceManagerUpdates()Z", shift = Shift.AFTER)
   )
   private void updateHolderMapAfterTick(CallbackInfo ci) {
      ((IThreadedAnvilChunkStorage)this.chunkMap).invokeUpdateHolderMap();
   }

   @WrapOperation(method = "runDistanceManagerUpdates", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ChunkMap;promoteChunkMap()Z"))
   private boolean disableUpdateHolderMapOnTask(ChunkMap instance, Operation<Boolean> original) {
      if (System.nanoTime() - this.c2me$lastHolderUpdate > 50000000L) {
         this.c2me$lastHolderUpdate = System.nanoTime();
         return (Boolean)original.call(new Object[]{instance});
      } else {
         return false;
      }
   }

   @Redirect(method = "chunkAbsent", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ChunkHolder;getTicketLevel()I"))
   private int replaceLevel(ChunkHolder instance) {
      return ((IChunkSystemAccess)this.chunkMap).c2me$getTheChunkSystem().vanillaIf$getManagedLevel(instance.getPos().pack());
   }

   @Overwrite
   public String gatherStats() {
      return Integer.toString(((IChunkSystemAccess)this.chunkMap).c2me$getTheChunkSystem().itemCount()) + ", " + Integer.toString(this.getLoadedChunksCount());
   }

   @WrapOperation(
      method = "runDistanceManagerUpdates",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/DistanceManager;runAllUpdates(Lnet/minecraft/server/level/ChunkMap;)Z")
   )
   private boolean consolidateSchedules(DistanceManager instance, ChunkMap chunkLoadingManager, Operation<Boolean> original) {
      ArrayDeque<Runnable> runnables;
      return ScopedValue.where(ChunkSystemExecutors.CONSOLIDATING_QUEUE, runnables = new ArrayDeque<>()).call(() -> {
         try {
            return (Boolean)original.call(new Object[]{instance, chunkLoadingManager});
         } finally {
            if (!runnables.isEmpty()) {
               ChunkSystemExecutors.consolidatingRoot0(runnables);
            }
         }
      });
   }
}
