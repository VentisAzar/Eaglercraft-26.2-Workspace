package me.fzzyhmstrs.fzzy_config.screen.widget

import java.util.function.Supplier
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.math.MathKt
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomTextWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomWidget.MouseEvent
import me.fzzyhmstrs.fzzy_config.util.FcText
import net.minecraft.client.gui.ActiveTextCollector
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.TextAlignment
import net.minecraft.client.gui.narration.NarratedElementType
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.util.FormattedCharSequence

@SourceDebugExtension(["SMAP\nSuppliedTextWidget.kt\nKotlin\n*S Kotlin\n*F\n+ 1 SuppliedTextWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/SuppliedTextWidget\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,93:1\n1#2:94\n*E\n"])
public class SuppliedTextWidget(messageSupplier: Supplier<Component>, textRenderer: Font, width: Int, height: Int) : CustomTextWidget, TooltipChild {
   private final val messageSupplier: Supplier<Component>
   private final var horizontalAlignment: Float
   private final var overflowTooltip: Supplier<Component>?

   init {
      val var10005: Any = messageSupplier.get()
      super(0, 0, width, height, var10005 as Component, textRenderer)
      this.messageSupplier = messageSupplier
      this.horizontalAlignment = 0.5F
   }

   public constructor(messageSupplier: Supplier<Component>, textRenderer: Font) : this(
         messageSupplier, textRenderer, textRenderer.width((messageSupplier.get() as Component).getVisualOrderText()), textRenderer.lineHeight
      )
   public fun align(horizontalAlignment: Float): SuppliedTextWidget {
      this.horizontalAlignment = horizontalAlignment
      return this
   }

   public fun supplyTooltipOnOverflow(tooltipText: Supplier<Component>): SuppliedTextWidget {
      this.overflowTooltip = tooltipText
      return this
   }

   public override fun visitLines(textConsumer: ActiveTextCollector) {
      val var10000: Any = this.messageSupplier.get()
      val text: Component = var10000 as Component
      val i: Int = this.getWidth()
      val j: Int = this.getFont().width(text as FormattedText)
      val k: Int = this.getX() + MathKt.roundToInt(this.horizontalAlignment * (float)Math.max(i - j, 0))
      val l: Int = this.getY() + (this.getHeight() - this.getFont().lineHeight) / 2
      val var9: FormattedCharSequence
      if (j > i) {
         val var8: FcText = FcText.INSTANCE
         val var10003: Font = this.getFont()
         var9 = var8.trim(text, i, var10003)
      } else {
         var9 = text.getVisualOrderText()
      }

      textConsumer.accept(TextAlignment.LEFT, k, l, var9)
   }

   public override fun onPress(event: MouseEvent): Boolean {
      return false
   }

   public override fun provideTooltipLines(mouseX: Int, mouseY: Int, parentSelected: Boolean, keyboardFocused: Boolean): List<Component> {
      if ((!parentSelected || !this.isFocused()) && !this.isMouseOver((double)mouseX, (double)mouseY)) {
         return TooltipChild.Companion.EMPTY
      } else {
         if (this.overflowTooltip != null) {
            var var10000: java.util.List = CollectionsKt.listOf(this.overflowTooltip.get())
            if (var10000 != null) {
               var10000 = if (this.getFont().width(var10000.get(0) as FormattedText) > this.getWidth()) var10000 else null
               if (var10000 != null) {
                  return var10000
               }
            }
         }

         return TooltipChild.Companion.EMPTY
      }
   }

   protected open fun updateWidgetNarration(builder: NarrationElementOutput) {
      if (this.overflowTooltip != null) {
         builder.add(NarratedElementType.TITLE, this.overflowTooltip.get())
      }
   }
}
