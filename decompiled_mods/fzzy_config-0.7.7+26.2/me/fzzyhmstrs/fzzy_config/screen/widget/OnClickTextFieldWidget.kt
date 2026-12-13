package me.fzzyhmstrs.fzzy_config.screen.widget

import java.util.function.Supplier
import me.fzzyhmstrs.fzzy_config.Fzzy_configKt
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomTextWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomWidget.KeyEvent
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomWidget.MouseEvent
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.RenderUtil
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.ActiveTextCollector
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.TextAlignment
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.network.chat.MutableComponent
import net.minecraft.util.FormattedCharSequence

public class OnClickTextFieldWidget(textSupplier: Supplier<String>, onClick: me.fzzyhmstrs.fzzy_config.screen.widget.OnClickTextFieldWidget.OnInteractAction)
   : CustomTextWidget {
   private final val textSupplier: Supplier<String>
   private final val onClick: me.fzzyhmstrs.fzzy_config.screen.widget.OnClickTextFieldWidget.OnInteractAction
   private final val textures: TextureProvider

   init {
      val var10005: Component = FcText.INSTANCE.EMPTY
      val var10006: Font = Minecraft.getInstance().font
      super(0, 0, 110, 20, var10005, var10006)
      this.textSupplier = textSupplier
      this.onClick = onClick
      this.textures = TextureSet(
         Fzzy_configKt.simpleId("widget/text_field"), Fzzy_configKt.simpleId("widget/text_field"), Fzzy_configKt.simpleId("widget/text_field_highlighted")
      )
   }

   public override fun visitLines(textConsumer: ActiveTextCollector) {
      var var10000: FcText = FcText.INSTANCE
      val var10001: Any = this.textSupplier.get()
      val text: MutableComponent = var10000.literal(var10001 as java.lang.String)
      val i: Int = this.getWidth() - 8
      val j: Int = this.getFont().width(text as FormattedText)
      val k: Int = this.getX() + 4
      val l: Int = this.getY() + (this.getHeight() - this.getFont().lineHeight + 1) / 2
      val var9: FormattedCharSequence
      if (j > i) {
         var10000 = FcText.INSTANCE
         val var10: Component = text as Component
         val var10003: Font = this.getFont()
         var9 = var10000.trim(var10, i, var10003)
      } else {
         var9 = text.getVisualOrderText()
      }

      textConsumer.accept(TextAlignment.LEFT, k, l, var9)
   }

   public override fun renderCustom(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, deltaTicks: Float) {
      RenderUtil.INSTANCE
         .drawNineSlice(context, this.textures.get(this.active, this.isHoveredOrFocused()), this.getX(), this.getY(), this.width, this.height, this.alpha)
      }

   public override fun onPress(event: MouseEvent): Boolean {
      this.onClick.interact(this, false, 0, 0, 0)
      return true
   }

   public override fun onKey(event: KeyEvent): Boolean {
      if (this.isFocused() && !this.isNavigation(event.key())) {
         if (event.isEnterOrSpace()) {
            this.onClick.interact(this, false, event.key(), event.scancode(), event.modifiers())
         } else {
            this.onClick.interact(this, true, event.key(), event.scancode(), event.modifiers())
         }

         return true
      } else {
         return false
      }
   }

   private fun isNavigation(keyCode: Int): Boolean {
      return keyCode == 258 || keyCode == 262 || keyCode == 263 || keyCode == 264 || keyCode == 265 || keyCode == 340 || keyCode == 344
   }

   @FunctionalInterface
   public fun interface OnInteractAction {
      public abstract fun interact(widget: OnClickTextFieldWidget, isKeyboard: Boolean, keyCode: Int, scanCode: Int, modifiers: Int) {
      }
   }
}
