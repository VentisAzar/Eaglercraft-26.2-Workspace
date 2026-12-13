package me.fzzyhmstrs.fzzy_config.screen.widget

import net.minecraft.resources.Identifier

public fun interface TextureProvider {
   public abstract fun get(enabled: Boolean, focused: Boolean): Identifier {
   }
}
