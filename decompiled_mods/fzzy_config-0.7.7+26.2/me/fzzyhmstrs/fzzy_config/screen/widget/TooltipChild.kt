package me.fzzyhmstrs.fzzy_config.screen.widget

import net.minecraft.network.chat.Component

public interface TooltipChild {
   @JvmStatic
   TooltipChild.Companion Companion = TooltipChild.Companion.$$INSTANCE;

   public open fun provideTooltipLines(mouseX: Int, mouseY: Int, parentSelected: Boolean, keyboardFocused: Boolean): List<Component> {
      return Companion.EMPTY
   }

   public open fun provideNarrationLines(): List<Component> {
      return this.provideTooltipLines(0, 0, true, true)
   }

   public companion object {
      public final val EMPTY: List<Component> = CollectionsKt.emptyList()
   }
}
