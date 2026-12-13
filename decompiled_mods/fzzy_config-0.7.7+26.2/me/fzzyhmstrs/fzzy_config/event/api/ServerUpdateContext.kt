package me.fzzyhmstrs.fzzy_config.event.api

import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer

public class ServerUpdateContext(server: MinecraftServer, player: ServerPlayer?) {
   private final val server: MinecraftServer
   private final val player: ServerPlayer?

   init {
      this.server = server
      this.player = player
   }

   public fun getServer(): MinecraftServer {
      return this.server
   }

   public fun getPlayer(): ServerPlayer? {
      return this.player
   }
}
