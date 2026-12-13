package me.fzzyhmstrs.fzzy_config.screen.widget

import java.util.ArrayList
import java.util.Collections
import java.util.Comparator
import java.util.EnumMap
import java.util.HashMap
import java.util.LinkedHashMap
import java.util.LinkedList
import java.util.function.BiFunction
import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Predicate
import java.util.function.Supplier
import kotlin.enums.EnumEntries
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.jvm.internal.markers.KMappedMarker
import kotlin.reflect.KFunction
import me.fzzyhmstrs.fzzy_config.FC
import me.fzzyhmstrs.fzzy_config.impl.config.SearchConfig
import me.fzzyhmstrs.fzzy_config.screen.LastSelectable
import me.fzzyhmstrs.fzzy_config.screen.SuggestionWindowListener
import me.fzzyhmstrs.fzzy_config.screen.context.ContextHandler
import me.fzzyhmstrs.fzzy_config.screen.context.ContextProvider
import me.fzzyhmstrs.fzzy_config.screen.context.ContextResultBuilder
import me.fzzyhmstrs.fzzy_config.screen.context.ContextType
import me.fzzyhmstrs.fzzy_config.screen.context.Position
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Entries##Lambda_10_195
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Entries##Lambda_13_195
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Entries##Lambda_15_195
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Entries##Lambda_16_195
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Entries##Lambda_17_195
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Entries##Lambda_4_195
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Entries##Lambda_5_195
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Entries##Lambda_8_195
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Entries##Lambda_9_195
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomListWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomWidget.KeyEvent
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomWidget.MouseEvent
import me.fzzyhmstrs.fzzy_config.screen.widget.internal.Neighbor
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.Searcher
import me.fzzyhmstrs.fzzy_config.util.Translatable
import me.fzzyhmstrs.fzzy_config.util.Translatable.Result
import me.fzzyhmstrs.fzzy_config.util.function.ConstSupplier
import me.fzzyhmstrs.fzzy_config.util.pos.ImmutableSuppliedPos
import me.fzzyhmstrs.fzzy_config.util.pos.Pos
import me.fzzyhmstrs.fzzy_config.util.pos.ReferencePos
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.ComponentPath
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.events.ContainerEventHandler
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.narration.NarratableEntry
import net.minecraft.client.gui.narration.NarratedElementType
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.gui.narration.NarratableEntry.NarrationPriority
import net.minecraft.client.gui.navigation.FocusNavigationEvent
import net.minecraft.client.gui.navigation.ScreenDirection
import net.minecraft.client.gui.navigation.ScreenRectangle
import net.minecraft.client.gui.navigation.FocusNavigationEvent.ArrowNavigation
import net.minecraft.client.gui.navigation.FocusNavigationEvent.TabNavigation
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.Screen.NarratableSearchResult
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.util.Mth
import org.jetbrains.annotations.NotNull
import org.jetbrains.annotations.ApiStatus.Internal

@SourceDebugExtension(["SMAP\nDynamicListWidget.kt\nKotlin\n*S Kotlin\n*F\n+ 1 DynamicListWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n+ 4 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,1541:1\n1596#2:1542\n1629#2,4:1543\n777#2:1547\n873#2,2:1548\n296#2,2:1553\n31#3:1550\n31#3:1551\n1#4:1552\n*S KotlinDebug\n*F\n+ 1 DynamicListWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget\n*L\n93#1:1542\n93#1:1543,4\n122#1:1547\n122#1:1548,2\n292#1:1553,2\n280#1:1550\n286#1:1551\n*E\n"])
public class DynamicListWidget(client: Minecraft,
      entryBuilders: List<BiFunction<DynamicListWidget, Int, out DynamicListWidget.Entry>>,
      x: Int,
      y: Int,
      width: Int,
      height: Int,
      spec: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.ListSpec = DynamicListWidget.ListSpec(0, 0, 0, 0, 0, false, null, 127, null)
   ) : CustomListWidget(client, x, y, width, height),
   Neighbor,
   LastSelectable,
   SuggestionWindowListener,
   ContextHandler,
   ContextProvider {
   private final val spec: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.ListSpec
   private final var entries: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Entries

   public open var lastSelected: GuiEventListener?
      internal final set

   public open val neighbor: EnumMap<ScreenDirection, Neighbor>
   private final var suggestionWindowElement: GuiEventListener?

   init {
      this.spec = spec
      val `$this$mapIndexed$iv`: java.lang.Iterable = entryBuilders
      val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(entryBuilders, 10))
      var `index$iv$iv`: Int = 0

      for (`item$iv$iv` in `$this$mapIndexed$iv`) {
         val var16: Int = `index$iv$iv`++
         if (var16 < 0) {
            CollectionsKt.throwIndexOverflow()
         }

         val var10000: Any = (`item$iv$iv` as BiFunction).apply(this, var16)
         `destination$iv$iv`.add(var10000 as DynamicListWidget.Entry)
      }

      this.entries = DynamicListWidget.Entries(`destination$iv$iv` as MutableList<DynamicListWidget.Entry>)
      this.neighbor = EnumMap<>(ScreenDirection::class.java)
   }

   public final val verticalPadding: Int
      public final get() {
         return this.spec.verticalPadding
      }


   protected open val leftPadding: Int
      protected open get() {
         return this.spec.leftPadding
      }


   protected open val rightPadding: Int
      protected open get() {
         return this.spec.rightPadding
      }


   public override fun listNarrationKey(): String {
      return this.spec.listNarrationKey
   }

   public override fun hideScrollWhileNotHovered(): Boolean {
      return this.spec.hideScrollBar
   }

   public override fun onReposition() {
      this.entries.onResize()
   }

   public fun removeEntry(entry: DynamicListWidget.Entry) {
      val `$this$filter$iv`: java.lang.Iterable = this.entries
      val `destination$iv$iv`: java.util.Collection = ArrayList()

      for (`element$iv$iv` in `$this$filter$iv`) {
         if (!(`element$iv$iv` as DynamicListWidget.Entry == entry)) {
            `destination$iv$iv`.add(`element$iv$iv`)
         }
      }

      this.entries = DynamicListWidget.Entries(`destination$iv$iv` as MutableList<DynamicListWidget.Entry>)
   }

   public fun addEntry(entry: BiFunction<DynamicListWidget, Int, out DynamicListWidget.Entry>) {
      val l: java.util.List = CollectionsKt.toList(this.entries)
      this.entries = DynamicListWidget.Entries(CollectionsKt.plus(l, CollectionsKt.listOf(entry.apply(this, l.size()))))
   }

   public fun addEntryAfter(entry: BiFunction<DynamicListWidget, Int, out DynamicListWidget.Entry>, after: DynamicListWidget.Entry) {
      val it: java.util.List = CollectionsKt.toMutableList(this.entries)
      val i: Int = it.indexOf(after)
      val var10001: Int = i + 1
      val var10002: Any = entry.apply(this, i + 1)
      it.add(var10001, var10002)
      this.entries = DynamicListWidget.Entries(it)
   }

   public fun addEntryBefore(entry: BiFunction<DynamicListWidget, Int, out DynamicListWidget.Entry>, after: DynamicListWidget.Entry) {
      val it: java.util.List = CollectionsKt.toMutableList(this.entries)
      val i: Int = it.indexOf(after)
      val var10002: Any = entry.apply(this, i)
      it.add(i, var10002)
      this.entries = DynamicListWidget.Entries(it)
   }

   public fun search(searchInput: String): Int {
      return this.entries.search(searchInput)
   }

   public fun groupIsVisible(g: String): Boolean {
      return this.entries.groupIsVisible(g)
   }

   public fun toggleGroup(g: String) {
      this.entries.toggleGroup(g)
   }

   public fun scrollToGroup(g: String) {
      this.entries.scrollToGroup(g)
   }

   public fun scrollToEntry(e: String) {
      this.entries.scrollToEntry(e)
   }

   public override fun selectableEntries(): List<DynamicListWidget.Entry> {
      return this.entries.selectableEntries()
   }

   public override fun inFrameEntries(): List<DynamicListWidget.Entry> {
      return this.entries.inFrameEntries()
   }

   private final val top: Int
      private final get() {
         return this.getY()
      }


   public fun fitToContent(max: Int) {
      this.height = Math.min(max, this.contentHeight())
      this.onReposition()
   }

   public open fun ensureVisible(entry: DynamicListWidget.Entry) {
      if (entry.top.get() < this.top) {
         this.entries.scroll(this.top - entry.top.get())
      } else if (entry.bottom.get() > this.getBottom()) {
         this.entries.scroll(this.getBottom() - entry.bottom.get())
      }
   }

   public override fun topDelta(): Int {
      return this.entries.top() - this.top
   }

   public override fun bottomDelta(): Int {
      return this.entries.bottom() - this.getBottom()
   }

   public override fun contentHeight(): Int {
      return this.entries.bottom() - this.entries.top()
   }

   public open fun entryAtY(mouseY: Int): DynamicListWidget.Entry? {
      return if (mouseY >= this.top && mouseY <= this.getBottom()) this.entries.entryAtY(mouseY) else null
   }

   public override fun handleScroll(verticalAmount: Double): Boolean {
      if (!this.entries.isEmpty() && verticalAmount != 0.0) {
         if (verticalAmount > 0.0) {
            val bottomDelta: Int = -this.topDelta()
            if (bottomDelta == 0) {
               return true
            }

            this.entries.scroll(Math.min(bottomDelta, RangesKt.coerceAtLeast((int)(verticalAmount * (double)10), 1)))
         } else {
            val var6: Int = -this.bottomDelta()
            if (var6 >= 0) {
               return true
            }

            this.entries.scroll(Math.max(var6, RangesKt.coerceAtMost((int)(verticalAmount * (double)10), -1)))
         }

         return true
      } else {
         return false
      }
   }

   public override fun handleScrollByBar(scrollAmount: Int): Boolean {
      if (!this.entries.isEmpty() && scrollAmount != 0) {
         if (scrollAmount > 0) {
            val bottomDelta: Int = -this.topDelta()
            if (bottomDelta == 0) {
               return true
            }

            this.entries.scroll(Math.min(bottomDelta, scrollAmount))
         } else {
            val var4: Int = -this.bottomDelta()
            if (var4 >= 0) {
               return true
            }

            this.entries.scroll(Math.max(var4, scrollAmount))
         }

         return true
      } else {
         return false
      }
   }

   public fun scrollToBottomOutEntry(entry: DynamicListWidget.Entry) {
      if (entry.bottom.get() < this.getBottom() && !this.noScroll()) {
         this.entries.scroll(this.getBottom() - entry.bottom.get())
      }
   }

   public override fun pushLast() {
      val var10000: Any = this.getFocused()
      if (var10000 != null) {
         var var3: LastSelectable = (LastSelectable)var10000
         if (var10000 !is LastSelectable) {
            var3 = null
         }

         var3 = var3
         if (var3 != null) {
            var3.pushLast()
         }
      }

      this.lastSelected = this.getFocused()
   }

   public override fun popLast() {
      var var10000: Any = this.lastSelected
      if (var10000 != null) {
         var var6: LastSelectable = (LastSelectable)var10000
         if (var10000 !is LastSelectable) {
            var6 = null
         }

         var6 = var6
         if (var6 != null) {
            var6.popLast()
         }
      }

      val var1: GuiEventListener = this.lastSelected
      var10000 = var1 as? DynamicListWidget.Entry
      if ((var1 as? DynamicListWidget.Entry) != null) {
         this.setFocused(var10000 as GuiEventListener)
      }
   }

   public override fun resetHover(mouseX: Double, mouseY: Double) {
      var var10000: DynamicListWidget = this
      val var13: DynamicListWidget.Entry
      if (this.isMouseOver(mouseX, mouseY)) {
         val var7: java.util.Iterator = this.inFrameEntries().iterator()

         while (true) {
            if (!var7.hasNext()) {
               var12 = null
               break
            }

            val `element$iv`: Any = var7.next()
            if ((`element$iv` as DynamicListWidget.Entry).isMouseOver(mouseX, mouseY)) {
               var12 = `element$iv`
               break
            }
         }

         var10000 = this
         var13 = var12 as DynamicListWidget.Entry
      } else {
         var13 = null
      }

      var10000.setHoveredElement(var13)
   }

   protected override fun extractWidgetRenderState(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
      super.extractWidgetRenderState(context, mouseX, mouseY, delta)
      val var10002: Int = this.top
      val var10003: Screen = Minecraft.getInstance().gui.screen()
      context.enableScissor(0, var10002, if (var10003 != null) var10003.width else 320, this.getBottom())

      for (entry in this.inFrameEntries()) {
         entry.renderExtras(context, mouseX, mouseY, delta)
      }

      context.disableScissor()
   }

   public override fun nextFocusPath(navigation: FocusNavigationEvent): ComponentPath? {
      if (this.entries.isEmpty()) {
         return null
      } else if (navigation !is ArrowNavigation) {
         return super.nextFocusPath(navigation)
      } else {
         val entry: DynamicListWidget.Entry = this.getFocusedElement()
         if (entry != null) {
            val var9: ComponentPath = entry.nextFocusPath(navigation)
            if (var9 != null) {
               return ComponentPath.path(this, var9)
            } else {
               var var14: ScreenDirection = (navigation as ArrowNavigation).direction()
               val var11: Neighbor = this.getNeighbor(var14)
               val neighborNavigationPath: ComponentPath = if (var11 != null) var11.nextFocusPath(navigation) else null
               if (neighborNavigationPath != null) {
                  return neighborNavigationPath
               } else {
                  var entry2: DynamicListWidget.Entry = entry
                  val c: Int = 0

                  val var12: ComponentPath
                  do {
                     val var13: DynamicListWidget.Entries = this.entries
                     var14 = (navigation as ArrowNavigation).direction()
                     entry2 = var13.getNextEntry(var14, entry2)
                     if (entry2 == null) {
                        return null
                     }

                     var12 = entry2.nextFocusPath(navigation)
                  } while (var12 == null && ++c < 25)

                  return ComponentPath.path(this, var12)
               }
            }
         } else {
            var entry2x: DynamicListWidget.Entry = null

            val var10: ComponentPath
            do {
               val var10000: DynamicListWidget.Entries = this.entries
               val var10001: ScreenDirection = (navigation as ArrowNavigation).direction()
               entry2x = var10000.getNextEntry(var10001, entry2x)
               if (entry2x == null) {
                  return null
               }

               var10 = entry2x.nextFocusPath(navigation)
            } while (var10 == null)

            return ComponentPath.path(this, var10)
         }
      }
   }

   public override fun onMouse(event: MouseEvent): Boolean {
      val var10000: java.lang.Boolean = event.clickWidgetOrNull(this.suggestionWindowElement)
      return var10000 ?: super.onMouse(event)
   }

   public override fun scrollToTop(): Boolean {
      return this.entries.scrollToTop()
   }

   public override fun scrollToBottom(): Boolean {
      return this.entries.scrollToBottom()
   }

   public override fun onMouseScroll(event: MouseEvent): Boolean {
      val var10000: java.lang.Boolean = event.scrollWidgetOrNull(this.suggestionWindowElement)
      return var10000 ?: super.onMouseScroll(event)
   }

   public override fun onKey(event: KeyEvent): Boolean {
      val var10000: java.lang.Boolean = event.keyWidgetOrNull(this.suggestionWindowElement)
      return var10000 != null && var10000
   }

   public override fun setSuggestionWindowElement(element: GuiEventListener?) {
      this.suggestionWindowElement = element
   }

   public override fun handleContext(contextType: ContextType, position: Position): Boolean {
      val var10000: Boolean
      if (contextType == ContextType.Companion.PAGE_UP) {
         this.page(true)
         val var10001: DynamicListWidget.Entry = CollectionsKt.firstOrNull(this.inFrameEntries()) as DynamicListWidget.Entry
         this.setFocused(if (var10001 != null) var10001 else this.getFocused())
         var10000 = true
      } else if (contextType == ContextType.Companion.PAGE_DOWN) {
         this.page(false)
         val var6: DynamicListWidget.Entry = CollectionsKt.lastOrNull(this.inFrameEntries()) as DynamicListWidget.Entry
         this.setFocused(if (var6 != null) var6 else this.getFocused())
         var10000 = true
      } else if (contextType == ContextType.Companion.HOME) {
         this.scrollToTop()
         val var7: DynamicListWidget.Entry = CollectionsKt.firstOrNull(this.inFrameEntries()) as DynamicListWidget.Entry
         this.setFocused(if (var7 != null) var7 else this.getFocused())
         var10000 = true
      } else if (contextType == ContextType.Companion.END) {
         this.scrollToBottom()
         val var8: DynamicListWidget.Entry = CollectionsKt.lastOrNull(this.inFrameEntries()) as DynamicListWidget.Entry
         this.setFocused(if (var8 != null) var8 else this.getFocused())
         var10000 = true
      } else {
         val var4: DynamicListWidget.Entry = this.getHoveredElement()
         if (var4 != null) {
            var10000 = var4.handleContext(contextType, position)
         } else {
            val var5: DynamicListWidget.Entry = this.getFocusedElement()
            var10000 = var5 != null && var5.handleContext(contextType, position)
         }
      }

      return var10000
   }

   public override fun provideContext(builder: ContextResultBuilder) {
      if (Minecraft.getInstance().getLastInputType().isKeyboard()) {
         var var10000: DynamicListWidget.Entry = this.getFocusedElement()
         if (var10000 != null) {
            var10000.provideContext(builder)
         } else {
            this.resetHover((double)builder.position().mX, (double)builder.position().mY)
            var10000 = this.getHoveredElement()
            if (var10000 != null) {
               var10000.provideContext(builder)
            }
         }
      } else {
         this.resetHover((double)builder.position().mX, (double)builder.position().mY)
         var var7: DynamicListWidget.Entry = this.getHoveredElement()
         val var8: Unit
         if (var7 != null) {
            var7.provideContext(builder)
            var8 = Unit.INSTANCE
         } else {
            var8 = null
         }

         if (var8 == null) {
            var7 = this.getFocusedElement()
            if (var7 != null) {
               var7.provideContext(builder)
            }
         }
      }
   }

   @SourceDebugExtension(["SMAP\nDynamicListWidget.kt\nKotlin\n*S Kotlin\n*F\n+ 1 DynamicListWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Entries\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,1541:1\n1915#2,2:1542\n777#2:1544\n873#2,2:1545\n777#2:1547\n873#2,2:1548\n1586#2:1550\n1661#2,3:1551\n1586#2:1554\n1661#2,3:1555\n1915#2,2:1558\n1915#2,2:1560\n1915#2,2:1562\n1915#2,2:1564\n1915#2,2:1566\n777#2:1568\n873#2,2:1569\n*S KotlinDebug\n*F\n+ 1 DynamicListWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Entries\n*L\n499#1:1542,2\n536#1:1544\n536#1:1545,2\n538#1:1547\n538#1:1548,2\n558#1:1550\n558#1:1551,3\n567#1:1554\n567#1:1555,3\n624#1:1558,2\n641#1:1560,2\n707#1:1562,2\n719#1:1564,2\n750#1:1566,2\n441#1:1568\n441#1:1569,2\n*E\n"])
   private inner class Entries(delegate: List<DynamicListWidget.Entry>) : java.lang.Iterable<DynamicListWidget.Entry>, KMappedMarker {
      private final val delegate: List<DynamicListWidget.Entry>

      private final val groupEntriesMap: Map<String, Map<String, DynamicListWidget.Entry>>
         private final get() {
            return this.groupEntriesMap$delegate.getValue() as MutableMap<java.lang.String, MutableMap<java.lang.String, DynamicListWidget.Entry>>
         }


      private final val groupsMap: Map<String, me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.GroupPair>
         private final get() {
            return this.groupsMap$delegate.getValue() as MutableMap<java.lang.String, DynamicListWidget.GroupPair>
         }


      private final val searcher: Searcher<DynamicListWidget.Entry>
         private final get() {
            return this.searcher$delegate.getValue() as Searcher<DynamicListWidget.Entry>
         }


      private final var inFrameEntries: List<DynamicListWidget.Entry>
      private final var selectableEntries: List<DynamicListWidget.Entry>
      private final var dirty: Boolean

      init {
         this.delegate = delegate
         this.groupEntriesMap$delegate = LazyKt.lazy({ 
            val entryMap: java.util.Map = HashMap()
            val groupMap: java.util.Map = HashMap()
            val groupInGroupMap: java.util.Map = HashMap()

            for (e in `this$0`.delegate) {
               if (!(e.scope.group == "")) {
                  groupMap.put(e.scope.group, e)
                  groupInGroupMap.put(e.scope.inGroups, e.scope.group)
               }
            }

            for (var18 in `this$0`.delegate) {
               val v: DynamicListWidget.Visibility = var18.getVisibility()
               if (!(v.skip xor v.group)) {
                  val var10000: java.util.List
                  if (var18.scope.group == "") {
                     var10000 = var18.scope.inGroups
                  } else {
                     val `$this$filterTo$iv$iv`: java.lang.Iterable = var18.scope.inGroups
                     val `destination$iv$iv`: java.util.Collection = ArrayList()

                     for (`element$iv$iv` in `$this$filterTo$iv$iv`) {
                        if (!(`element$iv$iv` as java.lang.String == var18.scope.group)) {
                           `destination$iv$iv`.add(`element$iv$iv`)
                        }
                     }

                     var10000 = `destination$iv$iv` as java.util.List
                  }

                  if (!var10000.isEmpty()) {
                     val var21: java.lang.String = groupInGroupMap.get(var10000) as java.lang.String
                     if (var21 != null) {
                        val var22: Any = entryMap.computeIfAbsent(var21, { p0: Any ->
                           `$tmp0`(p0) as java.util.Map
                        })
                        (var22 as java.util.Map).put(var18.scope.scope, var18)
                     }
                  }
               }
            }

            entryMap
         })
         this.groupsMap$delegate = LazyKt.lazy({ 
            val groupMap: java.util.Map = HashMap()

            for (e in `this$0`.delegate) {
               if (e.getVisibility().group) {
                  groupMap.put(e.scope.group, DynamicListWidget.GroupPair(e, e.getRootVisibility() != DynamicListWidget.Visibility.GROUP_VISIBLE_CLOSED))
               }
            }

            groupMap
         })
         this.searcher$delegate = LazyKt.lazy({ 
            Searcher(`this$0`.delegate)
         })
         var previousEntry: DynamicListWidget.Entry = null
         val pos: ReferencePos = ReferencePos({ 
            `this$0`.top
         })
         val groupMap: java.util.Iterator = this.delegate.iterator()
         var var6: Int = 0

         while (groupMap.hasNext()) {
            val ex: Int = var6++
            val ex: DynamicListWidget.Entry = groupMap.next() as DynamicListWidget.Entry
            ex.onAdd(pos, previousEntry, ex == CollectionsKt.getLastIndex(this.delegate))
            previousEntry = ex
         }

         val var11: java.util.Map = HashMap()

         for (var14 in this.delegate) {
            if (!(var14.scope.group == "")) {
               var11.put(var14.scope.group, var14)
            }
         }

         for (var15 in this.delegate) {
            for (g in var15.scope.inGroups) {
               val var10000: DynamicListWidget.Entry = var11.get(g) as DynamicListWidget.Entry
               if (var10000 != null) {
                  val var17: DynamicListWidget.Visibility = var10000.getRootVisibility()
                  if (var17 != null
                     && var17 === DynamicListWidget.Visibility.GROUP_VISIBLE_CLOSED
                     && (!var15.getVisibility().group || !(var15.scope.group == g))
                     && var15.getVisibility().visible) {
                     var15.applyVisibility(
                        DynamicListWidget.Visibility.Companion.me/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Entries##Lambda_4_195(
                           DynamicListWidget.Visibility.Companion
                        )
                     )
                  }
               }
            }
         }

         this.inFrameEntries = CollectionsKt.emptyList()
         this.selectableEntries = CollectionsKt.emptyList()
         this.dirty = true
      }

      public fun onResize() {
         this.dirty = true

         for (`element$iv` in this.delegate) {
            (`element$iv` as DynamicListWidget.Entry).onResize()
         }
      }

      public fun selectableEntries(): List<DynamicListWidget.Entry> {
         if (this.delegate.isEmpty()) {
            return CollectionsKt.emptyList()
         } else {
            this.refreshEntryLists()
            return this.selectableEntries
         }
      }

      public fun inFrameEntries(): List<DynamicListWidget.Entry> {
         if (this.delegate.isEmpty()) {
            return this.delegate
         } else {
            this.refreshEntryLists()
            return this.inFrameEntries
         }
      }

      private fun refreshEntryLists() {
         if (this.dirty) {
            var index: Int = 0

            while (
               index <= CollectionsKt.getLastIndex(this.delegate)
                  && (this.delegate.get(index) as DynamicListWidget.Entry).bottom.get() <= DynamicListWidget.this.top
            ) {
               index++
            }

            var index2: Int = CollectionsKt.getLastIndex(this.delegate)

            while (index2 >= 0 && (this.delegate.get(index2) as DynamicListWidget.Entry).top.get() >= DynamicListWidget.this.getBottom()) {
               index2--
            }

            index2++
            var var10000: DynamicListWidget.Entries = this
            val var10001: java.util.List
            if (index > index2) {
               var10001 = CollectionsKt.emptyList()
            } else {
               val `$this$filter$iv`: java.lang.Iterable = this.delegate.subList(index, index2)
               val `destination$iv$iv`: java.util.Collection = ArrayList()

               for (`element$iv$iv` in `$this$filter$iv`) {
                  if ((`element$iv$iv` as DynamicListWidget.Entry).getVisibility().visible) {
                     `destination$iv$iv`.add(`element$iv$iv`)
                  }
               }

               var10001 = `destination$iv$iv` as java.util.List
               var10000 = this
            }

            var10000.inFrameEntries = var10001
            val var14: java.lang.Iterable = this.delegate
            val var17: java.util.Collection = ArrayList()

            for (var20 in var14) {
               if ((var20 as DynamicListWidget.Entry).getVisibility().selectable) {
                  var17.add(var20)
               }
            }

            this.selectableEntries = CollectionsKt.toMutableList(var17 as java.util.List)
            this.dirty = false
         }
      }

      public fun search(searchInput: String): Int {
         this.dirty = true
         var childrenMatches: Int = 0
         val foundEntries: java.util.List = if (searchInput.length() == 0) this.delegate else this.searcher.search(searchInput)
         val gPrefixes: java.util.Map = HashMap()
         if (searchInput.length() > 0) {
            for (last in this.delegate) {
               if (!last.getVisibility().skip) {
                  val `$this$forEach$iv`: java.util.List = last.entrySearchResults(searchInput)
                  if (!`$this$forEach$iv`.isEmpty()) {
                     var `$i$f$forEach`: Boolean = false

                     for (`element$iv` in last.scope.inGroups) {
                        val var10000: DynamicListWidget.GroupPair = this.groupsMap.get(`element$iv`)
                        if (var10000 != null && !var10000.unfolded) {
                           `$i$f$forEach` = true
                           var10000.groupEntry
                              .applyVisibility(
                                 DynamicListWidget.Visibility.Companion.me/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Entries##Lambda_5_195(
                                    DynamicListWidget.Visibility.Companion
                                 )
                              )
                              val var59: java.util.List = gPrefixes.computeIfAbsent(`element$iv`, { p0: Any ->
                              `$tmp0`(p0) as java.util.List
                           })
                           val var12: java.lang.Iterable = `$this$forEach$iv`
                           val `item$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$forEach$iv`, 10))

                           for (`item$iv$ivx` in var12) {
                              `item$iv$iv`.add(
                                 FcText.INSTANCE
                                    .translatable("fc.search.child", last.texts.name, (`item$iv$ivx` as Translatable.Result).name)
                                    .withStyle(ChatFormatting.GRAY)
                              )
                           }

                           var59.addAll(`item$iv$iv` as java.util.List)
                        }
                     }

                     childrenMatches++
                     last.applyVisibility(
                        DynamicListWidget.Visibility.Companion.me/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Entries##Lambda_5_195(
                           DynamicListWidget.Visibility.Companion
                        )
                     )
                     if (`$i$f$forEach`) {
                        last.applyVisibility(
                           DynamicListWidget.Visibility.Companion.me/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Entries##Lambda_8_195(
                              DynamicListWidget.Visibility.Companion
                           )
                        )
                     }

                     val var10001: SearchConfig = SearchConfig.Companion.INSTANCE
                     val var38: java.lang.Iterable = `$this$forEach$iv`
                     val var49: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$forEach$iv`, 10))

                     for (var53 in var38) {
                        var49.add((var53 as Translatable.Result).name.copy().withStyle(ChatFormatting.GRAY))
                     }

                     last.applyTooltipPrefix(var10001.prefixText(var49 as MutableList<Component>))
                  } else {
                     last.applyTooltipPrefix(DynamicListWidget.Entry.EMPTY_PREFIX)
                     last.applyVisibility(
                        DynamicListWidget.Visibility.Companion.me/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Entries##Lambda_9_195(
                           DynamicListWidget.Visibility.Companion
                        )
                     )
                     last.applyVisibility(
                        DynamicListWidget.Visibility.Companion.me/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Entries##Lambda_10_195(
                           DynamicListWidget.Visibility.Companion
                        )
                     )
                  }
               }
            }
         } else {
            for (var27 in this.delegate) {
               var27.applyTooltipPrefix(DynamicListWidget.Entry.EMPTY_PREFIX)
               var27.applyVisibility(
                  DynamicListWidget.Visibility.Companion.me/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Entries##Lambda_9_195(
                     DynamicListWidget.Visibility.Companion
                  )
               )
            }
         }

         val var26: java.util.Map = LinkedHashMap()

         for (var32 in foundEntries) {
            if (searchInput.length() > 0) {
               for (var39 in var32.scope.inGroups) {
                  val var61: DynamicListWidget.GroupPair = this.groupsMap.get(var39)
                  if (var61 != null && !var61.unfolded) {
                     var61.groupEntry
                        .applyVisibility(
                           DynamicListWidget.Visibility.Companion.me/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Entries##Lambda_5_195(
                              DynamicListWidget.Visibility.Companion
                           )
                        )
                        val var62: java.util.List = var26.computeIfAbsent(var39, { p0: Any ->
                        `$tmp0`(p0) as java.util.List
                     })
                     val var72: MutableComponent = var32.texts.name.copy().withStyle(ChatFormatting.GRAY)
                     var62.add(var72)
                  }
               }
            }

            var32.applyVisibility(
               DynamicListWidget.Visibility.Companion.me/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Entries##Lambda_13_195(
                  DynamicListWidget.Visibility.Companion
               )
            )
         }

         for (var33 in this.groupsMap.entrySet()) {
            val var36: java.lang.String = var33.getKey() as java.lang.String
            val var40: DynamicListWidget.GroupPair = var33.getValue() as DynamicListWidget.GroupPair
            val var63: java.util.Map = this.groupEntriesMap.get(var36)
            val var44: java.util.Collection = if (var63 != null) var63.values() else null
            if (var44 == null) {
               FC.INSTANCE.LOGGER.error("Errored group $var36 disabled!")
               var40.groupEntry
                  .applyVisibility(
                     DynamicListWidget.Visibility.Companion.me/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Entries##Lambda_15_195(
                        DynamicListWidget.Visibility.Companion
                     )
                  )
               } else {
               var40.groupEntry.applyVisibility(DynamicListWidget.Visibility.Companion.groupFilter(var44))
               if (!gPrefixes.containsKey(var36) && !var26.containsKey(var36)) {
                  var40.groupEntry.applyTooltipPrefix(DynamicListWidget.Entry.EMPTY_PREFIX)
               } else {
                  var var64: java.util.List = var26.get(var36) as java.util.List
                  if (var64 == null) {
                     var64 = CollectionsKt.emptyList()
                  }

                  val var65: java.util.Collection = var64
                  val var73: java.util.List = gPrefixes.get(var36) as java.util.List
                  val var47: java.util.List = CollectionsKt.plus(var65, if (var73 != null) var73 else CollectionsKt.emptyList())
                  var40.groupEntry
                     .applyTooltipPrefix(
                        if (var47.isEmpty())
                           DynamicListWidget.Entry.EMPTY_PREFIX
                           else
                           ConstSupplier<>(CollectionsKt.plus(DynamicListWidget.Visibility.GROUP_PREFIX, var47))
                     )
                  }
            }
         }

         var var68: Boolean
         run label269@{
            val var66: DynamicListWidget.Entry = DynamicListWidget.access$getFocusedElement(DynamicListWidget.this)
            if (var66 != null) {
               val var67: DynamicListWidget.Visibility = var66.getVisibility()
               if (var67 != null) {
                  var68 = var67.selectable
                  return@label269
               }
            }

            var68 = false
         }

         if (!var68) {
            run label272@{
               val var69: DynamicListWidget.Entry = DynamicListWidget.access$getFocusedElement(DynamicListWidget.this)
               if (var69 != null) {
                  var70 = var69.getNeighbor(true)
                  if (var70 != null) {
                     return@label272
                  }
               }

               val var71: DynamicListWidget.Entry = DynamicListWidget.access$getFocusedElement(DynamicListWidget.this)
               var70 = if (var71 != null) var71.getNeighbor(false) else null
            }

            DynamicListWidget.this.setFocused(var70)
         }

         val var31: DynamicListWidget.Entry = this.lastSelectable()
         if (var31 == null) {
            this.scrollToTop()
         } else if (DynamicListWidget.this.noScroll()) {
            this.scrollToTop()
         } else if (searchInput.length() > 0) {
            DynamicListWidget.this.scrollToBottomOutEntry(var31)
         }

         for (var45 in this.delegate) {
            (var45 as DynamicListWidget.Entry).onScroll(0)
         }

         return if (childrenMatches > 0) -(foundEntries.size() + childrenMatches) else foundEntries.size()
      }

      public fun groupIsVisible(g: String): Boolean {
         val var10000: DynamicListWidget.GroupPair = this.groupsMap.get(g)
         return var10000 != null && var10000.unfolded && var10000.groupEntry.getVisibility().visible
      }

      public fun toggleGroup(g: String) {
         if (!this.delegate.isEmpty()) {
            this.dirty = true
            val var10000: DynamicListWidget.GroupPair = this.groupsMap.get(g)
            if (var10000 != null) {
               this.toggleGroupAction(g, var10000)
               DynamicListWidget.this.handleScrollByBar(DynamicListWidget.this.top - var10000.groupEntry.top.get())
               DynamicListWidget.this.setFocused(var10000.groupEntry)

               for (`element$iv` in this.delegate) {
                  (`element$iv` as DynamicListWidget.Entry).onScroll(0)
               }
            }
         }
      }

      private fun toggleGroupAction(g: String, groupPair: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.GroupPair) {
         val var10000: java.util.Map = this.groupEntriesMap.get(g)
         if (var10000 != null) {
            if (groupPair.unfolded) {
               val replacement: java.util.Iterator = var10000.entrySet().iterator()

               while (replacement.hasNext()) {
                  this.hideGroupAction((replacement.next() as java.util.Map.Entry).getValue() as DynamicListWidget.Entry)
               }

               run label77@{
                  val var9: DynamicListWidget.Entry = DynamicListWidget.access$getFocusedElement(DynamicListWidget.this)
                  if (var9 != null) {
                     val var10: DynamicListWidget.Visibility = var9.getVisibility()
                     if (var10 != null) {
                        var11 = var10.selectable
                        return@label77
                     }
                  }

                  var11 = false
               }

               if (!var11) {
                  run label80@{
                     val var12: DynamicListWidget.Entry = DynamicListWidget.access$getFocusedElement(DynamicListWidget.this)
                     if (var12 != null) {
                        var13 = var12.getNeighbor(true)
                        if (var13 != null) {
                           return@label80
                        }
                     }

                     val var14: DynamicListWidget.Entry = DynamicListWidget.access$getFocusedElement(DynamicListWidget.this)
                     var13 = if (var14 != null) var14.getNeighbor(false) else null
                  }

                  DynamicListWidget.this.setFocused(var13)
               }

               if (this.bottom() - this.top() <= DynamicListWidget.this.height) {
                  DynamicListWidget.this.ensureVisible(CollectionsKt.first(this.delegate) as DynamicListWidget.Entry)
               }

               groupPair.unfolded = false
            } else {
               val var7: java.util.Iterator = var10000.entrySet().iterator()

               while (var7.hasNext()) {
                  this.unhideGroupAction((var7.next() as java.util.Map.Entry).getValue() as DynamicListWidget.Entry)
               }

               groupPair.unfolded = true
            }
         }
      }

      private fun hideGroupAction(e: DynamicListWidget.Entry) {
         e.applyVisibility(
            DynamicListWidget.Visibility.Companion.me/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Entries##Lambda_16_195(
               DynamicListWidget.Visibility.Companion
            )
         )
         if (e.getVisibility().group) {
            val var10000: DynamicListWidget.GroupPair = this.groupsMap.get(e.scope.group)
            if (var10000 == null) {
               return
            }

            if (var10000.unfolded) {
               val var6: java.util.Map = this.groupEntriesMap.get(e.scope.group)
               if (var6 == null) {
                  return
               }

               val var4: java.util.Iterator = var6.entrySet().iterator()

               while (var4.hasNext()) {
                  this.hideGroupAction((var4.next() as java.util.Map.Entry).getValue() as DynamicListWidget.Entry)
               }
            }
         }
      }

      private fun unhideGroupAction(e: DynamicListWidget.Entry) {
         e.applyVisibility(
            DynamicListWidget.Visibility.Companion.me/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Entries##Lambda_17_195(
               DynamicListWidget.Visibility.Companion
            )
         )
         if (e.getVisibility().group) {
            val var10000: DynamicListWidget.GroupPair = this.groupsMap.get(e.scope.group)
            if (var10000 == null) {
               return
            }

            if (var10000.unfolded) {
               val var6: java.util.Map = this.groupEntriesMap.get(e.scope.group)
               if (var6 == null) {
                  return
               }

               val var4: java.util.Iterator = var6.entrySet().iterator()

               while (var4.hasNext()) {
                  this.unhideGroupAction((var4.next() as java.util.Map.Entry).getValue() as DynamicListWidget.Entry)
               }
            }
         }
      }

      public fun top(): Int {
         val var10000: DynamicListWidget.Entry = this.firstSelectable()
         if (var10000 != null) {
            val var1: DynamicListWidget.Entry.EntryPos = var10000.top
            if (var1 != null) {
               return var1.get() - DynamicListWidget.this.spec.verticalFirstPadding
            }
         }

         return DynamicListWidget.this.top
      }

      public fun bottom(): Int {
         val var10000: DynamicListWidget.Entry = this.lastSelectable()
         if (var10000 != null) {
            val var1: Pos = var10000.bottom
            if (var1 != null) {
               return var1.get()
            }
         }

         return DynamicListWidget.this.getBottom()
      }

      public fun scrollToTop(): Boolean {
         val var10000: DynamicListWidget.Entry = CollectionsKt.firstOrNull(this.delegate) as DynamicListWidget.Entry
         if (var10000 != null) {
            val var11: DynamicListWidget.Entry.EntryPos = var10000.top
            if (var11 != null) {
               val before: Int = var11.get()
               var11.set(0)
               val after: Int = var11.get()
               if (after - before != 0) {
                  this.dirty = true

                  for (`element$iv` in this.delegate) {
                     (`element$iv` as DynamicListWidget.Entry).onScroll(after - before)
                  }
               }

               return true
            }
         }

         return false
      }

      public fun scrollToBottom(): Boolean {
         val var10000: DynamicListWidget.Entry = CollectionsKt.firstOrNull(this.delegate) as DynamicListWidget.Entry
         if (var10000 == null) {
            return false
         } else {
            val delta: Int = -DynamicListWidget.this.bottomDelta()
            if (delta != 0) {
               var10000.scroll(delta)
               this.dirty = true

               for (`element$iv` in this.delegate) {
                  (`element$iv` as DynamicListWidget.Entry).onScroll(delta)
               }
            }

            return true
         }
      }

      public fun scrollToGroup(g: String) {
         if (!this.delegate.isEmpty()) {
            val var10000: DynamicListWidget.GroupPair = this.groupsMap.get(g)
            if (var10000 != null) {
               if (!DynamicListWidget.this.noScroll()) {
                  DynamicListWidget.this.handleScrollByBar(DynamicListWidget.this.top - var10000.groupEntry.top.get())
                  DynamicListWidget.this.setFocused(var10000.groupEntry)
               }
            }
         }
      }

      public fun scrollToEntry(e: String) {
         for (entry in this.delegate) {
            if (entry.scope.scope == e) {
               DynamicListWidget.this.handleScrollByBar(DynamicListWidget.this.top - entry.top.get())
               DynamicListWidget.this.setFocused(entry)
               break
            }
         }
      }

      public fun scroll(amount: Int) {
         if (!this.delegate.isEmpty()) {
            this.dirty = true
            (CollectionsKt.first(this.delegate) as DynamicListWidget.Entry).scroll(amount)
            if (amount != 0) {
               for (`element$iv` in this.delegate) {
                  (`element$iv` as DynamicListWidget.Entry).onScroll(amount)
               }
            }
         }
      }

      public fun entryAtY(mouseY: Int): DynamicListWidget.Entry? {
         for (entry in this.inFrameEntries) {
            if (entry.atY(mouseY)) {
               return entry
            }
         }

         return null
      }

      public fun get(i: Int): DynamicListWidget.Entry {
         return this.delegate.get(i)
      }

      public fun isEmpty(): Boolean {
         return this.delegate.isEmpty()
      }

      public override operator fun iterator(): Iterator<DynamicListWidget.Entry> {
         return this.delegate.iterator()
      }

      private fun firstSelectable(): DynamicListWidget.Entry? {
         for (e in this.delegate) {
            if (e.getVisibility().selectable) {
               return e
            }
         }

         return null
      }

      private fun lastSelectable(): DynamicListWidget.Entry? {
         val iterator: java.util.ListIterator = this.delegate.listIterator(this.delegate.size())

         while (iterator.hasPrevious()) {
            val e: DynamicListWidget.Entry = iterator.previous() as DynamicListWidget.Entry
            if (e.getVisibility().selectable) {
               return e
            }
         }

         return null
      }

      public fun getNextEntry(direction: ScreenDirection, entry: DynamicListWidget.Entry?): DynamicListWidget.Entry? {
         var var10000: DynamicListWidget.Entry
         if (entry == null) {
            when (DynamicListWidget.Entries.WhenMappings.$EnumSwitchMapping$0[direction.ordinal()]) {
               1 -> var10000 = this.lastSelectable()
               2 -> var10000 = this.firstSelectable()
               3 -> var10000 = this.firstSelectable()
               4 -> var10000 = this.lastSelectable()
               else -> throw NoWhenBranchMatchedException()
            }
         } else {
            var10000 = entry.getNeighbor(!direction.isPositive())
         }

         return var10000
      }
   }

   @SourceDebugExtension(["SMAP\nDynamicListWidget.kt\nKotlin\n*S Kotlin\n*F\n+ 1 DynamicListWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Entry\n+ 2 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,1541:1\n31#2:1542\n31#2:1543\n1#3:1544\n*S KotlinDebug\n*F\n+ 1 DynamicListWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Entry\n*L\n962#1:1542\n967#1:1543\n*E\n"])
   public abstract class Entry
      : CustomListWidget.Entry<DynamicListWidget>,
      ContainerEventHandler,
      Searcher.SearchContent,
      ContextHandler,
      ContextProvider,
      LastSelectable {
      public open val content: Result
      public final val scope: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Scope
      private final var visibilityProvider: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.VisibilityProvider
      protected open val x: Pos
      protected open val w: Pos
      internal final var top: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Entry.EntryPos
      internal final var bottom: Pos

      public open var lastSelected: GuiEventListener?
         internal final set

      private final var focusedSelectable: NarratableEntry?
      private final var focusedElement: GuiEventListener?
      private final var dragging: Boolean

      protected final var tooltipPrefix: Supplier<List<Component>>
         internal set

      open fun Entry(parentElement: DynamicListWidget, content: Translatable.Result, scope: DynamicListWidget.Scope, visibility: DynamicListWidget.Visibility) {
         super(parentElement)
         this.content = content
         this.scope = scope
         this.visibilityProvider = visibility
         this.x = ReferencePos({ 
            `$parentElement`.rowX()
         })
         this.w = ReferencePos({ 
            `$parentElement`.rowWidth()
         })
         this.top = DynamicListWidget.Entry.EntryPos.ZERO
         this.bottom = Pos.Companion.ZERO
         this.tooltipPrefix = EMPTY_PREFIX
      }

      public final val texts: Result
         public final get() {
            return this.content
         }


      @Internal
      public fun getVisibility(): me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Visibility {
         return this.visibilityProvider.get()
      }

      @Internal
      public fun getRootVisibility(): me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Visibility {
         return this.visibilityProvider.getRoot()
      }

      @Internal
      public fun applyVisibility(consumer: Consumer<me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.VisibilityStack>) {
         if (this.visibilityProvider !is DynamicListWidget.VisibilityStack) {
            val vs: DynamicListWidget.VisibilityStack = DynamicListWidget.VisibilityStack(this.getVisibility(), LinkedList<>())
            this.visibilityProvider = vs
            consumer.accept(vs)
         } else {
            val var10001: DynamicListWidget.VisibilityProvider = this.visibilityProvider
            consumer.accept(var10001 as DynamicListWidget.VisibilityStack)
         }
      }

      public open val skip: Boolean
         public open get() {
            return this.getVisibility().skip
         }


      protected abstract var h: Int
         internal final set

      @Internal
      public fun atY(mouseY: Int): Boolean {
         return mouseY >= this.top.get() && mouseY < this.bottom.get()
      }

      @Internal
      public fun applyTooltipPrefix(prefix: Supplier<List<Component>>) {
         this.tooltipPrefix = prefix
      }

      public open fun entrySearchResults(searchInput: String): List<Result> {
         val var10000: Any = EMPTY_RESULTS.apply(searchInput)
         return var10000 as MutableList<Translatable.Result>
      }

      public abstract fun selectableChildren(): List<me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Entry.SelectableElement> {
      }

      @Internal
      public fun getNeighbor(up: Boolean): DynamicListWidget.Entry? {
         return this.top.getSelectableNeighbor(up)
      }

      @Internal
      public fun onAdd(parentPos: Pos, previous: DynamicListWidget.Entry?, last: Boolean) {
         if (previous == null) {
            this.top = DynamicListWidget.Entry.RelEntryPos(parentPos, null, null, this.getParentElement().spec.verticalFirstPadding, 4, null)
         } else {
            this.top = DynamicListWidget.Entry.RelEntryPos(previous.bottom, previous.top, null, 0, 12, null)
            previous.top.next = this.top
         }

         this.bottom = ImmutableSuppliedPos(
            this.top,
            { 
               if (`this$0`.getVisibility().visible)
                  `this$0`.h
                     + (
                        if (`$last`)
                           `this$0`.getParentElement().spec.verticalLastPadding
                           else
                           (`this$0`.getParentElement() as DynamicListWidget).verticalPadding
                     )
                  else
                  0
               }
         )
         this.init()
      }

      public override fun provideContext(builder: ContextResultBuilder) {
      }

      public override fun handleContext(contextType: ContextType, position: Position): Boolean {
         return false
      }

      public open fun init() {
      }

      public open fun onResize() {
      }

      public open fun onScroll(dY: Int) {
      }

      @Internal
      public fun scroll(dY: Int) {
         if (dY != 0) {
            this.top.inc(dY)
         }
      }

      public override fun pushLast() {
         val var10000: Any = this.getFocused()
         if (var10000 != null) {
            var var3: LastSelectable = (LastSelectable)var10000
            if (var10000 !is LastSelectable) {
               var3 = null
            }

            var3 = var3
            if (var3 != null) {
               var3.pushLast()
            }
         }

         this.lastSelected = this.getFocused()
      }

      public override fun popLast() {
         var var10000: Any = this.lastSelected
         if (var10000 != null) {
            var var5: LastSelectable = (LastSelectable)var10000
            if (var10000 !is LastSelectable) {
               var5 = null
            }

            var5 = var5
            if (var5 != null) {
               var5.popLast()
            }
         }

         var10000 = this.lastSelected
         if (var10000 != null) {
            this.setFocused((GuiEventListener)var10000)
         }

         if (this.lastSelected == null) {
            this.setFocused(CollectionsKt.firstOrNull(this.selectableChildren()) as GuiEventListener)
         }
      }

      public override fun isFocused(): Boolean {
         return this.getParentElement().getFocused() == this
      }

      public override fun setFocused(focused: Boolean) {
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

      public open fun isDragging(): Boolean {
         return this.dragging
      }

      public open fun setDragging(dragging: Boolean) {
         this.dragging = dragging
      }

      public open fun isMouseOver(mouseX: Double, mouseY: Double): Boolean {
         return this.getParentElement().isMouseOver(mouseX, mouseY)
            && mouseX >= this.x.get().intValue()
            && mouseY >= this.top.get().intValue()
            && mouseX < this.x.plus(this.w)
            && mouseY < this.bottom.get().intValue()
         }

      @Deprecated(message = "Use renderEntry/renderBorder/renderHighlight for rendering instead")
      @Internal
      public override fun render(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
         if (this.getVisibility().visible) {
            val xx: Int = this.x.get()
            val tt: Int = this.top.get()
            val ww: Int = this.w.get()
            val hh: Int = this.h
            val bl: Boolean = this.isMouseOver((double)mouseX, (double)mouseY)
            this.renderHighlight(context, xx, tt, ww, hh, mouseX, mouseY, bl, this.isFocused(), delta)
            this.renderBorder(context, xx, tt, ww, hh, mouseX, mouseY, bl, this.isFocused(), delta)
            this.renderEntry(context, xx, tt, ww, hh, mouseX, mouseY, bl, this.isFocused(), delta)
         }
      }

      public abstract fun renderEntry(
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
      }

      public open fun renderBorder(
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
      }

      public open fun renderHighlight(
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
      }

      public fun renderExtras(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
         this.renderExtras(
            context,
            this.x.get(),
            this.top.get(),
            this.w.get(),
            this.h,
            mouseX,
            mouseY,
            this.isMouseOver((double)mouseX, (double)mouseY),
            this.isFocused(),
            delta
         )
      }

      public open fun renderExtras(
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
      }

      public open fun getCurrentFocusPath(): ComponentPath? {
         return super.getCurrentFocusPath()
      }

      public open fun nextFocusPath(navigation: FocusNavigationEvent): ComponentPath? {
         if (this.selectableChildren().isEmpty()) {
            return null
         } else {
            if (navigation is ArrowNavigation) {
               val i: Int = if ((navigation as ArrowNavigation).direction().isPositive()) 1 else -1

               // $VF: Unable to resugar Kotlin loop from Java for loop
               var k: Int = Mth.clamp(i + CollectionsKt.indexOf(this.selectableChildren(), this.getFocused()), 0, this.selectableChildren().size() - 1)
               while (true) {
                  if (k >= 0 && k < this.selectableChildren().size()) break
                  val var10000: Any = this.selectableChildren().get(k)
                  val guiNavigationPath: ComponentPath = (var10000 as GuiEventListener).nextFocusPath(navigation)
                  if (guiNavigationPath != null) {
                     return ComponentPath.path(this, guiNavigationPath)
                  }

                  k += i
               }
            } else if (navigation is TabNavigation) {
               return this.computeNavigationPath(navigation as TabNavigation)
            }

            return null
         }
      }

      private fun computeNavigationPath(navigation: TabNavigation): ComponentPath? {
         // $VF: Couldn't be decompiled
         // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
         // java.lang.IllegalStateException: Anonymous class does not have Class Kotlin metadata
         //   at org.vineflower.kotlin.KotlinWriter.writeClassDefinition(KotlinWriter.java:742)
         //   at org.vineflower.kotlin.KotlinWriter.writeClass(KotlinWriter.java:309)
         //   at org.vineflower.kotlin.expr.KNewExprent.toJava(KNewExprent.java:178)
         //   at org.jetbrains.java.decompiler.modules.decompiler.exps.FunctionExprent.wrapOperandString(FunctionExprent.java:770)
         //   at org.jetbrains.java.decompiler.modules.decompiler.exps.FunctionExprent.wrapOperandString(FunctionExprent.java:736)
         //
         // Bytecode:
         // 000: aload 1
         // 001: invokevirtual net/minecraft/client/gui/navigation/FocusNavigationEvent$TabNavigation.forward ()Z
         // 004: istore 2
         // 005: aload 0
         // 006: invokevirtual me/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Entry.getFocused ()Lnet/minecraft/client/gui/components/events/GuiEventListener;
         // 009: astore 3
         // 00a: aload 3
         // 00b: dup
         // 00c: ifnull 01b
         // 00f: aload 1
         // 010: checkcast net/minecraft/client/gui/navigation/FocusNavigationEvent
         // 013: invokeinterface net/minecraft/client/gui/components/events/GuiEventListener.nextFocusPath (Lnet/minecraft/client/gui/navigation/FocusNavigationEvent;)Lnet/minecraft/client/gui/ComponentPath; 2
         // 018: goto 01d
         // 01b: pop
         // 01c: aconst_null
         // 01d: astore 4
         // 01f: aload 4
         // 021: ifnull 02e
         // 024: aload 0
         // 025: checkcast net/minecraft/client/gui/components/events/ContainerEventHandler
         // 028: aload 4
         // 02a: invokestatic net/minecraft/client/gui/ComponentPath.path (Lnet/minecraft/client/gui/components/events/ContainerEventHandler;Lnet/minecraft/client/gui/ComponentPath;)Lnet/minecraft/client/gui/ComponentPath;
         // 02d: areturn
         // 02e: new java/util/ArrayList
         // 031: dup
         // 032: aload 0
         // 033: invokevirtual me/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Entry.selectableChildren ()Ljava/util/List;
         // 036: checkcast java/util/Collection
         // 039: invokespecial java/util/ArrayList.<init> (Ljava/util/Collection;)V
         // 03c: checkcast java/util/List
         // 03f: astore 5
         // 041: aload 5
         // 043: invokedynamic invoke ()Lkotlin/jvm/functions/Function1; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, me/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Entry.computeNavigationPath$lambda$0 (Lnet/minecraft/client/gui/components/events/GuiEventListener;)I, (Lnet/minecraft/client/gui/components/events/GuiEventListener;)Ljava/lang/Integer; ]
         // 048: invokedynamic applyAsInt (Lkotlin/jvm/functions/Function1;)Ljava/util/function/ToIntFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)I, me/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Entry.computeNavigationPath$lambda$1 (Lkotlin/jvm/functions/Function1;Ljava/lang/Object;)I, (Ljava/lang/Object;)I ]
         // 04d: invokestatic java/util/Comparator.comparingInt (Ljava/util/function/ToIntFunction;)Ljava/util/Comparator;
         // 050: invokestatic java/util/Collections.sort (Ljava/util/List;Ljava/util/Comparator;)V
         // 053: aload 5
         // 055: aload 3
         // 056: invokeinterface java/util/List.indexOf (Ljava/lang/Object;)I 2
         // 05b: istore 6
         // 05d: aload 3
         // 05e: ifnull 075
         // 061: iload 6
         // 063: iflt 075
         // 066: iload 6
         // 068: iload 2
         // 069: ifeq 070
         // 06c: bipush 1
         // 06d: goto 071
         // 070: bipush 0
         // 071: iadd
         // 072: goto 084
         // 075: iload 2
         // 076: ifeq 07d
         // 079: bipush 0
         // 07a: goto 084
         // 07d: aload 5
         // 07f: invokeinterface java/util/List.size ()I 1
         // 084: istore 7
         // 086: aload 5
         // 088: iload 7
         // 08a: invokeinterface java/util/List.listIterator (I)Ljava/util/ListIterator; 2
         // 08f: astore 8
         // 091: iload 2
         // 092: ifeq 0a4
         // 095: new me/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Entry$computeNavigationPath$booleanSupplier$1
         // 098: dup
         // 099: aload 8
         // 09b: invokespecial me/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Entry$computeNavigationPath$booleanSupplier$1.<init> (Ljava/lang/Object;)V
         // 09e: checkcast kotlin/reflect/KFunction
         // 0a1: goto 0b0
         // 0a4: new me/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Entry$computeNavigationPath$booleanSupplier$2
         // 0a7: dup
         // 0a8: aload 8
         // 0aa: invokespecial me/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Entry$computeNavigationPath$booleanSupplier$2.<init> (Ljava/lang/Object;)V
         // 0ad: checkcast kotlin/reflect/KFunction
         // 0b0: astore 9
         // 0b2: iload 2
         // 0b3: ifeq 0c5
         // 0b6: new me/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Entry$computeNavigationPath$supplier$1
         // 0b9: dup
         // 0ba: aload 8
         // 0bc: invokespecial me/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Entry$computeNavigationPath$supplier$1.<init> (Ljava/lang/Object;)V
         // 0bf: checkcast kotlin/reflect/KFunction
         // 0c2: goto 0d1
         // 0c5: new me/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Entry$computeNavigationPath$supplier$2
         // 0c8: dup
         // 0c9: aload 8
         // 0cb: invokespecial me/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Entry$computeNavigationPath$supplier$2.<init> (Ljava/lang/Object;)V
         // 0ce: checkcast kotlin/reflect/KFunction
         // 0d1: astore 10
         // 0d3: aload 9
         // 0d5: checkcast kotlin/jvm/functions/Function0
         // 0d8: invokeinterface kotlin/jvm/functions/Function0.invoke ()Ljava/lang/Object; 1
         // 0dd: checkcast java/lang/Boolean
         // 0e0: invokevirtual java/lang/Boolean.booleanValue ()Z
         // 0e3: ifeq 116
         // 0e6: aload 10
         // 0e8: checkcast kotlin/jvm/functions/Function0
         // 0eb: invokeinterface kotlin/jvm/functions/Function0.invoke ()Ljava/lang/Object; 1
         // 0f0: checkcast net/minecraft/client/gui/components/events/GuiEventListener
         // 0f3: dup
         // 0f4: ifnull 103
         // 0f7: aload 1
         // 0f8: checkcast net/minecraft/client/gui/navigation/FocusNavigationEvent
         // 0fb: invokeinterface net/minecraft/client/gui/components/events/GuiEventListener.nextFocusPath (Lnet/minecraft/client/gui/navigation/FocusNavigationEvent;)Lnet/minecraft/client/gui/ComponentPath; 2
         // 100: goto 105
         // 103: pop
         // 104: aconst_null
         // 105: astore 11
         // 107: aload 11
         // 109: ifnull 0d3
         // 10c: aload 0
         // 10d: checkcast net/minecraft/client/gui/components/events/ContainerEventHandler
         // 110: aload 11
         // 112: invokestatic net/minecraft/client/gui/ComponentPath.path (Lnet/minecraft/client/gui/components/events/ContainerEventHandler;Lnet/minecraft/client/gui/ComponentPath;)Lnet/minecraft/client/gui/ComponentPath;
         // 115: areturn
         // 116: aconst_null
         // 117: areturn
      }

      public open fun getRectangle(): ScreenRectangle {
         return ScreenRectangle(this.x.get(), this.top.get(), this.w.get(), this.h)
      }

      public override fun appendNarrations(builder: NarrationElementOutput) {
         this.appendTitleNarrations(builder)
         val list: java.util.List = this.selectableChildren()
         val selectedElementNarrationData: NarratableSearchResult = Screen.findNarratableWidget(list, this.focusedSelectable)
         if (selectedElementNarrationData != null) {
            if (selectedElementNarrationData.priority().isTerminal()) {
               this.focusedSelectable = selectedElementNarrationData.entry()
            }

            if (list.size() > 1) {
               builder.add(
                  NarratedElementType.POSITION,
                  FcText.INSTANCE.translatable("fc.narrator.position.entry", selectedElementNarrationData.index() + 1, list.size()) as Component
               )
               if (selectedElementNarrationData.priority() === NarrationPriority.FOCUSED) {
                  builder.add(NarratedElementType.USAGE, FcText.INSTANCE.translatable("narration.component_list.usage") as Component)
               }
            }

            selectedElementNarrationData.entry().updateNarration(builder.nest())
         }
      }

      public open fun appendTitleNarrations(builder: NarrationElementOutput) {
         builder.add(NarratedElementType.TITLE, this.texts.name)
      }

      public override fun toString(): String {
         return "Entry:${this.scope}"
      }

      public companion object {
         @JvmField
         @NotNull
         public final val EMPTY_RESULTS: Function<String, List<Result>>

         @JvmField
         @NotNull
         public final val EMPTY_PREFIX: Supplier<List<Component>>
      }

      internal interface EntryPos : Pos {
         @JvmStatic
         DynamicListWidget.Entry.EntryPos.Companion Companion = DynamicListWidget.Entry.EntryPos.Companion.$$INSTANCE;

         public val previous: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Entry.EntryPos?

         public var next: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Entry.EntryPos?
            internal final set

         public abstract fun getEntry(): DynamicListWidget.Entry? {
         }

         public open fun neighbor(up: Boolean): me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Entry.EntryPos? {
            return if (up) this.previous else this.next
         }

         public open fun getSelectableNeighbor(up: Boolean): DynamicListWidget.Entry? {
            val var10000: DynamicListWidget.Entry.EntryPos = this.neighbor(up)
            return if (var10000 != null) var10000.getThisOrSelectableNeighbor(up) else null
         }

         public open fun getThisOrSelectableNeighbor(up: Boolean): DynamicListWidget.Entry? {
            var var10000: DynamicListWidget.Entry = this.getEntry()
            if (var10000 == null) {
               val var2: DynamicListWidget.Entry.EntryPos = this.neighbor(up)
               var10000 = if (var2 != null) var2.getThisOrSelectableNeighbor(up) else null
            }

            return var10000
         }

         public companion object {
            @JvmField
            @NotNull
            public final val ZERO: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Entry.EntryPos
         }

         // $VF: Class flags could not be determined
         internal class DefaultImpls {
            @java.lang.Deprecated
            @JvmStatic
            fun neighbor(`$this`: DynamicListWidget.Entry.EntryPos, up: Boolean): DynamicListWidget.Entry.EntryPos {
               `$this`.neighbor(up)
            }

            @java.lang.Deprecated
            @JvmStatic
            fun getSelectableNeighbor(`$this`: DynamicListWidget.Entry.EntryPos, up: Boolean): DynamicListWidget.Entry {
               `$this`.getSelectableNeighbor(up)
            }

            @java.lang.Deprecated
            @JvmStatic
            fun getThisOrSelectableNeighbor(`$this`: DynamicListWidget.Entry.EntryPos, up: Boolean): DynamicListWidget.Entry {
               `$this`.getThisOrSelectableNeighbor(up)
            }

            @java.lang.Deprecated
            @JvmStatic
            fun plus(`$this`: DynamicListWidget.Entry.EntryPos, other: Pos): Int {
               `$this`.plus(other)
            }

            @java.lang.Deprecated
            @JvmStatic
            fun minus(`$this`: DynamicListWidget.Entry.EntryPos, other: Pos): Int {
               `$this`.minus(other)
            }

            @java.lang.Deprecated
            @JvmStatic
            fun times(`$this`: DynamicListWidget.Entry.EntryPos, other: Pos): Int {
               `$this`.times(other)
            }

            @java.lang.Deprecated
            @JvmStatic
            fun div(`$this`: DynamicListWidget.Entry.EntryPos, other: Pos): Int {
               `$this`.div(other)
            }

            @java.lang.Deprecated
            @JvmStatic
            fun rem(`$this`: DynamicListWidget.Entry.EntryPos, other: Pos): Int {
               `$this`.rem(other)
            }
         }
      }

      @SourceDebugExtension(["SMAP\nDynamicListWidget.kt\nKotlin\n*S Kotlin\n*F\n+ 1 DynamicListWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Entry$RelEntryPos\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,1541:1\n1#2:1542\n*E\n"])
      private inner class RelEntryPos(parent: Pos,
            previous: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Entry.EntryPos?,
            next: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Entry.EntryPos? = ...,
            offset: Int = ...
         ) : me.fzzyhmstrs.fzzy_config.util.pos.SuppliedPos(parent, 0, ConstSupplier<>(offset)),
         DynamicListWidget.Entry.EntryPos {
         public open val previous: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Entry.EntryPos?

         public open var next: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Entry.EntryPos?
            internal final set

         init {
            this.previous = previous
            this.next = next
         }

         public override fun getEntry(): DynamicListWidget.Entry? {
            val var1: DynamicListWidget.Entry = Entry.this
            return if (Entry.this.getVisibility().selectable) var1 else null
         }
      }

      public interface SelectableElement : NarratableEntry, GuiEventListener
   }

   private data class GroupPair(groupEntry: DynamicListWidget.Entry, unfolded: Boolean) {
      public final val groupEntry: DynamicListWidget.Entry

      public final var unfolded: Boolean
         internal set

      init {
         this.groupEntry = groupEntry
         this.unfolded = unfolded
      }

      public operator fun component1(): DynamicListWidget.Entry {
         return this.groupEntry
      }

      public operator fun component2(): Boolean {
         return this.unfolded
      }

      public fun copy(groupEntry: DynamicListWidget.Entry = this.groupEntry, unfolded: Boolean = this.unfolded): me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.GroupPair {
         return DynamicListWidget.GroupPair(groupEntry, unfolded)
      }

      public override fun toString(): String {
         return "GroupPair(groupEntry=${this.groupEntry}, unfolded=${this.unfolded})"
      }

      public override fun hashCode(): Int {
         return this.groupEntry.hashCode() * 31 + java.lang.Boolean.hashCode(this.unfolded)
      }

      public override operator fun equals(other: Any?): Boolean {
         label28@
         if (this === other) {
            return true
         } else {
            return other is DynamicListWidget.GroupPair
               && this.groupEntry == (other as DynamicListWidget.GroupPair).groupEntry
               && this.unfolded == (other as DynamicListWidget.GroupPair).unfolded
            }
      }
   }

   public data class ListSpec(leftPadding: Int = 16,
      rightPadding: Int = 10,
      verticalPadding: Int = 4,
      verticalFirstPadding: Int = verticalPadding,
      verticalLastPadding: Int = verticalFirstPadding,
      hideScrollBar: Boolean = false,
      listNarrationKey: String = "fc.narrator.position.config"
   ) {
      public final val leftPadding: Int
      public final val rightPadding: Int
      public final val verticalPadding: Int
      public final val verticalFirstPadding: Int
      public final val verticalLastPadding: Int
      public final val hideScrollBar: Boolean
      public final val listNarrationKey: String

      init {
         this.leftPadding = leftPadding
         this.rightPadding = rightPadding
         this.verticalPadding = verticalPadding
         this.verticalFirstPadding = verticalFirstPadding
         this.verticalLastPadding = verticalLastPadding
         this.hideScrollBar = hideScrollBar
         this.listNarrationKey = listNarrationKey
      }

      public operator fun component1(): Int {
         return this.leftPadding
      }

      public operator fun component2(): Int {
         return this.rightPadding
      }

      public operator fun component3(): Int {
         return this.verticalPadding
      }

      public operator fun component4(): Int {
         return this.verticalFirstPadding
      }

      public operator fun component5(): Int {
         return this.verticalLastPadding
      }

      public operator fun component6(): Boolean {
         return this.hideScrollBar
      }

      public operator fun component7(): String {
         return this.listNarrationKey
      }

      public fun copy(
         leftPadding: Int = this.leftPadding,
         rightPadding: Int = this.rightPadding,
         verticalPadding: Int = this.verticalPadding,
         verticalFirstPadding: Int = this.verticalFirstPadding,
         verticalLastPadding: Int = this.verticalLastPadding,
         hideScrollBar: Boolean = this.hideScrollBar,
         listNarrationKey: String = this.listNarrationKey
      ): me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.ListSpec {
         return DynamicListWidget.ListSpec(
            leftPadding, rightPadding, verticalPadding, verticalFirstPadding, verticalLastPadding, hideScrollBar, listNarrationKey
         )
      }

      public override fun toString(): String {
         return "ListSpec(leftPadding=${this.leftPadding}, rightPadding=${this.rightPadding}, verticalPadding=${this.verticalPadding}, verticalFirstPadding=${this.verticalFirstPadding}, verticalLastPadding=${this.verticalLastPadding}, hideScrollBar=${this.hideScrollBar}, listNarrationKey=${this.listNarrationKey})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (
                                    (
                                             (Integer.hashCode(this.leftPadding) * 31 + Integer.hashCode(this.rightPadding)) * 31
                                                + Integer.hashCode(this.verticalPadding)
                                          )
                                          * 31
                                       + Integer.hashCode(this.verticalFirstPadding)
                                 )
                                 * 31
                              + Integer.hashCode(this.verticalLastPadding)
                        )
                        * 31
                     + java.lang.Boolean.hashCode(this.hideScrollBar)
               )
               * 31
            + this.listNarrationKey.hashCode()
         }

      public override operator fun equals(other: Any?): Boolean {
         label58@
         if (this === other) {
            return true
         } else {
            return other is DynamicListWidget.ListSpec
               && this.leftPadding == (other as DynamicListWidget.ListSpec).leftPadding
               && this.rightPadding == (other as DynamicListWidget.ListSpec).rightPadding
               && this.verticalPadding == (other as DynamicListWidget.ListSpec).verticalPadding
               && this.verticalFirstPadding == (other as DynamicListWidget.ListSpec).verticalFirstPadding
               && this.verticalLastPadding == (other as DynamicListWidget.ListSpec).verticalLastPadding
               && this.hideScrollBar == (other as DynamicListWidget.ListSpec).hideScrollBar
               && this.listNarrationKey == (other as DynamicListWidget.ListSpec).listNarrationKey
            }
      }

      fun ListSpec() {
         this(0, 0, 0, 0, 0, false, null, 127, null)
      }
   }

   public data class Scope(scope: String, group: String = "", inGroups: List<String> = CollectionsKt.emptyList()) {
      public final val scope: String
      public final val group: String
      public final val inGroups: List<String>

      init {
         this.scope = scope
         this.group = group
         this.inGroups = inGroups
      }

      public operator fun component1(): String {
         return this.scope
      }

      public operator fun component2(): String {
         return this.group
      }

      public operator fun component3(): List<String> {
         return this.inGroups
      }

      public fun copy(scope: String = this.scope, group: String = this.group, inGroups: List<String> = this.inGroups): me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Scope {
         return DynamicListWidget.Scope(scope, group, inGroups)
      }

      public override fun toString(): String {
         return "Scope(scope=${this.scope}, group=${this.group}, inGroups=${this.inGroups})"
      }

      public override fun hashCode(): Int {
         return (this.scope.hashCode() * 31 + this.group.hashCode()) * 31 + this.inGroups.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         label34@
         if (this === other) {
            return true
         } else {
            return other is DynamicListWidget.Scope
               && this.scope == (other as DynamicListWidget.Scope).scope
               && this.group == (other as DynamicListWidget.Scope).group
               && this.inGroups == (other as DynamicListWidget.Scope).inGroups
            }
      }
   }

   public enum class Visibility(flags: Int, affectedBy: Predicate<me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Visibility>) :
      DynamicListWidget.VisibilityProvider {
      VISIBLE(5, { v: DynamicListWidget.Visibility ->
         !v.group
      }),
      VISIBLE_SEARCHED(37, { v: DynamicListWidget.Visibility ->
         !v.group
      }),
      HIDDEN(16, { v: DynamicListWidget.Visibility ->
         !v.group
      }),
      HIDDEN_SEARCHED(32, { v: DynamicListWidget.Visibility ->
         !v.group
      }),
      HIDDEN_CLOSED(80, { v: DynamicListWidget.Visibility ->
         !v.group
      }),
      FILTERED(128, { v: DynamicListWidget.Visibility ->
         !v.group
      }),
      GROUP_VISIBLE(15, { v: DynamicListWidget.Visibility ->
         v.group
      }),
      GROUP_VISIBLE_SEARCHED(47, { v: DynamicListWidget.Visibility ->
         v.group
      }),
      GROUP_VISIBLE_CLOSED(79, { v: DynamicListWidget.Visibility ->
         v.group
      }),
      GROUP_FILTERED(138, { v: DynamicListWidget.Visibility ->
         v.group
      }),
      GROUP_HIDDEN(26, { v: DynamicListWidget.Visibility ->
         v.group
      }),
      GROUP_HIDDEN_SEARCHED(58, { v: DynamicListWidget.Visibility ->
         v.group
      }),
      GROUP_HIDDEN_CLOSED(90, { v: DynamicListWidget.Visibility ->
         v.group
      }),
      GROUP_DISABLED(10, { var0: DynamicListWidget.Visibility ->
         false
      }),
      HEADER_VISIBLE(3, { var0: DynamicListWidget.Visibility ->
         false
      });

      private final val flags: Int
      public final val affectedBy: Predicate<me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Visibility>

      init {
         this.flags = flags
         this.affectedBy = affectedBy
      }

      public final val visible: Boolean
         public final get() {
            return (this.flags and 1) == 1
         }


      public final val skip: Boolean
         public final get() {
            return (this.flags and 2) == 2
         }


      public final val selectable: Boolean
         public final get() {
            return (this.flags and 4) == 4
         }


      public final val group: Boolean
         public final get() {
            return (this.flags and 8) == 8
         }


      public final val repeatable: Boolean
         public final get() {
            return (this.flags and 16) == 16
         }


      public final val searched: Boolean
         public final get() {
            return (this.flags and 32) == 32
         }


      public final val closed: Boolean
         public final get() {
            return (this.flags and 64) == 64
         }


      public final val filtered: Boolean
         public final get() {
            return (this.flags and 128) == 128
         }


      public override fun get(): me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Visibility {
         return this
      }

      @JvmStatic
      fun getEntries(): EnumEntries<DynamicListWidget.Visibility> {
         $ENTRIES
      }

      @SourceDebugExtension(["SMAP\nDynamicListWidget.kt\nKotlin\n*S Kotlin\n*F\n+ 1 DynamicListWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Visibility$Companion\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,1541:1\n1786#2,3:1542\n*S KotlinDebug\n*F\n+ 1 DynamicListWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/DynamicListWidget$Visibility$Companion\n*L\n1439#1:1542,3\n*E\n"])
      public companion object {
         @JvmField
         @NotNull
         internal final val GROUP_PREFIX: List<Component>

         public fun disable(visibilityStack: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.VisibilityStack) {
            visibilityStack.push(DynamicListWidget.Visibility.GROUP_DISABLED)
         }

         public fun filter(visibilityStack: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.VisibilityStack) {
            visibilityStack.push(DynamicListWidget.Visibility.FILTERED)
         }

         public fun unfilter(visibilityStack: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.VisibilityStack) {
            visibilityStack.remove(DynamicListWidget.Visibility.FILTERED)
         }

         public fun searched(visibilityStack: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.VisibilityStack) {
            visibilityStack.push(DynamicListWidget.Visibility.VISIBLE_SEARCHED)
            visibilityStack.push(DynamicListWidget.Visibility.GROUP_VISIBLE_SEARCHED)
         }

         public fun unsearched(visibilityStack: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.VisibilityStack) {
            visibilityStack.remove(DynamicListWidget.Visibility.VISIBLE_SEARCHED)
            visibilityStack.remove(DynamicListWidget.Visibility.GROUP_VISIBLE_SEARCHED)
         }

         public fun close(visibilityStack: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.VisibilityStack) {
            visibilityStack.push(DynamicListWidget.Visibility.HIDDEN_CLOSED)
            visibilityStack.push(DynamicListWidget.Visibility.GROUP_HIDDEN_CLOSED)
         }

         public fun hide(visibilityStack: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.VisibilityStack) {
            visibilityStack.push(DynamicListWidget.Visibility.HIDDEN)
            visibilityStack.push(DynamicListWidget.Visibility.GROUP_HIDDEN)
         }

         public fun hideSearched(visibilityStack: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.VisibilityStack) {
            visibilityStack.push(DynamicListWidget.Visibility.HIDDEN_SEARCHED)
            visibilityStack.push(DynamicListWidget.Visibility.GROUP_HIDDEN_SEARCHED)
         }

         public fun unhide(visibilityStack: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.VisibilityStack) {
            visibilityStack.remove(DynamicListWidget.Visibility.HIDDEN)
            visibilityStack.remove(DynamicListWidget.Visibility.GROUP_HIDDEN)
            visibilityStack.remove(DynamicListWidget.Visibility.HIDDEN_SEARCHED)
            visibilityStack.remove(DynamicListWidget.Visibility.GROUP_HIDDEN_SEARCHED)
            visibilityStack.remove(DynamicListWidget.Visibility.HIDDEN_CLOSED)
            visibilityStack.remove(DynamicListWidget.Visibility.GROUP_HIDDEN_CLOSED)
         }

         public fun groupFilter(groupEntries: Collection<DynamicListWidget.Entry>): Consumer<
               me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.VisibilityStack
            > {
            val `$this$all$iv`: java.lang.Iterable = groupEntries
            var var10000: Boolean
            if ((groupEntries as java.util.Collection).isEmpty()) {
               var10000 = true
            } else {
               val var4: java.util.Iterator = `$this$all$iv`.iterator()

               while (true) {
                  if (!var4.hasNext()) {
                     var10000 = true
                     break
                  }

                  if (!(var4.next() as DynamicListWidget.Entry).getVisibility().filtered) {
                     var10000 = false
                     break
                  }
               }
            }

            return if (var10000) { stack: DynamicListWidget.VisibilityStack ->
               stack.push(DynamicListWidget.Visibility.GROUP_FILTERED)
            } else { stack: DynamicListWidget.VisibilityStack ->
               stack.remove(DynamicListWidget.Visibility.GROUP_FILTERED)
            }
         }
      }
   }

   @FunctionalInterface
   public fun interface VisibilityProvider {
      public abstract fun get(): me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Visibility {
      }

      public open fun getRoot(): me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Visibility {
         return this.get()
      }

      // $VF: Class flags could not be determined
      internal class DefaultImpls {
         @java.lang.Deprecated
         @JvmStatic
         fun getRoot(`$this`: DynamicListWidget.VisibilityProvider): DynamicListWidget.Visibility {
            `$this`.getRoot()
         }
      }
   }

   public data class VisibilityStack(baseVisibility: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Visibility,
         visibilityStack: LinkedList<me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Visibility>
      ) :
      DynamicListWidget.VisibilityStackProvider {
      private final val baseVisibility: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Visibility
      private final val visibilityStack: LinkedList<me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Visibility>

      init {
         this.baseVisibility = baseVisibility
         this.visibilityStack = visibilityStack
      }

      public override fun get(): me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Visibility {
         var var10000: DynamicListWidget.Visibility = CollectionsKt.firstOrNull(this.visibilityStack) as DynamicListWidget.Visibility
         if (var10000 == null) {
            var10000 = this.baseVisibility
         }

         return var10000
      }

      public override fun getRoot(): me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Visibility {
         return this.baseVisibility
      }

      public override fun push(v: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Visibility) {
         if (this.baseVisibility.affectedBy.test(v) && (v.repeatable || !this.visibilityStack.contains(v))) {
            this.visibilityStack.push(v)
         }
      }

      public override fun remove(v: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Visibility) {
         if (this.baseVisibility.affectedBy.test(v)) {
            this.visibilityStack.removeFirstOccurrence(v)
         }
      }

      private operator fun component1(): me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Visibility {
         return this.baseVisibility
      }

      private operator fun component2(): LinkedList<me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Visibility> {
         return this.visibilityStack
      }

      public fun copy(
         baseVisibility: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Visibility = this.baseVisibility,
         visibilityStack: LinkedList<me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Visibility> = this.visibilityStack
      ): me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.VisibilityStack {
         return DynamicListWidget.VisibilityStack(baseVisibility, visibilityStack)
      }

      public override fun toString(): String {
         return "VisibilityStack(baseVisibility=${this.baseVisibility}, visibilityStack=${this.visibilityStack})"
      }

      public override fun hashCode(): Int {
         return this.baseVisibility.hashCode() * 31 + this.visibilityStack.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         label28@
         if (this === other) {
            return true
         } else {
            return other is DynamicListWidget.VisibilityStack
               && this.baseVisibility === (other as DynamicListWidget.VisibilityStack).baseVisibility
               && this.visibilityStack == (other as DynamicListWidget.VisibilityStack).visibilityStack
            }
      }
   }

   public interface VisibilityStackProvider : DynamicListWidget.VisibilityProvider {
      public abstract fun push(v: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Visibility) {
      }

      public abstract fun remove(v: me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Visibility) {
      }

      // $VF: Class flags could not be determined
      internal class DefaultImpls {
         @java.lang.Deprecated
         @JvmStatic
         fun getRoot(`$this`: DynamicListWidget.VisibilityStackProvider): DynamicListWidget.Visibility {
            `$this`.getRoot()
         }
      }
   }
}
