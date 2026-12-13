package me.fzzyhmstrs.fzzy_config.screen.widget.custom

import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Supplier
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureProvider
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureSet
import me.fzzyhmstrs.fzzy_config.screen.widget.TooltipChild
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.function.ConstSupplier
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.client.gui.components.Button.CreateNarration
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.Identifier

@SourceDebugExtension(["SMAP\nCustomButtonWidget.kt\nKotlin\n*S Kotlin\n*F\n+ 1 CustomButtonWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/custom/CustomButtonWidget\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,449:1\n1#2:450\n*E\n"])
public open class CustomButtonWidget protected constructor(x: Int,
   y: Int,
   width: Int,
   height: Int,
   message: Component,
   pressAction: Consumer<CustomButtonWidget>,
   narrationSupplier: me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget.ActiveNarrationSupplier? = null,
   narrationAppender: Consumer<NarrationElementOutput>? = null,
   child: TooltipChild? = null,
   textures: TextureProvider = CustomPressableWidget.Companion.DEFAULT_TEXTURES as TextureProvider,
   renderMessage: Boolean = true
) : CustomPressableWidget(x, y, width, height, message) {
   private final val pressAction: Consumer<CustomButtonWidget>
   private final val narrationSupplier: me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget.ActiveNarrationSupplier?
   private final val narrationAppender: Consumer<NarrationElementOutput>?
   private final val child: TooltipChild?
   protected open val textures: TextureProvider
   private final val renderMessage: Boolean

   protected final var activeSupplier: Supplier<Boolean>
      internal set

   protected final var messageSupplier: Supplier<Component>?
      internal set

   protected final var tooltipSupplier: Function<Boolean, Component>?
      internal set

   init {
      this.pressAction = pressAction
      this.narrationSupplier = narrationSupplier
      this.narrationAppender = narrationAppender
      this.child = child
      this.textures = textures
      this.renderMessage = renderMessage
      this.activeSupplier = DEFAULT_ACTIVE_SUPPLIER
   }

   public override fun onPress() {
      this.pressAction.accept(this)
   }

   public override fun renderCustom(context: GuiGraphicsExtractor, x: Int, y: Int, width: Int, height: Int, mouseX: Int, mouseY: Int, delta: Float) {
      if (this.renderMessage) {
         super.renderCustom(context, x, y, width, height, mouseX, mouseY, delta)
      }
   }

   public override fun renderBackground(context: GuiGraphicsExtractor, x: Int, y: Int, width: Int, height: Int, mouseX: Int, mouseY: Int, delta: Float) {
      val var10001: Any = this.activeSupplier.get()
      this.active = var10001 as java.lang.Boolean
      if (this.tooltipSupplier != null) {
         val var10000: Component = this.tooltipSupplier.apply(this.active)
         if (var10000 != null) {
            if (FcText.INSTANCE.isNotEmpty(var10000)) {
               this.setTooltip(Tooltip.create(var10000))
            } else {
               this.setTooltip(null)
            }
         }
      }

      super.renderBackground(context, x, y, width, height, mouseX, mouseY, delta)
   }

   public open fun getMessage(): Component {
      if (this.messageSupplier != null) {
         val var10000: Component = this.messageSupplier.get()
         if (var10000 != null) {
            return var10000
         }
      }

      val var1: Component = super.getMessage()
      return var1
   }

   protected open fun createNarrationMessage(): MutableComponent {
      var var10000: CustomButtonWidget.ActiveNarrationSupplier = this.narrationSupplier
      if (this.narrationSupplier == null) {
         var10000 = DEFAULT_ACTIVE_NARRATION_SUPPLIER
      }

      return var10000.createNarrationMessage(this.active, { 
         `this$0`.createNarrationMessage()
      })
   }

   public override fun provideTooltipLines(mouseX: Int, mouseY: Int, parentSelected: Boolean, keyboardFocused: Boolean): List<Component> {
      if (this.child != null) {
         val var10000: java.util.List = this.child.provideTooltipLines(mouseX, mouseY, parentSelected, keyboardFocused)
         if (var10000 != null) {
            return var10000
         }
      }

      return super.provideTooltipLines(mouseX, mouseY, parentSelected, keyboardFocused)
   }

   protected override fun updateWidgetNarration(builder: NarrationElementOutput) {
      super.updateWidgetNarration(builder)
      if (this.narrationAppender != null) {
         this.narrationAppender.accept(builder)
      }
   }

   @FunctionalInterface
   public fun interface ActiveNarrationSupplier {
      public abstract fun createNarrationMessage(active: Boolean, textSupplier: Supplier<MutableComponent>): MutableComponent {
      }
   }

   public class Builder(message: Component, onPress: Consumer<CustomButtonWidget>) {
      private final val message: Component
      private final val onPress: Consumer<CustomButtonWidget>
      private final var tooltip: Tooltip?
      private final var tooltipSupplier: Function<Boolean, Component>?
      private final var x: Int
      private final var y: Int
      private final var w: Int
      private final var h: Int
      private final var narrationSupplier: me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget.ActiveNarrationSupplier
      private final var narrationAppender: Consumer<NarrationElementOutput>
      private final var activeSupplier: Supplier<Boolean>
      private final var messageSupplier: Supplier<Component>?
      private final var textures: TextureProvider
      private final var child: TooltipChild?
      private final var renderMessage: Boolean

      init {
         this.message = message
         this.onPress = onPress
         this.w = 150
         this.h = 20
         this.narrationSupplier = CustomButtonWidget.Companion.DEFAULT_ACTIVE_NARRATION_SUPPLIER
         this.narrationAppender = { var0: NarrationElementOutput ->
         }
         this.activeSupplier = ConstSupplier<>(true)
         this.textures = CustomPressableWidget.Companion.DEFAULT_TEXTURES
         this.renderMessage = true
      }

      public constructor(onPress: Consumer<CustomButtonWidget>) : this(FcText.INSTANCE.EMPTY, onPress)
      public fun position(x: Int, y: Int): me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget.Builder {
         this.x = x
         this.y = y
         return this
      }

      public fun width(width: Int): me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget.Builder {
         this.w = width
         return this
      }

      public fun height(height: Int): me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget.Builder {
         this.h = height
         return this
      }

      public fun size(width: Int, height: Int): me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget.Builder {
         this.w = width
         this.h = height
         return this
      }

      public fun dimensions(x: Int, y: Int, width: Int, height: Int): me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget.Builder {
         return this.position(x, y).size(width, height)
      }

      public fun tooltip(tooltip: Tooltip?): me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget.Builder {
         this.tooltip = tooltip
         return this
      }

      public fun tooltip(tooltip: Component?): me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget.Builder {
         this.tooltip = if (tooltip != null) Tooltip.create(tooltip) else null
         return this
      }

      public fun tooltipSupplier(tooltipSupplier: Function<Boolean, Component>): me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget.Builder {
         this.tooltipSupplier = tooltipSupplier
         return this
      }

      @Deprecated(message = "Custom button widgets now use ActiveNarrationSupplier. Use the overload accepting that.")
      public fun narrationSupplier(narrationSupplier: CreateNarration): me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget.Builder {
         this.narrationSupplier = { var1: Boolean, textSupplier: Supplier ->
            val var10000: MutableComponent = `$narrationSupplier`.createNarrationMessage(textSupplier)
            var10000
         }
         return this
      }

      public fun narrationSupplier(narrationSupplier: me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget.ActiveNarrationSupplier): me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget.Builder {
         this.narrationSupplier = narrationSupplier
         return this
      }

      public fun narrationAppender(narrationAppender: Consumer<NarrationElementOutput>): me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget.Builder {
         this.narrationAppender = narrationAppender
         return this
      }

      public fun active(active: Boolean): me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget.Builder {
         this.activeSupplier = ConstSupplier<>(active)
         return this
      }

      public fun activeSupplier(activeSupplier: Supplier<Boolean>): me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget.Builder {
         this.activeSupplier = activeSupplier
         return this
      }

      public fun child(child: TooltipChild): me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget.Builder {
         this.child = child
         return this
      }

      public fun noMessage(): me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget.Builder {
         this.renderMessage = false
         return this
      }

      public fun messageSupplier(messageSupplier: Supplier<Component>): me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget.Builder {
         this.messageSupplier = messageSupplier
         return this
      }

      public fun textures(textures: TextureProvider): me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget.Builder {
         this.textures = textures
         return this
      }

      public fun textures(tex: Identifier, disabled: Identifier, highlighted: Identifier): me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget.Builder {
         this.textures = TextureSet(tex, disabled, highlighted)
         return this
      }

      public fun textures(tex: Identifier, disabled: Identifier, highlighted: Identifier, highlightedDisabled: Identifier): me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget.Builder {
         this.textures = TextureSet.Quad(tex, disabled, highlighted, highlightedDisabled)
         return this
      }

      public fun texture(tex: Identifier): me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget.Builder {
         this.textures = TextureSet.Single(tex)
         return this
      }

      public fun build(): CustomButtonWidget {
         val widget: CustomButtonWidget = CustomButtonWidget(
            this.x,
            this.y,
            this.w,
            this.h,
            this.message,
            this.onPress,
            this.narrationSupplier,
            this.narrationAppender,
            this.child,
            this.textures,
            this.renderMessage
         )
         widget.setTooltip(this.tooltip)
         widget.activeSupplier = this.activeSupplier
         widget.messageSupplier = this.messageSupplier
         widget.tooltipSupplier = this.tooltipSupplier
         return widget
      }
   }

   public companion object {
      @JvmStatic
      @Deprecated(message = "Custom button widgets now use ActiveNarrationSupplier. See DEFAULT_ACTIVE_NARRATION_SUPPLIER")
      protected final val DEFAULT_NARRATION_SUPPLIER: CreateNarration

      @JvmStatic
      public final val ACTIVE_ONLY_ACTIVE_NARRATION_SUPPLIER: me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget.ActiveNarrationSupplier

      @JvmStatic
      public final val DEFAULT_ACTIVE_NARRATION_SUPPLIER: me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget.ActiveNarrationSupplier

      private final val DEFAULT_ACTIVE_SUPPLIER: ConstSupplier<Boolean>

      public fun builder(message: Component, onPress: Consumer<CustomButtonWidget>): me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget.Builder {
         return CustomButtonWidget.Builder(message, onPress)
      }

      public fun builder(onPress: Consumer<CustomButtonWidget>): me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget.Builder {
         return CustomButtonWidget.Builder(onPress)
      }
   }
}
