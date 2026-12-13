package com.ishland.c2me.base.mixin.instrumentation;

import com.ishland.c2me.base.common.scheduler.ISyncLoadManager;
import com.ishland.c2me.base.common.scheduler.IVanillaChunkManager;
import com.ishland.c2me.base.common.threadstate.SyncLoadWork;
import com.ishland.c2me.base.common.threadstate.ThreadInstrumentation;
import com.ishland.c2me.base.common.threadstate.ThreadState;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.function.BooleanSupplier;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerChunkCache.MainThreadExecutor;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerChunkCache.class)
public abstract class MixinServerChunkManager implements ISyncLoadManager {
   @Shadow
   @Final
   private Thread mainThread;
   @Shadow
   @Final
   public ChunkMap chunkMap;
   @Shadow
   @Final
   private ServerLevel level;
   @Unique
   private volatile ChunkPos currentSyncLoadChunk = null;
   @Unique
   private volatile long syncLoadNanos = 0L;

   @Shadow
   protected abstract boolean chunkAbsent(@Nullable ChunkHolder var1, int var2);

   @Shadow
   @Nullable
   protected abstract ChunkHolder getVisibleChunkIfPresent(long var1);

   @WrapOperation(
      method = {
            "getChunk(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/ChunkAccess;",
            "getChunkBlocking(IILnet/minecraft/world/chunk/ChunkStatus;Z)Lnet/minecraft/world/chunk/Chunk;"
      },
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/server/level/ServerChunkCache$MainThreadExecutor;managedBlock(Ljava/util/function/BooleanSupplier;)V"
      ),
      require = 0
   )
   @Dynamic
   private void instrumentAwaitChunk(
      MainThreadExecutor instance, BooleanSupplier stopCondition, Operation<Void> original, int x, int z, ChunkStatus leastStatus, boolean create
   ) {
      if (Thread.currentThread() == this.mainThread && !stopCondition.getAsBoolean()) {
         this.currentSyncLoadChunk = new ChunkPos(x, z);
         this.syncLoadNanos = System.nanoTime();
         ((IVanillaChunkManager)this.chunkMap).c2me$getSchedulingManager().setCurrentSyncLoad(this.currentSyncLoadChunk);

         try (ThreadState.WorkClosable ignored = ThreadInstrumentation.getCurrent()
               .begin(new SyncLoadWork(this.level, new ChunkPos(x, z), leastStatus, create))) {
            original.call(new Object[]{instance, stopCondition});
         } finally {
            ((IVanillaChunkManager)this.chunkMap).c2me$getSchedulingManager().setCurrentSyncLoad(null);
            this.currentSyncLoadChunk = null;
         }
      }
   }

   @WrapMethod(method = "getChunk(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/ChunkAccess;")
   private ChunkAccess instrumentGetChunk(int x, int z, ChunkStatus leastStatus, boolean create, Operation<ChunkAccess> original) {
      if (Thread.currentThread() != this.mainThread) {
         try (ThreadState.WorkClosable ignored = ThreadInstrumentation.getCurrent()
               .begin(new SyncLoadWork(this.level, new ChunkPos(x, z), leastStatus, create))) {
            return (ChunkAccess)original.call(new Object[]{x, z, leastStatus, create});
         }
      } else {
         return (ChunkAccess)original.call(new Object[]{x, z, leastStatus, create});
      }
   }

   @Override
   public ChunkPos getCurrentSyncLoad() {
      return this.currentSyncLoadChunk;
   }
}
