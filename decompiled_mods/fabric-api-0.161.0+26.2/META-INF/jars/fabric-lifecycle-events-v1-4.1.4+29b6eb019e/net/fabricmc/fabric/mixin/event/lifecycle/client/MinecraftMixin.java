package net.fabricmc.fabric.mixin.event.lifecycle.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
   @Inject(at = @At("HEAD"), method = "tick")
   private void onStartTick(CallbackInfo info) {
      ((ClientTickEvents.StartTick)ClientTickEvents.START_CLIENT_TICK.invoker()).onStartTick((Minecraft)this);
   }

   @Inject(at = @At("RETURN"), method = "tick")
   private void onEndTick(CallbackInfo info) {
      ((ClientTickEvents.EndTick)ClientTickEvents.END_CLIENT_TICK.invoker()).onEndTick((Minecraft)this);
   }

   @Inject(at = @At(value = "INVOKE", target = "Lorg/slf4j/Logger;info(Ljava/lang/String;)V", shift = Shift.AFTER), method = "exitWorldAndClose")
   private void onStopping(CallbackInfo ci) {
      ((ClientLifecycleEvents.ClientStopping)ClientLifecycleEvents.CLIENT_STOPPING.invoker()).onClientStopping((Minecraft)this);
   }

   @Inject(
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;gameThread:Ljava/lang/Thread;", shift = Shift.AFTER, ordinal = 0, opcode = 181),
      method = "run"
   )
   private void onStart(CallbackInfo ci) {
      ((ClientLifecycleEvents.ClientStarted)ClientLifecycleEvents.CLIENT_STARTED.invoker()).onClientStarted((Minecraft)this);
   }

   @Inject(method = "updateLevelInEngines(Lnet/minecraft/client/multiplayer/ClientLevel;Z)V", at = @At("TAIL"))
   private void afterClientLevelChange(ClientLevel level, boolean stopSound, CallbackInfo ci) {
      if (level != null) {
         Minecraft client = (Minecraft)this;
         ((ClientLevelEvents.AfterClientLevelChange)ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.invoker()).afterLevelChange(client, level);
      }
   }
}
