package com.ishland.c2me.opts.scheduling.mixin.shutdown;

import com.ishland.c2me.base.mixin.access.IThreadExecutor;
import com.ishland.c2me.opts.scheduling.common.ITryFlushable;
import java.util.concurrent.locks.LockSupport;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProgressListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public class MixinServerWorld {
   @Shadow
   @Final
   private MinecraftServer server;
   @Shadow
   @Final
   private ServerChunkCache chunkSource;
   @Shadow
   @Final
   private PersistentEntitySectionManager<Entity> entityManager;

   @Inject(
      method = "save",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/entity/PersistentEntitySectionManager;saveAll()V", shift = Shift.BEFORE)
   )
   private void replaceEntityFlushLogic(ProgressListener progressListener, boolean flush, boolean savingDisabled, CallbackInfo ci) {
      while (!((ITryFlushable)this.entityManager).c2me$tryFlush()) {
         ((IThreadExecutor)this.server).invokeRunTask();

         while (this.chunkSource.pollTask()) {
         }

         LockSupport.parkNanos("waiting for completion", 1000000L);
      }
   }
}
