package me.fzzyhmstrs.fzzy_config.screen

import java.util.Optional
import me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget
import me.fzzyhmstrs.fzzy_config.util.TriState
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.events.ContainerEventHandler
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.input.CharacterEvent
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import org.jetbrains.annotations.ApiStatus.Internal

public interface PopupParentElement : ContainerEventHandler, PopupController {
   public open val child: LastSelectable?
      public open get() {
         val var1: GuiEventListener = this.getFocused()
         return var1 as? LastSelectable
      }


   public override fun pushLast() {
      val var10000: GuiEventListener = this.getFocused()
      if (var10000 != null) {
         var10000.setFocused(false)
      }

      this.setLastSelected(this.getFocused())
   }

   public override fun popLast() {
      val var10000: GuiEventListener = this.getLastSelected()
      if (var10000 != null) {
         var10000.setFocused(true)
      }

      this.setFocused(this.getLastSelected())
   }

   public open fun getChildAt(mouseX: Double, mouseY: Double): Optional<GuiEventListener> {
      if (this.getPopupWidgets().isEmpty()) {
         val var5: Optional = super.getChildAt(mouseX, mouseY)
         return var5
      } else {
         val var10000: Optional = Optional.empty()
         return var10000
      }
   }

   public open fun mouseClicked(click: MouseButtonEvent, doubled: Boolean): Boolean {
      val var10000: PopupWidget = this.activeWidget()
      if (var10000 == null) {
         return this.mouseClick(click, doubled)
      } else if (!var10000.mouseClicked(click, doubled) && !var10000.isMouseOver(click.x(), click.y())) {
         if (var10000.closesOnMissedClick() != TriState.FALSE) {
            this.setPopupInternal(null, click.x(), click.y(), false)
            if (var10000.closesOnMissedClick().getAsBoolean()) {
               return this.mouseClick(click, doubled)
            }
         }

         return false
      } else {
         return true
      }
   }

   private fun mouseClick(click: MouseButtonEvent, doubled: Boolean): Boolean {
      for (element in this.children()) {
         if (element.mouseClicked(click, doubled)) {
            this.setFocused(element)
            if (click.button() == 0) {
               this.setDragging(true)
            }

            return true
         }
      }

      return false
   }

   public open fun mouseReleased(click: MouseButtonEvent): Boolean {
      label24@
      if (this.getJustClosedWidget()) {
         this.setJustClosedWidget(false)
         return false
      } else {
         val var10000: PopupWidget = this.activeWidget()
         return if (var10000 == null)
            super.mouseReleased(click)
            else
            (var10000.isMouseOver(click.x(), click.y()) || var10000.isDragging()) && var10000.mouseReleased(click)
         }
   }

   public open fun mouseScrolled(mouseX: Double, mouseY: Double, horizontalAmount: Double, verticalAmount: Double): Boolean {
      val var10000: PopupWidget = this.activeWidget()
      return if (var10000 == null)
         super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)
         else
         var10000.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)
      }

   public open fun mouseDragged(click: MouseButtonEvent, offsetX: Double, offsetY: Double): Boolean {
      val var10000: PopupWidget = this.activeWidget()
      return if (var10000 == null) super.mouseDragged(click, offsetX, offsetY) else var10000.mouseDragged(click, offsetX, offsetY)
   }

   public open fun keyReleased(input: KeyEvent): Boolean {
      val var10000: PopupWidget = this.activeWidget()
      return if (var10000 != null) var10000.keyReleased(input) else super.keyReleased(input)
   }

   public open fun charTyped(input: CharacterEvent): Boolean {
      val var10000: PopupWidget = this.activeWidget()
      return if (var10000 != null) var10000.charTyped(input) else super.charTyped(input)
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @Deprecated
      @JvmStatic
      fun getChild(`$this`: PopupParentElement): LastSelectable {
         `$this`.child
      }

      @Deprecated
      @JvmStatic
      fun pushLast(`$this`: PopupParentElement) {
         `$this`.pushLast()
      }

      @Deprecated
      @JvmStatic
      fun popLast(`$this`: PopupParentElement) {
         `$this`.popLast()
      }

      @Deprecated
      @JvmStatic
      fun getChildAt(`$this`: PopupParentElement, mouseX: Double, mouseY: Double): Optional<GuiEventListener> {
         `$this`.getChildAt(mouseX, mouseY)
      }

      @Deprecated
      @JvmStatic
      fun mouseClicked(`$this`: PopupParentElement, click: MouseButtonEvent, doubled: Boolean): Boolean {
         `$this`.mouseClicked(click, doubled)
      }

      @Deprecated
      @JvmStatic
      fun mouseReleased(`$this`: PopupParentElement, click: MouseButtonEvent): Boolean {
         `$this`.mouseReleased(click)
      }

      @Deprecated
      @JvmStatic
      fun mouseScrolled(`$this`: PopupParentElement, mouseX: Double, mouseY: Double, horizontalAmount: Double, verticalAmount: Double): Boolean {
         `$this`.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)
      }

      @Deprecated
      @JvmStatic
      fun mouseDragged(`$this`: PopupParentElement, click: MouseButtonEvent, offsetX: Double, offsetY: Double): Boolean {
         `$this`.mouseDragged(click, offsetX, offsetY)
      }

      @Deprecated
      @JvmStatic
      fun keyReleased(`$this`: PopupParentElement, input: KeyEvent): Boolean {
         `$this`.keyReleased(input)
      }

      @Deprecated
      @JvmStatic
      fun charTyped(`$this`: PopupParentElement, input: CharacterEvent): Boolean {
         `$this`.charTyped(input)
      }

      @Deprecated
      @JvmStatic
      fun activeWidget(`$this`: PopupParentElement): PopupWidget {
         `$this`.activeWidget()
      }

      @Deprecated
      @JvmStatic
      fun setPopup(`$this`: PopupParentElement, widget: PopupWidget?, mouseX: java.lang.Double?, mouseY: java.lang.Double?) {
         `$this`.setPopup(widget, mouseX, mouseY)
      }

      @Deprecated
      @JvmStatic
      fun setPopupImmediate(`$this`: PopupParentElement, widget: PopupWidget?, mouseX: java.lang.Double?, mouseY: java.lang.Double?) {
         `$this`.setPopupImmediate(widget, mouseX, mouseY)
      }

      @Deprecated
      @Internal
      @JvmStatic
      fun setPopupInternal(`$this`: PopupParentElement, widget: PopupWidget?, mouseX: java.lang.Double?, mouseY: java.lang.Double?, setJustClosed: Boolean) {
         `$this`.setPopupInternal(widget, mouseX, mouseY, setJustClosed)
      }

      @Deprecated
      @JvmStatic
      fun preRender(`$this`: PopupParentElement, context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
         `$this`.preRender(context, mouseX, mouseY, delta)
      }

      @Deprecated
      @JvmStatic
      fun postRender(`$this`: PopupParentElement, context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
         `$this`.postRender(context, mouseX, mouseY, delta)
      }

      @Deprecated
      @JvmStatic
      fun blurBackground(`$this`: PopupParentElement, context: GuiGraphicsExtractor) {
         `$this`.blurBackground(context)
      }

      @Deprecated
      @JvmStatic
      fun resetHover(`$this`: PopupParentElement, mouseX: Double, mouseY: Double) {
         `$this`.resetHover(mouseX, mouseY)
      }
   }
}
