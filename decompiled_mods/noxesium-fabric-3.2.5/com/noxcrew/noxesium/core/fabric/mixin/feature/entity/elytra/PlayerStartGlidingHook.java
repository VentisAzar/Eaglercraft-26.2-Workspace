package com.noxcrew.noxesium.core.fabric.mixin.feature.entity.elytra;

import com.noxcrew.noxesium.api.component.GameComponents;
import com.noxcrew.noxesium.core.fabric.feature.entity.FallFlyingEntityExtension;
import com.noxcrew.noxesium.core.registry.CommonGameComponentTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerStartGlidingHook {
   @Shadow
   protected abstract boolean canGlide();

   @Inject(method = "startFallFlying", at = @At("HEAD"), cancellable = true)
   public void onStartGlidingByForce(CallbackInfo ci) {
      if (GameComponents.getInstance().noxesium$hasComponent(CommonGameComponentTypes.CLIENT_AUTHORITATIVE_ELYTRA)) {
         LocalPlayer player = Minecraft.getInstance().player;
         if (this == player) {
            ci.cancel();
            ((FallFlyingEntityExtension)this).noxesium$startFallFlying();
         }
      }
   }

   @Inject(method = "tryToStartFallFlying", at = @At("HEAD"), cancellable = true)
   public void onStartGliding(CallbackInfoReturnable<Boolean> cir) {
      if (GameComponents.getInstance().noxesium$hasComponent(CommonGameComponentTypes.CLIENT_AUTHORITATIVE_ELYTRA)) {
         LocalPlayer player = Minecraft.getInstance().player;
         if (this == player) {
            if (!player.isFallFlying() && this.canGlide() && !player.isInWater()) {
               cir.setReturnValue(false);
               ((FallFlyingEntityExtension)this).noxesium$startFallFlying();
            }
         }
      }
   }
}
