package dev.architectury.mixin.fabric;

import dev.architectury.event.events.common.PlayerEvent;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerAdvancements.class)
public class MixinPlayerAdvancements {
   @Shadow
   private ServerPlayer player;

   @Inject(
      method = "award",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/advancements/AdvancementRewards;grant(Lnet/minecraft/server/level/ServerPlayer;)V",
         shift = Shift.AFTER
      )
   )
   private void award(AdvancementHolder advancement, String string, CallbackInfoReturnable<Boolean> cir) {
      PlayerEvent.PLAYER_ADVANCEMENT.invoker().award(this.player, advancement);
   }
}
