package me.fzzyhmstrs.fzzy_config.networking.api

import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.server.level.ServerPlayer

@FunctionalInterface
public fun interface C2SPayloadHandler<T extends CustomPacketPayload> : PayloadHandler<T, ServerPlayer, ServerPlayNetworkContext> {
   public abstract fun handle(payload: Any, context: ServerPlayNetworkContext) {
   }
}
