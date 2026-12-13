package me.fzzyhmstrs.fzzy_config.screen

import net.minecraft.client.gui.components.events.GuiEventListener

public interface SuggestionWindowListener {
   public abstract fun setSuggestionWindowElement(element: GuiEventListener?) {
   }
}
