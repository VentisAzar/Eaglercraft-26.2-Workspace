package com.ishland.c2me.opts.scheduling.mixin.shutdown;

import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public class MixinMinecraftServer {
   @Shadow
   private long nextTickTimeNanos;
   @Shadow
   private long delayedTasksMaxNextTickTimeNanos;

   @Inject(method = "stopServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;waitUntilNextTick()V", shift = Shift.BEFORE))
   private void shutdownBeforeRunTasks(CallbackInfo ci) {
      this.delayedTasksMaxNextTickTimeNanos = this.nextTickTimeNanos = Util.getNanos() + 50000000L;
   }
}
