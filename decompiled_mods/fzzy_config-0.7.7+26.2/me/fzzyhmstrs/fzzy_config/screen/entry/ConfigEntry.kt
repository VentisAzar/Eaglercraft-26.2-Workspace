package me.fzzyhmstrs.fzzy_config.screen.entry

import java.util.ArrayList
import java.util.LinkedHashMap
import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Supplier
import java.util.function.UnaryOperator
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.annotations.Action
import me.fzzyhmstrs.fzzy_config.config.ConfigGroup
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator.CreatorContext
import me.fzzyhmstrs.fzzy_config.impl.config.SearchConfig
import me.fzzyhmstrs.fzzy_config.screen.SuggestionWindowProvider
import me.fzzyhmstrs.fzzy_config.screen.context.ContextAction
import me.fzzyhmstrs.fzzy_config.screen.context.ContextInput
import me.fzzyhmstrs.fzzy_config.screen.context.ContextResultBuilder
import me.fzzyhmstrs.fzzy_config.screen.context.ContextType
import me.fzzyhmstrs.fzzy_config.screen.context.Position
import me.fzzyhmstrs.fzzy_config.screen.context.ContextAction.Builder
import me.fzzyhmstrs.fzzy_config.screen.decoration.AbstractDecorationWidget
import me.fzzyhmstrs.fzzy_config.screen.decoration.Decorated
import me.fzzyhmstrs.fzzy_config.screen.decoration.DecorationWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.OnClickTextFieldWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.Scalable
import me.fzzyhmstrs.fzzy_config.screen.widget.SuppliedTextWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureIds
import me.fzzyhmstrs.fzzy_config.screen.widget.TooltipChild
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Scope
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Visibility
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Entry.SelectableElement
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomMultilineTextWidget
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.RenderUtil
import me.fzzyhmstrs.fzzy_config.util.Translatable
import me.fzzyhmstrs.fzzy_config.util.Translatable.Result
import me.fzzyhmstrs.fzzy_config.util.function.ConstSupplier
import net.minecraft.client.InputType
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractStringWidget
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Renderable
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.client.gui.narration.NarratableEntry
import net.minecraft.client.gui.narration.NarratedElementType
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.gui.navigation.ScreenRectangle
import net.minecraft.client.gui.screens.inventory.tooltip.BelowOrAboveWidgetTooltipPositioner
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.network.chat.Style
import net.minecraft.util.FormattedCharSequence
import org.jetbrains.annotations.ApiStatus.Internal

@SourceDebugExtension(["SMAP\nConfigEntry.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ConfigEntry.kt\nme/fzzyhmstrs/fzzy_config/screen/entry/ConfigEntry\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n+ 4 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 5 Maps.kt\nkotlin/collections/MapsKt__MapsKt\n*L\n1#1,618:1\n777#2:619\n873#2,2:620\n1642#2,10:622\n1915#2:632\n1916#2:635\n1652#2:636\n1642#2,10:637\n1915#2:647\n1916#2:650\n1652#2:651\n832#2:652\n862#2,2:653\n812#2,12:655\n1586#2:668\n1661#2,3:669\n777#2:672\n873#2,2:673\n1586#2:675\n1661#2,3:676\n1391#2:679\n1480#2,5:680\n1586#2:685\n1661#2,3:686\n1266#2,4:698\n31#3:633\n31#3:648\n27#3:667\n1#4:634\n1#4:649\n567#5:689\n552#5,6:690\n493#5:696\n442#5:697\n*S KotlinDebug\n*F\n+ 1 ConfigEntry.kt\nme/fzzyhmstrs/fzzy_config/screen/entry/ConfigEntry\n*L\n120#1:619\n120#1:620,2\n121#1:622,10\n121#1:632\n121#1:635\n121#1:636\n122#1:637,10\n122#1:647\n122#1:650\n122#1:651\n125#1:652\n125#1:653,2\n125#1:655,12\n156#1:668\n156#1:669,3\n236#1:672\n236#1:673,2\n236#1:675\n236#1:676,3\n237#1:679\n237#1:680,5\n237#1:685\n237#1:686,3\n96#1:698,4\n121#1:633\n122#1:648\n125#1:667\n121#1:634\n122#1:649\n296#1:689\n296#1:690,6\n96#1:696\n96#1:697\n*E\n"])
public class ConfigEntry(parentElement: DynamicListWidget,
   content: me.fzzyhmstrs.fzzy_config.screen.entry.ConfigEntry.ContentBuilder.BuildResult,
   texts: Result
) : DynamicListWidget.Entry(parentElement, texts, content.scope, content.visibility) {
   private final val layout: LayoutWidget
   private final val groupOffset: Int
   private final val actions: List<AbstractDecorationWidget>
   private final var children: MutableList<GuiEventListener>
   private final var drawables: List<Renderable>
   private final var selectables: List<SelectableElement>
   private final var narratables: List<AbstractStringWidget>
   private final var tooltipProviders: List<TooltipChild>
   private final val searchResults: Function<String, List<Result>>
   private final val contextBuilders: Map<String, Map<ContextType, Builder>>

   private final val context: Map<ContextType, ContextAction>
      private final get() {
         val var10000: Any = this.context$delegate.getValue()
         return var10000 as MutableMap<ContextType, ContextAction>
      }


   private final val tooltip: List<FormattedCharSequence>
      private final get() {
         return this.tooltip$delegate.getValue() as MutableList<FormattedCharSequence>
      }


   init {
      var var10000: ConfigEntry = this
      val var10001: LayoutWidget
      if (content.groupTypes.isEmpty()) {
         var10001 = LayoutWidget.compute$default(content.layoutWidget.setPos(this.getX(), this.getTop$fzzy_config()), false, 1, null)
      } else {
         val lo: LayoutWidget = LayoutWidget.Companion.builder().paddingBoth(0).spacingBoth(0).build()
         val var5: java.util.Iterator = content.groupTypes.iterator()
         var var6: Int = 0

         while (var5.hasNext()) {
            lo.add(
               java.lang.String.valueOf(var6++),
               ConfigEntry.GroupLineWidget(var5.next() as java.lang.Boolean),
               LayoutWidget.Position.Impl.RIGHT,
               LayoutWidget.Position.Impl.ALIGN_LEFT_OF_AND_STRETCH,
               LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE
            )
         }

         var10000 = this
         lo.add(
            "layout",
            content.layoutWidget,
            LayoutWidget.Position.Impl.RIGHT,
            LayoutWidget.Position.Impl.POSITION_RIGHT_OF_AND_JUSTIFY,
            LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE
         )
         lo.setPos(this.getX(), this.getTop$fzzy_config())
         var10001 = LayoutWidget.compute$default(lo, false, 1, null)
      }

      var10000.layout = var10001
      this.groupOffset = content.groupTypes.size() * 7
      this.actions = content.actionWidgets
      this.children = ArrayList<>()
      this.drawables = CollectionsKt.emptyList()
      this.selectables = CollectionsKt.emptyList()
      this.narratables = CollectionsKt.emptyList()
      this.tooltipProviders = CollectionsKt.emptyList()
      this.searchResults = content.searchResults
      this.contextBuilders = content.contextActions
      this.context$delegate = LazyKt.lazy({ 
         `this$0`.contextBuilders.entrySet().stream().collect({ 
            LinkedHashMap() as java.util.Map
         }, { p0: java.util.Map, p1: Any ->
            `$tmp0`(p0, p1)
         }, { m1: java.util.Map, m2: java.util.Map ->
            m1.putAll(m2)
         }) as java.util.Map
      })
      this.tooltip$delegate = LazyKt.lazy({ 
         var var10001: Component = `$texts`.desc
         if (var10001 == null) {
            var10001 = FcText.INSTANCE.empty() as Component
         }

         `this$0`.createTooltip(var10001)
      })
   }

   public override fun init() {
      this.layout.setPos(this.getX(), this.getTop$fzzy_config())
      this.layout.setWidth(this.getW().get())
      val c: java.util.List = ArrayList()
      val d: java.util.List = ArrayList()
      val s: java.util.List = ArrayList()
      val n: java.util.List = ArrayList()
      val t: java.util.List = ArrayList()
      this.layout.categorize(c, d, s, { w: LayoutElement ->
         if (w is AbstractStringWidget && w !is OnClickTextFieldWidget) {
            `$n`.add(w)
         }

         if (w is TooltipChild) {
            `$t`.add(w)
         }

         if (w is SuggestionWindowProvider) {
            (w as SuggestionWindowProvider).addListener(`this$0`.getParentElement())
         }
      })
      var `$this$cast$iv`: java.lang.Iterable = n
      var `destination$iv$iv`: java.util.Collection = ArrayList()

      for (`element$iv$iv` in `$this$cast$iv`) {
         if (!((`element$iv$iv` as AbstractStringWidget).getMessage() == this.getTexts().name)) {
            `destination$iv$iv`.add(`element$iv$iv`)
         }
      }

      this.narratables = `destination$iv$iv` as MutableList<AbstractStringWidget>
      `$this$cast$iv` = this.actions
      `destination$iv$iv` = ArrayList()

      for (var57 in `$this$cast$iv`) {
         val `$this$nullCast$iv`: Any = var57 as AbstractDecorationWidget
         var var10000: Any = var57 as AbstractDecorationWidget
         if (`$this$nullCast$iv` !is GuiEventListener) {
            var10000 = null
         }

         var10000 = var10000 as GuiEventListener
         if (var10000 as GuiEventListener != null) {
            `destination$iv$iv`.add(var10000)
         }
      }

      c.addAll(`destination$iv$iv` as java.util.List)
      `$this$cast$iv` = this.actions
      `destination$iv$iv` = ArrayList()

      for (var58 in `$this$cast$iv`) {
         val var64: Any = var58 as AbstractDecorationWidget
         var var73: Any = var58 as AbstractDecorationWidget
         if (var64 !is TooltipChild) {
            var73 = null
         }

         var73 = var73 as TooltipChild
         if (var73 as TooltipChild != null) {
            `destination$iv$iv`.add(var73)
         }
      }

      t.addAll(`destination$iv$iv` as java.util.List)
      this.children = c
      this.drawables = d
      `$this$cast$iv` = s
      `destination$iv$iv` = ArrayList()

      for (var52 in `$this$cast$iv`) {
         if ((var52 as NarratableEntry) !is AbstractStringWidget || var52 as NarratableEntry is OnClickTextFieldWidget) {
            `destination$iv$iv`.add(var52)
         }
      }

      `$this$cast$iv` = `destination$iv$iv` as java.util.List
      `destination$iv$iv` = ArrayList()

      for (var53 in `$this$cast$iv`) {
         if (var53 is GuiEventListener) {
            `destination$iv$iv`.add(var53)
         }
      }

      this.selectables = `destination$iv$iv` as MutableList<DynamicListWidget.Entry.SelectableElement>
      this.tooltipProviders = t
   }

   @Internal
   public override fun onResize() {
      this.layout.setWidth(this.getW().get())
      this.layout.update()
   }

   @Internal
   public override fun onScroll(dY: Int) {
      this.layout.update()
   }

   @Internal
   public override fun entrySearchResults(searchInput: String): List<Result> {
      val var10000: Any = this.searchResults.apply(searchInput)
      return var10000 as MutableList<Translatable.Result>
   }

   public override fun renderEntry(
      context: GuiGraphicsExtractor,
      x: Int,
      y: Int,
      width: Int,
      height: Int,
      mouseX: Int,
      mouseY: Int,
      hovered: Boolean,
      focused: Boolean,
      delta: Float
   ) {
      for (over in this.drawables) {
         over.extractRenderState(context, mouseX, mouseY, delta)
      }

      val var26: Boolean = focused && Minecraft.getInstance().getLastInputType().isKeyboard()
      val var27: Boolean = hovered && !Minecraft.getInstance().getLastInputType().isKeyboard() || var26
      val tooltipList: java.util.List = ArrayList()
      val var10000: Any = this.getTooltipPrefix().get()
      val prefix: java.util.List = var10000 as java.util.List
      if (!(var10000 as java.util.List).isEmpty() && var27) {
         val client: java.lang.Iterable = prefix
         val provider: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(prefix, 10))

         for (t in client) {
            provider.add((t as Component).getVisualOrderText())
         }

         tooltipList.addAll(provider as java.util.List)
         val var10001: FormattedCharSequence = FormattedCharSequence.EMPTY
         tooltipList.add(var10001)
      }

      val var28: java.util.Iterator = this.tooltipProviders.iterator()
      var var30: Int = 0

      while (var28.hasNext()) {
         val var31: Int = var30++
         val var33: java.util.List = (var28.next() as TooltipChild).provideTooltipLines(mouseX, mouseY, hovered || var26, var26)

         for (var35 in var33) {
            val var36: java.util.List = this.createTooltip(var35)
            if (!var36.isEmpty()) {
               tooltipList.addAll(var36)
            }
         }

         if (!var33.isEmpty() && var31 != CollectionsKt.getLastIndex(this.tooltipProviders)) {
            val var38: FormattedCharSequence = FormattedCharSequence.EMPTY
            tooltipList.add(var38)
         }
      }

      if (var27) {
         tooltipList.addAll(this.tooltip)
      }

      if (this.getParentElement().isMouseOver((double)mouseX, (double)mouseY) && !tooltipList.isEmpty()) {
         if (CollectionsKt.last(tooltipList) == FormattedCharSequence.EMPTY) {
            tooltipList.removeLast()
         }

         val var37: Minecraft = Minecraft.getInstance()
         if (var26) {
            context.setTooltipForNextFrame(
               var37.font,
               tooltipList,
               BelowOrAboveWidgetTooltipPositioner(ScreenRectangle(x + 2, y + 4, width, height)) as ClientTooltipPositioner,
               x,
               y,
               true
            )
         } else {
            context.setTooltipForNextFrame(var37.font, tooltipList, DefaultTooltipPositioner.INSTANCE, mouseX, mouseY, true)
         }
      }
   }

   public override fun renderExtras(
      context: GuiGraphicsExtractor,
      x: Int,
      y: Int,
      width: Int,
      height: Int,
      mouseX: Int,
      mouseY: Int,
      hovered: Boolean,
      focused: Boolean,
      delta: Float
   ) {
      if (!this.actions.isEmpty()) {
         var offset: Int = -24
         val offsetIncrement: Int = if (this.actions.size() == 1) 19 else Math.min(19, (x - 24) / (this.actions.size() - 1))

         for (action in this.actions) {
            action.setX(x + offset)
            val var10001: LayoutWidget.LayoutElement = this.layout.getElement("title")
            action.setY(if (var10001 != null) var10001.getTop() else y)
            action.extractRenderState(context, mouseX, mouseY, delta)
            offset -= offsetIncrement
         }
      }
   }

   public override fun renderBorder(
      context: GuiGraphicsExtractor,
      x: Int,
      y: Int,
      width: Int,
      height: Int,
      mouseX: Int,
      mouseY: Int,
      hovered: Boolean,
      focused: Boolean,
      delta: Float
   ) {
      val over: Boolean = hovered && !Minecraft.getInstance().getLastInputType().isKeyboard()
         || focused && Minecraft.getInstance().getLastInputType().isKeyboard()
         if (over) {
         RenderUtil.INSTANCE.drawOutline(context, x - 2 + this.groupOffset, y - 2, width + 4 - this.groupOffset, height + 4, -1)
      } else if (focused || hovered) {
         RenderUtil.INSTANCE.drawOutline(context, x - 2 + this.groupOffset, y - 2, width + 4 - this.groupOffset, height + 4, -6250336)
      }

      if (this.getVisibility() === DynamicListWidget.Visibility.VISIBLE_SEARCHED
         || this.getVisibility() === DynamicListWidget.Visibility.GROUP_VISIBLE_SEARCHED) {
         RenderUtil.INSTANCE
            .drawNineSlice(
               context,
               TextureIds.INSTANCE.DASHED,
               x - 1 + this.groupOffset,
               y - 1,
               width + 2 - this.groupOffset,
               height + 2,
               if (over) (if (SearchConfig.Companion.INSTANCE.willPassSearch()) -256 else -1) else -6250336
            )
         }
   }

   public override fun renderHighlight(
      context: GuiGraphicsExtractor,
      x: Int,
      y: Int,
      width: Int,
      height: Int,
      mouseX: Int,
      mouseY: Int,
      hovered: Boolean,
      focused: Boolean,
      delta: Float
   ) {
      if (hovered) {
         context.fill(x - 1 + this.groupOffset, y - 1, x + width + 1, y + height + 1, 1684300900)
      }
   }

   @Internal
   public override fun appendNarrations(builder: NarrationElementOutput) {
      super.appendNarrations(builder)
      var `$i$f$map`: java.lang.Iterable = this.narratables
      var `$this$mapTo$iv$iv`: java.util.Collection = ArrayList()

      for (`item$iv$iv` in `$i$f$map`) {
         if ((`item$iv$iv` as AbstractStringWidget).isActive()) {
            `$this$mapTo$iv$iv`.add(`item$iv$iv`)
         }
      }

      `$i$f$map` = `$this$mapTo$iv$iv` as java.util.List
      `$this$mapTo$iv$iv` = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$mapTo$iv$iv` as java.util.List, 10))

      for (var32 in `$i$f$map`) {
         `$this$mapTo$iv$iv`.add((var32 as AbstractStringWidget).getMessage().getVisualOrderText())
      }

      val narratablesNarrations: java.util.List = `$this$mapTo$iv$iv` as java.util.List
      var var24: java.lang.Iterable = this.tooltipProviders
      var `destination$iv$ivx`: java.util.Collection = ArrayList()

      for (var36 in var24) {
         CollectionsKt.addAll(`destination$iv$ivx`, (var36 as TooltipChild).provideNarrationLines())
      }

      var24 = `destination$iv$ivx` as java.util.List
      `destination$iv$ivx` = ArrayList(CollectionsKt.collectionSizeOrDefault(`destination$iv$ivx` as java.util.List, 10))

      for (var37 in var24) {
         `destination$iv$ivx`.add((var37 as Component).getVisualOrderText())
      }

      val var15: java.util.List = `destination$iv$ivx` as java.util.List
      val var19: java.lang.String = this.createTooltipString(
         CollectionsKt.plus(CollectionsKt.plus(narratablesNarrations, `destination$iv$ivx` as java.util.List), this.tooltip)
      )
      if (var19.length() > 0) {
         builder.add(NarratedElementType.HINT, var19)
         if (!var15.isEmpty()) {
            builder.add(NarratedElementType.HINT, var19)
         }
      }
   }

   private fun createTooltip(input: Component): List<FormattedCharSequence> {
      val list: java.util.List = ArrayList()
      if (FcText.INSTANCE.isEmpty(input)) {
         return list
      } else {
         val var10001: java.util.List = Minecraft.getInstance().font.split(input as FormattedText, 190)
         list.addAll(var10001)
         return list
      }
   }

   private fun createTooltipString(tt: List<FormattedCharSequence>): String {
      val builder: StringBuilder = StringBuilder()

      for (tip in tt) {
         tip.accept({ var1: Int, var2: Style, codepoint: Int ->
            `$builder`.appendCodePoint(codepoint)
            true
         })
         builder.append(". ")
      }

      val var10000: java.lang.String = builder.toString()
      return var10000
   }

   @Internal
   public open fun children(): MutableList<out GuiEventListener> {
      return this.children
   }

   protected open var h: Int
      protected open get() {
         return this.layout.getHeight()
      }

      protected open set(value) {
         this.layout.setHeight(value)
      }


   @Internal
   public override fun selectableChildren(): List<SelectableElement> {
      return this.selectables
   }

   public override fun provideContext(builder: ContextResultBuilder) {
      builder.move(
         { position: Position ->
            if (`$content` != null && position.contextInput === ContextInput.KEYBOARD)
               Position.copy$default(
                  position, null, 0, 0, `$content`.getLeft(), `$content`.getTop(), `$content`.elWidth(), `$content`.elHeight(), 0, 0, 391, null
               )
               else
               (
                  if (`$content` != null)
                     Position.copy$default(position, null, 0, 0, 0, 0, `$content`.elWidth(), `$content`.elHeight(), 0, 0, 415, null)
                     else
                     position
               )
            }
      )

      for (var4 in this.contextBuilders.entrySet()) {
         val g: java.lang.String = var4.getKey() as java.lang.String
         val `$this$filter$iv`: java.util.Map = var4.getValue() as java.util.Map
         val `destination$iv$iv`: java.util.Map = LinkedHashMap()

         for (`element$iv$iv` in `$this$filter$iv`.entrySet()) {
            if ((`element$iv$iv`.getValue() as ContextAction.Builder).isForMenu()) {
               `destination$iv$iv`.put(`element$iv$iv`.getKey(), `element$iv$iv`.getValue())
            }
         }

         builder.addAll(g, `destination$iv$iv`)
      }
   }

   public override fun handleContext(contextType: ContextType, position: Position): Boolean {
      val var10000: ContextAction = this.context.get(contextType)
      if (var10000 == null) {
         return false
      } else {
         val content: LayoutWidget.LayoutElement = this.layout.getElement("content")
         val newPosition: Position = if (content != null && position.contextInput === ContextInput.KEYBOARD)
            Position.copy$default(position, null, 0, 0, content.getLeft(), content.getTop(), content.elWidth(), content.elHeight(), 0, 0, 391, null)
            else
            (if (content != null) Position.copy$default(position, null, 0, 0, 0, 0, content.elWidth(), content.elHeight(), 0, 0, 415, null) else position)
            val var6: Any = var10000.action.apply(newPosition)
         return var6 as java.lang.Boolean
      }
   }

   public class ActionDecorationWidget private constructor(action: Action, actionTooltip: Component = action.settingTooltip)
      : AbstractDecorationWidget,
      TooltipChild {
      private final val action: Action
      private final val actionTooltip: Component

      init {
         this.action = action
         this.actionTooltip = actionTooltip
      }

      @Internal
      public fun isMouseOver(mouseX: Double, mouseY: Double): Boolean {
         return mouseX >= this.getX() && mouseY >= this.getY() && mouseX < this.getX() + this.getWidth() && mouseY < this.getY() + this.getHeight()
      }

      public override fun getWidth(): Int {
         return 19
      }

      public override fun visitWidgets(consumer: Consumer<AbstractWidget>) {
      }

      public open fun extractRenderState(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
         RenderUtil.INSTANCE.drawTex(context, this.action.sprite, this.getX(), this.getY(), 20, 20)
      }

      public override fun provideTooltipLines(mouseX: Int, mouseY: Int, parentSelected: Boolean, keyboardFocused: Boolean): List<Component> {
         return if ((!this.isMouseOver((double)mouseX, (double)mouseY) || Minecraft.getInstance().getLastInputType() != InputType.MOUSE) && !keyboardFocused)
            TooltipChild.Companion.EMPTY
            else
            CollectionsKt.listOf(this.actionTooltip)
         }

      public companion object {
         public fun setting(action: Action): me.fzzyhmstrs.fzzy_config.screen.entry.ConfigEntry.ActionDecorationWidget {
            return ConfigEntry.ActionDecorationWidget(action, null, 2, null)
         }

         public fun section(action: Action): me.fzzyhmstrs.fzzy_config.screen.entry.ConfigEntry.ActionDecorationWidget {
            return ConfigEntry.ActionDecorationWidget(action, action.sectionTooltip, null)
         }

         public fun config(action: Action): me.fzzyhmstrs.fzzy_config.screen.entry.ConfigEntry.ActionDecorationWidget {
            return ConfigEntry.ActionDecorationWidget(action, action.configTooltip, null)
         }
      }
   }

   @SourceDebugExtension(["SMAP\nConfigEntry.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ConfigEntry.kt\nme/fzzyhmstrs/fzzy_config/screen/entry/ConfigEntry$ContentBuilder\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,618:1\n812#2,12:619\n1586#2:631\n1661#2,3:632\n1586#2:635\n1661#2,3:636\n1#3:639\n*S KotlinDebug\n*F\n+ 1 ConfigEntry.kt\nme/fzzyhmstrs/fzzy_config/screen/entry/ConfigEntry$ContentBuilder\n*L\n347#1:619,12\n331#1:631\n331#1:632,3\n339#1:635\n339#1:636,3\n*E\n"])
   public class ContentBuilder(context: CreatorContext, actionWidgets: List<AbstractDecorationWidget>) {
      private final val context: CreatorContext
      private final val actionWidgets: List<AbstractDecorationWidget>
      private final var mainLayout: LayoutWidget
      private final var contentLayout: LayoutWidget
      private final val decorationWidget: DecorationWidget
      private final var group: String
      private final var visibility: Visibility
      private final var contextActions: Map<String, Map<ContextType, Builder>>
      private final val popStart: Int
      private final var searchResults: Function<String, List<Result>>

      init {
         this.context = context
         this.actionWidgets = actionWidgets
         this.mainLayout = LayoutWidget.Companion.builder().paddingBoth(0).spacingBoth(0).build()
         this.contentLayout = LayoutWidget.Companion.builder().paddingBoth(0).clampWidth(110).build()
         this.decorationWidget = DecorationWidget(null, 0, 0, 7, null)
         this.group = ""
         this.visibility = DynamicListWidget.Visibility.VISIBLE
         this.contextActions = MapsKt.emptyMap()
         val var10001: Int = this.context.groups.size()
         val nameSupplier: java.lang.Iterable = this.context.annotations
         val `destination$iv$iv`: java.util.Collection = ArrayList()

         for (`element$iv$iv` in nameSupplier) {
            if (`element$iv$iv` is ConfigGroup.Pop) {
               `destination$iv$iv`.add(`element$iv$iv`)
            }
         }

         this.popStart = var10001 - (`destination$iv$iv` as java.util.List).size()
         this.searchResults = DynamicListWidget.Entry.EMPTY_RESULTS
         val var13: ConstSupplier = ConstSupplier<>(this.context.texts.name)
         val var10002: Supplier = var13
         val var10003: Font = Minecraft.getInstance().font
         val var14: SuppliedTextWidget = SuppliedTextWidget(var10002, var10003, 70, 20).supplyTooltipOnOverflow(var13).align(0.0F)
         this.mainLayout.add("content", this.contentLayout, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_RIGHT)
         this.mainLayout.add("deco", this.decorationWidget, "content", LayoutWidget.Position.Impl.LEFT)
         this.mainLayout
            .add(
               "title",
               var14 as LayoutElement,
               "deco",
               LayoutWidget.Position.Impl.POSITION_LEFT_OF_AND_JUSTIFY,
               LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE
            )
         }

      public constructor(context: CreatorContext, actions: Set<Action>)  {
         val `$this$map$iv`: java.lang.Iterable = actions
         val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(actions, 10))

         for (`item$iv$iv` in `$this$map$iv`) {
            `destination$iv$iv`.add(ConfigEntry.ActionDecorationWidget.Companion.setting(`item$iv$iv` as Action))
         }

         this(context, `destination$iv$iv` as MutableList<AbstractDecorationWidget>)
      }

      public constructor(context: CreatorContext)  {
         val `$this$map$iv`: java.lang.Iterable = context.actions
         val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))

         for (`item$iv$iv` in `$this$map$iv`) {
            `destination$iv$iv`.add(ConfigEntry.ActionDecorationWidget.Companion.setting(`item$iv$iv` as Action))
         }

         this(context, `destination$iv$iv` as MutableList<AbstractDecorationWidget>)
      }

      @Deprecated(message = "Consider layoutContent unless total structural change of the entry is needed")
      public fun layoutMain(layoutOperations: UnaryOperator<LayoutWidget>): me.fzzyhmstrs.fzzy_config.screen.entry.ConfigEntry.ContentBuilder {
         val var10001: Any = layoutOperations.apply(this.mainLayout)
         this.mainLayout = var10001 as LayoutWidget
         return this
      }

      public fun layoutContent(layoutOperations: UnaryOperator<LayoutWidget>): me.fzzyhmstrs.fzzy_config.screen.entry.ConfigEntry.ContentBuilder {
         val var10001: Any = layoutOperations.apply(this.contentLayout)
         this.contentLayout = var10001 as LayoutWidget
         return this
      }

      public fun decoration(decoration: Decorated, offsetX: Int = 0, offsetY: Int = 0): me.fzzyhmstrs.fzzy_config.screen.entry.ConfigEntry.ContentBuilder {
         this.decorationWidget.setDeco(decoration, offsetX, offsetY)
         return this
      }

      internal fun group(group: String): me.fzzyhmstrs.fzzy_config.screen.entry.ConfigEntry.ContentBuilder {
         this.group = group
         return this
      }

      public fun visibility(visibility: Visibility): me.fzzyhmstrs.fzzy_config.screen.entry.ConfigEntry.ContentBuilder {
         this.visibility = visibility
         return this
      }

      public fun contextActions(contextActions: Map<String, Map<ContextType, Builder>>): me.fzzyhmstrs.fzzy_config.screen.entry.ConfigEntry.ContentBuilder {
         this.contextActions = contextActions
         return this
      }

      public fun searchResults(searchResults: Function<String, List<Result>>): me.fzzyhmstrs.fzzy_config.screen.entry.ConfigEntry.ContentBuilder {
         this.searchResults = searchResults
         return this
      }

      public fun build(): me.fzzyhmstrs.fzzy_config.screen.entry.ConfigEntry.ContentBuilder.BuildResult {
         val var10000: Component = this.context.texts.prefix
         val var11: CustomMultilineTextWidget = if (var10000 != null) CustomMultilineTextWidget(var10000, 10, 10, 4, 0, 0, 48, null) else null
         val var12: LayoutWidget
         if (var11 != null) {
            val groupTypes: LayoutWidget = LayoutWidget.Companion.builder().paddingBoth(0).spacingBoth(0).build()
            groupTypes.add("prefix", var11 as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_JUSTIFY)
            if (!this.mainLayout.isEmpty()) {
               groupTypes.add("main", this.mainLayout, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_LEFT_AND_JUSTIFY)
            }

            var12 = groupTypes
         } else {
            var12 = this.mainLayout
         }

         val var6: java.util.List = ArrayList()
         var var9: Int = 0

         for (var10 in this.context.groups.size()..var9) {
            if (!(this.context.groups.get(var9) == this.group)) {
               var6.add(var9 >= this.popStart)
            }
         }

         return ConfigEntry.ContentBuilder.BuildResult(
            var12,
            this.actionWidgets,
            DynamicListWidget.Scope(this.context.scope, this.group, this.context.groups),
            var6,
            this.visibility,
            this.contextActions,
            this.searchResults
         )
      }

      public class BuildResult internal constructor(layoutWidget: LayoutWidget,
         actionWidgets: List<AbstractDecorationWidget>,
         scope: Scope,
         groupTypes: List<Boolean>,
         visibility: Visibility,
         contextActions: Map<String, Map<ContextType, Builder>>,
         searchResults: Function<String, List<Result>>
      ) {
         internal final val layoutWidget: LayoutWidget
         internal final val actionWidgets: List<AbstractDecorationWidget>
         internal final val scope: Scope
         internal final val groupTypes: List<Boolean>
         internal final val visibility: Visibility
         internal final val contextActions: Map<String, Map<ContextType, Builder>>
         internal final val searchResults: Function<String, List<Result>>

         init {
            this.layoutWidget = layoutWidget
            this.actionWidgets = actionWidgets
            this.scope = scope
            this.groupTypes = groupTypes
            this.visibility = visibility
            this.contextActions = contextActions
            this.searchResults = searchResults
         }
      }
   }

   private inner class GroupLineWidget(end: Boolean) : Renderable, LayoutElement, Scalable {
      private final val end: Boolean
      private final var x: Int
      private final var y: Int
      private final var height: Int

      init {
         this.end = end
         this.height = 20
      }

      public open fun setX(x: Int) {
         this.x = x
      }

      public open fun setY(y: Int) {
         this.y = y
      }

      public open fun getX(): Int {
         return this.x
      }

      public open fun getY(): Int {
         return this.y
      }

      public open fun getWidth(): Int {
         return 7
      }

      public open fun getHeight(): Int {
         return this.height
      }

      public override fun setWidth(width: Int) {
      }

      public override fun setHeight(height: Int) {
         this.height = height
      }

      public open fun visitWidgets(consumer: Consumer<AbstractWidget>) {
      }

      public open fun extractRenderState(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
         val p: Int = (ConfigEntry.this.getParentElement() as DynamicListWidget).verticalPadding
         if (this.end) {
            context.fill(this.x, this.y - p, this.x + 1, this.y + this.height - 1, -1)
            context.fill(this.x + 1, this.y - p, this.x + 2, this.y + this.height - 2, -12698050)
            context.fill(this.x + 1, this.y + this.height - 2, this.x + 3, this.y + this.height - 1, -1)
            context.fill(this.x + 1, this.y + this.height - 1, this.x + 4, this.y + this.height, -12698050)
         } else {
            context.fill(this.x, this.y - p, this.x + 1, this.y + this.height, -1)
            context.fill(this.x + 1, this.y - p, this.x + 2, this.y + this.height, -12698050)
         }
      }
   }
}
