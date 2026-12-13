package me.fzzyhmstrs.fzzy_config.screen.widget

import me.fzzyhmstrs.fzzy_config.config.ConfigAction
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomTextWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomWidget.MouseEvent
import net.minecraft.client.gui.ActiveTextCollector
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.ActiveTextCollector.ClickableStyleFinder
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Style

public class ClickableTextWidget(parent: Screen, message: Component, textRenderer: Font) : CustomTextWidget(
      0, 0, textRenderer.width(message.getVisualOrderText()), textRenderer.lineHeight, message, textRenderer
   ) {
   private final val parent: Screen

   init {
      this.parent = parent
   }

   public override fun onPress(event: MouseEvent): Boolean {
      val clickHandler: ClickableStyleFinder = ClickableStyleFinder(this.getFont(), (int)event.x(), (int)event.y())
      this.visitLines(clickHandler as ActiveTextCollector)
      val style: Style = clickHandler.result()
      label16@
      if (style != null && style.getClickEvent() != null) {
         val var10000: ClickEvent = style.getClickEvent()
         return var10000 != null && ConfigAction.Companion.handleClickEvent$fzzy_config(var10000)
      } else {
         return false
      }
   }
}
