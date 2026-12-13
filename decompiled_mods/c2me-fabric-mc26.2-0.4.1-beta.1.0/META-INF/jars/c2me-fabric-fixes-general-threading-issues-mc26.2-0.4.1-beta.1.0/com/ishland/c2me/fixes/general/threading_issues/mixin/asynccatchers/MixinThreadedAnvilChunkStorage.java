package com.ishland.c2me.fixes.general.threading_issues.mixin.asynccatchers;

import java.util.ConcurrentModificationException;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.util.thread.BlockableEventLoop;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkMap.class)
public class MixinThreadedAnvilChunkStorage {
   @Shadow
   @Final
   private BlockableEventLoop<Runnable> mainThreadExecutor;

   @Inject(method = "addEntity", at = @At("HEAD"))
   private void preventAsyncEntityLoad(CallbackInfo ci) {
      if (!this.mainThreadExecutor.isSameThread()) {
         ConcurrentModificationException e = new ConcurrentModificationException("Async entity load");
         e.printStackTrace();
         throw e;
      }
   }

   @Inject(method = "removeEntity", at = @At("HEAD"))
   private void preventAsyncEntityUnload(CallbackInfo ci) {
      if (!this.mainThreadExecutor.isSameThread()) {
         ConcurrentModificationException e = new ConcurrentModificationException("Async entity unload");
         e.printStackTrace();
         throw e;
      }
   }

   @Inject(method = "setChunkUnsaved", at = @At("HEAD"))
   private void onMarkChunkNeedsSaving(CallbackInfo ci) {
      if (!this.mainThreadExecutor.isSameThread()) {
         ConcurrentModificationException e = new ConcurrentModificationException("Async chunk modification");
         e.printStackTrace();
         throw e;
      }
   }
}
