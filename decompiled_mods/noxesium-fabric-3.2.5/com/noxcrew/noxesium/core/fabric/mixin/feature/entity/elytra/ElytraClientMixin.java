package com.noxcrew.noxesium.core.fabric.mixin.feature.entity.elytra;

import com.noxcrew.noxesium.api.NoxesiumApi;
import com.noxcrew.noxesium.api.component.GameComponents;
import com.noxcrew.noxesium.api.network.NoxesiumServerboundNetworking;
import com.noxcrew.noxesium.core.fabric.feature.entity.FallFlyingEntityExtension;
import com.noxcrew.noxesium.core.network.serverbound.ServerboundGlidePacket;
import com.noxcrew.noxesium.core.network.serverbound.ServerboundLandPacket;
import com.noxcrew.noxesium.core.registry.CommonGameComponentTypes;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.ElytraOnPlayerSoundInstance;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class ElytraClientMixin implements FallFlyingEntityExtension {
   @Unique
   private boolean noxesium$fallFlying = false;
   @Unique
   private Future<?> noxesium$elytraCoyoteTask = null;
   @Unique
   @Nullable
   private ElytraOnPlayerSoundInstance noxesium$elytraSoundInstance = null;

   @Shadow
   protected abstract boolean canGlide();

   @Shadow
   public abstract void stopFallFlying();

   @Override
   public void noxesium$startFallFlying() {
      this.noxesium$fallFlying = true;
      NoxesiumServerboundNetworking.send(new ServerboundGlidePacket(true));
      if (this instanceof LocalPlayer localPlayer && (this.noxesium$elytraSoundInstance == null || this.noxesium$elytraSoundInstance.isStopped())) {
         this.noxesium$elytraSoundInstance = new ElytraOnPlayerSoundInstance(localPlayer);
         Minecraft.getInstance().getSoundManager().play(this.noxesium$elytraSoundInstance);
      }
   }

   @Override
   public void noxesium$stopFallFlying() {
      this.noxesium$fallFlying = false;
      if (this.noxesium$elytraCoyoteTask != null) {
         this.noxesium$elytraCoyoteTask.cancel(true);
      }

      this.noxesium$elytraCoyoteTask = null;
      NoxesiumServerboundNetworking.send(new ServerboundGlidePacket(false));
   }

   @Inject(method = "pushEntities", at = @At("HEAD"))
   public void updateFallFlying(CallbackInfo ci) {
      if (GameComponents.getInstance().noxesium$hasComponent(CommonGameComponentTypes.CLIENT_AUTHORITATIVE_ELYTRA)) {
         if (this == Minecraft.getInstance().player) {
            if (this.noxesium$fallFlying) {
               if (!this.canGlide() && this.noxesium$elytraCoyoteTask == null) {
                  Long extraTime = (Long)GameComponents.getInstance().noxesium$getComponentOr(CommonGameComponentTypes.ELYTRA_COYOTE_TIME_MS, () -> 0L);
                  if (extraTime <= 0L) {
                     this.stopFallFlying();
                  } else {
                     NoxesiumServerboundNetworking.send(new ServerboundLandPacket());
                     this.noxesium$elytraCoyoteTask = NoxesiumApi.getInstance()
                        .getThreadPool()
                        .schedule(() -> Minecraft.getInstance().schedule(this::stopFallFlying), extraTime, TimeUnit.MILLISECONDS);
                  }
               }
            }
         }
      }
   }

   @Inject(method = "stopFallFlying", at = @At("HEAD"), cancellable = true)
   private void stopFallFlying(CallbackInfo ci) {
      if (GameComponents.getInstance().noxesium$hasComponent(CommonGameComponentTypes.CLIENT_AUTHORITATIVE_ELYTRA)) {
         if (this == Minecraft.getInstance().player) {
            ci.cancel();
            this.noxesium$stopFallFlying();
         }
      }
   }

   @Inject(method = "isFallFlying", at = @At("HEAD"), cancellable = true)
   private void isFallFlying(CallbackInfoReturnable<Boolean> cir) {
      if (GameComponents.getInstance().noxesium$hasComponent(CommonGameComponentTypes.CLIENT_AUTHORITATIVE_ELYTRA)) {
         if (this == Minecraft.getInstance().player) {
            cir.setReturnValue(this.noxesium$fallFlying);
         }
      }
   }
}
