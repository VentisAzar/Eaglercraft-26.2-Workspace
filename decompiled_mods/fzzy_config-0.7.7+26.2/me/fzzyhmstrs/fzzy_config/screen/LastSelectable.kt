package me.fzzyhmstrs.fzzy_config.screen

import net.minecraft.client.gui.components.events.GuiEventListener

public interface LastSelectable {
   public var lastSelected: GuiEventListener?
      internal final set

   public abstract fun pushLast() {
   }

   public abstract fun popLast() {
   }

   public open fun resetHover(mouseX: Double, mouseY: Double) {
   }
}
