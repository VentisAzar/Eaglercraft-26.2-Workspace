package net.fabricmc.fabric.mixin.event.lifecycle.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
abstract class ClientLevelMixin {
   @Inject(method = "tickEntities", at = @At("HEAD"))
   private void startLevelTick(CallbackInfo ci) {
      ((ClientTickEvents.StartLevelTick)ClientTickEvents.START_LEVEL_TICK.invoker()).onStartTick((ClientLevel)this);
   }

   @Inject(method = "tick", at = @At("RETURN"))
   public void endLevelTick(CallbackInfo ci) {
      ((ClientTickEvents.EndLevelTick)ClientTickEvents.END_LEVEL_TICK.invoker()).onEndTick((ClientLevel)this);
   }
}
