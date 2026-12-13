package me.fzzyhmstrs.fzzy_config.screen

import java.util.LinkedList
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.screen.internal.SuggestionWindow
import me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.events.GuiEventListener
import org.jetbrains.annotations.ApiStatus.Internal

@SourceDebugExtension(["SMAP\nPopupController.kt\nKotlin\n*S Kotlin\n*F\n+ 1 PopupController.kt\nme/fzzyhmstrs/fzzy_config/screen/PopupController\n+ 2 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,203:1\n31#2:204\n2792#3,3:205\n546#3,6:208\n*S KotlinDebug\n*F\n+ 1 PopupController.kt\nme/fzzyhmstrs/fzzy_config/screen/PopupController\n*L\n106#1:204\n136#1:205,3\n155#1:208,6\n*E\n"])
public interface PopupController : LastSelectable {
   @JvmStatic
   PopupController.Companion Companion = PopupController.Companion.$$INSTANCE;

   public val popupWidgets: LinkedList<PopupWidget>

   public var justClosedWidget: Boolean
      internal final set

   public val child: LastSelectable?

   public var suggestionWindow: SuggestionWindow?
      internal final set

   public open fun activeWidget(): PopupWidget? {
      return this.popupWidgets.peek()
   }

   public abstract fun blurElements() {
   }

   public abstract fun initPopup(widget: PopupWidget) {
   }

   public open fun setPopup(widget: PopupWidget?, mouseX: Double? = null, mouseY: Double? = null) {
      Companion.push(PopupController.PopupEntry(this, widget, mouseX, mouseY, null, 16, null))
   }

   public open fun setPopupImmediate(widget: PopupWidget?, mouseX: Double? = null, mouseY: Double? = null) {
      setPopupInternal$default(this, widget, mouseX, mouseY, false, 8, null)
   }

   @Internal
   public open fun setPopupInternal(widget: PopupWidget?, mouseX: Double? = null, mouseY: Double? = null, setJustClosed: Boolean = true) {
      if (widget == null) {
         if (this.popupWidgets.isEmpty()) {
            return
         }

         if (setJustClosed) {
            this.justClosedWidget = true
         }

         val pu: PopupWidget = this.popupWidgets.pop()
         pu.onClose()
         val var10000: PopupWidget = this.popupWidgets.peek()
         if (var10000 != null) {
            var10000.blur()
         }

         if (this.popupWidgets.isEmpty()) {
            val var6: GuiEventListener = this.getLastSelected()
            val var9: LastSelectable = var6 as? LastSelectable
            if ((var6 as? LastSelectable) != null) {
               var9.popLast()
            }

            if (mouseX != null && mouseY != null) {
               this.resetHover(mouseX, mouseY)
               val var10: Any = this.getLastSelected()
               if (var10 != null) {
                  var var11: LastSelectable = (LastSelectable)var10
                  if (var10 !is LastSelectable) {
                     var11 = null
                  }

                  var11 = var11
                  if (var11 != null) {
                     var11.resetHover(mouseX, mouseY)
                  }
               }
            }

            this.popLast()
         }

         pu.afterClose()
      } else {
         if (this.popupWidgets.isEmpty()) {
            val var13: LastSelectable = this.child
            if (var13 != null) {
               var13.pushLast()
            }

            this.pushLast()
         }

         this.blurElements()
         this.popupWidgets.push(widget)
         this.initPopup(widget)
      }
   }

   public open fun preRender(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
      context.pose().pushMatrix()
      val `$this$none$iv`: java.lang.Iterable = this.popupWidgets
      var var10000: Boolean
      if (`$this$none$iv` is java.util.Collection && (`$this$none$iv` as java.util.Collection).isEmpty()) {
         var10000 = true
      } else {
         val var7: java.util.Iterator = `$this$none$iv`.iterator()

         while (true) {
            if (!var7.hasNext()) {
               var10000 = true
               break
            }

            if ((var7.next() as PopupWidget).blurs()) {
               var10000 = false
               break
            }
         }
      }

      if (var10000) {
         this.blurBackground(context)
      }
   }

   public open fun postRender(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
      if (!this.popupWidgets.isEmpty()) {
         val `$this$lastOrNull$iv`: java.util.List = this.popupWidgets
         val index: java.util.ListIterator = `$this$lastOrNull$iv`.listIterator(`$this$lastOrNull$iv`.size())

         var var10000: Any
         while (true) {
            if (!index.hasPrevious()) {
               var10000 = null
               break
            }

            val popup: Any = index.previous()
            if ((popup as PopupWidget).blurs()) {
               var10000 = popup
               break
            }
         }

         val highestBlurred: PopupWidget = var10000 as PopupWidget
         val var16: java.util.Iterator = this.popupWidgets.descendingIterator()
         val var12: java.util.Iterator = CollectionsKt.withIndex(var16)

         while (var12.hasNext()) {
            val var13: IndexedValue = var12.next() as IndexedValue
            val var14: Int = var13.component1()
            val var15: PopupWidget = var13.component2() as PopupWidget
            context.nextStratum()
            if (var15 == highestBlurred) {
               this.blurBackground(context)
            }

            if (var14 == CollectionsKt.getLastIndex(this.popupWidgets)) {
               var15.extractRenderState(context, mouseX, mouseY, delta)
            } else {
               var15.extractRenderState(context, 0, 0, delta)
            }
         }
      }

      val var17: SuggestionWindow = this.suggestionWindow
      if (var17 != null) {
         var17.render(context, mouseX, mouseY, delta)
      }

      this.suggestionWindow = null
      context.pose().popMatrix()
   }

   public open fun blurBackground(context: GuiGraphicsExtractor) {
      context.blurBeforeThisStratum()
   }

   @SourceDebugExtension(["SMAP\nPopupController.kt\nKotlin\n*S Kotlin\n*F\n+ 1 PopupController.kt\nme/fzzyhmstrs/fzzy_config/screen/PopupController$Companion\n+ 2 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n*L\n1#1,203:1\n31#2:204\n*S KotlinDebug\n*F\n+ 1 PopupController.kt\nme/fzzyhmstrs/fzzy_config/screen/PopupController$Companion\n*L\n189#1:204\n*E\n"])
   public companion object {
      private final val popupStack: LinkedList<me.fzzyhmstrs.fzzy_config.screen.PopupController.PopupEntry> = LinkedList()

      private fun push(entry: me.fzzyhmstrs.fzzy_config.screen.PopupController.PopupEntry) {
         popupStack.push(entry)
      }

      internal fun pop() {
         val var10000: Any = Minecraft.getInstance().gui.screen()
         if (var10000 != null) {
            var var4: PopupController = (PopupController)var10000
            if (var10000 !is PopupController) {
               var4 = null
            }

            var4 = var4
            if (var4 != null) {
               PopupController.setPopupInternal$default(var4, null, null, null, false, 8, null)
               return
            }
         }
      }

      internal fun popAll() {
         Minecraft.getInstance().execute({ 
            while (!popupStack.isEmpty()) {
               val e: PopupController.PopupEntry = popupStack.pop()
               PopupController.setPopupInternal$default(e.parent, e.widget, e.mouseX, e.mouseY, false, 8, null)
               e.popAction.run()
            }
         })
      }
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @Deprecated
      @JvmStatic
      fun activeWidget(`$this`: PopupController): PopupWidget {
         `$this`.activeWidget()
      }

      @Deprecated
      @JvmStatic
      fun setPopup(`$this`: PopupController, widget: PopupWidget?, mouseX: java.lang.Double?, mouseY: java.lang.Double?) {
         `$this`.setPopup(widget, mouseX, mouseY)
      }

      @Deprecated
      @JvmStatic
      fun setPopupImmediate(`$this`: PopupController, widget: PopupWidget?, mouseX: java.lang.Double?, mouseY: java.lang.Double?) {
         `$this`.setPopupImmediate(widget, mouseX, mouseY)
      }

      @Deprecated
      @Internal
      @JvmStatic
      fun setPopupInternal(`$this`: PopupController, widget: PopupWidget?, mouseX: java.lang.Double?, mouseY: java.lang.Double?, setJustClosed: Boolean) {
         `$this`.setPopupInternal(widget, mouseX, mouseY, setJustClosed)
      }

      @Deprecated
      @JvmStatic
      fun preRender(`$this`: PopupController, context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
         `$this`.preRender(context, mouseX, mouseY, delta)
      }

      @Deprecated
      @JvmStatic
      fun postRender(`$this`: PopupController, context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
         `$this`.postRender(context, mouseX, mouseY, delta)
      }

      @Deprecated
      @JvmStatic
      fun blurBackground(`$this`: PopupController, context: GuiGraphicsExtractor) {
         `$this`.blurBackground(context)
      }

      @Deprecated
      @JvmStatic
      fun resetHover(`$this`: PopupController, mouseX: Double, mouseY: Double) {
         `$this`.resetHover(mouseX, mouseY)
      }
   }

   public data class PopupEntry(parent: PopupController, widget: PopupWidget?, mouseX: Double? = null, mouseY: Double? = null, popAction: Runnable = { 
      }) {
      public final val parent: PopupController
      public final val widget: PopupWidget?
      public final val mouseX: Double?
      public final val mouseY: Double?
      public final val popAction: Runnable

      init {
         this.parent = parent
         this.widget = widget
         this.mouseX = mouseX
         this.mouseY = mouseY
         this.popAction = popAction
      }

      public operator fun component1(): PopupController {
         return this.parent
      }

      public operator fun component2(): PopupWidget? {
         return this.widget
      }

      public operator fun component3(): Double? {
         return this.mouseX
      }

      public operator fun component4(): Double? {
         return this.mouseY
      }

      public operator fun component5(): Runnable {
         return this.popAction
      }

      public fun copy(
         parent: PopupController = this.parent,
         widget: PopupWidget? = this.widget,
         mouseX: Double? = this.mouseX,
         mouseY: Double? = this.mouseY,
         popAction: Runnable = this.popAction
      ): me.fzzyhmstrs.fzzy_config.screen.PopupController.PopupEntry {
         return PopupController.PopupEntry(parent, widget, mouseX, mouseY, popAction)
      }

      public override fun toString(): String {
         return "PopupEntry(parent=${this.parent}, widget=${this.widget}, mouseX=${this.mouseX}, mouseY=${this.mouseY}, popAction=${this.popAction})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (this.parent.hashCode() * 31 + (if (this.widget == null) 0 else this.widget.hashCode())) * 31
                              + (if (this.mouseX == null) 0 else this.mouseX.hashCode())
                        )
                        * 31
                     + (if (this.mouseY == null) 0 else this.mouseY.hashCode())
               )
               * 31
            + this.popAction.hashCode()
         }

      public override operator fun equals(other: Any?): Boolean {
         label46@
         if (this === other) {
            return true
         } else {
            return other is PopupController.PopupEntry
               && this.parent == (other as PopupController.PopupEntry).parent
               && this.widget == (other as PopupController.PopupEntry).widget
               && this.mouseX == (other as PopupController.PopupEntry).mouseX
               && this.mouseY == (other as PopupController.PopupEntry).mouseY
               && this.popAction == (other as PopupController.PopupEntry).popAction
            }
      }
   }
}
