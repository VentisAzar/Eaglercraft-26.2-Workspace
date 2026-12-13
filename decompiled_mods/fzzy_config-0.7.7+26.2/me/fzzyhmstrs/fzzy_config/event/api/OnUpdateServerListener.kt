package me.fzzyhmstrs.fzzy_config.event.api

import me.fzzyhmstrs.fzzy_config.config.Config
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerPlayer

/** @deprecated */
@Deprecated(message = "Scheduled for removal 0.9.0. Will stop functioning by 0.8.0. Will not crash in 0.8.0, but will not be wired in any more. Replace with the v2 version. This may not be called in all cases, potentially skipping needed events")
@FunctionalInterface
public fun interface OnUpdateServerListener {
   @Deprecated(message = "Scheduled for removal 0.9.0. Will stop functioning by 0.8.0. Will not crash in 0.8.0, but will not be wired in any more. Replace with the v2 version. This may not be called in all cases, potentially skipping needed events")
   public abstract fun onChanged(id: Identifier, config: Config, player: ServerPlayer) {
   }
}
