package com.ishland.c2me.rewrites.chunkio.mixin;

import com.ishland.c2me.rewrites.chunkio.common.C2MEStorageVanillaInterface;
import java.util.SequencedMap;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.util.thread.PriorityConsecutiveExecutor;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.storage.IOWorker;
import net.minecraft.world.level.chunk.storage.RegionFileStorage;
import net.minecraft.world.level.chunk.storage.IOWorker.PendingStore;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(IOWorker.class)
public class MixinStorageIoWorker {
   @Mutable
   @Shadow
   @Final
   private SequencedMap<ChunkPos, PendingStore> pendingWrites;
   @Mutable
   @Shadow
   @Final
   private RegionFileStorage storage;
   @Mutable
   @Shadow
   @Final
   private AtomicBoolean shutdownRequested;
   @Mutable
   @Shadow
   @Final
   private PriorityConsecutiveExecutor consecutiveExecutor;

   @Inject(method = "<init>", at = @At("RETURN"))
   private void onInit(CallbackInfo ci) {
      if (this instanceof C2MEStorageVanillaInterface) {
         this.pendingWrites = null;
         this.storage = null;
         this.shutdownRequested = null;
         this.consecutiveExecutor = null;
      }
   }
}
