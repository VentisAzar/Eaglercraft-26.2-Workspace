package me.fzzyhmstrs.fzzy_config.networking.api

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.Context
import net.minecraft.client.player.LocalPlayer
import net.minecraft.network.ConnectionProtocol
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.PacketFlow
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.Identifier

public class ClientPlayNetworkContext(context: Context) : NetworkContext<LocalPlayer> {
   private final val context: Context

   init {
      this.context = context
   }

   public override fun execute(runnable: Runnable) {
      this.context.client().execute(runnable)
   }

   public override fun disconnect(reason: Component) {
      this.context.responseSender().disconnect(reason)
   }

   public override fun canReply(id: Identifier): Boolean {
      return ClientPlayNetworking.canSend(id)
   }

   public override fun reply(payload: CustomPacketPayload) {
      this.context.responseSender().sendPacket(payload)
   }

   public open fun player(): LocalPlayer {
      val var10000: LocalPlayer = this.context.player()
      return var10000
   }

   public override fun networkPhase(): ConnectionProtocol {
      return ConnectionProtocol.PLAY
   }

   public override fun networkSide(): PacketFlow {
      return PacketFlow.SERVERBOUND
   }
}
