package me.fzzyhmstrs.fzzy_config.screen

import java.util.LinkedList
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.screen.internal.SuggestionWindow
import me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component
import org.jetbrains.annotations.ApiStatus.Internal

@SourceDebugExtension(["SMAP\nPopupWidgetScreen.kt\nKotlin\n*S Kotlin\n*F\n+ 1 PopupWidgetScreen.kt\nme/fzzyhmstrs/fzzy_config/screen/PopupWidgetScreen\n+ 2 Iterators.kt\nkotlin/collections/CollectionsKt__IteratorsKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 4 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n*L\n1#1,141:1\n32#2,2:142\n296#3,2:144\n296#3,2:147\n31#4:146\n*S KotlinDebug\n*F\n+ 1 PopupWidgetScreen.kt\nme/fzzyhmstrs/fzzy_config/screen/PopupWidgetScreen\n*L\n64#1:142,2\n70#1:144,2\n89#1:147,2\n71#1:146\n*E\n"])
public open class PopupWidgetScreen(title: Component) : Screen(title), PopupParentElement {
   public open val popupWidgets: LinkedList<PopupWidget> = LinkedList()

   public open var justClosedWidget: Boolean
      internal final set

   public open var lastSelected: GuiEventListener?
      internal final set

   protected final var hoveredElement: GuiEventListener?
      internal set

   public open var suggestionWindow: SuggestionWindow?
      internal final set

   @Internal
   public override fun blurElements() {
      this.clearFocus()
   }

   @Internal
   public override fun initPopup(widget: PopupWidget) {
      widget.position(this.width, this.height)
   }

   protected open fun initPopup() {
      val var10000: java.util.Iterator = this.popupWidgets.descendingIterator()
      val var3: java.util.Iterator = var10000

      while (var3.hasNext()) {
         (var3.next() as PopupWidget).position(this.width, this.height)
      }
   }

   public override fun resetHover(mouseX: Double, mouseY: Double) {
      var var10000: PopupWidgetScreen = this
      val var10001: GuiEventListener
      if (!this.popupWidgets.isEmpty()) {
         var10001 = null
      } else {
         val var17: java.util.List = this.children()
         val `$i$f$nullCast`: java.util.Iterator = var17.iterator()

         while (true) {
            if (!`$i$f$nullCast`.hasNext()) {
               var14 = null
               break
            }

            val `element$iv`: Any = `$i$f$nullCast`.next()
            if ((`element$iv` as GuiEventListener).isMouseOver(mouseX, mouseY)) {
               var14 = `element$iv`
               break
            }
         }

         var10000 = this
         var10001 = var14 as GuiEventListener
      }

      var10000.hoveredElement = var10001
      var var15: LastSelectable = this.hoveredElement
      if (this.hoveredElement !is LastSelectable) {
         var15 = null
      }

      var15 = var15
      if (var15 != null) {
         var15.resetHover(mouseX, mouseY)
      }
   }

   public open fun resize(width: Int, height: Int) {
      super.resize(width, height)
      this.initPopup()
   }

   public open fun setFocused(focused: GuiEventListener?) {
      if (this.getFocused() != focused) {
         super.setFocused(focused)
      }
   }

   public fun extractRenderState(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
      var var10000: PopupWidgetScreen = this
      val var10001: GuiEventListener
      if (!this.popupWidgets.isEmpty()) {
         var10001 = null
      } else {
         val var13: java.util.List = this.children()
         val var7: java.util.Iterator = var13.iterator()

         while (true) {
            if (!var7.hasNext()) {
               var12 = null
               break
            }

            val `element$iv`: Any = var7.next()
            if ((`element$iv` as GuiEventListener).isMouseOver((double)mouseX, (double)mouseY)) {
               var12 = `element$iv`
               break
            }
         }

         var10000 = this
         var10001 = var12 as GuiEventListener
      }

      var10000.hoveredElement = var10001
      this.preRender(context, mouseX, mouseY, delta)
      this.renderContents(context, mouseX, mouseY, delta)
      this.postRender(context, mouseX, mouseY, delta)
   }

   public open fun renderContents(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
      if (this.popupWidgets.isEmpty()) {
         super.extractRenderState(context, mouseX, mouseY, delta)
      } else {
         super.extractRenderState(context, 0, 0, delta)
      }
   }

   @Deprecated(message = "Only for 1.21.6+")
   protected open fun extractBlurredBackground(context: GuiGraphicsExtractor) {
   }

   public open fun keyPressed(input: KeyEvent): Boolean {
      val var10000: PopupWidget = this.activeWidget()
      if (var10000 == null) {
         return super.keyPressed(input)
      } else if (var10000.keyPressed(input)) {
         return true
      } else if (input.isEscape()) {
         PopupController.setPopup$default(this, null, null, null, 6, null)
         return true
      } else {
         return false
      }
   }

   public override fun mouseClicked(click: MouseButtonEvent, doubled: Boolean): Boolean {
      val var10000: PopupWidget = this.activeWidget()
      if (var10000 == null) {
         return this.onClick(click, doubled)
      } else {
         return if (var10000.preClick(click.x(), click.y(), click.button()) === PopupWidget.ClickResult.PASS)
            this.onClick(click, doubled)
            else
            PopupParentElement.super.mouseClicked(click, doubled)
         }
   }

   public open fun onClick(click: MouseButtonEvent, doubled: Boolean): Boolean {
      return PopupParentElement.super.mouseClicked(click, doubled)
   }

   protected open fun updateNarrationState(messageBuilder: NarrationElementOutput) {
      val var10000: PopupWidget = this.activeWidget()
      if (var10000 != null) {
         var10000.updateNarration(messageBuilder)
      } else {
         super.updateNarrationState(messageBuilder)
      }
   }
}
