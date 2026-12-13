package me.fzzyhmstrs.fzzy_config.networking.api

import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.world.entity.player.Player

public interface PayloadHandler<T extends CustomPacketPayload, P extends Player, C extends NetworkContext<P>> {
   public abstract fun handle(payload: Any, context: Any) {
   }
}
