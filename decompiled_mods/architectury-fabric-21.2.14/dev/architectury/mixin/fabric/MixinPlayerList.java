package dev.architectury.mixin.fabric;

import dev.architectury.event.events.common.PlayerEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.Entity.RemovalReason;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerList.class)
public class MixinPlayerList {
   @Inject(method = "respawn", at = @At("RETURN"))
   private void respawn(ServerPlayer serverPlayer, boolean bl, RemovalReason removalReason, CallbackInfoReturnable<ServerPlayer> cir) {
      PlayerEvent.PLAYER_RESPAWN.invoker().respawn((ServerPlayer)cir.getReturnValue(), bl, removalReason);
   }
}
