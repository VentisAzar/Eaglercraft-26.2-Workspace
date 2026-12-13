package me.fzzyhmstrs.fzzy_config.screen.widget

import java.util.function.Consumer
import java.util.function.Supplier
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.RenderUtil
import net.minecraft.client.InputType
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.narration.NarratedElementType
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.client.sounds.SoundManager
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.Identifier
import net.minecraft.util.Mth

public class VerticalSliderWidget(wrappedValue: Supplier<Double>, x: Int, y: Int, width: Int, height: Int, message: Component, valueApplier: Consumer<Double>) : AbstractWidget(
      x, y, width, height, message
   ) {
   private final val wrappedValue: Supplier<Double>
   private final val valueApplier: Consumer<Double>
   private final var mouseHasBeenClicked: Boolean
   private final var sliderFocused: Boolean
   private final var value: Double

   init {
      this.wrappedValue = wrappedValue
      this.valueApplier = valueApplier
      val var10001: Any = this.wrappedValue.get()
      this.value = (var10001 as java.lang.Number).doubleValue()
   }

   private fun getTexture(): Identifier {
      return if (this.isFocused() && !this.sliderFocused) TEXTURE_HIGHLIGHTED else TEXTURE
   }

   private fun getHandlerTexture(): Identifier {
      return if (!this.isHovered && !this.sliderFocused) HANDLE else HANDLE_HIGHLIGHTED
   }

   protected open fun extractWidgetRenderState(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
      if (this.wrappedValue.get().doubleValue() != this.value) {
         val var10001: Any = this.wrappedValue.get()
         this.value = (var10001 as java.lang.Number).doubleValue()
      }

      RenderUtil.INSTANCE.drawNineSlice(context, this.getTexture(), this.getX(), this.getY(), this.getWidth(), this.getHeight())
      RenderUtil.INSTANCE
         .drawNineSlice(context, this.getHandlerTexture(), this.getX(), this.getY() + (int)(this.value * (double)(this.height - 8)), this.getWidth(), 8)
      }

   public open fun setFocused(focused: Boolean) {
      super.setFocused(focused)
      if (!focused) {
         this.sliderFocused = false
      } else {
         val var10000: InputType = Minecraft.getInstance().getLastInputType()
         if (var10000 === InputType.MOUSE || var10000 === InputType.KEYBOARD_TAB) {
            this.sliderFocused = true
         }
      }
   }

   public open fun keyPressed(input: KeyEvent): Boolean {
      if (input.isSelection()) {
         this.sliderFocused = !this.sliderFocused
         return true
      } else {
         if (this.sliderFocused) {
            val bl: Boolean = input.isUp()
            if (bl || input.isDown()) {
               this.setValue(this.value + (double)((if (bl) -1.0F else 1.0F) / (float)(this.height - 8)))
               return true
            }
         }

         return false
      }
   }

   public open fun onClick(click: MouseButtonEvent, doubled: Boolean) {
      this.mouseHasBeenClicked = true
      this.setValueFromMouse(click.y())
   }

   protected open fun onDrag(click: MouseButtonEvent, offsetX: Double, offsetY: Double) {
      this.setValueFromMouse(click.y())
      super.onDrag(click, offsetX, offsetY)
   }

   public open fun playDownSound(soundManager: SoundManager) {
   }

   public open fun onRelease(click: MouseButtonEvent) {
      if (this.mouseHasBeenClicked) {
         super.playDownSound(Minecraft.getInstance().getSoundManager())
      }
   }

   private fun setValueFromMouse(mouseY: Double) {
      this.setValue((mouseY - (double)(this.getY() + 4)) / (double)(this.height - 8))
   }

   private fun setValue(value: Double) {
      val d: Double = this.value
      this.value = Mth.clamp(value, 0.0, 1.0)
      if (d != this.value) {
         this.valueApplier.accept(this.value)
      }
   }

   protected open fun createNarrationMessage(): MutableComponent {
      val var10000: FcText = FcText.INSTANCE
      val var1: Array<Any> = arrayOfNulls(1)
      val var10004: Component = this.message
      var1[0] = var10004
      return var10000.translate("gui.narrate.slider", var1)
   }

   protected open fun updateWidgetNarration(builder: NarrationElementOutput) {
      val var10001: NarratedElementType = NarratedElementType.TITLE
      val var10002: MutableComponent = this.createNarrationMessage()
      builder.add(var10001, var10002 as Component)
      if (this.active) {
         if (this.isFocused()) {
            builder.add(NarratedElementType.USAGE, FcText.INSTANCE.translate("fc.button.slider.usage.focused") as Component)
         } else {
            builder.add(NarratedElementType.USAGE, FcText.INSTANCE.translate("narration.slider.usage.hovered") as Component)
         }
      }
   }

   public companion object {
      private final val TEXTURE: Identifier
      private final val TEXTURE_HIGHLIGHTED: Identifier
      private final val HANDLE: Identifier
      private final val HANDLE_HIGHLIGHTED: Identifier
   }
}
