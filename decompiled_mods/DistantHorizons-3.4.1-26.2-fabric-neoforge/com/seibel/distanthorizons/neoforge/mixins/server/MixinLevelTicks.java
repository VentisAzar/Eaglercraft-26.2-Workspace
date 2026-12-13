package com.seibel.distanthorizons.neoforge.mixins.server;

import com.seibel.distanthorizons.api.DhApi;
import net.minecraft.world.ticks.LevelTicks;
import net.minecraft.world.ticks.ScheduledTick;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelTicks.class)
public class MixinLevelTicks<T> {
   @Inject(method = "schedule", at = @At("HEAD"), cancellable = true)
   private void onChunkSave(ScheduledTick<T> tick, CallbackInfo ci) {
      if (DhApi.isDhThread()) {
         ci.cancel();
      }
   }
}
