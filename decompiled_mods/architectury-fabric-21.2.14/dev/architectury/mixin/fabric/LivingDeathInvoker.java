package dev.architectury.mixin.fabric;

import dev.architectury.event.events.common.EntityEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({LivingEntity.class, Player.class, ServerPlayer.class})
public class LivingDeathInvoker {
   @Inject(method = "die", at = @At("HEAD"), cancellable = true)
   private void die(DamageSource source, CallbackInfo ci) {
      if (EntityEvent.LIVING_DEATH.invoker().die((LivingEntity)this, source).isFalse()) {
         ci.cancel();
      }
   }
}
