package me.fzzyhmstrs.fzzy_config.screen.widget.custom

import me.fzzyhmstrs.fzzy_config.FC
import me.fzzyhmstrs.fzzy_config.api.ConfigApi
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureProvider
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureSet
import me.fzzyhmstrs.fzzy_config.screen.widget.TooltipChild
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomWidget.KeyEvent
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomWidget.MouseEvent
import me.fzzyhmstrs.fzzy_config.util.PortingUtils
import me.fzzyhmstrs.fzzy_config.util.RenderUtil
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.ActiveTextCollector
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.GuiGraphicsExtractor.HoveredTextEffects
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.input.CharacterEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Style
import net.minecraft.resources.Identifier
import org.jetbrains.annotations.ApiStatus.Internal

public open class CustomPressableWidget(x: Int, y: Int, width: Int, height: Int, message: Component) : AbstractWidget(x, y, width, height, message),
   CustomWidget,
   TooltipChild {
   protected open val textures: TextureProvider

   init {
      this.textures = DEFAULT_TEXTURES
   }

   public open fun onPress() {
   }

   public open fun renderCustom(context: GuiGraphicsExtractor, x: Int, y: Int, width: Int, height: Int, mouseX: Int, mouseY: Int, delta: Float) {
      val var10000: Minecraft = Minecraft.getInstance()
      val i: Int = if (this.active) 16777215 else 10526880
      val var10002: Font = var10000.font
      this.drawMessage(context, var10002, x, y, width, height, PortingUtils.INSTANCE.fullAlpha(i))
   }

   public open fun renderBackground(context: GuiGraphicsExtractor, x: Int, y: Int, width: Int, height: Int, mouseX: Int, mouseY: Int, delta: Float) {
      RenderUtil.INSTANCE.drawNineSlice(context, this.textures.get(this.active, this.isHoveredOrFocused()), x, y, width, height, this.alpha)
   }

   protected open fun extractWidgetRenderState(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
      this.renderBackground(context, this.getX(), this.getY(), this.width, this.height, mouseX, mouseY, delta)
      this.renderCustom(context, this.getX(), this.getY(), this.width, this.height, mouseX, mouseY, delta)
   }

   public open fun drawMessage(context: GuiGraphicsExtractor, textRenderer: Font, x: Int, y: Int, width: Int, height: Int, color: Int) {
      this.drawScrollableText(context, textRenderer, x, y, width, height, 2, color)
   }

   protected open fun drawScrollableText(context: GuiGraphicsExtractor, textRenderer: Font, x: Int, y: Int, width: Int, height: Int, xMargin: Int, color: Int) {
      val i: Int = x + xMargin
      val j: Int = x + width - xMargin
      val var10000: ActiveTextCollector = context.textRendererForWidget(this, HoveredTextEffects.NONE)
      val var13: Component = if (color == -1) this.getMessage() else this.getMessage().copy().withStyle({ s: Style ->
         s.withColor(`$color`)
      }) as Component
      var10000.acceptScrollingWithDefaultCenter(var13, i, j, y, y + height)
   }

   @Deprecated(message = "Will be marked final in 0.8.0. Use onMouse instead")
   @Internal
   public open fun mouseClicked(click: MouseButtonEvent, doubled: Boolean): Boolean {
      return this.onMouse(CustomWidget.OnClick(click, doubled))
   }

   @Deprecated(message = "Won't work as intended, CustomPressableWidget calls onPress directly. Will be marked final in 0.8.0. Use onMouse instead.")
   @Internal
   public open fun onClick(click: MouseButtonEvent, doubled: Boolean) {
      if (ConfigApi.platform().isDev()) {
         throw IllegalStateException("CustomPressableWidget onClick method called. This is a bug in 0.7.3! See the source for information.")
      } else {
         FC.INSTANCE.LOGGER.error("CustomPressableWidget onClick method called. This is a bug in 0.7.3! See the source for information.")
         this.onPress()
      }
   }

   public override fun onMouse(event: MouseEvent): Boolean {
      if (!this.isActive()) {
         return false
      } else if (this.isMouse(event) && this.isMouseOver(event.x(), event.y())) {
         this.playDownSound(Minecraft.getInstance().getSoundManager())
         this.onPress()
         return true
      } else {
         return false
      }
   }

   @Deprecated(message = "Will be marked final in 0.8.0. Use onMouseDrag instead")
   @Internal
   public open fun mouseDragged(click: MouseButtonEvent, offsetX: Double, offsetY: Double): Boolean {
      return this.isValidClickButton(click.buttonInfo()) && this.onMouseDrag(CustomWidget.OnDrag(click, offsetX, offsetY))
   }

   @Deprecated(message = "Won't work as intended, CustomPressableWidget calls onMouseDrag instead. Will be marked final in 0.8.0. Use onMouseDrag instead.")
   @Internal
   protected open fun onDrag(click: MouseButtonEvent, offsetX: Double, offsetY: Double) {
      if (ConfigApi.platform().isDev()) {
         throw IllegalStateException("CustomPressableWidget onDrag method called. This is a bug in 0.7.3! See the source for information.")
      } else {
         FC.INSTANCE.LOGGER.error("CustomPressableWidget onDrag method called. This is a bug in 0.7.3! See the source for information.")
         super.onDrag(click, offsetX, offsetY)
      }
   }

   @Deprecated(message = "Will be marked final in 0.8.0. Use onMouseRelease instead")
   @Internal
   public open fun mouseReleased(click: MouseButtonEvent): Boolean {
      return this.isValidClickButton(click.buttonInfo()) && this.onMouseRelease(CustomWidget.OnRelease(click))
   }

   @Deprecated(message = "Won't work as intended, CustomPressableWidget calls onMouseRelease instead. Will be marked final in 0.8.0. Use onMouseRelease instead.")
   @Internal
   public open fun onRelease(click: MouseButtonEvent) {
      if (ConfigApi.platform().isDev()) {
         throw IllegalStateException("CustomPressableWidget onRelease method called. This is a bug in 0.7.3! See the source for information.")
      } else {
         FC.INSTANCE.LOGGER.error("CustomPressableWidget onRelease method called. This is a bug in 0.7.3! See the source for information.")
         super.onRelease(click)
      }
   }

   @Deprecated(message = "Will be marked final in 0.8.0. Use onMouseScroll instead")
   @Internal
   public open fun mouseScrolled(mouseX: Double, mouseY: Double, horizontalAmount: Double, verticalAmount: Double): Boolean {
      return this.onMouseScroll(CustomWidget.OnScroll(mouseX, mouseY, horizontalAmount, verticalAmount))
   }

   @Deprecated(message = "Will be marked final in 0.8.0. Use onKey instead")
   @Internal
   public open fun keyPressed(input: net.minecraft.client.input.KeyEvent): Boolean {
      return this.onKey(CustomWidget.KeyEvent(input))
   }

   public override fun onKey(event: KeyEvent): Boolean {
      if (!this.active || !this.visible) {
         return false
      } else if (event.isEnterOrSpace()) {
         this.playDownSound(Minecraft.getInstance().getSoundManager())
         this.onPress()
         return true
      } else {
         return false
      }
   }

   @Deprecated(message = "Will be marked final in 0.8.0. Use onKeyRelease instead")
   @Internal
   public open fun keyReleased(input: net.minecraft.client.input.KeyEvent): Boolean {
      return this.onKeyRelease(CustomWidget.KeyEvent(input))
   }

   @Deprecated(message = "Will be marked final in 0.8.0. Use onChar instead")
   @Internal
   public open fun charTyped(input: CharacterEvent): Boolean {
      return this.onChar(CustomWidget.CharEvent(input))
   }

   @Internal
   protected open fun updateWidgetNarration(builder: NarrationElementOutput) {
      this.defaultButtonNarrationText(builder)
   }

   public companion object {
      @JvmStatic
      protected final val tex: Identifier

      @JvmStatic
      protected final val disabled: Identifier

      @JvmStatic
      protected final val highlighted: Identifier

      public final val DEFAULT_TEXTURES: TextureSet
   }
}
