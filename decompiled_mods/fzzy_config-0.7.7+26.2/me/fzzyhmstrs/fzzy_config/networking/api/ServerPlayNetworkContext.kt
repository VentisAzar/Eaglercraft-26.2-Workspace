package me.fzzyhmstrs.fzzy_config.networking.api

import me.fzzyhmstrs.fzzy_config.api.ConfigApi
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.Context
import net.minecraft.network.ConnectionProtocol
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.PacketFlow
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player

public class ServerPlayNetworkContext(context: Context) : NetworkContext<ServerPlayer> {
   private final val context: Context

   init {
      this.context = context
   }

   public override fun execute(runnable: Runnable) {
      this.context.server().execute(runnable)
   }

   public override fun disconnect(reason: Component) {
      this.context.responseSender().disconnect(reason)
   }

   public override fun canReply(id: Identifier): Boolean {
      return ServerPlayNetworking.canSend(this.player(), id)
   }

   public override fun reply(payload: CustomPacketPayload) {
      this.context.responseSender().sendPacket(payload)
   }

   @JvmOverloads
   public fun sendToAllPlayers(payload: CustomPacketPayload, skipCurrentPlayer: Boolean = true) {
      for (var10000 in this.context.server().getPlayerList().getPlayers()) {
         val player: ServerPlayer = var10000 as ServerPlayer
         if (!skipCurrentPlayer || !(var10000 as ServerPlayer == this.player())) {
            ConfigApi.INSTANCE.network().send(payload, player as Player)
         }
      }
   }

   public open fun player(): ServerPlayer {
      val var10000: ServerPlayer = this.context.player()
      return var10000
   }

   public override fun networkPhase(): ConnectionProtocol {
      return ConnectionProtocol.PLAY
   }

   public override fun networkSide(): PacketFlow {
      return PacketFlow.CLIENTBOUND
   }

   @JvmOverloads
   fun sendToAllPlayers(payload: CustomPacketPayload) {
      sendToAllPlayers$default(this, payload, false, 2, null)
   }
}
