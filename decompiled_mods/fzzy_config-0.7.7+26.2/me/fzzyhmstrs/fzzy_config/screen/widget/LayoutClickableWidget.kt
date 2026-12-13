package me.fzzyhmstrs.fzzy_config.screen.widget

import java.util.ArrayList
import java.util.function.Consumer
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.pos.ReferencePos
import net.minecraft.client.gui.ComponentPath
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Renderable
import net.minecraft.client.gui.components.events.ContainerEventHandler
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.client.gui.narration.NarratableEntry
import net.minecraft.client.gui.narration.NarratedElementType
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.gui.navigation.FocusNavigationEvent
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.Screen.NarratableSearchResult
import net.minecraft.client.input.CharacterEvent
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component

@SourceDebugExtension(["SMAP\nLayoutClickableWidget.kt\nKotlin\n*S Kotlin\n*F\n+ 1 LayoutClickableWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/LayoutClickableWidget\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,231:1\n777#2:232\n873#2,2:233\n1391#2:235\n1480#2,5:236\n1391#2:241\n1480#2,5:242\n*S KotlinDebug\n*F\n+ 1 LayoutClickableWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/LayoutClickableWidget\n*L\n208#1:232\n208#1:233,2\n225#1:235\n225#1:236,5\n229#1:241\n229#1:242,5\n*E\n"])
public class LayoutClickableWidget(x: Int, y: Int, width: Int, height: Int, layout: LayoutWidget) : AbstractWidget(
         x, y, width, height, FcText.INSTANCE.empty() as Component
      ),
   ContainerEventHandler,
   TooltipChild {
   private final val layout: LayoutWidget
   private final var children: MutableList<GuiEventListener>
   private final var drawables: List<Renderable>
   private final var selectables: List<NarratableEntry>
   private final var tooltipProviders: List<TooltipChild>
   private final var focusedSelectable: NarratableEntry?
   private final var focusedElement: GuiEventListener?
   private final var dragging: Boolean
   private final var narrationAppender: Consumer<NarrationElementOutput>

   init {
      this.layout = layout
      this.children = ArrayList<>()
      this.drawables = CollectionsKt.emptyList()
      this.selectables = CollectionsKt.emptyList()
      this.tooltipProviders = CollectionsKt.emptyList()
      this.narrationAppender = { var0: NarrationElementOutput ->
      }
      this.layout.setPos(ReferencePos({ 
         `this$0`.getX()
      }), ReferencePos({ 
         `this$0`.getY()
      }))
      this.layout.setDimensions(width, height)
      val c: java.util.List = ArrayList()
      val d: java.util.List = ArrayList()
      val s: java.util.List = ArrayList()
      val t: java.util.List = ArrayList()
      this.layout.categorize(c, d, s, { w: LayoutElement ->
         if (w is TooltipChild) {
            `$t`.add(w)
         }
      })
      this.children = c
      this.drawables = d
      this.selectables = s
      this.tooltipProviders = t
   }

   public fun withNarrationAppender(narrationAppender: Consumer<NarrationElementOutput>): LayoutClickableWidget {
      this.narrationAppender = narrationAppender
      return this
   }

   public open fun setX(x: Int) {
      super.setX(x)
      this.layout.update()
   }

   public open fun setY(y: Int) {
      super.setY(y)
      this.layout.update()
   }

   public open fun setPosition(x: Int, y: Int) {
      super.setX(x)
      super.setY(y)
      this.layout.update()
   }

   public open fun setWidth(width: Int) {
      super.setWidth(width)
      this.layout.setWidth(width)
   }

   public open fun setHeight(height: Int) {
      super.setHeight(height)
      this.layout.setHeight(height)
   }

   public open fun setSize(width: Int, height: Int) {
      super.setWidth(width)
      super.setHeight(height)
      this.layout.setDimensions(width, height)
   }

   public open fun setRectangle(width: Int, height: Int, x: Int, y: Int) {
      super.setWidth(width)
      super.setHeight(height)
      super.setX(x)
      super.setY(y)
      this.layout.setDimensions(width, height)
      this.layout.update()
   }

   public open fun children(): MutableList<out GuiEventListener> {
      return this.children
   }

   public open fun isDragging(): Boolean {
      return this.dragging
   }

   public open fun setDragging(dragging: Boolean) {
      this.dragging = dragging
   }

   protected open fun extractWidgetRenderState(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
      for (d in this.drawables) {
         d.extractRenderState(context, mouseX, mouseY, delta)
      }
   }

   public open fun onClick(click: MouseButtonEvent, doubled: Boolean) {
   }

   public open fun mouseClicked(click: MouseButtonEvent, doubled: Boolean): Boolean {
      return super.mouseClicked(click, doubled)
   }

   public open fun mouseReleased(click: MouseButtonEvent): Boolean {
      return super.mouseReleased(click)
   }

   public open fun mouseScrolled(mouseX: Double, mouseY: Double, horizontalAmount: Double, verticalAmount: Double): Boolean {
      return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)
   }

   public open fun mouseDragged(click: MouseButtonEvent, offsetX: Double, offsetY: Double): Boolean {
      return super.mouseDragged(click, offsetX, offsetY)
   }

   public open fun charTyped(input: CharacterEvent): Boolean {
      return super.charTyped(input)
   }

   public open fun getCurrentFocusPath(): ComponentPath? {
      return super.getCurrentFocusPath()
   }

   public open fun nextFocusPath(navigation: FocusNavigationEvent): ComponentPath? {
      return super.nextFocusPath(navigation)
   }

   public open fun setFocused(focused: Boolean) {
      if (!focused) {
         if (this.focusedElement != null) {
            this.focusedElement.setFocused(false)
         }

         this.focusedElement = null
      }
   }

   public open fun getFocused(): GuiEventListener? {
      return this.focusedElement
   }

   public open fun setFocused(focused: GuiEventListener?) {
      if (this.focusedElement != focused) {
         if (this.focusedElement != null) {
            this.focusedElement.setFocused(false)
         }

         if (focused != null) {
            focused.setFocused(true)
         }

         this.focusedElement = focused
      }
   }

   public open fun isFocused(): Boolean {
      return this.focusedElement != null
   }

   public open fun keyPressed(input: KeyEvent): Boolean {
      return super.keyPressed(input)
   }

   public open fun keyReleased(input: KeyEvent): Boolean {
      return super.keyReleased(input)
   }

   protected open fun updateWidgetNarration(builder: NarrationElementOutput) {
      this.narrationAppender.accept(builder)
      val `$this$filterTo$iv$iv`: java.lang.Iterable = this.selectables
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
               NarratedElementType.POSITION, Component.translatable("fc.narrator.position.child", arrayOf(var12.index() + 1, list.size())) as Component
            )
            if (var12.priority().isTerminal()) {
               builder.add(NarratedElementType.USAGE, Component.translatable("narration.component_list.usage") as Component)
            }
         }

         var12.entry().updateNarration(builder.nest())
      }
   }

   public override fun provideTooltipLines(mouseX: Int, mouseY: Int, parentSelected: Boolean, keyboardFocused: Boolean): List<Component> {
      val `$this$flatMapTo$iv$iv`: java.lang.Iterable = this.tooltipProviders
      val `destination$iv$iv`: java.util.Collection = ArrayList()

      for (`element$iv$iv` in `$this$flatMapTo$iv$iv`) {
         CollectionsKt.addAll(`destination$iv$iv`, (`element$iv$iv` as TooltipChild).provideTooltipLines(mouseX, mouseY, parentSelected, keyboardFocused))
      }

      return `destination$iv$iv` as MutableList<Component>
   }

   public override fun provideNarrationLines(): List<Component> {
      val `$this$flatMapTo$iv$iv`: java.lang.Iterable = this.tooltipProviders
      val `destination$iv$iv`: java.util.Collection = ArrayList()

      for (`element$iv$iv` in `$this$flatMapTo$iv$iv`) {
         CollectionsKt.addAll(`destination$iv$iv`, (`element$iv$iv` as TooltipChild).provideNarrationLines())
      }

      return `destination$iv$iv` as MutableList<Component>
   }
}
