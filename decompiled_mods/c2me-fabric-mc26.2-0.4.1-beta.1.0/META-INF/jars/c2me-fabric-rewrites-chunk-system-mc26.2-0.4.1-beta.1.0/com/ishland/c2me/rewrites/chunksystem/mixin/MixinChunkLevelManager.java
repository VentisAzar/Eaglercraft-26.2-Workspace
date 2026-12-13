package com.ishland.c2me.rewrites.chunksystem.mixin;

import com.bawnorton.mixinsquared.TargetHandler;
import com.ishland.c2me.rewrites.chunksystem.common.Config;
import com.ishland.c2me.rewrites.chunksystem.common.ducks.TicketDistanceLevelPropagatorExtension;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import it.unimi.dsi.fastutil.longs.Long2IntLinkedOpenHashMap;
import java.util.concurrent.Executor;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.DistanceManager;
import net.minecraft.server.level.LoadingChunkTracker;
import net.minecraft.server.level.ThrottlingChunkTaskDispatcher;
import net.minecraft.util.thread.TaskScheduler;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = DistanceManager.class, priority = 1051)
public abstract class MixinChunkLevelManager {
   @Shadow
   @Final
   private LoadingChunkTracker loadingChunkTracker;

   @Shadow
   @Nullable
   protected abstract ChunkHolder updateChunkScheduling(long var1, int var3, @Nullable ChunkHolder var4, int var5);

   @TargetHandler(mixin = "com.ishland.vmp.mixins.ticketsystem.ticketpropagator.MixinChunkLevelManager", name = "tickTickets")
   @Redirect(method = "@MixinSquared:Handler", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ChunkHolder;getTicketLevel()I"), require = 0)
   @Dynamic
   private int fakeLevel(ChunkHolder instance) {
      return Integer.MAX_VALUE;
   }

   @TargetHandler(mixin = "com.ishland.vmp.mixins.ticketsystem.ticketpropagator.MixinChunkLevelManager", name = "tickTickets")
   @Redirect(
      method = "@MixinSquared:Handler",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/DistanceManager;getChunk(J)Lnet/minecraft/server/level/ChunkHolder;"),
      require = 0
   )
   @Dynamic
   private ChunkHolder fakeLevel(DistanceManager instance, long l) {
      return null;
   }

   @TargetHandler(mixin = "com.ishland.vmp.mixins.ticketsystem.ticketpropagator.MixinChunkLevelManager", name = "tickTickets")
   @Redirect(
      method = "@MixinSquared:Handler",
      at = @At(value = "FIELD", target = "Lnet/minecraft/server/level/ChunkLevel;MAX_LEVEL:I", opcode = 178, ordinal = 0),
      require = 0
   )
   @Dynamic
   private int fakeLevel() {
      return 2147483646;
   }

   @WrapOperation(
      method = "<init>",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/util/thread/TaskScheduler;Ljava/util/concurrent/Executor;I)Lnet/minecraft/server/level/ThrottlingChunkTaskDispatcher;"
      )
   )
   private ThrottlingChunkTaskDispatcher syncPlayerTickets(
      TaskScheduler<Runnable> executor, Executor dispatchExecutor, int maxConcurrentChunks, Operation<ThrottlingChunkTaskDispatcher> original
   ) {
      return Config.syncPlayerTickets
         ? (ThrottlingChunkTaskDispatcher)original.call(new Object[]{executor, Runnable::run, maxConcurrentChunks})
         : (ThrottlingChunkTaskDispatcher)original.call(new Object[]{executor, dispatchExecutor, maxConcurrentChunks});
   }

   @Inject(
      method = "runAllUpdates",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/LoadingChunkTracker;runDistanceUpdates(I)I", shift = Shift.AFTER)
   )
   private void postTicketPropagator(ChunkMap chunkLoadingManager, CallbackInfoReturnable<Boolean> cir) {
      if (this.loadingChunkTracker != null) {
         Long2IntLinkedOpenHashMap updates = ((TicketDistanceLevelPropagatorExtension)this.loadingChunkTracker).c2me$getTicketLevelUpdates();

         while (!updates.isEmpty()) {
            long pos = updates.firstLongKey();
            int level = updates.removeFirstInt();
            this.updateChunkScheduling(pos, level, null, 2147483646);
         }
      }
   }
}
