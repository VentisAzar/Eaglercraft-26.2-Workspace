package me.fzzyhmstrs.fzzy_config.screen.widget

import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.ComponentPath
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.narration.NarratedElementType
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.gui.narration.NarratableEntry.NarrationPriority
import net.minecraft.client.gui.navigation.FocusNavigationEvent
import net.minecraft.client.input.CharacterEvent
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component

@SourceDebugExtension(["SMAP\nLabelWrappedWidget.kt\nKotlin\n*S Kotlin\n*F\n+ 1 LabelWrappedWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/LabelWrappedWidget\n+ 2 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n*L\n1#1,154:1\n31#2:155\n*S KotlinDebug\n*F\n+ 1 LabelWrappedWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/LabelWrappedWidget\n*L\n136#1:155\n*E\n"])
public class LabelWrappedWidget(child: AbstractWidget, label: Component, showLabel: Boolean = true) : AbstractWidget(
         child.getX(), child.getY(), child.getWidth(), child.getHeight(), label
      ),
   TooltipChild {
   private final val child: AbstractWidget
   private final val label: Component
   private final val showLabel: Boolean

   init {
      this.child = child
      this.label = label
      this.showLabel = showLabel
   }

   protected open fun extractWidgetRenderState(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
      this.child.extractRenderState(context, mouseX, mouseY, delta)
      if (this.showLabel) {
         context.text(Minecraft.getInstance().font, this.label.getVisualOrderText(), this.getX(), this.getY() + this.getHeight() - 9, -1)
      }
   }

   public open fun mouseClicked(click: MouseButtonEvent, doubled: Boolean): Boolean {
      return this.child.mouseClicked(click, doubled)
   }

   public open fun mouseDragged(click: MouseButtonEvent, offsetX: Double, offsetY: Double): Boolean {
      return this.child.mouseDragged(click, offsetX, offsetY)
   }

   public open fun mouseReleased(click: MouseButtonEvent): Boolean {
      return this.child.mouseReleased(click)
   }

   public open fun mouseScrolled(mouseX: Double, mouseY: Double, horizontalAmount: Double, verticalAmount: Double): Boolean {
      return this.child.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)
   }

   public open fun keyPressed(input: KeyEvent): Boolean {
      return this.child.keyPressed(input)
   }

   public open fun keyReleased(input: KeyEvent): Boolean {
      return this.child.keyReleased(input)
   }

   public open fun charTyped(input: CharacterEvent): Boolean {
      return this.child.charTyped(input)
   }

   public open fun setFocused(focused: Boolean) {
      this.child.setFocused(focused)
   }

   public open fun isFocused(): Boolean {
      return this.child.isFocused()
   }

   public open fun isHovered(): Boolean {
      return this.child.isHovered()
   }

   public open fun isHoveredOrFocused(): Boolean {
      return this.child.isHoveredOrFocused()
   }

   public open fun narrationPriority(): NarrationPriority {
      val var10000: NarrationPriority = this.child.narrationPriority()
      return var10000
   }

   public open fun isMouseOver(mouseX: Double, mouseY: Double): Boolean {
      return this.child.isMouseOver(mouseX, mouseY)
   }

   public open fun setX(x: Int) {
      super.setX(x)
      this.child.setX(x)
   }

   public open fun setY(y: Int) {
      super.setY(y)
      this.child.setY(y)
   }

   public open fun getWidth(): Int {
      return this.child.getWidth()
   }

   public open fun getHeight(): Int {
      return if (this.showLabel) this.child.getHeight() + 11 else this.child.getHeight()
   }

   public open fun setWidth(width: Int) {
      this.child.setWidth(width)
   }

   public open fun setHeight(height: Int) {
      this.child.setHeight(height)
   }

   public open fun nextFocusPath(navigation: FocusNavigationEvent): ComponentPath? {
      val childPath: ComponentPath = this.child.nextFocusPath(navigation)
      return if (childPath != null) LabelWrappedWidget.Layered(this as GuiEventListener, childPath) else null
   }

   protected open fun updateWidgetNarration(builder: NarrationElementOutput) {
      builder.add(NarratedElementType.TITLE, this.label)
      this.child.updateNarration(builder.nest())
   }

   public override fun provideTooltipLines(mouseX: Int, mouseY: Int, parentSelected: Boolean, keyboardFocused: Boolean): List<Component> {
      var var10000: TooltipChild = this.child
      if (this.child !is TooltipChild) {
         var10000 = null
      }

      var10000 = var10000
      if (var10000 != null) {
         val var8: java.util.List = var10000.provideTooltipLines(mouseX, mouseY, parentSelected, keyboardFocused)
         if (var8 != null) {
            return var8
         }
      }

      return TooltipChild.Companion.EMPTY
   }

   private class Layered(element: GuiEventListener, childPath: ComponentPath) : ComponentPath {
      private final val element: GuiEventListener
      private final val childPath: ComponentPath

      init {
         this.element = element
         this.childPath = childPath
      }

      public open fun component(): GuiEventListener {
         return this.element
      }

      public open fun leafComponent(): GuiEventListener {
         val var10000: GuiEventListener = this.childPath.leafComponent()
         return var10000
      }

      public open fun applyFocus(focused: Boolean) {
         this.element.setFocused(focused)
         this.childPath.applyFocus(focused)
      }
   }
}
