package me.fzzyhmstrs.fzzy_config.event.api

import me.fzzyhmstrs.fzzy_config.config.Config

@FunctionalInterface
public fun interface OnRegisteredClientListener {
   public abstract fun onRegistered(config: Config) {
   }
}
