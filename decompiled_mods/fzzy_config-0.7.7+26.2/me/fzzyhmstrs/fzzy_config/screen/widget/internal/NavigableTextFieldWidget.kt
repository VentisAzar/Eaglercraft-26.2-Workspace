package me.fzzyhmstrs.fzzy_config.screen.widget.internal

import me.fzzyhmstrs.fzzy_config.util.FcText
import net.minecraft.ChatFormatting
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent

internal class NavigableTextFieldWidget(textRenderer: Font, width: Int, height: Int, text: Component) : EditBox(textRenderer, width, height, text) {
   private final val textRenderer: Font
   private final val searchText: MutableComponent
   private final var clicked: Boolean

   init {
      this.textRenderer = textRenderer
      val var6: MutableComponent = FcText.INSTANCE.translate("fc.config.search").withStyle(arrayOf(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC))
      this.searchText = var6
   }

   public open fun keyPressed(input: KeyEvent): Boolean {
      if (this.isActive() && this.isFocused()) {
         if (input.isLeft()) {
            val var10000: java.lang.String = this.getValue()
            if (var10000.length() == 0) {
               return false
            }
         }

         if (input.isRight()) {
            val var2: java.lang.String = this.getValue()
            if (var2.length() == 0) {
               return false
            }
         }

         return super.keyPressed(input)
      } else {
         return false
      }
   }

   public open fun extractWidgetRenderState(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
      super.extractWidgetRenderState(context, mouseX, mouseY, delta)
      val var10000: java.lang.String = this.getValue()
      if (var10000.length() == 0 && !this.isFocused()) {
         context.text(
            this.textRenderer,
            this.searchText as Component,
            if (this.isBordered()) this.getX() + 4 else this.getX(),
            if (this.isBordered()) this.getY() + (this.height - 8) / 2 else this.getY(),
            -1
         )
      }
   }

   public open fun onClick(click: MouseButtonEvent, doubled: Boolean) {
      this.clicked = true
      super.onClick(click, doubled)
      this.clicked = false
   }

   public open fun moveCursorTo(cursor: Int, shiftKeyPressed: Boolean) {
      if (this.clicked) {
         this.setCursorPosition(cursor)
         if (!shiftKeyPressed) {
            this.setHighlightPos(this.getCursorPosition())
         }
      } else {
         super.moveCursorTo(cursor, shiftKeyPressed)
      }
   }
}
