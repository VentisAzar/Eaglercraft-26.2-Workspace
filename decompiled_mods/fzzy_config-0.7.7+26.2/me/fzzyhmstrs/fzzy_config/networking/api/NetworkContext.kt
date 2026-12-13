package me.fzzyhmstrs.fzzy_config.networking.api

import net.minecraft.network.ConnectionProtocol
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.PacketFlow
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.Identifier
import net.minecraft.world.entity.player.Player

public interface NetworkContext<T extends Player> {
   public abstract fun execute(runnable: Runnable) {
   }

   public abstract fun disconnect(reason: Component) {
   }

   public abstract fun canReply(id: Identifier): Boolean {
   }

   public abstract fun reply(payload: CustomPacketPayload) {
   }

   public abstract fun player(): Any {
   }

   public abstract fun networkPhase(): ConnectionProtocol {
   }

   public abstract fun networkSide(): PacketFlow {
   }
}
