package me.fzzyhmstrs.fzzy_config.networking.api

import me.fzzyhmstrs.fzzy_config.config.Config
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type
import net.minecraft.resources.Identifier
import net.minecraft.server.MinecraftServer
import net.minecraft.world.entity.player.Player

public interface NetworkApi {
   public abstract fun canSend(id: Identifier, playerEntity: Player?): Boolean {
   }

   public abstract fun send(payload: CustomPacketPayload, playerEntity: Player?) {
   }

   public abstract fun <T : CustomPacketPayload> registerS2C(id: Type<T>, codec: StreamCodec<in RegistryFriendlyByteBuf, T>, handler: S2CPayloadHandler<T>) {
   }

   public abstract fun <T : CustomPacketPayload> registerC2S(id: Type<T>, codec: StreamCodec<in RegistryFriendlyByteBuf, T>, handler: C2SPayloadHandler<T>) {
   }

   public abstract fun <T : CustomPacketPayload> registerLenientS2C(
      id: Type<T>,
      codec: StreamCodec<in RegistryFriendlyByteBuf, T>,
      handler: S2CPayloadHandler<T>
   ) {
   }

   public abstract fun <T : CustomPacketPayload> registerLenientC2S(
      id: Type<T>,
      codec: StreamCodec<in RegistryFriendlyByteBuf, T>,
      handler: C2SPayloadHandler<T>
   ) {
   }

   public abstract fun syncConfig(config: Config, server: MinecraftServer) {
   }
}
