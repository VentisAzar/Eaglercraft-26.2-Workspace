package me.fzzyhmstrs.fzzy_config.screen.widget.custom

import me.fzzyhmstrs.fzzy_config.FC
import me.fzzyhmstrs.fzzy_config.api.ConfigApi
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomWidget.KeyEvent
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomWidget.MouseEvent
import me.fzzyhmstrs.fzzy_config.util.FcText
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.ActiveTextCollector
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.TextAlignment
import net.minecraft.client.gui.components.AbstractStringWidget
import net.minecraft.client.input.CharacterEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.util.FormattedCharSequence
import org.jetbrains.annotations.ApiStatus.Internal

public abstract class CustomTextWidget : AbstractStringWidget, CustomWidget {
   open fun CustomTextWidget(x: Int, y: Int, width: Int, height: Int, message: Component, textRenderer: Font) {
      super(x, y, width, height, message, textRenderer)
   }

   public open fun visitLines(textConsumer: ActiveTextCollector) {
      val var10000: Component = this.message
      val i: Int = this.getWidth()
      val j: Int = this.getFont().width(var10000 as FormattedText)
      val k: Int = this.getX() + this.getWidth() / 2
      val l: Int = this.getY() + (this.getHeight() - this.getFont().lineHeight) / 2
      val var9: FormattedCharSequence
      if (j > i) {
         val var8: FcText = FcText.INSTANCE
         val var10003: Font = this.getFont()
         var9 = var8.trim(var10000, i, var10003)
      } else {
         var9 = var10000.getVisualOrderText()
      }

      textConsumer.accept(TextAlignment.CENTER, k, l, var9)
   }

   public open fun renderCustom(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, deltaTicks: Float) {
   }

   public fun extractWidgetRenderState(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, deltaTicks: Float) {
      this.renderCustom(context, mouseX, mouseY, deltaTicks)
      super.extractWidgetRenderState(context, mouseX, mouseY, deltaTicks)
   }

   public open fun onPress(event: MouseEvent): Boolean {
      return false
   }

   @Internal
   public fun mouseClicked(click: MouseButtonEvent, doubled: Boolean): Boolean {
      return this.onMouse(CustomWidget.OnClick(click, doubled))
   }

   @Internal
   public fun onClick(click: MouseButtonEvent, doubled: Boolean) {
      if (ConfigApi.platform().isDev()) {
         throw IllegalStateException("CustomPressableWidget onClick method called. This is a bug in 0.7.3! See the source for information.")
      } else {
         FC.INSTANCE.LOGGER.error("CustomPressableWidget onClick method called. This is a bug in 0.7.3! See the source for information.")
      }
   }

   public override fun onMouse(event: MouseEvent): Boolean {
      if (!this.isActive()) {
         return false
      } else if (this.isMouse(event) && this.isMouseOver(event.x(), event.y()) && this.onPress(event)) {
         this.playDownSound(Minecraft.getInstance().getSoundManager())
         return true
      } else {
         return false
      }
   }

   @Internal
   public fun mouseDragged(click: MouseButtonEvent, offsetX: Double, offsetY: Double): Boolean {
      return this.isValidClickButton(click.buttonInfo()) && this.onMouseDrag(CustomWidget.OnDrag(click, offsetX, offsetY))
   }

   @Internal
   protected fun onDrag(click: MouseButtonEvent, offsetX: Double, offsetY: Double) {
      if (ConfigApi.platform().isDev()) {
         throw IllegalStateException("CustomPressableWidget onDrag method called. This is a bug in 0.7.3! See the source for information.")
      } else {
         FC.INSTANCE.LOGGER.error("CustomPressableWidget onDrag method called. This is a bug in 0.7.3! See the source for information.")
         super.onDrag(click, offsetX, offsetY)
      }
   }

   @Internal
   public fun mouseReleased(click: MouseButtonEvent): Boolean {
      return this.isValidClickButton(click.buttonInfo()) && this.onMouseRelease(CustomWidget.OnRelease(click))
   }

   @Internal
   public fun onRelease(click: MouseButtonEvent) {
      if (ConfigApi.platform().isDev()) {
         throw IllegalStateException("CustomPressableWidget onRelease method called. This is a bug in 0.7.3! See the source for information.")
      } else {
         FC.INSTANCE.LOGGER.error("CustomPressableWidget onRelease method called. This is a bug in 0.7.3! See the source for information.")
         super.onRelease(click)
      }
   }

   @Internal
   public fun mouseScrolled(mouseX: Double, mouseY: Double, horizontalAmount: Double, verticalAmount: Double): Boolean {
      return this.onMouseScroll(CustomWidget.OnScroll(mouseX, mouseY, horizontalAmount, verticalAmount))
   }

   @Internal
   public fun keyPressed(input: net.minecraft.client.input.KeyEvent): Boolean {
      return this.onKey(CustomWidget.KeyEvent(input))
   }

   public override fun onKey(event: KeyEvent): Boolean {
      return false
   }

   @Internal
   public fun keyReleased(input: net.minecraft.client.input.KeyEvent): Boolean {
      return this.onKeyRelease(CustomWidget.KeyEvent(input))
   }

   @Internal
   public fun charTyped(input: CharacterEvent): Boolean {
      return this.onChar(CustomWidget.CharEvent(input))
   }
}
