package me.fzzyhmstrs.fzzy_config.screen.widget.custom

import java.util.function.Supplier
import kotlin.enums.EnumEntries
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.Fzzy_configKt
import me.fzzyhmstrs.fzzy_config.screen.widget.RepositioningWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomWidget.KeyEvent
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomWidget.MouseEvent
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.RenderUtil
import me.fzzyhmstrs.fzzy_config.util.function.ConstSupplier
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.ComponentPath
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.events.ContainerEventHandler
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.narration.NarratedElementType
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.gui.navigation.FocusNavigationEvent
import net.minecraft.client.input.CharacterEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.client.resources.sounds.SimpleSoundInstance
import net.minecraft.client.resources.sounds.SoundInstance
import net.minecraft.core.Holder
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.sounds.SoundEvents
import net.minecraft.util.Mth
import org.jetbrains.annotations.ApiStatus.Internal

@SourceDebugExtension(["SMAP\nCustomListWidget.kt\nKotlin\n*S Kotlin\n*F\n+ 1 CustomListWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/custom/CustomListWidget\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,812:1\n1#2:813\n296#3,2:814\n*S KotlinDebug\n*F\n+ 1 CustomListWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/custom/CustomListWidget\n*L\n173#1:814,2\n*E\n"])
public abstract class CustomListWidget<E extends CustomListWidget.Entry<?>> : AbstractWidget, CustomWidget, ContainerEventHandler, RepositioningWidget {
   protected final val client: Minecraft

   protected final var focusedElement: Any?
      internal set

   protected final var hoveredElement: Any?
      internal set

   private final var dragging: Boolean
   protected open val leftPadding: Int
   protected open val rightPadding: Int
   protected final val scrollWidth: Int
   protected final val scrollButtonHeight: Int
   protected final val scrollType: Supplier<me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomListWidget.ScrollBarType>
   protected final val scrollFixedHeight: Int
   protected final val scrollButtonType: Supplier<me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomListWidget.ScrollBarButtons>
   protected final val scrollBarBackground: Identifier
   protected final val scrollBar: Identifier
   protected final val scrollBarHighlighted: Identifier
   protected final val scrollBarDown: Identifier
   protected final val scrollBarDownHighlighted: Identifier
   protected final val scrollBarUp: Identifier
   protected final val scrollBarUpHighlighted: Identifier
   private final var scrollingY: Double
   private final var scrollingTop: Double
   private final var scrollingBottom: Double

   open fun CustomListWidget(client: Minecraft, x: Int, y: Int, width: Int, height: Int) {
      super(x, y, width, height, CommonComponents.EMPTY)
      this.client = client
      this.leftPadding = 16
      this.rightPadding = 10
      this.scrollWidth = 6
      this.scrollButtonHeight = 6
      this.scrollType = ConstSupplier<>(CustomListWidget.ScrollBarType.DYNAMIC)
      this.scrollFixedHeight = 8
      this.scrollButtonType = ConstSupplier<>(CustomListWidget.ScrollBarButtons.SPLIT)
      this.scrollBarBackground = Fzzy_configKt.fcId("widget/scroll/vanilla/scroller_background")
      this.scrollBar = Fzzy_configKt.fcId("widget/scroll/vanilla/scroller")
      this.scrollBarHighlighted = Fzzy_configKt.fcId("widget/scroll/vanilla/scroller_highlighted")
      this.scrollBarDown = Fzzy_configKt.fcId("widget/scroll/vanilla/scroll_down")
      this.scrollBarDownHighlighted = Fzzy_configKt.fcId("widget/scroll/vanilla/scroll_down_highlighted")
      this.scrollBarUp = Fzzy_configKt.fcId("widget/scroll/vanilla/scroll_up")
      this.scrollBarUpHighlighted = Fzzy_configKt.fcId("widget/scroll/vanilla/scroll_up_highlighted")
      this.scrollingY = -1.0
      this.scrollingTop = -1.0
      this.scrollingBottom = -1.0
   }

   public fun rowWidth(): Int {
      return this.width - this.leftPadding - this.rightPadding - this.scrollWidth
   }

   public fun rowX(): Int {
      return this.getX() + this.leftPadding
   }

   public open fun setWidth(width: Int) {
      super.setWidth(width)
      this.onReposition()
      if (this.focusedElement != null) {
         this.ensureVisible(this.focusedElement)
      }
   }

   public open fun setHeight(height: Int) {
      super.setHeight(height)
      this.onReposition()
   }

   public open fun setPosition(x: Int, y: Int) {
      super.setPosition(x, y)
      this.onReposition()
      if (this.focusedElement != null) {
         this.ensureVisible(this.focusedElement)
      }
   }

   public open fun setSize(width: Int, height: Int) {
      super.setSize(width, height)
      this.onReposition()
      if (this.focusedElement != null) {
         this.ensureVisible(this.focusedElement)
      }
   }

   public open fun setRectangle(width: Int, height: Int, x: Int, y: Int) {
      super.setPosition(x, y)
      super.setSize(width, height)
      this.onReposition()
      if (this.focusedElement != null) {
         this.ensureVisible(this.focusedElement)
      }
   }

   public override fun onReposition() {
   }

   public abstract fun selectableEntries(): List<Any> {
   }

   public abstract fun inFrameEntries(): List<Any> {
   }

   public open fun children(): List<GuiEventListener> {
      return this.selectableEntries()
   }

   protected open fun extractWidgetRenderState(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
      var var10000: CustomListWidget = this
      val var19: CustomListWidget.Entry
      if (this.isMouseOver((double)mouseX, (double)mouseY)) {
         val type: java.util.Iterator = this.inFrameEntries().iterator()

         while (true) {
            if (!type.hasNext()) {
               var17 = null
               break
            }

            val `element$iv`: Any = type.next()
            if ((`element$iv` as CustomListWidget.Entry).isMouseOver((double)mouseX, (double)mouseY)) {
               var17 = `element$iv`
               break
            }
         }

         var10000 = this
         var19 = var17 as CustomListWidget.Entry
      } else {
         var19 = null
      }

      var10000.hoveredElement = (E)var19
      context.enableScissor(this.getX(), this.getY(), this.getRight(), this.getBottom())

      for (var14 in this.inFrameEntries()) {
         var14.render(context, mouseX, mouseY, delta)
      }

      if (!this.noScroll() && (!this.hideScrollWhileNotHovered() || this.isHovered || this.isDragging())) {
         val var13: Int = this.scrollWidth
         RenderUtil.INSTANCE.drawTex(context, this.scrollBarBackground, this.getRight() - var13, this.getY(), var13, this.height)
         val var15: CustomListWidget.ScrollBarPosition = this.scrollBarPosition((double)mouseY)
         val var18: Any = this.scrollButtonType.get()
         val var16: CustomListWidget.ScrollBarButtons = var18 as CustomListWidget.ScrollBarButtons
         if (mouseX >= this.getRight() - var13 && mouseX < this.getRight()) {
            if (var15.over) {
               RenderUtil.INSTANCE.drawTex(context, this.scrollBarHighlighted, this.getRight() - var13, var15.top, var13, var15.bot - var15.top)
            } else {
               RenderUtil.INSTANCE.drawTex(context, this.scrollBar, this.getRight() - var13, var15.top, var13, var15.bot - var15.top)
            }

            if (var16.renderButtons()) {
               if (var16.mouseOverUp((double)mouseY, this.getY(), this.getBottom())) {
                  RenderUtil.INSTANCE
                     .drawTex(
                        context, this.scrollBarUpHighlighted, this.getRight() - var13, var16.upY(this.getY(), this.getBottom()), var13, this.scrollButtonHeight
                     )
                  } else {
                  RenderUtil.INSTANCE
                     .drawTex(context, this.scrollBarUp, this.getRight() - var13, var16.upY(this.getY(), this.getBottom()), var13, this.scrollButtonHeight)
                  }

               if (var16.mouseOverDown((double)mouseY, this.getY(), this.getBottom())) {
                  RenderUtil.INSTANCE
                     .drawTex(
                        context,
                        this.scrollBarDownHighlighted,
                        this.getRight() - var13,
                        var16.downY(this.getY(), this.getBottom()),
                        var13,
                        this.scrollButtonHeight
                     )
                  } else {
                  RenderUtil.INSTANCE
                     .drawTex(context, this.scrollBarDown, this.getRight() - var13, var16.downY(this.getY(), this.getBottom()), var13, this.scrollButtonHeight)
                  }
            }
         } else {
            RenderUtil.INSTANCE.drawTex(context, this.scrollBar, this.getRight() - var13, var15.top, var13, var15.bot - var15.top)
            if (var16.renderButtons()) {
               RenderUtil.INSTANCE
                  .drawTex(context, this.scrollBarUp, this.getRight() - var13, var16.upY(this.getY(), this.getBottom()), var13, this.scrollButtonHeight)
                  RenderUtil.INSTANCE
                  .drawTex(context, this.scrollBarDown, this.getRight() - var13, var16.downY(this.getY(), this.getBottom()), var13, this.scrollButtonHeight)
               }
         }
      }

      context.disableScissor()
   }

   public abstract fun ensureVisible(entry: Any) {
   }

   public open fun getFocused(): GuiEventListener? {
      return this.focusedElement
   }

   public open fun setFocused(focused: GuiEventListener?) {
      if (this.focusedElement != focused) {
         val f: CustomListWidget.Entry = focused as? CustomListWidget.Entry
         if ((focused as? CustomListWidget.Entry) == null || this.selectableEntries().contains(focused as? CustomListWidget.Entry)) {
            if (this.focusedElement != null) {
               this.focusedElement.setFocused(false)
            }

            if (f != null) {
               f.setFocused(true)
            }

            this.focusedElement = (E)f
            if (f != null && this.client.getLastInputType().isKeyboard()) {
               this.ensureVisible((E)f)
            }
         }
      }
   }

   @Internal
   public open fun isDragging(): Boolean {
      return this.dragging
   }

   @Internal
   public open fun setDragging(dragging: Boolean) {
      this.dragging = dragging
   }

   public open fun nextFocusPath(navigation: FocusNavigationEvent): ComponentPath? {
      return super.nextFocusPath(navigation)
   }

   public abstract fun topDelta(): Int {
   }

   public abstract fun bottomDelta(): Int {
   }

   public abstract fun contentHeight(): Int {
   }

   public abstract fun entryAtY(mouseY: Int): Any? {
   }

   protected open fun isSelectButton(button: Int): Boolean {
      return button == 0 || button == 1
   }

   protected fun noScroll(): Boolean {
      return this.contentHeight() <= this.height
   }

   public open fun listNarrationKey(): String {
      return "fc.narrator.position.list"
   }

   public open fun hideScrollWhileNotHovered(): Boolean {
      return false
   }

   private fun scrollHeight(): Int {
      return this.scrollButtonType.get().scrollBottom(this.getBottom()) - this.scrollButtonType.get().scrollTop(this.getY())
   }

   private fun scrollTop(): Int {
      return this.scrollButtonType.get().scrollTop(this.getY())
   }

   private fun scrollBottom(): Int {
      return this.scrollButtonType.get().scrollBottom(this.getBottom())
   }

   private fun updateScrollingState(mouseY: Double, button: Int) {
      if (!this.noScroll()) {
         if (button == 0) {
            this.scrollingY = mouseY
            if (this.scrollingY > 0.0) {
               if (this.scrollType.get() === CustomListWidget.ScrollBarType.DYNAMIC) {
                  val halfBarHeight: Double = (double)this.scrollHeight() / this.contentHeight()
                  if (mouseY >= this.scrollTop() + -this.topDelta() * halfBarHeight && mouseY < this.scrollBottom() - this.bottomDelta() * halfBarHeight) {
                     this.scrollingTop = this.scrollingY + this.topDelta() * halfBarHeight
                     this.scrollingBottom = this.scrollingY + this.bottomDelta() * halfBarHeight
                  } else {
                     this.scrollingY = -1.0
                  }
               } else {
                  val var16: Double = (double)this.topDelta() / (this.topDelta() - this.bottomDelta())
                  val var17: Int = this.scrollFixedHeight / 2
                  val midPoint: Int = Mth.lerpInt((float)var16, this.scrollTop() + var17, this.scrollBottom() - var17)
                  if (mouseY >= midPoint - var17 && mouseY < midPoint + var17) {
                     this.scrollingTop = this.scrollTop() + var17
                     this.scrollingBottom = this.scrollBottom() + var17
                  } else {
                     this.scrollingY = -1.0
                  }
               }
            }
         }
      }
   }

   private fun jumpScrollBarToMouse(mouseY: Double, button: Int): Int {
      if (this.noScroll()) {
         return 0
      } else if (button != 0) {
         return 0
      } else if (!(mouseY < this.scrollTop()) && !(mouseY > this.scrollBottom())) {
         when (CustomListWidget.WhenMappings.$EnumSwitchMapping$0[this.scrollType.get().ordinal()]) {
            1 -> {
               val var14: Double = (double)this.scrollHeight() / this.contentHeight()
               if (mouseY >= this.scrollTop() - this.topDelta() * var14 && mouseY < this.scrollBottom() - this.bottomDelta() * var14) {
                  return 0
               }

               val progress: Double = (double)this.topDelta() / (this.topDelta() - this.bottomDelta())
               val halfBarHeight: Int = (int)(this.height * var14) / 2
               return (int)((Mth.lerpInt((float)progress, this.scrollTop() + halfBarHeight, this.scrollBottom() - halfBarHeight) - mouseY) / var14)
            }
            2 -> {
               val progress: Double = (double)this.topDelta() / (this.topDelta() - this.bottomDelta())
               val halfBarHeight: Int = this.scrollFixedHeight / 2
               return (int)(
                  (Mth.lerpInt((float)progress, this.scrollTop() + halfBarHeight, this.scrollBottom() - halfBarHeight) - mouseY)
                     / ((double)this.scrollHeight() / this.contentHeight())
               )
            }
            else -> throw NoWhenBranchMatchedException()
         }
      } else {
         return 0
      }
   }

   private fun scrollBarPosition(mouseY: Double): me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomListWidget.ScrollBarPosition {
      var var10000: CustomListWidget.ScrollBarPosition
      when (CustomListWidget.WhenMappings.$EnumSwitchMapping$0[this.scrollType.get().ordinal()]) {
         1 -> {
            val var9: Double = (double)this.scrollHeight() / this.contentHeight()
            val var10: Double = -this.topDelta() * var9
            val bottomGap: Double = this.bottomDelta() * var9
            var10000 = CustomListWidget.ScrollBarPosition(
               (int)(this.scrollTop() + var10),
               (int)(this.scrollBottom() - bottomGap),
               mouseY >= this.scrollTop() + var10 && mouseY < this.scrollBottom() - bottomGap
            )
         }
         2 -> {
            val progress: Double = (double)this.topDelta() / (this.topDelta() - this.bottomDelta())
            val halfBarHeight: Int = this.scrollFixedHeight / 2
            val midPoint: Int = Mth.lerpInt((float)progress, this.scrollTop() + halfBarHeight, this.scrollBottom() - halfBarHeight)
            var10000 = CustomListWidget.ScrollBarPosition(
               midPoint - halfBarHeight, midPoint + halfBarHeight, mouseY >= midPoint - halfBarHeight && mouseY < midPoint + halfBarHeight
            )
         }
         else -> throw NoWhenBranchMatchedException()
      }

      return var10000
   }

   public override fun onMouse(event: MouseEvent): Boolean {
      if (!this.isSelectButton(event.button())) {
         return false
      } else if (!this.isMouseOver(event.x(), event.y())) {
         return false
      } else if (event.x() >= this.getRight() - this.scrollWidth && event.x() < this.getRight()) {
         this.dragging = true
         if (this.scrollButtonType.get().mouseOverUp(event.y(), this.getY(), this.getBottom())) {
            this.client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK as Holder, 1.0F) as SoundInstance)
            return this.handleScrollByBar(50)
         } else if (this.scrollButtonType.get().mouseOverDown(event.y(), this.getY(), this.getBottom())) {
            this.client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK as Holder, 1.0F) as SoundInstance)
            return this.handleScrollByBar(-50)
         } else {
            val var4: Int = this.jumpScrollBarToMouse(event.y(), event.button())
            if (var4 != 0) {
               this.handleScrollByBar(var4)
            }

            this.updateScrollingState(event.y(), event.button())
            return true
         }
      } else {
         this.scrollingY = -1.0
         val e: CustomListWidget.Entry = this.entryAtY((int)event.y())
         val e2: GuiEventListener = this.getFocused()
         if (e != null) {
            this.setFocused(e)
            if (event.clickWidget(e)) {
               if (!(e2 == e) && e2 is ContainerEventHandler) {
                  (e2 as ContainerEventHandler).setFocused(null)
               }

               this.dragging = true
               return true
            }

            this.setFocused(e2)
         }

         return this.scrollingY >= 0.0
      }
   }

   @Deprecated(message = "Will be marked final 0.8.0. Use onMouse instead")
   public open fun mouseClicked(click: MouseButtonEvent, doubled: Boolean): Boolean {
      return this.onMouse(CustomWidget.OnClick(click, doubled))
   }

   public override fun onMouseRelease(event: MouseEvent): Boolean {
      this.dragging = false
      return event.releaseWidgetOrNull(this.getFocused()) == true
   }

   @Deprecated(message = "Will be marked final 0.8.0. Use onMouseRelease instead")
   public open fun mouseReleased(click: MouseButtonEvent): Boolean {
      return this.onMouseRelease(CustomWidget.OnRelease(click))
   }

   public override fun onMouseDrag(event: MouseEvent): Boolean {
      if (event.button() == 0 && this.scrollingY >= 0.0) {
         val mouseDelta: Double = event.y() - this.scrollingY
         val var10000: Boolean
         if (event.y() < this.getY()) {
            var10000 = this.scrollToTop()
         } else {
            if (!(event.y() > this.getBottom())) {
               if (this.topDelta() >= 0 && mouseDelta < 0.0) {
                  this.scrollingY = event.y()
                  return true
               }

               if (this.bottomDelta() <= 0 && mouseDelta > 0.0) {
                  this.scrollingY = event.y()
                  return true
               }

               val travelProgress: Double = Mth.inverseLerp(event.y(), this.scrollingTop, this.scrollingBottom)
               if (travelProgress < 0.0) {
                  this.scrollToTop()
                  this.scrollingBottom = this.scrollingBottom - this.scrollingTop + event.y()
                  this.scrollingTop = event.y()
               } else {
                  if (!(travelProgress > 1.0)) {
                     return this.handleScrollByBar((int)((double)-1 * ((double)(this.contentHeight() - this.height) * travelProgress)) - this.topDelta())
                  }

                  this.scrollToBottom()
                  this.scrollingTop = event.y() - (this.scrollingBottom - this.scrollingTop)
                  this.scrollingBottom = event.y()
               }

               return true
            }

            var10000 = this.scrollToBottom()
         }

         return var10000
      } else {
         return false
      }
   }

   @Deprecated(message = "Will be marked final 0.8.0. Use onMouseDrag instead")
   public open fun mouseDragged(click: MouseButtonEvent, offsetX: Double, offsetY: Double): Boolean {
      return super.mouseDragged(click, offsetX, offsetY) || this.onMouseDrag(CustomWidget.OnDrag(click, offsetX, offsetY))
   }

   public fun page(up: Boolean) {
      if (up) {
         this.handleScrollByBar(this.scrollHeight())
      } else {
         this.handleScrollByBar(-this.scrollHeight())
      }
   }

   public abstract fun scrollToTop(): Boolean {
   }

   public abstract fun scrollToBottom(): Boolean {
   }

   public abstract fun handleScroll(verticalAmount: Double): Boolean {
   }

   public abstract fun handleScrollByBar(scrollAmount: Int): Boolean {
   }

   public override fun onMouseScroll(event: MouseEvent): Boolean {
      return false
   }

   @Deprecated(message = "Will be marked final 0.8.0. Use onMouseScroll instead.")
   public open fun mouseScrolled(mouseX: Double, mouseY: Double, horizontalAmount: Double, verticalAmount: Double): Boolean {
      return this.onMouseScroll(CustomWidget.OnScroll(mouseX, mouseY, horizontalAmount, verticalAmount)) || this.handleScroll(verticalAmount)
   }

   public override fun onKey(event: KeyEvent): Boolean {
      return false
   }

   @Deprecated(message = "Will be marked final 0.8.0. Use onKey instead.")
   public open fun keyPressed(input: net.minecraft.client.input.KeyEvent): Boolean {
      return this.onKey(CustomWidget.KeyEvent(input)) || super.keyPressed(input)
   }

   @Deprecated(message = "Will be marked final 0.8.0. Use onKeyRelease instead.")
   public open fun keyReleased(input: net.minecraft.client.input.KeyEvent): Boolean {
      return this.onKeyRelease(CustomWidget.KeyEvent(input)) || super.keyReleased(input)
   }

   @Deprecated(message = "Will be marked final 0.8.0. Use onChar instead.")
   public open fun charTyped(input: CharacterEvent): Boolean {
      return this.onChar(CustomWidget.CharEvent(input)) || super.charTyped(input)
   }

   public open fun isFocused(): Boolean {
      return super.isFocused()
   }

   public open fun setFocused(focused: Boolean) {
      if (!focused) {
         if (this.focusedElement != null) {
            this.focusedElement.setFocused(false)
         }

         this.focusedElement = null
      }
   }

   protected open fun updateWidgetNarration(builder: NarrationElementOutput) {
      if (this.client.getLastInputType().isKeyboard()) {
         val var10000: CustomListWidget.Entry = this.focusedElement
         if (this.focusedElement != null) {
            val var10001: NarrationElementOutput = builder.nest()
            var10000.appendNarrations(var10001)
         }

         val i: Int = CollectionsKt.indexOf(this.selectableEntries(), this.focusedElement)
         if (i >= 0) {
            builder.add(
               NarratedElementType.POSITION, FcText.INSTANCE.translatable(this.listNarrationKey(), i + 1, this.selectableEntries().size()) as Component
            )
         }
      } else {
         val var6: CustomListWidget.Entry = this.hoveredElement
         if (this.hoveredElement != null) {
            val var8: NarrationElementOutput = builder.nest().nest()
            var6.appendNarrations(var8)
         }

         val var4: Int = CollectionsKt.indexOf(this.selectableEntries(), this.hoveredElement)
         if (var4 >= 0) {
            builder.add(
               NarratedElementType.POSITION, FcText.INSTANCE.translatable(this.listNarrationKey(), var4 + 1, this.selectableEntries().size()) as Component
            )
         }
      }

      builder.add(NarratedElementType.USAGE, FcText.INSTANCE.translatable("narration.component_list.usage") as Component)
   }

   public abstract class Entry<P extends ContainerEventHandler> : GuiEventListener {
      public final val parentElement: Any

      open fun Entry(parentElement: P) {
         this.parentElement = (P)parentElement
      }

      public open fun isFocused(): Boolean {
         return this.parentElement.getFocused() == this
      }

      public open fun setFocused(focused: Boolean) {
      }

      public abstract fun render(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
      }

      public open fun appendNarrations(builder: NarrationElementOutput) {
      }
   }

   protected enum class ScrollBarButtons {
      NONE,
      TOP,
      BOTTOM,
      SPLIT;

      public abstract fun renderButtons(): Boolean {
      }

      public abstract fun upY(top: Int, bottom: Int): Int {
      }

      public abstract fun downY(top: Int, bottom: Int): Int {
      }

      public abstract fun scrollTop(top: Int): Int {
      }

      public abstract fun scrollBottom(bottom: Int): Int {
      }

      public abstract fun mouseOverUp(mouseY: Double, top: Int, bottom: Int): Boolean {
      }

      public abstract fun mouseOverDown(mouseY: Double, top: Int, bottom: Int): Boolean {
      }

      @JvmStatic
      fun getEntries(): EnumEntries<CustomListWidget.ScrollBarButtons> {
         $ENTRIES
      }

      // $VF: local visibility outside of methodSupplier
internal class BOTTOM : CustomListWidget.ScrollBarButtons {
         fun BOTTOM(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun renderButtons(): Boolean {
            return true
         }

         public override fun upY(top: Int, bottom: Int): Int {
            return bottom - 12
         }

         public override fun downY(top: Int, bottom: Int): Int {
            return bottom - 6
         }

         public override fun scrollTop(top: Int): Int {
            return top
         }

         public override fun scrollBottom(bottom: Int): Int {
            return bottom - 12
         }

         public override fun mouseOverUp(mouseY: Double, top: Int, bottom: Int): Boolean {
            return mouseY < bottom - 6 && mouseY >= this.scrollBottom(bottom)
         }

         public override fun mouseOverDown(mouseY: Double, top: Int, bottom: Int): Boolean {
            return mouseY < bottom && mouseY >= bottom - 6
         }
      }

      // $VF: local visibility outside of methodSupplier
internal class NONE : CustomListWidget.ScrollBarButtons {
         fun NONE(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun renderButtons(): Boolean {
            return false
         }

         public override fun upY(top: Int, bottom: Int): Int {
            return 0
         }

         public override fun downY(top: Int, bottom: Int): Int {
            return 0
         }

         public override fun scrollTop(top: Int): Int {
            return top
         }

         public override fun scrollBottom(bottom: Int): Int {
            return bottom
         }

         public override fun mouseOverUp(mouseY: Double, top: Int, bottom: Int): Boolean {
            return false
         }

         public override fun mouseOverDown(mouseY: Double, top: Int, bottom: Int): Boolean {
            return false
         }
      }

      // $VF: local visibility outside of methodSupplier
internal class SPLIT : CustomListWidget.ScrollBarButtons {
         fun SPLIT(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun renderButtons(): Boolean {
            return true
         }

         public override fun upY(top: Int, bottom: Int): Int {
            return top
         }

         public override fun downY(top: Int, bottom: Int): Int {
            return bottom - 6
         }

         public override fun scrollTop(top: Int): Int {
            return top + 6
         }

         public override fun scrollBottom(bottom: Int): Int {
            return bottom - 6
         }

         public override fun mouseOverUp(mouseY: Double, top: Int, bottom: Int): Boolean {
            return mouseY < this.scrollTop(top) && mouseY >= top
         }

         public override fun mouseOverDown(mouseY: Double, top: Int, bottom: Int): Boolean {
            return mouseY < bottom && mouseY >= this.scrollBottom(bottom)
         }
      }

      // $VF: local visibility outside of methodSupplier
internal class TOP : CustomListWidget.ScrollBarButtons {
         fun TOP(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun renderButtons(): Boolean {
            return true
         }

         public override fun upY(top: Int, bottom: Int): Int {
            return top
         }

         public override fun downY(top: Int, bottom: Int): Int {
            return top + 6
         }

         public override fun scrollTop(top: Int): Int {
            return top + 12
         }

         public override fun scrollBottom(bottom: Int): Int {
            return bottom
         }

         public override fun mouseOverUp(mouseY: Double, top: Int, bottom: Int): Boolean {
            return mouseY < top + 6 && mouseY >= top
         }

         public override fun mouseOverDown(mouseY: Double, top: Int, bottom: Int): Boolean {
            return mouseY < this.scrollTop(top) && mouseY >= top + 6
         }
      }
   }

   private class ScrollBarPosition(top: Int, bot: Int, over: Boolean) {
      public final val top: Int
      public final val bot: Int
      public final val over: Boolean

      init {
         this.top = top
         this.bot = bot
         this.over = over
      }
   }

   protected enum class ScrollBarType {
      DYNAMIC,
      FIXED;

      @JvmStatic
      fun getEntries(): EnumEntries<CustomListWidget.ScrollBarType> {
         $ENTRIES
      }
   }
}
