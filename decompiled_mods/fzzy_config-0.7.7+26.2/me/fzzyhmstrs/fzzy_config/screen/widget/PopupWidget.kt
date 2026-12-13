package me.fzzyhmstrs.fzzy_config.screen.widget

import java.util.ArrayDeque
import java.util.ArrayList
import java.util.Arrays
import java.util.Deque
import java.util.LinkedList
import java.util.function.BiFunction
import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Supplier
import java.util.function.UnaryOperator
import kotlin.enums.EnumEntries
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.FC
import me.fzzyhmstrs.fzzy_config.Fzzy_configKt
import me.fzzyhmstrs.fzzy_config.screen.PopupController
import me.fzzyhmstrs.fzzy_config.screen.PopupParentElement
import me.fzzyhmstrs.fzzy_config.screen.PopupWidgetScreen
import me.fzzyhmstrs.fzzy_config.screen.SuggestionWindowListener
import me.fzzyhmstrs.fzzy_config.screen.SuggestionWindowProvider
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Position
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PositionRelativePos
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.internal.DividerWidget
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.PortingUtils
import me.fzzyhmstrs.fzzy_config.util.RenderUtil
import me.fzzyhmstrs.fzzy_config.util.TriState
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.ComponentPath
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractStringWidget
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.Renderable
import net.minecraft.client.gui.components.StringWidget
import net.minecraft.client.gui.components.Button.OnPress
import net.minecraft.client.gui.components.events.ContainerEventHandler
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.client.gui.narration.NarratableEntry
import net.minecraft.client.gui.narration.NarratedElementType
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.gui.narration.NarrationSupplier
import net.minecraft.client.gui.navigation.FocusNavigationEvent
import net.minecraft.client.gui.navigation.ScreenDirection
import net.minecraft.client.gui.navigation.FocusNavigationEvent.ArrowNavigation
import net.minecraft.client.gui.navigation.FocusNavigationEvent.TabNavigation
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.Screen.NarratableSearchResult
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.Identifier

@SourceDebugExtension(["SMAP\nPopupWidget.kt\nKotlin\n*S Kotlin\n*F\n+ 1 PopupWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/PopupWidget\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,1201:1\n1#2:1202\n777#3:1203\n873#3,2:1204\n*S KotlinDebug\n*F\n+ 1 PopupWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/PopupWidget\n*L\n248#1:1203\n248#1:1204,2\n*E\n"])
public class PopupWidget private constructor(message: Component, width: Int, height: Int, context: me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Context) :
   ContainerEventHandler,
   NarrationSupplier,
   Renderable,
   SuggestionWindowListener {
   private final var message: Component
   private final var width: Int
   private final var height: Int
   private final val context: me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Context

   public final var x: Int
      internal set

   public final var y: Int
      internal set

   private final var focused: GuiEventListener?
   private final var focusedSelectable: NarratableEntry?
   private final var dragging: Boolean
   private final var suggestionWindowElement: GuiEventListener?

   init {
      this.message = message
      this.width = width
      this.height = height
      this.context = context

      for (child in this.context.children) {
         if (child is SuggestionWindowProvider) {
            (child as SuggestionWindowProvider).addListener(this)
         }
      }
   }

   public override fun setSuggestionWindowElement(element: GuiEventListener?) {
   }

   public fun onClose() {
      this.context.onClose.run()
   }

   public fun afterClose() {
      this.context.afterClose.run()
   }

   public fun closesOnMissedClick(): TriState {
      return this.context.closeOnOutOfBounds
   }

   public fun blur() {
      val guiNavigationPath: ComponentPath = this.getCurrentFocusPath()
      if (guiNavigationPath != null) {
         guiNavigationPath.applyFocus(false)
      }
   }

   public fun position(screenWidth: Int, screenHeight: Int) {
      val var10000: Any = this.context.layoutDimensions.get()
      val w: Int = Math.min(screenWidth, ((var10000 as Pair).getFirst() as java.lang.Number).intValue())
      val h: Int = Math.min(screenHeight, ((var10000 as Pair).getSecond() as java.lang.Number).intValue())
      var var10001: Any = this.context.widthFunction.apply(screenWidth, w)
      this.width = (var10001 as java.lang.Number).intValue()
      var10001 = this.context.heightFunction.apply(screenHeight, h)
      this.height = (var10001 as java.lang.Number).intValue()
      var10001 = this.context.positionX.apply(screenWidth, this.width)
      this.x = (var10001 as java.lang.Number).intValue()
      var10001 = this.context.positionY.apply(screenHeight, this.height)
      this.y = (var10001 as java.lang.Number).intValue()
      this.context.positioner.position(this.x, this.y, this.width, this.height)

      for (el in this.context.children) {
         if (el is RepositioningWidget) {
            (el as RepositioningWidget).onReposition()
         }
      }
   }

   public open fun children(): List<GuiEventListener> {
      return this.context.children
   }

   public fun blurs(): Boolean {
      return this.context.blurBackground
   }

   public open fun extractRenderState(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
      if (this.context.blurBackground) {
         RenderUtil.INSTANCE.renderBlur(context, (float)this.x, (float)this.y, delta)
      }

      if (this.context.drawAreas.isEmpty()) {
         RenderUtil.INSTANCE.drawNineSlice(context, this.context.background, this.x, this.y, this.width, this.height)
      } else {
         for (drawable in this.context.drawAreas) {
            RenderUtil.INSTANCE.drawNineSlice(context, this.context.background, drawable.getX(), drawable.getY(), drawable.getWidth(), drawable.getHeight())
         }
      }

      for (var8 in this.context.drawables) {
         var8.extractRenderState(context, mouseX, mouseY, delta)
      }
   }

   public open fun mouseClicked(click: MouseButtonEvent, doubled: Boolean): Boolean {
      if (this.suggestionWindowElement != null) {
         val var3: java.lang.Boolean = this.suggestionWindowElement.mouseClicked(click, doubled)
         val it: Boolean = var3
         val var10000: java.lang.Boolean = if (it) var3 else null
         if ((if (it) var3 else null) != null) {
            return var10000
         }
      }

      val var7: java.lang.Boolean = super.mouseClicked(click, doubled)
      val var8: Boolean = var7
      return if ((if (var8) var7 else null) != null) if (var8) var7 else null else this.isMouseOver(click.x(), click.y())
   }

   public fun preClick(mouseX: Double, mouseY: Double, button: Int): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.ClickResult {
      return this.context.onClick.onClick(mouseX, mouseY, this.isMouseOver(mouseX, mouseY), button)
   }

   public open fun mouseReleased(click: MouseButtonEvent): Boolean {
      return if (this.suggestionWindowElement != null) this.suggestionWindowElement.mouseReleased(click) else super.mouseReleased(click)
   }

   public open fun isMouseOver(mouseX: Double, mouseY: Double): Boolean {
      return mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height
   }

   public open fun mouseDragged(click: MouseButtonEvent, offsetX: Double, offsetY: Double): Boolean {
      return if (this.suggestionWindowElement != null)
         this.suggestionWindowElement.mouseDragged(click, offsetX, offsetY)
         else
         super.mouseDragged(click, offsetX, offsetY)
      }

   public open fun mouseScrolled(mouseX: Double, mouseY: Double, horizontalAmount: Double, verticalAmount: Double): Boolean {
      return if (this.suggestionWindowElement != null)
         this.suggestionWindowElement.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)
         else
         super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)
      }

   public open fun keyPressed(input: KeyEvent): Boolean {
      if (if (this.suggestionWindowElement != null) this.suggestionWindowElement.keyPressed(input) else super.keyPressed(input)) {
         return true
      } else {
         var var10000: FocusNavigationEvent
         when (input.input()) {
            258 -> var10000 = this.getTabNavigation() as FocusNavigationEvent
            259, 260, 261 -> var10000 = null
            262 -> var10000 = this.getArrowNavigation(ScreenDirection.RIGHT) as FocusNavigationEvent
            263 -> var10000 = this.getArrowNavigation(ScreenDirection.LEFT) as FocusNavigationEvent
            264 -> var10000 = this.getArrowNavigation(ScreenDirection.DOWN) as FocusNavigationEvent
            265 -> var10000 = this.getArrowNavigation(ScreenDirection.UP) as FocusNavigationEvent
            else -> var10000 = null
         }

         if (var10000 != null) {
            var guiNavigationPath: ComponentPath = super.nextFocusPath(var10000)
            if (guiNavigationPath == null && var10000 is TabNavigation) {
               this.blur()
               guiNavigationPath = super.nextFocusPath(var10000)
            }

            if (guiNavigationPath != null) {
               this.switchFocus(guiNavigationPath)
            }
         }

         return false
      }
   }

   private fun getTabNavigation(): TabNavigation {
      return TabNavigation(!PortingUtils.INSTANCE.isShiftDown())
   }

   private fun getArrowNavigation(direction: ScreenDirection): ArrowNavigation {
      return ArrowNavigation(direction)
   }

   private fun switchFocus(path: ComponentPath) {
      this.blur()
      path.applyFocus(true)
   }

   private fun trySetFocused(focused: GuiEventListener) {
      if (this.children().contains(focused)) {
         this.setFocused(focused)
      }
   }

   public open fun setFocused(focused: GuiEventListener?) {
      if (!(this.focused == focused)) {
         this.context.onSwitchFocus.accept(focused)
         if (this.focused != null) {
            this.focused.setFocused(false)
         }

         if (focused != null) {
            focused.setFocused(true)
         }

         this.focused = focused
      }
   }

   public open fun setFocused(focused: Boolean) {
   }

   public open fun isFocused(): Boolean {
      return this.getFocused() != null
   }

   public open fun isDragging(): Boolean {
      return this.dragging
   }

   public open fun setDragging(dragging: Boolean) {
      this.dragging = dragging
   }

   public open fun getFocused(): GuiEventListener? {
      return this.focused
   }

   public open fun updateNarration(builder: NarrationElementOutput) {
      builder.add(NarratedElementType.TITLE, this.message)
      val `$this$filterTo$iv$iv`: java.lang.Iterable = this.context.selectables
      val `destination$iv$iv`: java.util.Collection = ArrayList()

      for (`element$iv$iv` in `$this$filterTo$iv$iv`) {
         if ((`element$iv$iv` as NarratableEntry).isActive()) {
            `destination$iv$iv`.add(`element$iv$iv`)
         }
      }

      val list: java.util.List = `destination$iv$iv` as java.util.List
      val var12: NarratableSearchResult = Screen.findNarratableWidget(`destination$iv$iv` as java.util.List, this.focusedSelectable)
      if (var12 != null) {
         if (var12.priority().isTerminal()) {
            this.focusedSelectable = var12.entry()
         }

         if (list.size() > 1) {
            builder.add(
               NarratedElementType.POSITION, Component.translatable("narrator.position.object_list", arrayOf(var12.index() + 1, list.size())) as Component
            )
            if (var12.priority().isTerminal()) {
               builder.add(NarratedElementType.USAGE, Component.translatable("narration.component_list.usage") as Component)
            }
         }

         var12.entry().updateNarration(builder.nest())
      }
   }

   @SourceDebugExtension(["SMAP\nPopupWidget.kt\nKotlin\n*S Kotlin\n*F\n+ 1 PopupWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/PopupWidget$Api\n+ 2 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n*L\n1#1,1201:1\n31#2:1202\n31#2:1203\n*S KotlinDebug\n*F\n+ 1 PopupWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/PopupWidget$Api\n*L\n278#1:1202\n311#1:1203\n*E\n"])
   public companion object Api {
      @JvmOverloads
      public fun push(popup: PopupWidget?, mouseX: Double? = null, mouseY: Double? = null) {
         val var10000: Any = Minecraft.getInstance().gui.screen()
         if (var10000 != null) {
            var var6: PopupParentElement = (PopupParentElement)var10000
            if (var10000 !is PopupParentElement) {
               var6 = null
            }

            var6 = var6
            if (var6 != null) {
               var6.setPopup(popup, mouseX, mouseY)
            }
         }
      }

      public fun pop() {
         push$default(this, null, null, null, 6, null)
      }

      public fun pop(mouseX: Double, mouseY: Double) {
         this.push(null, mouseX, mouseY)
      }

      @JvmOverloads
      public fun pushImmediate(popup: PopupWidget?, mouseX: Double? = null, mouseY: Double? = null) {
         val var10000: Any = Minecraft.getInstance().gui.screen()
         if (var10000 != null) {
            var var6: PopupParentElement = (PopupParentElement)var10000
            if (var10000 !is PopupParentElement) {
               var6 = null
            }

            var6 = var6
            if (var6 != null) {
               var6.setPopupImmediate(popup, mouseX, mouseY)
            }
         }
      }

      public fun popImmediate() {
         PopupController.Companion.pop$fzzy_config()
      }

      public fun focusElement(element: GuiEventListener) {
         val var2: Screen = Minecraft.getInstance().gui.screen()
         val var10000: PopupWidgetScreen = var2 as? PopupWidgetScreen
         if ((var2 as? PopupWidgetScreen) != null) {
            val var3: LinkedList = var10000.popupWidgets
            if (var3 != null) {
               val var4: PopupWidget = var3.peek() as PopupWidget
               if (var4 != null) {
                  var4.trySetFocused(element)
               }
            }
         }
      }

      public fun focusElement(popup: PopupWidget, element: GuiEventListener) {
         popup.trySetFocused(element)
      }

      @JvmOverloads
      fun push(popup: PopupWidget?, mouseX: java.lang.Double?) {
         push$default(this, popup, mouseX, null, 4, null)
      }

      @JvmOverloads
      fun push(popup: PopupWidget?) {
         push$default(this, popup, null, null, 6, null)
      }

      @JvmOverloads
      fun pushImmediate(popup: PopupWidget?, mouseX: java.lang.Double?) {
         pushImmediate$default(this, popup, mouseX, null, 4, null)
      }

      @JvmOverloads
      fun pushImmediate(popup: PopupWidget?) {
         pushImmediate$default(this, popup, null, null, 6, null)
      }
   }

   @SourceDebugExtension(["SMAP\nPopupWidget.kt\nKotlin\n*S Kotlin\n*F\n+ 1 PopupWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/PopupWidget$Builder\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,1201:1\n1#2:1202\n1915#3,2:1203\n1915#3,2:1205\n*S KotlinDebug\n*F\n+ 1 PopupWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/PopupWidget$Builder\n*L\n943#1:1203,2\n947#1:1205,2\n*E\n"])
   public class Builder @JvmOverloads  public constructor(title: Component, spacingW: Int = 4, spacingH: Int = spacingW) {
      private final val title: Component
      private final val baseLayoutWidget: LayoutWidget
      private final var positionX: BiFunction<Int, Int, Int>
      private final var positionY: BiFunction<Int, Int, Int>
      private final var widthFunction: BiFunction<Int, Int, Int>
      private final var heightFunction: BiFunction<Int, Int, Int>
      private final val layouts: Deque<LayoutWidget>
      private final val poppedLayouts: MutableList<LayoutWidget>
      private final var onClose: Runnable
      private final var afterClose: Runnable
      private final var onClick: me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.MouseClickResult
      private final var onSwitchFocus: Consumer<GuiEventListener?>
      private final var blurBackground: Boolean
      private final var closeOnOutOfBounds: TriState
      private final var background: Identifier
      private final var additionalTitleNarration: MutableList<Component>
      private final val titleElement: StringWidget

      init {
         this.title = title
         this.baseLayoutWidget = LayoutWidget.Companion.builder().spacingW(spacingW).spacingH(spacingH).build()
         this.positionX = { sw: Int, w: Int ->
            sw / 2 - w / 2
         }
         this.positionY = { sw: Int, w: Int ->
            sw / 2 - w / 2
         }
         this.widthFunction = { var0: Int, w: Int ->
            w
         }
         this.heightFunction = { var0: Int, h: Int ->
            h
         }
         val tw: ArrayDeque = ArrayDeque(1)
         tw.add(this.baseLayoutWidget)
         this.layouts = tw
         this.poppedLayouts = ArrayList<>()
         this.onClose = { 
         }
         this.afterClose = { 
         }
         this.onClick = { var0: Double, var2: Double, var4: Boolean, var5: Int ->
            PopupWidget.ClickResult.USE
         }
         this.onSwitchFocus = { var0: GuiEventListener ->
         }
         this.blurBackground = true
         this.closeOnOutOfBounds = TriState.DEFAULT
         this.background = Fzzy_configKt.fcId("widget/popup/background")
         this.additionalTitleNarration = ArrayList<>()
         val var8: StringWidget = StringWidget(this.title, Minecraft.getInstance().font)
         if (spacingH < 4) {
            var8.setHeight(var8.getHeight() + (4 - spacingH) * 2)
         }

         this.titleElement = var8
         this.layoutWidget.add("title", var8 as LayoutElement, LayoutWidget.Position.Impl.ALIGN_CENTER)
      }

      private final val layoutWidget: LayoutWidget
         private final get() {
            val var10000: Any = this.layouts.peek()
            return var10000 as LayoutWidget
         }


      @Deprecated(message = "Use 'add' and 'push/popSpacing' instead")
      public fun <E : LayoutElement> addElementSpacedBoth(id: String, element: E, parent: String, spacingW: Int, spacingH: Int, vararg positions: Position): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         this.layoutWidget.pushSpacing({ var1: Int ->
            `$spacingW`
         }, { var1: Int ->
            `$spacingH`
         })
         this.layoutWidget.add(id, element, parent, Arrays.copyOf(positions, positions.length))
         this.layoutWidget.popSpacing()
         return this
      }

      @Deprecated(message = "Use 'add' and 'push/popSpacing' instead")
      public fun <E : LayoutElement> addElementSpacedW(id: String, element: E, parent: String, spacingW: Int, vararg positions: Position): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         val var10000: LayoutWidget = this.layoutWidget
         val var10001: UnaryOperator = { var1: Int ->
            `$spacingW`
         }
         val var10002: UnaryOperator = UnaryOperator.identity()
         var10000.pushSpacing(var10001, var10002)
         this.layoutWidget.add(id, element, parent, Arrays.copyOf(positions, positions.length))
         this.layoutWidget.popSpacing()
         return this
      }

      @Deprecated(message = "Use 'add' and 'push/popSpacing' instead")
      public fun <E : LayoutElement> addElementSpacedH(id: String, element: E, parent: String, spacingH: Int, vararg positions: Position): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         val var10000: LayoutWidget = this.layoutWidget
         val var10001: UnaryOperator = UnaryOperator.identity()
         var10000.pushSpacing(var10001, { var1: Int ->
            `$spacingH`
         })
         this.layoutWidget.add(id, element, parent, Arrays.copyOf(positions, positions.length))
         this.layoutWidget.popSpacing()
         return this
      }

      @Deprecated(message = "Use 'add' and 'push/popSpacing' instead")
      public fun <E : LayoutElement> addElementSpacedBoth(id: String, element: E, spacingW: Int, spacingH: Int, vararg positions: Position): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         this.layoutWidget.pushSpacing({ var1: Int ->
            `$spacingW`
         }, { var1: Int ->
            `$spacingH`
         })
         this.layoutWidget.add(id, element, Arrays.copyOf(positions, positions.length))
         this.layoutWidget.popSpacing()
         return this
      }

      @Deprecated(message = "Use 'add' and 'push/popSpacing' instead")
      public fun <E : LayoutElement> addElementSpacedW(id: String, element: E, spacingW: Int, vararg positions: Position): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         val var10000: LayoutWidget = this.layoutWidget
         val var10001: UnaryOperator = { var1: Int ->
            `$spacingW`
         }
         val var10002: UnaryOperator = UnaryOperator.identity()
         var10000.pushSpacing(var10001, var10002)
         this.layoutWidget.add(id, element, Arrays.copyOf(positions, positions.length))
         this.layoutWidget.popSpacing()
         return this
      }

      @Deprecated(message = "Use 'add' and 'push/popSpacing' instead")
      public fun <E : LayoutElement> addElementSpacedH(id: String, element: E, spacingH: Int, vararg positions: Position): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         val var10000: LayoutWidget = this.layoutWidget
         val var10001: UnaryOperator = UnaryOperator.identity()
         var10000.pushSpacing(var10001, { var1: Int ->
            `$spacingH`
         })
         this.layoutWidget.add(id, element, Arrays.copyOf(positions, positions.length))
         this.layoutWidget.popSpacing()
         return this
      }

      @Deprecated(message = "Use 'add' instead")
      public fun <E : LayoutElement> addElement(id: String, element: E, parent: String, vararg positions: Position): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         this.layoutWidget.add(id, element, parent, Arrays.copyOf(positions, positions.length))
         return this
      }

      @Deprecated(message = "Use 'add' instead")
      public fun <E : LayoutElement> addElement(id: String, element: E, vararg positions: Position): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         this.layoutWidget.add(id, element, Arrays.copyOf(positions, positions.length))
         return this
      }

      public fun <E : LayoutElement> add(id: String, element: E, parent: String, vararg positions: Position): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         this.layoutWidget.add(id, element, parent, Arrays.copyOf(positions, positions.length))
         return this
      }

      public fun <E : LayoutElement> add(id: String, element: E, vararg positions: Position): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         this.layoutWidget.add(id, element, Arrays.copyOf(positions, positions.length))
         return this
      }

      public fun pushSpacing(w: UnaryOperator<Int>, h: UnaryOperator<Int>): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         this.layoutWidget.pushSpacing(w, h)
         return this
      }

      public fun popSpacing(): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         this.layoutWidget.popSpacing()
         return this
      }

      public fun pushChildLayout(
         position: me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.ChildPosition,
         operation: UnaryOperator<LayoutWidget.Builder> = UnaryOperator.identity()
      ): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         this.layouts
            .push(
               operation.apply(
                     LayoutWidget.Companion
                        .builder()
                        .copyMarginsFrom(this.baseLayoutWidget)
                        .x(position.position.getChildXPos(this.baseLayoutWidget))
                        .y(position.position.getChildYPos(this.baseLayoutWidget))
                  )
                  .build()
            )
            return this
      }

      public fun popChildLayout(): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         if (this.layouts.size() > 1) {
            val var10000: java.util.List = this.poppedLayouts
            val var10001: Any = this.layouts.pop()
            var10000.add(var10001)
         }

         return this
      }

      @JvmOverloads
      public fun addDivider(parent: String? = null): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         var var10000: java.lang.String = parent
         if (parent == null) {
            var10000 = this.layoutWidget.lastElement()
         }

         this.add("divider_for_$var10000", DividerWidget(10), var10000, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_JUSTIFY_WEAK)
         return this
      }

      @Deprecated(message = "Use addDoneWidget instead")
      @JvmOverloads
      public fun addDoneButton(pressAction: OnPress = { it: Button ->
            PopupWidget.Api.pop()
         }, parent: String? = null, spacingH: Int = 4): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         val var10000: Button = Button.builder(CommonComponents.GUI_DONE, pressAction).build()
         var var7: java.lang.String = parent
         if (parent == null) {
            var7 = this.layoutWidget.lastElement()
         }

         val var8: LayoutWidget = this.layoutWidget
         val var10001: UnaryOperator = UnaryOperator.identity()
         var8.pushSpacing(var10001, { var1: Int ->
            `$spacingH`
         })
         val var9: java.lang.String = "done_for_$var7"
         val var10002: CustomButtonWidget.Companion = CustomButtonWidget.Companion
         val var10003: Component = CommonComponents.GUI_DONE
         this.add(var9, var10002.builder(var10003, { cbw: CustomButtonWidget ->
            `$bw`.setSize(cbw.getWidth(), cbw.getHeight())
            `$bw`.setPosition(cbw.getX(), cbw.getY())
            `$bw`.setMessage(cbw.getMessage())
            `$pressAction`.onPress(`$bw`)
            cbw.setMessage(`$bw`.getMessage())
            cbw.setSize(`$bw`.getWidth(), `$bw`.getHeight())
            cbw.setPosition(`$bw`.getX(), `$bw`.getY())
         }).size(50, 20).build() as LayoutElement, var7, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_JUSTIFY_WEAK)
         this.layoutWidget.popSpacing()
         return this
      }

      @JvmOverloads
      public fun addDoneWidget(pressAction: Consumer<CustomButtonWidget> = { it: CustomButtonWidget ->
            PopupWidget.Api.pop()
         }, parent: String? = null, spacingH: Int = 4): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         var var10000: java.lang.String = parent
         if (parent == null) {
            var10000 = this.layoutWidget.lastElement()
         }

         val var6: LayoutWidget = this.layoutWidget
         val var10001: UnaryOperator = UnaryOperator.identity()
         var6.pushSpacing(var10001, { var1: Int ->
            `$spacingH`
         })
         val var7: java.lang.String = "done_for_$var10000"
         val var10002: CustomButtonWidget.Companion = CustomButtonWidget.Companion
         val var10003: Component = CommonComponents.GUI_DONE
         this.add(
            var7,
            var10002.builder(var10003, pressAction).size(50, 20).build() as LayoutElement,
            var10000,
            LayoutWidget.Position.Impl.BELOW,
            LayoutWidget.Position.Impl.ALIGN_JUSTIFY_WEAK
         )
         this.layoutWidget.popSpacing()
         return this
      }

      public fun width(width: Int): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         this.layoutWidget.setWidthQuiet$fzzy_config(width)
         return this
      }

      public fun contentWidth(width: Int): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         this.layoutWidget.setWidthQuiet$fzzy_config(width + this.layoutWidget.getGeneralHorizontalPadding() * 2)
         return this
      }

      public fun widthFunction(widthFunction: BiFunction<Int, Int, Int>): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         this.widthFunction = widthFunction
         return this
      }

      public fun height(height: Int): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         this.layoutWidget.setHeightQuiet$fzzy_config(height)
         return this
      }

      public fun heightFunction(heightFunction: BiFunction<Int, Int, Int>): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         this.heightFunction = heightFunction
         return this
      }

      public fun positionX(positionX: BiFunction<Int, Int, Int>): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         this.positionX = positionX
         return this
      }

      public fun positionY(positionY: BiFunction<Int, Int, Int>): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         this.positionY = positionY
         return this
      }

      public fun onClose(onClose: Runnable): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         this.onClose = onClose
         return this
      }

      public fun afterClose(afterClose: Runnable): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         this.afterClose = afterClose
         return this
      }

      public fun onClick(onClick: me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.MouseClickResult): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         this.onClick = onClick
         return this
      }

      public fun onSwitchFocus(consumer: Consumer<GuiEventListener?>): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         this.onSwitchFocus = consumer
         return this
      }

      public fun noBlur(): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         this.blurBackground = false
         return this
      }

      public fun noCloseOnClick(): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         this.closeOnOutOfBounds = TriState.FALSE
         return this
      }

      public fun closeAndPassOnClick(): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         this.closeOnOutOfBounds = TriState.TRUE
         return this
      }

      public fun background(id: Identifier): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         this.background = id
         return this
      }

      public fun additionalNarration(message: Component): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Builder {
         this.additionalTitleNarration.add(message)
         return this
      }

      public fun build(): PopupWidget {
         val var10000: MutableComponent = this.title.copy()
         val narratedTitle: MutableComponent = var10000

         for (children in this.additionalTitleNarration) {
            narratedTitle.append(FcText.INSTANCE.lit(", ") as Component).append(children)
         }

         if (this.layouts.size() != 1) {
            FC.INSTANCE.DEVLOG.warn("Un-popped child layouts detected in PopupWidget builder")
         }

         val var19: java.util.List = CollectionsKt.plus(this.layouts, this.poppedLayouts)

         for (baseX in var19) {
            (baseX as LayoutWidget).compute(true)
         }

         val var21: java.util.List = ArrayList()
         val var22: java.util.List = ArrayList()
         val var23: java.util.List = ArrayList()

         for (minY in var19) {
            (minY as LayoutWidget).categorize(var21, var23, var22, { el: LayoutElement ->
               if (el is AbstractStringWidget) {
                  val var10000: Component = (el as AbstractStringWidget).getMessage()
                  if (!(var10000 == `this$0`.title)) {
                     `$narratedTitle`.append(FcText.INSTANCE.lit(", ") as Component).append(var10000)
                  }
               }
            })
         }

         val var25: Int = this.baseLayoutWidget.getX()
         val var27: Int = this.baseLayoutWidget.getY()
         var var29: Int = var25
         var var30: Int = var27
         var var31: Int = var25 + this.baseLayoutWidget.getWidth()
         var var32: Int = var27 + this.baseLayoutWidget.getHeight()

         for (yOffset in var19) {
            val wOffset: Int = yOffset.getX()
            if (wOffset < var29) {
               var29 = wOffset
            }

            val hOffset: Int = wOffset + yOffset.getWidth()
            if (hOffset > var31) {
               var31 = hOffset
            }

            val positioner: Int = yOffset.getY()
            if (positioner < var30) {
               var30 = positioner
            }

            val drawAreas: Int = positioner + yOffset.getHeight()
            if (drawAreas > var32) {
               var32 = drawAreas
            }
         }

         return PopupWidget(
            narratedTitle as Component,
            Math.max(this.layoutWidget.getWidth(), var31 - var29),
            Math.max(this.layoutWidget.getHeight(), var32 - var30),
            PopupWidget.Context(
               this.blurBackground,
               this.closeOnOutOfBounds,
               this.background,
               this.positionX,
               this.positionY,
               { x: Int, y: Int, w: Int, h: Int ->
                  `this$0`.baseLayoutWidget.setPosition(x + `$xOffset`, y + `$yOffset`)
                  `this$0`.baseLayoutWidget.setDimensions(w + `$wOffset`, h + `$hOffset`)

                  for (layout in `this$0`.poppedLayouts) {
                     layout.updateElements$fzzy_config()
                  }
               },
               { 
                  val bX: Int = `this$0`.baseLayoutWidget.getX()
                  val bY: Int = `this$0`.baseLayoutWidget.getY()
                  var mnX: Int = bX
                  var mnY: Int = bY
                  var mxX: Int = bX + `this$0`.baseLayoutWidget.getWidth()
                  var mxY: Int = bY + `this$0`.baseLayoutWidget.getHeight()

                  for (layout in `$totalLayouts`) {
                     val testX: Int = layout.getX()
                     if (testX < mnX) {
                        mnX = testX
                     }

                     val testMaxX: Int = testX + layout.getWidth()
                     if (testMaxX > mxX) {
                        mxX = testMaxX
                     }

                     val testY: Int = layout.getY()
                     if (testY < mnY) {
                        mnY = testY
                     }

                     val testMaxY: Int = testY + layout.getHeight()
                     if (testMaxY > mxY) {
                        mxY = testMaxY
                     }
                  }

                  Pair(Math.max(`this$0`.layoutWidget.getWidth(), mxX - mnX), Math.max(`this$0`.layoutWidget.getHeight(), mxY - mnY))
               },
               this.widthFunction,
               this.heightFunction,
               this.onClose,
               this.afterClose,
               this.onClick,
               this.onSwitchFocus,
               var21,
               var22,
               var23,
               if (var19.size() == 1) CollectionsKt.emptyList() else var19
            ),
            null
         )
      }

      @JvmOverloads
      fun Builder(title: Component, spacingW: Int) {
         this(title, spacingW, 0, 4, null)
      }

      @JvmOverloads
      fun Builder(title: Component) {
         this(title, 0, 0, 6, null)
      }

      @JvmOverloads
      fun addDivider(): PopupWidget.Builder {
         addDivider$default(this, null, 1, null)
      }

      /** @deprecated */
      @Deprecated(message = "Use addDoneWidget instead")
      @JvmOverloads
      fun addDoneButton(pressAction: OnPress, parent: java.lang.String?): PopupWidget.Builder {
         addDoneButton$default(this, pressAction, parent, 0, 4, null)
      }

      /** @deprecated */
      @Deprecated(message = "Use addDoneWidget instead")
      @JvmOverloads
      fun addDoneButton(pressAction: OnPress): PopupWidget.Builder {
         addDoneButton$default(this, pressAction, null, 0, 6, null)
      }

      /** @deprecated */
      @Deprecated(message = "Use addDoneWidget instead")
      @JvmOverloads
      fun addDoneButton(): PopupWidget.Builder {
         addDoneButton$default(this, null, null, 0, 7, null)
      }

      @JvmOverloads
      fun addDoneWidget(pressAction: Consumer<CustomButtonWidget>, parent: java.lang.String?): PopupWidget.Builder {
         addDoneWidget$default(this, pressAction, parent, 0, 4, null)
      }

      @JvmOverloads
      fun addDoneWidget(pressAction: Consumer<CustomButtonWidget>): PopupWidget.Builder {
         addDoneWidget$default(this, pressAction, null, 0, 6, null)
      }

      @JvmOverloads
      fun addDoneWidget(): PopupWidget.Builder {
         addDoneWidget$default(this, null, null, 0, 7, null)
      }

      public companion object Positioners {
         public fun abs(a: Int): BiFunction<Int, Int, Int> {
            return { var1: Int, var2: Int ->
               `$a`
            }
         }

         public fun at(a: Supplier<Int>): BiFunction<Int, Int, Int> {
            return { sd: Int, d: Int ->
               val var3: Int = sd - d
               val var10000: Any = `$a`.get()
               Math.max(Math.min(var3, (var10000 as java.lang.Number).intValue()), 0)
            }
         }

         public fun popupContext(f: Function<Int, Int>): BiFunction<Int, Int, Int> {
            return { sd: Int, d: Int ->
               val var3: Int = sd - d
               val var10000: Any = `$f`.apply(d)
               Math.max(Math.min(var3, (var10000 as java.lang.Number).intValue()), 0)
            }
         }

         public fun absScreen(a: Int): BiFunction<Int, Int, Int> {
            return { sd: Int, d: Int ->
               Math.max(Math.min(sd - d, `$a`), 0)
            }
         }

         public fun screenContext(f: Function<Int, Int>): BiFunction<Int, Int, Int> {
            return { sd: Int, d: Int ->
               val var3: Int = sd - d
               val var10000: Any = `$f`.apply(sd)
               Math.max(Math.min(var3, (var10000 as java.lang.Number).intValue()), 0)
            }
         }

         public fun center(): BiFunction<Int, Int, Int> {
            return { sd: Int, d: Int ->
               sd / 2 - d / 2
            }
         }

         public fun centerOffset(o: Supplier<Int>): BiFunction<Int, Int, Int> {
            return { sd: Int, d: Int ->
               val var3: Int = sd - d
               val var10000: Int = sd / 2 - d / 2
               val var10001: Any = `$o`.get()
               Math.max(Math.min(var3, var10000 + (var10001 as java.lang.Number).intValue()), 0)
            }
         }
      }
   }

   public enum class ChildPosition(position: PositionRelativePos) {
      BELOW(LayoutWidget.PositionRelativePos.BELOW),
      RIGHT(LayoutWidget.PositionRelativePos.RIGHT);

      internal final val position: PositionRelativePos

      init {
         this.position = position
      }

      @JvmStatic
      fun getEntries(): EnumEntries<PopupWidget.ChildPosition> {
         $ENTRIES
      }
   }

   public enum class ClickResult {
      PASS,
      USE;

      @JvmStatic
      fun getEntries(): EnumEntries<PopupWidget.ClickResult> {
         $ENTRIES
      }
   }

   private class Context(blurBackground: Boolean,
      closeOnOutOfBounds: TriState,
      background: Identifier,
      positionX: BiFunction<Int, Int, Int>,
      positionY: BiFunction<Int, Int, Int>,
      positioner: me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Positioner,
      layoutDimensions: Supplier<Pair<Int, Int>>,
      widthFunction: BiFunction<Int, Int, Int>,
      heightFunction: BiFunction<Int, Int, Int>,
      onClose: Runnable,
      afterClose: Runnable,
      onClick: me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.MouseClickResult,
      onSwitchFocus: Consumer<GuiEventListener?>,
      children: List<GuiEventListener>,
      selectables: List<NarratableEntry>,
      drawables: List<Renderable>,
      drawAreas: List<LayoutElement>
   ) {
      public final val blurBackground: Boolean
      public final val closeOnOutOfBounds: TriState
      public final val background: Identifier
      public final val positionX: BiFunction<Int, Int, Int>
      public final val positionY: BiFunction<Int, Int, Int>
      public final val positioner: me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.Positioner
      public final val layoutDimensions: Supplier<Pair<Int, Int>>
      public final val widthFunction: BiFunction<Int, Int, Int>
      public final val heightFunction: BiFunction<Int, Int, Int>
      public final val onClose: Runnable
      public final val afterClose: Runnable
      public final val onClick: me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.MouseClickResult
      public final val onSwitchFocus: Consumer<GuiEventListener?>
      public final val children: List<GuiEventListener>
      public final val selectables: List<NarratableEntry>
      public final val drawables: List<Renderable>
      public final val drawAreas: List<LayoutElement>

      init {
         this.blurBackground = blurBackground
         this.closeOnOutOfBounds = closeOnOutOfBounds
         this.background = background
         this.positionX = positionX
         this.positionY = positionY
         this.positioner = positioner
         this.layoutDimensions = layoutDimensions
         this.widthFunction = widthFunction
         this.heightFunction = heightFunction
         this.onClose = onClose
         this.afterClose = afterClose
         this.onClick = onClick
         this.onSwitchFocus = onSwitchFocus
         this.children = children
         this.selectables = selectables
         this.drawables = drawables
         this.drawAreas = drawAreas
      }
   }

   @FunctionalInterface
   public fun interface MouseClickResult {
      public abstract fun onClick(mouseX: Double, mouseY: Double, isMouseOver: Boolean, button: Int): me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget.ClickResult {
      }
   }

   private fun interface Positioner {
      public abstract fun position(x: Int, y: Int, width: Int, height: Int) {
      }
   }
}
