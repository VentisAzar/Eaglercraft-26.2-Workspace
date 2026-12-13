package me.fzzyhmstrs.fzzy_config.screen.widget.custom

import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.input.CharacterEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.client.input.MouseButtonInfo
import org.jetbrains.annotations.ApiStatus.Experimental

@Experimental
public interface CustomWidget {
   public open fun isMouse(event: me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomWidget.MouseEvent): Boolean {
      return event.button() == 0
   }

   public abstract fun onMouse(event: me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomWidget.MouseEvent): Boolean {
   }

   public open fun onMouseDrag(event: me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomWidget.MouseEvent): Boolean {
      return true
   }

   public open fun onMouseRelease(event: me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomWidget.MouseEvent): Boolean {
      return true
   }

   public open fun onMouseScroll(event: me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomWidget.MouseEvent): Boolean {
      return false
   }

   public abstract fun onKey(event: me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomWidget.KeyEvent): Boolean {
   }

   public open fun onKeyRelease(event: me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomWidget.KeyEvent): Boolean {
      return false
   }

   public open fun onChar(event: me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomWidget.CharEvent): Boolean {
      return false
   }

   public class CharEvent(input: CharacterEvent) {
      private final val input: CharacterEvent

      init {
         this.input = input
      }

      public fun codepoint(): Int {
         return this.input.codepoint()
      }

      public fun modifiers(): Int {
         return 0
      }

      public fun charWidget(widget: GuiEventListener): Boolean {
         val var10000: java.lang.Boolean = this.charWidgetOrNull(widget)
         return var10000 != null && var10000
      }

      public fun charWidgetOrNull(widget: GuiEventListener?): Boolean? {
         return if (widget is CustomWidget)
            (widget as CustomWidget).onChar(this)
            else
            (if (widget != null) widget.charTyped(CharacterEvent(this.codepoint())) else null)
         }
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @Deprecated
      @JvmStatic
      fun isMouse(`$this`: CustomWidget, event: CustomWidget.MouseEvent): Boolean {
         `$this`.isMouse(event)
      }

      @Deprecated
      @JvmStatic
      fun onMouseDrag(`$this`: CustomWidget, event: CustomWidget.MouseEvent): Boolean {
         `$this`.onMouseDrag(event)
      }

      @Deprecated
      @JvmStatic
      fun onMouseRelease(`$this`: CustomWidget, event: CustomWidget.MouseEvent): Boolean {
         `$this`.onMouseRelease(event)
      }

      @Deprecated
      @JvmStatic
      fun onMouseScroll(`$this`: CustomWidget, event: CustomWidget.MouseEvent): Boolean {
         `$this`.onMouseScroll(event)
      }

      @Deprecated
      @JvmStatic
      fun onKeyRelease(`$this`: CustomWidget, event: CustomWidget.KeyEvent): Boolean {
         `$this`.onKeyRelease(event)
      }

      @Deprecated
      @JvmStatic
      fun onChar(`$this`: CustomWidget, event: CustomWidget.CharEvent): Boolean {
         `$this`.onChar(event)
      }
   }

   public class KeyEvent(input: net.minecraft.client.input.KeyEvent) {
      private final val input: net.minecraft.client.input.KeyEvent

      init {
         this.input = input
      }

      public fun key(): Int {
         return this.input.key()
      }

      public fun scancode(): Int {
         return this.input.scancode()
      }

      public fun modifiers(): Int {
         return this.input.modifiers()
      }

      public fun isEnterOrSpace(): Boolean {
         return this.key() == 257 || this.key() == 32 || this.key() == 335
      }

      public fun isLeft(): Boolean {
         return this.key() == 263
      }

      public fun isRight(): Boolean {
         return this.key() == 262
      }

      public fun keyWidget(widget: GuiEventListener): Boolean {
         val var10000: java.lang.Boolean = this.keyWidgetOrNull(widget)
         return var10000 != null && var10000
      }

      public fun keyWidgetOrNull(widget: GuiEventListener?): Boolean? {
         return if (widget is CustomWidget)
            (widget as CustomWidget).onKey(this)
            else
            (if (widget != null) widget.keyPressed(net.minecraft.client.input.KeyEvent(this.key(), this.scancode(), this.modifiers())) else null)
         }

      public fun releaseWidget(widget: GuiEventListener): Boolean {
         val var10000: java.lang.Boolean = this.releaseWidgetOrNull(widget)
         return var10000 != null && var10000
      }

      public fun releaseWidgetOrNull(widget: GuiEventListener?): Boolean? {
         return if (widget is CustomWidget)
            (widget as CustomWidget).onKeyRelease(this)
            else
            (if (widget != null) widget.keyReleased(net.minecraft.client.input.KeyEvent(this.key(), this.scancode(), this.modifiers())) else null)
         }
   }

   public sealed interface MouseEvent {
      public abstract fun x(): Double {
      }

      public abstract fun y(): Double {
      }

      public abstract fun button(): Int {
      }

      public abstract fun modifiers(): Int {
      }

      public abstract fun double(): Boolean {
      }

      public abstract fun deltaX(): Double {
      }

      public abstract fun deltaY(): Double {
      }

      public abstract fun horizontalAmount(): Double {
      }

      public abstract fun verticalAmount(): Double {
      }

      public open fun clickWidget(widget: GuiEventListener): Boolean {
         val var10000: java.lang.Boolean = this.clickWidgetOrNull(widget)
         return var10000 != null && var10000
      }

      public open fun clickWidgetOrNull(widget: GuiEventListener?): Boolean? {
         return if (widget is CustomWidget)
            (widget as CustomWidget).onMouse(this)
            else
            (
               if (widget != null)
                  widget.mouseClicked(MouseButtonEvent(this.x(), this.y(), MouseButtonInfo(this.button(), this.modifiers())), this.double())
                  else
                  null
            )
         }

      public open fun dragWidget(widget: GuiEventListener): Boolean {
         val var10000: java.lang.Boolean = this.dragWidgetOrNull(widget)
         return var10000 != null && var10000
      }

      public open fun dragWidgetOrNull(widget: GuiEventListener?): Boolean? {
         return if (widget is CustomWidget)
            (widget as CustomWidget).onMouseDrag(this)
            else
            (
               if (widget != null)
                  widget.mouseDragged(MouseButtonEvent(this.x(), this.y(), MouseButtonInfo(this.button(), this.modifiers())), this.deltaX(), this.deltaY())
                  else
                  null
            )
         }

      public open fun releaseWidget(widget: GuiEventListener): Boolean {
         val var10000: java.lang.Boolean = this.releaseWidgetOrNull(widget)
         return var10000 != null && var10000
      }

      public open fun releaseWidgetOrNull(widget: GuiEventListener?): Boolean? {
         return if (widget is CustomWidget)
            (widget as CustomWidget).onMouseRelease(this)
            else
            (if (widget != null) widget.mouseReleased(MouseButtonEvent(this.x(), this.y(), MouseButtonInfo(this.button(), this.modifiers()))) else null)
         }

      public open fun scrollWidget(widget: GuiEventListener): Boolean {
         val var10000: java.lang.Boolean = this.scrollWidgetOrNull(widget)
         return var10000 != null && var10000
      }

      public open fun scrollWidgetOrNull(widget: GuiEventListener?): Boolean? {
         return if (widget is CustomWidget)
            (widget as CustomWidget).onMouseScroll(this)
            else
            (if (widget != null) widget.mouseScrolled(this.x(), this.y(), this.horizontalAmount(), this.verticalAmount()) else null)
         }

      // $VF: Class flags could not be determined
      internal class DefaultImpls {
         @Deprecated
         @JvmStatic
         fun clickWidget(`$this`: CustomWidget.MouseEvent, widget: GuiEventListener): Boolean {
            `$this`.clickWidget(widget)
         }

         @Deprecated
         @JvmStatic
         fun clickWidgetOrNull(`$this`: CustomWidget.MouseEvent, widget: GuiEventListener?): java.lang.Boolean {
            `$this`.clickWidgetOrNull(widget)
         }

         @Deprecated
         @JvmStatic
         fun dragWidget(`$this`: CustomWidget.MouseEvent, widget: GuiEventListener): Boolean {
            `$this`.dragWidget(widget)
         }

         @Deprecated
         @JvmStatic
         fun dragWidgetOrNull(`$this`: CustomWidget.MouseEvent, widget: GuiEventListener?): java.lang.Boolean {
            `$this`.dragWidgetOrNull(widget)
         }

         @Deprecated
         @JvmStatic
         fun releaseWidget(`$this`: CustomWidget.MouseEvent, widget: GuiEventListener): Boolean {
            `$this`.releaseWidget(widget)
         }

         @Deprecated
         @JvmStatic
         fun releaseWidgetOrNull(`$this`: CustomWidget.MouseEvent, widget: GuiEventListener?): java.lang.Boolean {
            `$this`.releaseWidgetOrNull(widget)
         }

         @Deprecated
         @JvmStatic
         fun scrollWidget(`$this`: CustomWidget.MouseEvent, widget: GuiEventListener): Boolean {
            `$this`.scrollWidget(widget)
         }

         @Deprecated
         @JvmStatic
         fun scrollWidgetOrNull(`$this`: CustomWidget.MouseEvent, widget: GuiEventListener?): java.lang.Boolean {
            `$this`.scrollWidgetOrNull(widget)
         }
      }
   }

   public class OnClick(click: MouseButtonEvent, doubled: Boolean) : CustomWidget.MouseEvent {
      private final val click: MouseButtonEvent
      private final val doubled: Boolean

      init {
         this.click = click
         this.doubled = doubled
      }

      public override fun x(): Double {
         return this.click.x()
      }

      public override fun y(): Double {
         return this.click.y()
      }

      public override fun button(): Int {
         return this.click.button()
      }

      public override fun modifiers(): Int {
         return this.click.modifiers()
      }

      public override fun double(): Boolean {
         return this.doubled
      }

      public override fun deltaX(): Double {
         return 0.0
      }

      public override fun deltaY(): Double {
         return 0.0
      }

      public override fun horizontalAmount(): Double {
         return 0.0
      }

      public override fun verticalAmount(): Double {
         return 0.0
      }
   }

   public class OnDrag(click: MouseButtonEvent, offsetX: Double, offsetY: Double) : CustomWidget.MouseEvent {
      private final val click: MouseButtonEvent
      private final val offsetX: Double
      private final val offsetY: Double

      init {
         this.click = click
         this.offsetX = offsetX
         this.offsetY = offsetY
      }

      public override fun x(): Double {
         return this.click.x()
      }

      public override fun y(): Double {
         return this.click.y()
      }

      public override fun button(): Int {
         return this.click.button()
      }

      public override fun modifiers(): Int {
         return this.click.modifiers()
      }

      public override fun double(): Boolean {
         return false
      }

      public override fun deltaX(): Double {
         return this.offsetX
      }

      public override fun deltaY(): Double {
         return this.offsetY
      }

      public override fun horizontalAmount(): Double {
         return 0.0
      }

      public override fun verticalAmount(): Double {
         return 0.0
      }
   }

   public class OnRelease(click: MouseButtonEvent) : CustomWidget.MouseEvent {
      private final val click: MouseButtonEvent

      init {
         this.click = click
      }

      public override fun x(): Double {
         return this.click.x()
      }

      public override fun y(): Double {
         return this.click.y()
      }

      public override fun button(): Int {
         return this.click.button()
      }

      public override fun modifiers(): Int {
         return this.click.modifiers()
      }

      public override fun double(): Boolean {
         return false
      }

      public override fun deltaX(): Double {
         return 0.0
      }

      public override fun deltaY(): Double {
         return 0.0
      }

      public override fun horizontalAmount(): Double {
         return 0.0
      }

      public override fun verticalAmount(): Double {
         return 0.0
      }
   }

   public class OnScroll(mouseX: Double, mouseY: Double, horizontalAmount: Double, verticalAmount: Double) : CustomWidget.MouseEvent {
      private final val mouseX: Double
      private final val mouseY: Double
      private final val horizontalAmount: Double
      private final val verticalAmount: Double

      init {
         this.mouseX = mouseX
         this.mouseY = mouseY
         this.horizontalAmount = horizontalAmount
         this.verticalAmount = verticalAmount
      }

      public override fun x(): Double {
         return this.mouseX
      }

      public override fun y(): Double {
         return this.mouseY
      }

      public override fun button(): Int {
         return -1
      }

      public override fun modifiers(): Int {
         return 0
      }

      public override fun double(): Boolean {
         return false
      }

      public override fun deltaX(): Double {
         return 0.0
      }

      public override fun deltaY(): Double {
         return 0.0
      }

      public override fun horizontalAmount(): Double {
         return this.horizontalAmount
      }

      public override fun verticalAmount(): Double {
         return this.verticalAmount
      }
   }
}
