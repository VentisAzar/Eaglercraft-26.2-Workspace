package me.fzzyhmstrs.fzzy_config.event.api.v2

import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.event.api.ServerUpdateContext
import net.minecraft.resources.Identifier

@FunctionalInterface
public fun interface OnUpdateServerListener {
   public abstract fun onChanged(id: Identifier, config: Config, context: ServerUpdateContext) {
   }
}
