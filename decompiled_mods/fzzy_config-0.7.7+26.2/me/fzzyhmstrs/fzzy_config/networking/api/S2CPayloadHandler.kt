package me.fzzyhmstrs.fzzy_config.networking.api

import net.minecraft.client.player.LocalPlayer
import net.minecraft.network.protocol.common.custom.CustomPacketPayload

@FunctionalInterface
public fun interface S2CPayloadHandler<T extends CustomPacketPayload> : PayloadHandler<T, LocalPlayer, ClientPlayNetworkContext> {
   public abstract fun handle(payload: Any, context: ClientPlayNetworkContext) {
   }
}
