package me.fzzyhmstrs.fzzy_config.networking.impl

import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.networking.api.C2SPayloadHandler
import me.fzzyhmstrs.fzzy_config.networking.api.ClientPlayNetworkContext
import me.fzzyhmstrs.fzzy_config.networking.api.NetworkApi
import me.fzzyhmstrs.fzzy_config.networking.api.S2CPayloadHandler
import me.fzzyhmstrs.fzzy_config.networking.api.ServerPlayNetworkContext
import me.fzzyhmstrs.fzzy_config.registry.SyncedConfigRegistry
import me.fzzyhmstrs.fzzy_config.util.platform.impl.PlatformUtils
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.Context
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type
import net.minecraft.resources.Identifier
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player

internal object NetworkApiImpl : NetworkApi {
   public override fun canSend(id: Identifier, playerEntity: Player?): Boolean {
      return if (playerEntity is ServerPlayer) ServerPlayNetworking.canSend(playerEntity as ServerPlayer, id) else ClientPlayNetworking.canSend(id)
   }

   public override fun send(payload: CustomPacketPayload, playerEntity: Player?) {
      if (playerEntity is ServerPlayer) {
         ServerPlayNetworking.send(playerEntity as ServerPlayer, payload)
      } else {
         ClientPlayNetworking.send(payload)
      }
   }

   public override fun <T : CustomPacketPayload> registerS2C(id: Type<T>, codec: StreamCodec<in RegistryFriendlyByteBuf, T>, handler: S2CPayloadHandler<T>) {
      PayloadTypeRegistry.clientboundPlay().register(id, codec)
      if (PlatformUtils.INSTANCE.isClient()) {
         ClientPlayNetworking.registerGlobalReceiver(id, { payload: CustomPacketPayload, context: Context ->
            `$handler`.handle(payload, ClientPlayNetworkContext(context))
         })
      }
   }

   public override fun <T : CustomPacketPayload> registerC2S(id: Type<T>, codec: StreamCodec<in RegistryFriendlyByteBuf, T>, handler: C2SPayloadHandler<T>) {
      PayloadTypeRegistry.serverboundPlay().register(id, codec)
      ServerPlayNetworking.registerGlobalReceiver(
         id, { payload: CustomPacketPayload, context: net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.Context ->
            `$handler`.handle(payload, ServerPlayNetworkContext(context))
         }
      )
   }

   public override fun <T : CustomPacketPayload> registerLenientS2C(
      id: Type<T>,
      codec: StreamCodec<in RegistryFriendlyByteBuf, T>,
      handler: S2CPayloadHandler<T>
   ) {
      this.registerS2C(id, codec, handler)
   }

   public override fun <T : CustomPacketPayload> registerLenientC2S(
      id: Type<T>,
      codec: StreamCodec<in RegistryFriendlyByteBuf, T>,
      handler: C2SPayloadHandler<T>
   ) {
      this.registerC2S(id, codec, handler)
   }

   public override fun syncConfig(config: Config, server: MinecraftServer) {
      SyncedConfigRegistry.INSTANCE.manualSync$fzzy_config(config, server)
   }
}
