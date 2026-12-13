package net.fabricmc.fabric.mixin.networking;

import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerEntity.class)
abstract class ServerEntityMixin {
   @Shadow
   @Final
   private Entity entity;

   @Inject(method = "addPairing", at = @At("TAIL"))
   private void onStartTracking(ServerPlayer player, CallbackInfo ci) {
      ((EntityTrackingEvents.StartTracking)EntityTrackingEvents.START_TRACKING.invoker()).onStartTracking(this.entity, player);
   }

   @Inject(method = "removePairing", at = @At("HEAD"))
   private void onStopTracking(ServerPlayer player, CallbackInfo ci) {
      ((EntityTrackingEvents.StopTracking)EntityTrackingEvents.STOP_TRACKING.invoker()).onStopTracking(this.entity, player);
   }
}
