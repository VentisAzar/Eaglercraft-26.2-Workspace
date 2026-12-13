package me.fzzyhmstrs.fzzy_config.event.api

import me.fzzyhmstrs.fzzy_config.config.Config
import net.minecraft.resources.Identifier

@FunctionalInterface
public fun interface OnSyncClientListener {
   public abstract fun onSync(id: Identifier, config: Config) {
   }
}
